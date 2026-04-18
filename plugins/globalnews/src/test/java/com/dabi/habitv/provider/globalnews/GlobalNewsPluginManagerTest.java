package com.dabi.habitv.provider.globalnews;

import com.dabi.habitv.api.plugin.exception.DownloadFailedException;
import com.dabi.habitv.plugintester.BasePluginProviderTester;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("integration")
public class GlobalNewsPluginManagerTest extends BasePluginProviderTester {

    @Test
    public final void test() throws InstantiationException, IllegalAccessException, DownloadFailedException {
        testPluginProvider(GlobalNewsPluginManager.class, true);
    }
}
