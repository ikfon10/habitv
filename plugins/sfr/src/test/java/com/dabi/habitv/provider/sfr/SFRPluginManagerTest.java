package com.dabi.habitv.provider.sfr;

import com.dabi.habitv.api.plugin.dto.CategoryDTO;
import com.dabi.habitv.api.plugin.dto.EpisodeDTO;
import com.dabi.habitv.api.plugin.exception.DownloadFailedException;
import com.dabi.habitv.plugintester.BasePluginProviderTester;
import java.util.Set;
import org.junit.Ignore;
import org.junit.Test;

// Integration tests: hit the live SFR site. Will be re-enabled under the
// JUnit 5 @Tag("integration") tag as part of plan phase 2.5.
@Ignore("integration: requires network to www.sfr.fr")
public class SFRPluginManagerTest extends BasePluginProviderTester {

    @Test
    public final void testSFR() throws InstantiationException, IllegalAccessException, DownloadFailedException {
        testPluginProvider(SFRPluginManager.class, true);
    }

    @Test
    public final void specificFindEp() throws DownloadFailedException {
        Set<EpisodeDTO> ep;

        ep = new SFRPluginManager()
                .findEpisode(new CategoryDTO("sfr+", "Premier League", "footballpremierleague", "mp4"));
        LOG.error("{}", ep);
    }
}
