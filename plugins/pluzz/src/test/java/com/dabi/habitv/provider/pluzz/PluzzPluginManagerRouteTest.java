package com.dabi.habitv.provider.pluzz;

import static org.assertj.core.api.Assertions.assertThat;

import com.dabi.habitv.api.plugin.api.PluginDownloaderInterface;
import org.junit.jupiter.api.Test;

class PluzzPluginManagerRouteTest {

    private final PluzzPluginManager plugin = new PluzzPluginManager();

    @Test
    void useYtDlpForUrl_franceTvReplay_returnsTrue() {
        assertThat(PluzzPluginManager.useYtDlpForUrl("https://www.france.tv/france-2/emission/123-titre.html"))
                .isTrue();
    }

    @Test
    void useYtDlpForUrl_mobileFranceTv_returnsTrue() {
        assertThat(PluzzPluginManager.useYtDlpForUrl("https://mobile.france.tv/france-5/direct.html"))
                .isTrue();
    }

    @Test
    void useYtDlpForUrl_francetvinfo_returnsTrue() {
        assertThat(PluzzPluginManager.useYtDlpForUrl("https://www.francetvinfo.fr/replay-jt/foo_123.html"))
                .isTrue();
    }

    @Test
    void useYtDlpForUrl_pluzzLegacy_returnsTrue() {
        assertThat(PluzzPluginManager.useYtDlpForUrl("http://pluzz.francetv.fr/videos/foo_,104497701.html"))
                .isTrue();
    }

    @Test
    void useYtDlpForUrl_null_returnsFalse() {
        assertThat(PluzzPluginManager.useYtDlpForUrl(null)).isFalse();
    }

    @Test
    void useYtDlpForUrl_unrelated_returnsFalse() {
        assertThat(PluzzPluginManager.useYtDlpForUrl("https://example.com/video")).isFalse();
    }

    @Test
    void canDownload_franceTv_returnsSpecific() {
        assertThat(plugin.canDownload("https://www.france.tv/france-3/direct.html"))
                .isEqualTo(PluginDownloaderInterface.DownloadableState.SPECIFIC);
    }

    @Test
    void canDownload_legacyChannel_returnsSpecific() {
        assertThat(plugin.canDownload("https://www.france3.fr/emissions/foo")).isEqualTo(PluginDownloaderInterface.DownloadableState.SPECIFIC);
    }
}
