package com.dabi.habitv.provider.clubic;

import com.dabi.habitv.api.plugin.exception.DownloadFailedException;
import com.dabi.habitv.plugintester.BasePluginProviderTester;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("integration")
public class ClubicPluginManagerTest extends BasePluginProviderTester {

    @Test
    public final void testProviderClubic()
            throws InstantiationException, IllegalAccessException, DownloadFailedException {
        testPluginProvider(ClubicPluginManager.class, true);
    }
}
