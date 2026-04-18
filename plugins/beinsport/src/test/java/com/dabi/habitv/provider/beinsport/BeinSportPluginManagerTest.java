package com.dabi.habitv.provider.beinsport;

import com.dabi.habitv.api.plugin.exception.DownloadFailedException;
import com.dabi.habitv.plugintester.BasePluginProviderTester;
import org.junit.Test;

public class BeinSportPluginManagerTest extends BasePluginProviderTester {

    @Test
    public final void testBeinSport() throws InstantiationException, IllegalAccessException, DownloadFailedException {
        testPluginProvider(BeinSportPluginManager.class, true);
    }
}
