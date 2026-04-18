package com.dabi.habitv.core.task;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.dabi.habitv.api.plugin.api.PluginProviderDownloaderInterface;
import com.dabi.habitv.api.plugin.dto.CategoryDTO;
import com.dabi.habitv.api.plugin.dto.DownloadParamDTO;
import com.dabi.habitv.api.plugin.dto.EpisodeDTO;
import com.dabi.habitv.api.plugin.exception.DownloadFailedException;
import com.dabi.habitv.api.plugin.exception.ExecutorFailedException;
import com.dabi.habitv.api.plugin.exception.TechnicalException;
import com.dabi.habitv.api.plugin.holder.DownloaderPluginHolder;
import com.dabi.habitv.api.plugin.holder.ProcessHolder;
import com.dabi.habitv.api.plugin.pub.Publisher;
import com.dabi.habitv.api.plugin.pub.Subscriber;
import com.dabi.habitv.core.dao.DownloadedDAO;
import com.dabi.habitv.core.event.EpisodeStateEnum;
import com.dabi.habitv.core.event.RetrieveEvent;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

public class DownloadTaskTest {

    private DownloadTask task;

    private boolean downloaded = false;

    @BeforeAll
    public static void setUpBeforeClass() throws Exception {}

    @AfterAll
    public static void tearDownAfterClass() throws Exception {}

    @BeforeEach
    public void setUp() throws Exception {}

    @AfterEach
    public void tearDown() throws Exception {}

    final ExecutorFailedException executorFailedException =
            new ExecutorFailedException("cmd", "fullOuput", "lastline", null);
    final DownloadFailedException downloadFailedException = new DownloadFailedException(executorFailedException);

    public void init(final boolean toFail) {
        final CategoryDTO category = new CategoryDTO("channel", "category", "identifier", "extension");
        final EpisodeDTO episode =
                new EpisodeDTO(category, "episode1234567890123456789012345678901234567890123456789", "videoUrl");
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
                return null;
            }

            MockProcessHolder processHolder = new MockProcessHolder() {
                @Override
                public void start() {
                    try (FileOutputStream fileOutputStream = new FileOutputStream(downloadParam.getDownloadOutput())) {
                        fileOutputStream.write(1);
                    } catch (IOException e1) {
                        throw new TechnicalException(e1);
                    }

                    processHolder.setProgression("0");

                    try {
                        Thread.sleep(10);
                    } catch (final InterruptedException e) {
                        fail(e.getMessage());
                    }

                    processHolder.setProgression("50");

                    if (toFail) {
                        throw downloadFailedException;
                    }

                    try {
                        Thread.sleep(10);
                    } catch (final InterruptedException e) {
                        fail(e.getMessage());
                    }

                    processHolder.setProgression("100");
                }
            };
            private DownloadParamDTO downloadParam;

            @Override
            public ProcessHolder download(
                    final DownloadParamDTO downloadParam, final DownloaderPluginHolder downloadersr)
                    throws DownloadFailedException {
                this.downloadParam = downloadParam;
                assertEquals("episode1234567890123_channel_category_extension.tmp", downloadParam.getDownloadOutput());

                return processHolder;
            }

            @Override
            public DownloadableState canDownload(final String downloadInput) {
                return DownloadableState.IMPOSSIBLE;
            }
        };
        final DownloaderPluginHolder downloader = new DownloaderPluginHolder(
                null,
                null,
                null,
                "#EPISODE_NAME§20#_#CHANNEL_NAME#_#TVSHOW_NAME#_#EXTENSION#",
                "indexDir",
                "bin",
                "plugins");
        final Publisher<RetrieveEvent> publisher = new Publisher<>();
        final Subscriber<RetrieveEvent> subscriber = new Subscriber<RetrieveEvent>() {

            private int i = 0;

            @Override
            public void update(final RetrieveEvent event) {
                switch (i) {
                    case 0:
                        assertEquals(new RetrieveEvent(episode, EpisodeStateEnum.DOWNLOAD_STARTING), event);
                        break;
                    case 1:
                        if (toFail) {
                            assertEquals(
                                    new RetrieveEvent(
                                            episode,
                                            EpisodeStateEnum.DOWNLOAD_FAILED,
                                            downloadFailedException,
                                            "download"),
                                    event);
                        } else {
                            assertEquals(new RetrieveEvent(episode, EpisodeStateEnum.DOWNLOADED), event);
                        }
                        break;
                    case 2:
                        assertEquals(new RetrieveEvent(episode, EpisodeStateEnum.DOWNLOADED), event);
                        break;
                    default:
                        fail("unexpected event" + event);
                        break;
                }
                i++;
            }
        };
        publisher.attach(subscriber);
        final DownloadedDAO downloadedDAO = new DownloadedDAO(category, ".") {

            @Override
            public void addDownloadedFiles(final boolean manual, final EpisodeDTO... episodes) {
                downloaded = true;
            }
        };
        task = new DownloadTask(episode, provider, downloader, publisher, downloadedDAO, false);
        assertTrue(task.equals(task));
        assertEquals(task.hashCode(), task.hashCode());
    }

    @Test
    public final void testDownloadTaskSuccess() {
        init(false);
        task.addedTo("download", null);
        task.call();
        assertTrue(downloaded);
    }

    @Test
    public final void testDownloadTaskFailed() {
        init(true);
        task.addedTo("download", null);
        assertThrows(TaskFailedException.class, () -> task.call());
        assertFalse(downloaded);
    }

    // @Test
    // public final void testDownloadRemovePreviousFile() throws IOException {
    // final String filename =
    // "episode1234567890123_channel_category_extension";
    // final FileWriter fileWriter = new FileWriter(filename);
    // fileWriter.write("test");
    // fileWriter.close();
    // init(false);
    // task.addedTo("download", null);
    // task.call();
    // assertTrue(downloaded);
    // assertTrue(!(new File(filename)).exists());
    // }

    @Test
    @Disabled("Uses a hardcoded local path — replace with a temp-dir fixture before enabling")
    public final void testMatchingFiles() {
        File file = DownloadTask.findFileWithoutExtension(
                "D:\\media\\video\\regular\\avi\\20150731 - JAMAIS_ENTRE_AMIS_Bande_Annonce_Sexe_-Comdie_-_201.flv");
        assertNotNull(file);
    }
}
