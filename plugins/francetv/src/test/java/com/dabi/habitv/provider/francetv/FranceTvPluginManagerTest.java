package com.dabi.habitv.provider.francetv;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dabi.habitv.api.plugin.dto.CategoryDTO;
import com.dabi.habitv.api.plugin.dto.EpisodeDTO;
import com.dabi.habitv.api.plugin.exception.DownloadFailedException;
import com.dabi.habitv.plugintester.BasePluginProviderTester;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("integration")
public class FranceTvPluginManagerTest extends BasePluginProviderTester {

    /**
     * Many programme taxonomies have no current replay; random picks rarely hit one within 10 tries.
     * Scan sequentially until the first emission with at least one replay item (bounded cost).
     */
    private static final int MAX_EMISSIONS_TO_PROBE = 400;

    @Test
    public void test() throws InstantiationException, IllegalAccessException, DownloadFailedException {
        final FranceTvPluginManager plugin = new FranceTvPluginManager();
        final Set<CategoryDTO> categories = plugin.findCategory();
        checkCategories(categories);

        Set<EpisodeDTO> episodeList = Collections.emptySet();
        int probed = 0;
        outer:
        for (final CategoryDTO outlet : categories) {
            for (final CategoryDTO emission : outlet.getSubCategories()) {
                if (probed >= MAX_EMISSIONS_TO_PROBE) {
                    break outer;
                }
                if (!emission.isDownloadable()) {
                    continue;
                }
                probed++;
                episodeList = plugin.findEpisode(emission);
                if (!episodeList.isEmpty()) {
                    break outer;
                }
            }
        }

        assertTrue(
                !episodeList.isEmpty(),
                "no replay episode found after probing " + probed + " emissions (cap " + MAX_EMISSIONS_TO_PROBE + ")");

        checkEpisodes(episodeList);
        final EpisodeDTO episode = new ArrayList<>(episodeList).get(getRandomIndex(episodeList));
        testEpisode(plugin, episode);
    }
}
