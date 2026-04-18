package com.dabi.habitv.core.task;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.dabi.habitv.api.plugin.api.PluginProviderDownloaderInterface;
import com.dabi.habitv.api.plugin.dto.CategoryDTO;
import com.dabi.habitv.api.plugin.dto.DownloadParamDTO;
import com.dabi.habitv.api.plugin.dto.EpisodeDTO;
import com.dabi.habitv.api.plugin.exception.DownloadFailedException;
import com.dabi.habitv.api.plugin.exception.TechnicalException;
import com.dabi.habitv.api.plugin.holder.DownloaderPluginHolder;
import com.dabi.habitv.api.plugin.holder.ProcessHolder;
import com.dabi.habitv.api.plugin.pub.Publisher;
import com.dabi.habitv.api.plugin.pub.Subscriber;
import com.dabi.habitv.core.event.SearchCategoryEvent;
import com.dabi.habitv.core.event.SearchCategoryStateEnum;
import java.util.LinkedHashSet;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class SearchCategoryTaskTest {

    private SearchCategoryTask task;

    private boolean done;

    @BeforeAll
    public static void setUpBeforeClass() throws Exception {}

    @AfterAll
    public static void tearDownAfterClass() throws Exception {}

    @BeforeEach
    public void setUp() throws Exception {
        done = false;
    }

    @AfterEach
    public void tearDown() throws Exception {}

    public void init(final boolean toFail) {
        final PluginProviderDownloaderInterface provider = new PluginProviderDownloaderInterface() {

            @Override
            public String getName() {
                return "provider";
            }

            @Override
            public Set<EpisodeDTO> findEpisode(final CategoryDTO category) {
                return null;
            }

            @Override
            public Set<CategoryDTO> findCategory() {
                if (toFail) {
                    throw new TechnicalException("string");
                }
                final Set<CategoryDTO> categoryDTOs = new LinkedHashSet<>();
                categoryDTOs.add(new CategoryDTO("channel", "name", "identifier", "extension"));
                return categoryDTOs;
            }

            @Override
            public ProcessHolder download(
                    final DownloadParamDTO downloadParam, final DownloaderPluginHolder downloaders)
                    throws DownloadFailedException {
                return ProcessHolder.EMPTY_PROCESS_HOLDER;
            }

            @Override
            public DownloadableState canDownload(final String downloadInput) {
                return DownloadableState.IMPOSSIBLE;
            }
        };

        final Publisher<SearchCategoryEvent> publisher = new Publisher<>();
        final Subscriber<SearchCategoryEvent> subscriber = new Subscriber<SearchCategoryEvent>() {

            private int i = 0;

            @Override
            public void update(final SearchCategoryEvent event) {
                switch (i) {
                    case 0:
                        assertEquals(
                                new SearchCategoryEvent("channel", SearchCategoryStateEnum.CHANNEL_CATEGORIES_TO_BUILD),
                                event);
                        break;
                    case 1:
                        assertEquals(
                                new SearchCategoryEvent("channel", SearchCategoryStateEnum.BUILDING_CATEGORIES), event);
                        break;
                    case 2:
                        if (toFail) {
                            assertEquals(new SearchCategoryEvent("channel", SearchCategoryStateEnum.ERROR), event);
                        } else {
                            assertEquals(new SearchCategoryEvent("channel", SearchCategoryStateEnum.DONE), event);
                        }
                        done = true;
                        break;
                    default:
                        fail("unexpected event" + event);
                        break;
                }
                i++;
            }
        };
        publisher.attach(subscriber);

        task = new SearchCategoryTask("channel", provider, publisher);
    }

    @Test
    public final void testSearchCategoryTaskSuccess() {
        init(false);
        task.adding();
        task.addedTo("retrieve", null);
        task.call();
        assertTrue(done);
    }

    public final void testSearchCategoryTaskFailed() {
        init(true);
        task.adding();
        task.addedTo("retrieve", null);
        SearchCategoryResult result = task.call();
        assertFalse(result.isSuccess());
    }
}
