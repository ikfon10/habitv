package com.dabi.habitv.provider.sixplay;

import com.dabi.habitv.api.plugin.exception.DownloadFailedException;
import com.dabi.habitv.plugintester.BasePluginProviderTester;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("integration")
public class SixPlayPluginManagerTest extends BasePluginProviderTester {

    @Test
    public final void testProviderWat() throws InstantiationException, IllegalAccessException, DownloadFailedException {
        testPluginProvider(SixPlayPluginManager.class, true);
    }
}
