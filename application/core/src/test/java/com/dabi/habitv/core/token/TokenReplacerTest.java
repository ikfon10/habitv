package com.dabi.habitv.core.token;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.dabi.habitv.api.plugin.dto.CategoryDTO;
import com.dabi.habitv.api.plugin.dto.EpisodeDTO;
import java.text.SimpleDateFormat;
import java.util.Date;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TokenReplacerTest {

    private EpisodeDTO episode;

    @BeforeAll
    public static void setUpBeforeClass() throws Exception {}

    @AfterAll
    public static void tearDownAfterClass() throws Exception {}

    @BeforeEach
    public void setUp() throws Exception {
        final CategoryDTO category = new CategoryDTO("channel", "catName", "catId", "extension");
        episode = new EpisodeDTO(category, "epName", "videoUrl");
        episode.setNum(5);
        TokenReplacer.setCutSize(5);
    }

    @AfterEach
    public void tearDown() throws Exception {}

    @Test
    public final void testReplaceAll() {
        assertEquals(
                (new SimpleDateFormat("yyyyMMDD").format(new Date()) + " epN channel catName extension "
                        + new SimpleDateFormat("yyyy").format(new Date())),
                TokenReplacer.replaceAll(
                        "#DATETIME§yyyyMMDD# #EPISODE§3# #CHANNEL# #CATEGORY# #EXTENSION# #DATETIME§yyyy#", episode));
        assertEquals(
                "channel epName channel catName extension",
                TokenReplacer.replaceAll("#CHANNEL# #EPISODE# #CHANNEL# #CATEGORY# #EXTENSION#", episode));
    }
}
