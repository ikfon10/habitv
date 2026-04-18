package com.dabi.habitv.provider.arte;

import com.dabi.habitv.api.plugin.exception.DownloadFailedException;
import com.dabi.habitv.plugintester.BasePluginProviderTester;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("integration")
public class ArtePluginManagerTest extends BasePluginProviderTester {

    @Test
    public final void testArtePluginManager()
            throws InstantiationException, IllegalAccessException, DownloadFailedException {
        testPluginProvider(ArtePluginManager.class, true);
    }
}
