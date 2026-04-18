package com.dabi.habitv.plugin.rtmpdump;

import com.dabi.habitv.plugintester.BasePluginUpdateTester;
import org.junit.Test;

public class RtmpDumpPluginDownloaderTest extends BasePluginUpdateTester {

    @Test
    public final void testRtmpDump() throws InstantiationException, IllegalAccessException {
        testUpdatablePlugin(RtmpDumpPluginDownloader.class);
    }
}
