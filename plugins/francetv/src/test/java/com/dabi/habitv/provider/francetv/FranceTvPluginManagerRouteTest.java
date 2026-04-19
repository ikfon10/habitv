package com.dabi.habitv.provider.francetv;

import static org.assertj.core.api.Assertions.assertThat;

import com.dabi.habitv.api.plugin.api.PluginDownloaderInterface;
import org.junit.jupiter.api.Test;

class FranceTvPluginManagerRouteTest {

    private final FranceTvPluginManager plugin = new FranceTvPluginManager();

    @Test
    void useYtDlpForUrl_franceTvReplay_returnsTrue() {
        assertThat(FranceTvPluginManager.useYtDlpForUrl("https://www.france.tv/france-2/emission/123-titre.html"))
                .isTrue();
    }

    @Test
    void useYtDlpForUrl_mobileFranceTv_returnsTrue() {
        assertThat(FranceTvPluginManager.useYtDlpForUrl("https://mobile.france.tv/france-5/direct.html"))
                .isTrue();
    }

    @Test
    void useYtDlpForUrl_francetvinfo_returnsTrue() {
        assertThat(FranceTvPluginManager.useYtDlpForUrl("https://www.francetvinfo.fr/replay-jt/foo_123.html"))
                .isTrue();
    }

    @Test
    void useYtDlpForUrl_pluzzLegacy_returnsTrue() {
        assertThat(FranceTvPluginManager.useYtDlpForUrl("http://pluzz.francetv.fr/videos/foo_,104497701.html"))
                .isTrue();
    }

    @Test
    void useYtDlpForUrl_null_returnsFalse() {
        assertThat(FranceTvPluginManager.useYtDlpForUrl(null)).isFalse();
    }

    @Test
    void useYtDlpForUrl_unrelated_returnsFalse() {
        assertThat(FranceTvPluginManager.useYtDlpForUrl("https://example.com/video"))
                .isFalse();
    }

    @Test
    void canDownload_franceTv_returnsSpecific() {
        assertThat(plugin.canDownload("https://www.france.tv/france-3/direct.html"))
                .isEqualTo(PluginDownloaderInterface.DownloadableState.SPECIFIC);
    }

    @Test
    void canDownload_legacyChannel_returnsSpecific() {
        assertThat(plugin.canDownload("https://www.france3.fr/emissions/foo"))
                .isEqualTo(PluginDownloaderInterface.DownloadableState.SPECIFIC);
    }

    @Test
    void canDownload_siId_returnsSpecific() {
        assertThat(plugin.canDownload("84d7bd66-9ff2-42d7-b6ad-255a0ea03d8a"))
                .isEqualTo(PluginDownloaderInterface.DownloadableState.SPECIFIC);
    }
}
