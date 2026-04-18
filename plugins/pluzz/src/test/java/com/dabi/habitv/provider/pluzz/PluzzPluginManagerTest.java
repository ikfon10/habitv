package com.dabi.habitv.provider.pluzz;

import com.dabi.habitv.api.plugin.exception.DownloadFailedException;
import com.dabi.habitv.plugintester.BasePluginProviderTester;
import org.junit.Test;

public class PluzzPluginManagerTest extends BasePluginProviderTester {

    @Test
    public void test() throws InstantiationException, IllegalAccessException, DownloadFailedException {
        testPluginProvider(PluzzPluginManager.class, true);
    }
}
