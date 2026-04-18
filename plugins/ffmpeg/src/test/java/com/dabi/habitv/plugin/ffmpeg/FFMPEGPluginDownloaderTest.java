package com.dabi.habitv.plugin.ffmpeg;

import com.dabi.habitv.plugintester.BasePluginUpdateTester;
import org.junit.Test;

public class FFMPEGPluginDownloaderTest extends BasePluginUpdateTester {

    @Test
    public final void testFFMPEG() throws InstantiationException, IllegalAccessException {
        testUpdatablePlugin(FFMPEGPluginDownloader.class);
    }
}
