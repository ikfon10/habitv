package com.dabi.habitv.provider.wat;

import com.dabi.habitv.api.plugin.exception.DownloadFailedException;
import com.dabi.habitv.plugintester.BasePluginProviderTester;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("integration")
public class WatPluginManagerTest extends BasePluginProviderTester {

    @Test
    public final void testProviderWat() throws InstantiationException, IllegalAccessException, DownloadFailedException {
        testPluginProvider(WatPluginManager.class, true);
    }
}
