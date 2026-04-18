package com.dabi.habitv.plugin.curl;

import com.dabi.habitv.plugintester.BasePluginUpdateTester;
import org.junit.Test;

public class CurlPluginDownloaderTest extends BasePluginUpdateTester {

    @Test
    public final void testCurl() throws InstantiationException, IllegalAccessException {
        testUpdatablePlugin(CurlPluginDownloader.class);
    }
}
