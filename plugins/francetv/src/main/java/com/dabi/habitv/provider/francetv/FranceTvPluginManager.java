package com.dabi.habitv.provider.francetv;

import com.dabi.habitv.api.plugin.api.PluginProviderDownloaderInterface;
import com.dabi.habitv.api.plugin.dto.CategoryDTO;
import com.dabi.habitv.api.plugin.dto.DownloadParamDTO;
import com.dabi.habitv.api.plugin.dto.EpisodeDTO;
import com.dabi.habitv.api.plugin.exception.DownloadFailedException;
import com.dabi.habitv.api.plugin.holder.DownloaderPluginHolder;
import com.dabi.habitv.api.plugin.holder.ProcessHolder;
import com.dabi.habitv.framework.FrameworkConf;
import com.dabi.habitv.framework.plugin.api.BasePluginWithProxy;
import com.dabi.habitv.framework.plugin.utils.DownloadUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class FranceTvPluginManager extends BasePluginWithProxy implements PluginProviderDownloaderInterface {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final int PAGE_SIZE = 100;
    private static final String UUID_REGEX = "^[0-9a-fA-F\\-]{36}$";

    @Override
    public String getName() {
        return FranceTvConf.NAME;
    }

    @Override
    public Set<EpisodeDTO> findEpisode(final CategoryDTO category) {
        final Set<EpisodeDTO> episodeList = new LinkedHashSet<>();
        // Only leaf emissions (downloadable) load episodes; channel nodes are folders in the UI.
        if (!category.isDownloadable()) {
            return episodeList;
        }

        try {
            final String taxonomyId = category.getId();
            final Map<String, Object> firstPage = getContentsPage(taxonomyId, 1);
            int lastPage = 1;
            final Map<String, Object> cursor = toMap(firstPage.get("cursor"));
            if (cursor != null && cursor.get("last") instanceof Number) {
                lastPage = Math.max(1, ((Number) cursor.get("last")).intValue());
            }
            for (int page = 1; page <= lastPage; page++) {
                final Map<String, Object> pagePayload = page == 1 ? firstPage : getContentsPage(taxonomyId, page);
                final List<Object> results = toList(pagePayload.get("result"));
                if (results == null) {
                    continue;
                }
                for (final Object itemObj : results) {
                    final Map<String, Object> item = toMap(itemObj);
                    if (item == null) {
                        continue;
                    }
                    final String siId = extractSiId(item);
                    if (siId == null || siId.isBlank()) {
                        continue;
                    }
                    final String title = Objects.toString(item.get("title"), siId);
                    episodeList.add(new EpisodeDTO(category, title, siId));
                }
            }
        } catch (RuntimeException | IOException e) {
            // Network fluctuations must not break provider discovery entirely.
        }

        return episodeList;
    }

    @Override
    public Set<CategoryDTO> findCategory() {
        final Set<CategoryDTO> root = new LinkedHashSet<>();
        final Set<String> seenSlugs = new HashSet<>();
        try {
            addOutletsFromApiListing(root, seenSlugs, FranceTvConf.CHANNELS_ENDPOINT);
        } catch (IOException | RuntimeException e) {
            // France Télévisions channels unavailable; partners may still load below.
        }
        try {
            addOutletsFromApiListing(root, seenSlugs, FranceTvConf.PARTNERS_ENDPOINT);
        } catch (IOException | RuntimeException e) {
            // Partner outlets unavailable.
        }

        return root;
    }

    /**
     * Appends channel or partner “outlets” from a publish API listing ({@code result[]} with {@code url}, {@code label}).
     * Skips duplicate slugs when the same outlet appears in both lists.
     */
    private void addOutletsFromApiListing(
            final Set<CategoryDTO> root, final Set<String> seenSlugs, final String listingEndpoint)
            throws IOException {
        @SuppressWarnings("unchecked")
        final Map<String, Object> payload = MAPPER.readValue(getUrlContent(listingEndpoint), Map.class);
        final List<Object> rows = toList(payload.get("result"));
        if (rows == null) {
            return;
        }
        for (final Object rowObj : rows) {
            final Map<String, Object> outlet = toMap(rowObj);
            if (outlet == null) {
                continue;
            }
            final String slug = Objects.toString(outlet.get("url"), "").trim();
            if (slug.isEmpty() || seenSlugs.contains(slug)) {
                continue;
            }
            final Collection<CategoryDTO> emissions = loadEmissionsForChannel(slug);
            if (emissions.isEmpty()) {
                continue;
            }
            seenSlugs.add(slug);
            final String label = Objects.toString(outlet.get("label"), slug);
            final CategoryDTO channelCat =
                    new CategoryDTO(FranceTvConf.NAME, label, slug, FranceTvConf.EXTENSION);
            channelCat.setDownloadable(false);
            channelCat.addSubCategories(emissions);
            root.add(channelCat);
        }
    }

    /**
     * Channel (not downloadable) → emissions (downloadable); each emission id is {@code channelSlug_programSlug}
     * for the taxonomies contents API.
     */
    private Collection<CategoryDTO> loadEmissionsForChannel(final String channelSlug) {
        final Set<CategoryDTO> emissions = new LinkedHashSet<>();
        try {
            int page = 1;
            int lastPage = 1;
            while (page <= lastPage) {
                final String programsUrl =
                        String.format(FranceTvConf.PROGRAMS_ENDPOINT_TEMPLATE, channelSlug, PAGE_SIZE, page);
                @SuppressWarnings("unchecked")
                final Map<String, Object> payload =
                        MAPPER.readValue(getUrlContent(programsUrl), Map.class);
                if (page == 1) {
                    final Map<String, Object> cursor = toMap(payload.get("cursor"));
                    if (cursor != null && cursor.get("last") instanceof Number) {
                        lastPage = Math.max(1, ((Number) cursor.get("last")).intValue());
                    }
                }
                final List<Object> result = toList(payload.get("result"));
                if (result != null) {
                    for (final Object programObj : result) {
                        final Map<String, Object> program = toMap(programObj);
                        if (program == null) {
                            continue;
                        }
                        final String slug = Objects.toString(program.get("url"), "").trim();
                        if (slug.isEmpty()) {
                            continue;
                        }
                        final String programLabel = Objects.toString(program.get("label"), slug);
                        final String taxonomyId = channelSlug + "_" + slug;
                        final CategoryDTO emission =
                                new CategoryDTO(FranceTvConf.NAME, programLabel, taxonomyId, FranceTvConf.EXTENSION);
                        emission.setDownloadable(true);
                        emissions.add(emission);
                    }
                }
                page++;
            }
        } catch (IOException | RuntimeException e) {
            // Caller may skip empty channel.
        }
        return emissions;
    }

    @Override
    public ProcessHolder download(final DownloadParamDTO downloadParam, final DownloaderPluginHolder downloaders)
            throws DownloadFailedException {
        final String input = downloadParam.getDownloadInput();
        if (useYtDlpForUrl(input)) {
            return DownloadUtils.download(downloadParam, downloaders, FrameworkConf.YOUTUBE);
        }

        if (input == null || !input.matches(UUID_REGEX)) {
            throw new DownloadFailedException("invalid france.tv media id");
        }
        try {
            final String mediaUrl = resolveMediaUrl(input);
            return DownloadUtils.download(DownloadParamDTO.buildDownloadParam(downloadParam, mediaUrl), downloaders);
        } catch (IOException e) {
            throw new DownloadFailedException(e);
        }
    }

    /**
     * Replay pages on france.tv / francetvinfo require yt-dlp (signed manifests, Next.js metadata).
     * Uses an explicit downloader name so {@link DownloadUtils} does not pick this plugin again
     * (this class is both provider and downloader).
     */
    static boolean useYtDlpForUrl(String downloadInput) {
        if (downloadInput == null) {
            return false;
        }
        final String lower = downloadInput.toLowerCase();
        return lower.contains("france.tv")
                || lower.contains("francetvinfo.fr")
                || lower.contains("franceinfo.fr")
                || lower.contains("pluzz.francetv");
    }

    @Override
    public DownloadableState canDownload(String downloadInput) {
        if (downloadInput == null) {
            return DownloadableState.IMPOSSIBLE;
        }
        if (downloadInput.matches(UUID_REGEX)) {
            return DownloadableState.SPECIFIC;
        }
        if (useYtDlpForUrl(downloadInput)
                || downloadInput.contains("france2.")
                || downloadInput.contains("france3.")
                || downloadInput.contains("france4.")
                || downloadInput.contains("france5.")
                || downloadInput.contains("pluzz.")) {
            return DownloadableState.SPECIFIC;
        } else {
            return DownloadableState.IMPOSSIBLE;
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> getContentsPage(final String taxonomyId, final int page) throws IOException {
        final String url = String.format(
                FranceTvConf.CONTENTS_ENDPOINT_TEMPLATE,
                taxonomyId,
                PAGE_SIZE,
                page,
                FranceTvConf.CONTENTS_FILTER);
        return MAPPER.readValue(getUrlContent(url), Map.class);
    }

    @SuppressWarnings("unchecked")
    private String resolveMediaUrl(final String siId) throws IOException {
        final String k7Url = String.format(FranceTvConf.K7_ENDPOINT_TEMPLATE, siId);
        final Map<String, Object> k7Payload = MAPPER.readValue(getUrlContent(k7Url), Map.class);
        final Map<String, Object> video = toMap(k7Payload.get("video"));
        if (video == null) {
            throw new IOException("missing video payload from k7");
        }

        final String rawUrl = Objects.toString(video.get("url"), null);
        if (rawUrl == null || rawUrl.isBlank()) {
            throw new IOException("missing media url from k7");
        }

        String tokenEndpoint = "https://hdfauth.ftven.fr/esi/TA?format=json";
        final Map<String, Object> token = toMap(video.get("token"));
        if (token != null) {
            tokenEndpoint = Objects.toString(token.get("akamai"), tokenEndpoint);
        }

        final String tokenUrl = tokenEndpoint + "&url=" + URLEncoder.encode(rawUrl, StandardCharsets.UTF_8);
        final Map<String, Object> tokenPayload = MAPPER.readValue(getUrlContent(tokenUrl), Map.class);
        final String signedUrl = Objects.toString(tokenPayload.get("url"), null);
        return signedUrl == null || signedUrl.isBlank() ? rawUrl : signedUrl;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> toMap(final Object value) {
        return value instanceof Map ? (Map<String, Object>) value : null;
    }

    @SuppressWarnings("unchecked")
    private static List<Object> toList(final Object value) {
        return value instanceof List ? (List<Object>) value : null;
    }

    private static String extractSiId(final Map<String, Object> item) {
        final List<Object> medias = toList(item.get("content_has_medias"));
        if (medias != null) {
            for (final Object mediaObj : medias) {
                final Map<String, Object> mediaEntry = toMap(mediaObj);
                if (mediaEntry == null) {
                    continue;
                }
                final Map<String, Object> media = toMap(mediaEntry.get("media"));
                if (media == null) {
                    continue;
                }
                final String siId = Objects.toString(media.get("si_id"), null);
                if (siId != null && !siId.isBlank()) {
                    return siId;
                }
            }
        }
        return Objects.toString(item.get("external_id"), null);
    }
}
