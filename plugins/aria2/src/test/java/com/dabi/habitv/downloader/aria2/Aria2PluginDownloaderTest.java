package com.dabi.habitv.downloader.aria2;

import com.dabi.habitv.plugintester.BasePluginUpdateTester;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("integration")
public class Aria2PluginDownloaderTest extends BasePluginUpdateTester {

    @Test
    public final void testAria2() throws InstantiationException, IllegalAccessException {
        testUpdatablePlugin(Aria2PluginDownloader.class);
    }
}
