package com.dabi.habitv.provider.francetv;

import com.dabi.habitv.api.plugin.exception.DownloadFailedException;
import com.dabi.habitv.plugintester.BasePluginProviderTester;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("integration")
public class FranceTvPluginManagerTest extends BasePluginProviderTester {

    @Test
    public void test() throws InstantiationException, IllegalAccessException, DownloadFailedException {
        testPluginProvider(FranceTvPluginManager.class, true);
    }
}
