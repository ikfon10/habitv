package com.dabi.habitv.plugintester;

import com.dabi.habitv.api.plugin.api.UpdatablePluginInterface;
import com.dabi.habitv.api.plugin.holder.DownloaderPluginHolder;
import com.dabi.habitv.api.plugin.pub.Publisher;
import com.dabi.habitv.api.plugin.pub.Subscriber;
import com.dabi.habitv.api.plugin.pub.UpdatablePluginEvent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BasePluginUpdateTester implements Subscriber<UpdatablePluginEvent> {

    private static final Logger LOG = LoggerFactory.getLogger(BasePluginUpdateTester.class);
    private DownloaderPluginHolder downloaders;
    private Publisher<UpdatablePluginEvent> publisher;

    @BeforeAll
    public static void setUpBeforeClass() throws Exception {}

    @AfterAll
    public static void tearDownAfterClass() throws Exception {}

    public BasePluginUpdateTester() {
        super();
    }

    @BeforeEach
    public void setUp() throws Exception {
        downloaders = new DownloaderPluginHolder("", null, null, "downloads", "index", "bin", "plugins");
        publisher = new Publisher<>();
        publisher.attach(this);
    }

    @AfterEach
    public void tearDown() throws Exception {}

    protected void testUpdatablePlugin(final Class<? extends UpdatablePluginInterface> class1)
            throws InstantiationException, IllegalAccessException {
        final UpdatablePluginInterface updatablePlugin = class1.newInstance();
        updatablePlugin.update(publisher, downloaders);
    }

    @Override
    public void update(final UpdatablePluginEvent event) {
        LOG.info("{}", event);
    }
}
