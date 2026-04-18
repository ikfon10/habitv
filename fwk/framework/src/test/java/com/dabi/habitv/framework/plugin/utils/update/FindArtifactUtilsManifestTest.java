package com.dabi.habitv.framework.plugin.utils.update;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Test;

public class FindArtifactUtilsManifestTest {

    @Test
    public void parseUpdateManifestJson_readsPlugins() throws Exception {
        final String json =
                "{\"plugins\":{\"canalPlus\":{\"version\":\"4.1.0\",\"url\":\"https://example.test/canalPlus.jar\","
                        + "\"sha256\":\"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\"}}}";
        final FindArtifactUtils.UpdateManifestRoot root = FindArtifactUtils.parseUpdateManifestJson(json);
        assertNotNull(root.plugins);
        final FindArtifactUtils.UpdateManifestPlugin p = root.plugins.get("canalPlus");
        assertNotNull(p);
        assertEquals("4.1.0", p.version);
        assertEquals("https://example.test/canalPlus.jar", p.url);
        assertEquals("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", p.sha256);
    }
}
