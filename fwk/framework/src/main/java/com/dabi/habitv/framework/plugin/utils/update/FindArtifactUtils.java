package com.dabi.habitv.framework.plugin.utils.update;

import com.dabi.habitv.framework.FrameworkConf;
import com.dabi.habitv.framework.plugin.utils.AlphanumComparator;
import com.dabi.habitv.framework.plugin.utils.RetrieverUtils;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FindArtifactUtils {

    private static final Logger LOG = LoggerFactory.getLogger(FindArtifactUtils.class);

    private static final Object MANIFEST_LOCK = new Object();

    private static final long MANIFEST_CACHE_MS = 60_000L;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    /** Parses {@code update-manifest.json} body (used by tests and tooling). */
    public static UpdateManifestRoot parseUpdateManifestJson(final String json) throws IOException {
        return MAPPER.readValue(json, UpdateManifestRoot.class);
    }

    private static String manifestCacheBaseUrl;

    private static UpdateManifestRoot manifestCacheRoot;

    /** When non-null and {@code false}, the last fetch had no manifest file (cache negative result). */
    private static Boolean manifestCacheMissingMarker;

    private static long manifestCacheExpiresMs;

    private static List<String> EXCLUDE =
            Arrays.asList("Parent Directory", "Name", "Last modified", "Size", "Description");

    public static class ArtifactVersion {
        private String artifactId;
        private final String url;
        private final String version;
        /** Expected SHA-256 (hex) from update manifest; optional for legacy index mode. */
        private final String sha256;

        public ArtifactVersion(final String url, final String version, final String sha256) {
            this.url = url;
            this.version = version;
            this.sha256 = sha256;
        }

        public String getUrl() {
            return url;
        }

        public String getVersion() {
            return version;
        }

        public String getArtifactId() {
            return artifactId;
        }

        public void setArtifactId(final String artifactId) {
            this.artifactId = artifactId;
        }

        /** Hex digest from manifest, or null when not supplied (legacy updates). */
        public String getSha256() {
            return sha256;
        }

        @Override
        public String toString() {
            return "ArtifactVersion [url=" + url + ", version=" + version + "]";
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static final class UpdateManifestRoot {
        public Map<String, UpdateManifestPlugin> plugins = new LinkedHashMap<>();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static final class UpdateManifestPlugin {
        public String version;
        public String url;
        public String sha256;
    }

    /**
     * When a valid {@code update-manifest.json} exists, it fully governs resolution for that base URL (no HTML
     * fallback for missing plugins).
     */
    private record ManifestLookup(Optional<ArtifactVersion> hit, boolean manifestAuthoritative) {
        static ManifestLookup absent() {
            return new ManifestLookup(Optional.empty(), false);
        }

        static ManifestLookup authoritative(final Optional<ArtifactVersion> artifact) {
            return new ManifestLookup(artifact, true);
        }
    }

    public static ArtifactVersion findLastVersionUrl(
            final String groupId,
            final String artifactId,
            final String coreVersion,
            final boolean autoriseSnapshot,
            String extension) {
        final String ext = normalizeExtension(extension);
        final ManifestLookup lookup = resolveFromUpdateManifest(artifactId, coreVersion, autoriseSnapshot, ext);
        if (lookup.hit().isPresent()) {
            final ArtifactVersion v = lookup.hit().get();
            v.setArtifactId(artifactId);
            return v;
        }
        if (lookup.manifestAuthoritative()) {
            return null;
        }

        final String versionMaj = getVersionMaj(coreVersion);
        final String groupIdUrl = groupId.replace(".", "/");
        final String artifactURL = FrameworkConf.UPDATE_URL + "/" + groupIdUrl + "/" + artifactId;

        final ArtifactVersion lastVersion = findLastVersionUrlLegacy(artifactURL, versionMaj, autoriseSnapshot, ext);
        if (lastVersion == null) {
            return null;
        }
        lastVersion.setArtifactId(artifactId);
        return lastVersion;
    }

    private static String normalizeExtension(String extension) {
        if (extension == null || extension.isEmpty()) {
            return "";
        }
        return extension.charAt(0) == '.' ? extension.substring(1) : extension;
    }

    /**
     * Resolves an artifact using {@code update-manifest.json} next to {@link FrameworkConf#UPDATE_URL}
     * (GitHub Releases "latest/download" layout). Falls back to legacy HTML directory scraping only when the
     * manifest file is absent or not JSON.
     */
    private static ManifestLookup resolveFromUpdateManifest(
            final String artifactId, final String coreVersion, final boolean autoriseSnapshot, final String extension) {
        final Optional<UpdateManifestRoot> root = loadUpdateManifest();
        if (root.isEmpty()) {
            return ManifestLookup.absent();
        }
        final UpdateManifestRoot r = root.get();
        if (r.plugins == null) {
            return ManifestLookup.authoritative(Optional.empty());
        }
        final UpdateManifestPlugin entry = r.plugins.get(artifactId);
        if (entry == null || entry.version == null || entry.url == null) {
            return ManifestLookup.authoritative(Optional.empty());
        }
        if (!extension.isEmpty()) {
            final String lower = entry.url.toLowerCase(Locale.ROOT);
            if (!lower.endsWith("." + extension.toLowerCase(Locale.ROOT))) {
                return ManifestLookup.authoritative(Optional.empty());
            }
        }
        final String versionMaj = getVersionMaj(coreVersion);
        if (!versionMatches(entry.version, versionMaj, autoriseSnapshot)) {
            return ManifestLookup.authoritative(Optional.empty());
        }
        return ManifestLookup.authoritative(
                Optional.of(new ArtifactVersion(entry.url, entry.version, emptyToNull(entry.sha256))));
    }

    private static String emptyToNull(final String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        return s.trim();
    }

    private static boolean versionMatches(
            final String version, final String versionMaj, final boolean autoriseSnapshot) {
        if (versionMaj == null) {
            return true;
        }
        if (!version.startsWith(versionMaj)) {
            return false;
        }
        return !version.contains("SNAPSHOT") || autoriseSnapshot;
    }

    /**
     * @return empty if there is no usable manifest (caller may use legacy HTML index); non-empty if JSON was parsed
     *         successfully (caller must treat manifest as authoritative, even when the map has no matching plugin).
     */
    private static Optional<UpdateManifestRoot> loadUpdateManifest() {
        final String base = trimTrailingSlash(FrameworkConf.UPDATE_URL);
        synchronized (MANIFEST_LOCK) {
            final long now = System.currentTimeMillis();
            if (manifestCacheRoot != null && base.equals(manifestCacheBaseUrl) && now < manifestCacheExpiresMs) {
                return Optional.of(manifestCacheRoot);
            }
            if (Boolean.FALSE.equals(manifestCacheMissingMarker)
                    && base.equals(manifestCacheBaseUrl)
                    && now < manifestCacheExpiresMs) {
                return Optional.empty();
            }
            final String jsonUrl = base + "/update-manifest.json";
            final String body = RetrieverUtils.getUrlContentOrNull(jsonUrl, null);
            if (body == null || body.isBlank()) {
                manifestCacheBaseUrl = base;
                manifestCacheRoot = null;
                manifestCacheMissingMarker = Boolean.FALSE;
                manifestCacheExpiresMs = now + MANIFEST_CACHE_MS;
                return Optional.empty();
            }
            try {
                final UpdateManifestRoot parsed = parseUpdateManifestJson(body);
                manifestCacheBaseUrl = base;
                manifestCacheRoot = parsed;
                manifestCacheMissingMarker = null;
                manifestCacheExpiresMs = now + MANIFEST_CACHE_MS;
                return Optional.of(parsed);
            } catch (final Exception e) {
                LOG.warn("Invalid update-manifest.json from {}: {}", jsonUrl, e.toString());
                manifestCacheBaseUrl = base;
                manifestCacheRoot = null;
                manifestCacheMissingMarker = Boolean.FALSE;
                manifestCacheExpiresMs = now + MANIFEST_CACHE_MS;
                return Optional.empty();
            }
        }
    }

    private static String trimTrailingSlash(final String url) {
        if (url == null || url.isEmpty()) {
            return "";
        }
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    private static String getVersionMaj(final String coreVersion) {
        final String versionMaj;
        if (coreVersion == null) {
            versionMaj = null;
        } else {
            final String[] coreVersionSplit = coreVersion.split("\\.");
            if (coreVersionSplit.length < 2) {
                versionMaj = coreVersion;
            } else {
                versionMaj = coreVersionSplit[0] + "." + coreVersionSplit[1];
            }
        }
        return versionMaj;
    }

    private static ArtifactVersion findLastVersionUrlLegacy(
            final String artifactURL, final String versionMaj, final boolean autoriseSnapshot, final String extension) {
        List<String> items = findItems(Type.DIR, artifactURL + "/");
        final String version = findLastVersion(versionMaj, items, autoriseSnapshot);
        if (version == null) {
            return null;
        }
        final String artifactVersionUrl = artifactURL + "/" + version;
        items = findItems(Type.FILE, artifactVersionUrl);
        final List<String> files = new LinkedList<>();
        for (final String file : items) {
            if (extension.isEmpty() || file.endsWith("." + extension)) {
                files.add(file);
            }
        }
        if (files.isEmpty()) {
            return null;
        } else {
            Collections.sort(files);
            return new ArtifactVersion(artifactVersionUrl + "/" + files.get(files.size() - 1), version, null);
        }
    }

    private enum Type {
        FILE,
        DIR,
        ALL,
    }

    private static List<String> findItems(final Type type, final String url) {
        final org.jsoup.nodes.Document doc = Jsoup.parse(RetrieverUtils.getUrlContent(url, null));

        final Elements select = doc.select("a");

        final List<String> items = new LinkedList<>();
        if (!select.isEmpty()) {

            for (final Element aElement : select) {
                final String hRef = aElement.attr("href");
                final String text = aElement.text();
                final boolean isDirectory = isDirectory(hRef);
                if (!EXCLUDE.contains(text)
                        && (type == Type.ALL
                                || (type == Type.DIR && isDirectory)
                                || (type == Type.FILE && !isDirectory))) {
                    items.add(hRef.replace("/", ""));
                }
            }
        }
        return items;
    }

    private static String findLastVersion(
            final String versionRef, final List<String> items, final boolean autoriseSnapshot) {
        Collections.sort(items, AlphanumComparator.INSTANCE);
        for (int i = items.size() - 1; i >= 0; i--) {
            final String version = items.get(i);
            if (versionRef == null
                    || (version.startsWith(versionRef)
                            && ((autoriseSnapshot && version.contains("SNAPSHOT") || !version.contains("SNAPSHOT"))))) {
                return version;
            }
        }
        return null;
    }

    private static boolean isDirectory(final String attr) {
        return attr.endsWith("/");
    }
}
