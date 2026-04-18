package com.dabi.habitv.framework.plugin.utils.update;

import com.dabi.habitv.framework.FrameworkConf;
import com.dabi.habitv.framework.plugin.utils.AlphanumComparator;
import com.dabi.habitv.framework.plugin.utils.RetrieverUtils;
import java.util.LinkedList;
import java.util.List;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.parser.Parser;
import org.jsoup.select.Elements;

public class FindArtifactUtils {

    public static class ArtifactVersion {
        private String artifactId;
        private final String url;
        private final String version;

        private ArtifactVersion(final String url, final String version) {
            this.url = url;
            this.version = version;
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

        /** Not used for maven-metadata resolution; optional checksums would come from another source. */
        public String getSha256() {
            return null;
        }

        @Override
        public String toString() {
            return "ArtifactVersion [url=" + url + ", version=" + version + "]";
        }
    }

    public static ArtifactVersion findLastVersionUrl(
            final String groupId,
            final String artifactId,
            final String coreVersion,
            final boolean autoriseSnapshot,
            final String extension) {
        final String versionMaj = getVersionMaj(coreVersion);
        final String groupIdUrl = groupId.replace(".", "/");
        final String artifactBaseUrl = FrameworkConf.UPDATE_URL + "/" + groupIdUrl + "/" + artifactId;

        // 1. Lire maven-metadata.xml pour lister les versions disponibles
        final String metadataUrl = artifactBaseUrl + "/maven-metadata.xml";
        final String metadataXml = RetrieverUtils.getUrlContentOrNull(metadataUrl, null);
        if (metadataXml == null || metadataXml.isEmpty()) {
            return null;
        }

        final Document doc = Jsoup.parse(metadataXml, "", Parser.xmlParser());
        final Elements versionNodes = doc.select("metadata > versioning > versions > version");
        final List<String> versions = new LinkedList<>();
        for (final Element v : versionNodes) {
            versions.add(v.text());
        }
        if (versions.isEmpty()) {
            return null;
        }

        // 2. Trouver la dernière version compatible
        final String version = findLastVersion(versionMaj, versions, autoriseSnapshot);
        if (version == null) {
            return null;
        }

        // 3. Composer l'URL finale du fichier (déterministe pour les releases)
        //    Pour les SNAPSHOT, il faut lire le maven-metadata.xml du dossier version/
        //    pour avoir le timestamp exact.
        final String fileUrl;
        if (version.endsWith("-SNAPSHOT")) {
            fileUrl = resolveSnapshotUrl(artifactBaseUrl, artifactId, version, extension);
        } else {
            fileUrl = artifactBaseUrl + "/" + version + "/" + artifactId + "-" + version + "." + extension;
        }
        if (fileUrl == null) {
            return null;
        }

        final ArtifactVersion result = new ArtifactVersion(fileUrl, version);
        result.setArtifactId(artifactId);
        return result;
    }

    private static String resolveSnapshotUrl(
            final String artifactBaseUrl, final String artifactId, final String version, final String extension) {
        final String versionFolder = artifactBaseUrl + "/" + version;
        final String metaXml = RetrieverUtils.getUrlContentOrNull(versionFolder + "/maven-metadata.xml", null);
        if (metaXml == null || metaXml.isEmpty()) {
            // Fallback : le jar "-SNAPSHOT.jar" non daté (cas simple)
            return versionFolder + "/" + artifactId + "-" + version + "." + extension;
        }
        final Document doc = Jsoup.parse(metaXml, "", Parser.xmlParser());
        // On cherche le snapshotVersion correspondant à l'extension demandée
        final Elements snapshots = doc.select("metadata > versioning > snapshotVersions > snapshotVersion");
        for (final Element sv : snapshots) {
            final String ext = sv.select("extension").text();
            if (extension.equalsIgnoreCase(ext)) {
                final String value = sv.select("value").text();
                return versionFolder + "/" + artifactId + "-" + value + "." + extension;
            }
        }
        return versionFolder + "/" + artifactId + "-" + version + "." + extension;
    }

    private static String getVersionMaj(final String coreVersion) {
        if (coreVersion == null) {
            return null;
        }
        final String[] parts = coreVersion.split("\\.");
        if (parts.length < 2) {
            return coreVersion;
        }
        return parts[0] + "." + parts[1];
    }

    private static String findLastVersion(
            final String versionRef, final List<String> items, final boolean autoriseSnapshot) {
        java.util.Collections.sort(items, AlphanumComparator.INSTANCE);
        for (int i = items.size() - 1; i >= 0; i--) {
            final String version = items.get(i);
            final boolean isSnapshot = version.contains("SNAPSHOT");
            final boolean versionOk = (versionRef == null) || version.startsWith(versionRef);
            final boolean snapshotOk = autoriseSnapshot || !isSnapshot;
            if (versionOk && snapshotOk) {
                return version;
            }
        }
        return null;
    }
}
