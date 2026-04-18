package com.dabi.habitv.provider.canalplus;

import com.dabi.habitv.plugintester.BasePluginProviderTester;
import org.junit.Test;

public class D8PluginManagerTest extends BasePluginProviderTester {

    @Test
    public final void testProviderD8() throws InstantiationException, IllegalAccessException {
        testPluginProvider(D8PluginManager.class, true);
    }
}
