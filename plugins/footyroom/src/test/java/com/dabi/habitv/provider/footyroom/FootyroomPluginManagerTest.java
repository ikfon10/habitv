package com.dabi.habitv.provider.footyroom;

import com.dabi.habitv.api.plugin.exception.DownloadFailedException;
import com.dabi.habitv.plugintester.BasePluginProviderTester;
import org.junit.Test;

public class FootyroomPluginManagerTest extends BasePluginProviderTester {

    @Test
    public final void test() throws InstantiationException, IllegalAccessException, DownloadFailedException {
        testPluginProvider(FootyroomPluginManager.class, true);
    }
}
