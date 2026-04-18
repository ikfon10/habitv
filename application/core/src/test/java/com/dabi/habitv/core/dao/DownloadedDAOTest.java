/**
 *
 */
package com.dabi.habitv.core.dao;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dabi.habitv.api.plugin.dto.CategoryDTO;
import com.dabi.habitv.api.plugin.dto.EpisodeDTO;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * @author bidou
 *
 */
public class DownloadedDAOTest {

    private DownloadedDAO dao;
    private CategoryDTO category;

    /**
     * @throws java.lang.Exception
     */
    @BeforeAll
    public static void setUpBeforeClass() throws Exception {}

    /**
     * @throws java.lang.Exception
     */
    @AfterAll
    public static void tearDownAfterClass() throws Exception {}

    /**
     * @throws java.lang.Exception
     */
    @BeforeEach
    public void setUp() throws Exception {
        initDAO();
    }

    /**
     * @throws java.lang.Exception
     */
    @AfterEach
    public void tearDown() throws Exception {}

    private void initDAO() {
        category = new CategoryDTO("channel", "tvshow", "channel", "mp4");
        dao = new DownloadedDAO(category, ".");
    }

    @Test
    public final void canAddDownloadedFilesAnReadIt() {
        final EpisodeDTO[] toAdd =
                new EpisodeDTO[] {new EpisodeDTO(category, "test1", "test1"), new EpisodeDTO(category, "test2", "test2")
                };
        dao.initIndex();
        initDAO();
        assertTrue(!dao.isIndexCreated());
        dao.addDownloadedFiles(false, toAdd);
        initDAO();
        assertTrue(dao.isIndexCreated());
        final Set<String> toTest = dao.findDownloadedFiles();
        assertArrayEquals(new String[] {toAdd[0].getName(), toAdd[1].getName()}, toTest.toArray());
    }

    @Test
    public final void findDownloadedFilesReturnEmptyIfNoIndex() {
        dao.initIndex();
        final Set<String> toTest = dao.findDownloadedFiles();
        assertTrue(toTest.isEmpty());
    }
}
