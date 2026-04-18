package com.dabi.habitv.plugin.curl;

import com.dabi.habitv.plugintester.BasePluginUpdateTester;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("integration")
public class CurlPluginDownloaderTest extends BasePluginUpdateTester {

    @Test
    public final void testCurl() throws InstantiationException, IllegalAccessException {
        testUpdatablePlugin(CurlPluginDownloader.class);
    }
}
