package com.dabi.habitv.core.task;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.dabi.habitv.api.plugin.api.PluginExporterInterface;
import com.dabi.habitv.api.plugin.dto.CategoryDTO;
import com.dabi.habitv.api.plugin.dto.EpisodeDTO;
import com.dabi.habitv.api.plugin.dto.ExportDTO;
import com.dabi.habitv.api.plugin.exception.ExecutorFailedException;
import com.dabi.habitv.api.plugin.exception.ExportFailedException;
import com.dabi.habitv.api.plugin.holder.ProcessHolder;
import com.dabi.habitv.api.plugin.pub.Publisher;
import com.dabi.habitv.api.plugin.pub.Subscriber;
import com.dabi.habitv.core.event.EpisodeStateEnum;
import com.dabi.habitv.core.event.RetrieveEvent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ExportTaskTest {

    private ExportTask task;

    @BeforeAll
    public static void setUpBeforeClass() throws Exception {}

    @AfterAll
    public static void tearDownAfterClass() throws Exception {}

    @BeforeEach
    public void setUp() throws Exception {}

    @AfterEach
    public void tearDown() throws Exception {}

    public void init(final boolean toFail) {
        final CategoryDTO category = new CategoryDTO("channel", "category", "identifier", "extension");
        final EpisodeDTO episode =
                new EpisodeDTO(category, "episode1234567890123456789012345678901234567890123456789", "videoUrl");
        final ExecutorFailedException executorFailedException =
                new ExecutorFailedException("cmd", "fullOuput", "lastLine", null);
        final ExportFailedException exportFailedException = new ExportFailedException(executorFailedException);
        final PluginExporterInterface pluginExporter = new PluginExporterInterface() {

            @Override
            public String getName() {
                return "exporter";
            }

            @Override
            public ProcessHolder export(final String cmdProcessor, final String cmd) throws ExportFailedException {
                MockProcessHolder processHolder = new MockProcessHolder();

                assertEquals("episode1234567890123/channel/category/extension", cmd);

                processHolder.setProgression("0");

                try {
                    Thread.sleep(10);
                } catch (final InterruptedException e) {
                    fail(e.getMessage());
                }

                processHolder.setProgression("50");

                if (toFail) {
                    throw exportFailedException;
                }

                try {
                    Thread.sleep(10);
                } catch (final InterruptedException e) {
                    fail(e.getMessage());
                }

                processHolder.setProgression("100");

                return ProcessHolder.EMPTY_PROCESS_HOLDER;
            }
        };

        final Publisher<RetrieveEvent> publisher = new Publisher<>();
        final Subscriber<RetrieveEvent> subscriber = new Subscriber<RetrieveEvent>() {

            private int i = 0;

            @Override
            public void update(final RetrieveEvent event) {
                assertNotNull(event.hashCode());
                assertEquals(event, event);
                switch (i) {
                    case 0:
                        assertEquals(new RetrieveEvent(episode, EpisodeStateEnum.TO_EXPORT), event);
                        break;
                    case 1:
                        if (toFail) {
                            assertEquals(
                                    new RetrieveEvent(
                                            episode, EpisodeStateEnum.EXPORT_FAILED, exportFailedException, "output"),
                                    event);
                        } else {
                            assertEquals(new RetrieveEvent(episode, EpisodeStateEnum.EXPORT_STARTING), event);
                        }
                        break;
                    case 2:
                        assertEquals(new RetrieveEvent(episode, EpisodeStateEnum.EXPORT_FAILED), event);
                        break;
                    default:
                        fail("unexpected event" + event);
                        break;
                }
                i++;
            }
        };
        publisher.attach(subscriber);
        final ExportDTO export = new ExportDTO(
                "conditionReference",
                "conditionPattern",
                "name",
                "output",
                null,
                "#EPISODE_NAME§20#/#CHANNEL_NAME#/#TVSHOW_NAME#/#EXTENSION#",
                null);
        task = new ExportTask(episode, export, pluginExporter, publisher, 0);
        assertTrue(task.equals(task));
        assertEquals(task.hashCode(), task.hashCode());
    }

    @Test
    public final void testExportTaskSuccess() {
        init(false);
        task.adding();
        task.addedTo("export", null);
        task.call();
    }

    @Test
    public final void testExportTaskFailed() {
        init(true);
        task.adding();
        task.addedTo("export", null);
        assertThrows(TaskFailedException.class, () -> task.call());
    }
}
