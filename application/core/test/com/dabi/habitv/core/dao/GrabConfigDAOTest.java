package com.dabi.habitv.core.dao;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.LinkedHashSet;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;

import com.dabi.habitv.api.plugin.dto.CategoryDTO;
import com.dabi.habitv.api.plugin.dto.StatusEnum;
import com.dabi.habitv.api.plugin.exception.TechnicalException;
import com.dabi.habitv.core.dao.GrabConfigDAO.LoadModeEnum;

public class GrabConfigDAOTest {

	private GrabConfigDAO dao;

	private static final String XML_FILE = "testGrabConfig.xml";

	private static final String OLD_XML_FILE = "testOldGrabconfig.xml";

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
	}

	@AfterClass
	public static void tearDownAfterClass() throws Exception {
	}

	@Before
	public void setUp() throws Exception {
		(new File(XML_FILE)).delete();
		dao = new GrabConfigDAO(XML_FILE);
	}

	@After
	public void tearDown() throws Exception {
		// (new File(XML_FILE)).delete();
	}

	@Test
	@Ignore
	public final void testLoadOld() throws IOException {
		File file = new File(XML_FILE);
		Files.copy(new File(OLD_XML_FILE).toPath(), file.toPath());
		final Map<String, CategoryDTO> channel2CategoriesTotest = dao
				.load(LoadModeEnum.ALL);
		assertNotNull(channel2CategoriesTotest);
	}

	@Test
	public final void testSaveAndLoadGrabConfig() {
		final Map<String, CategoryDTO> channel2Categories = buildChannelMap(
				true, false);
		assertFalse(dao.exist());
		dao.saveGrabConfig(channel2Categories);
		assertTrue((new File(XML_FILE)).exists());
		final Map<String, CategoryDTO> channel2CategoriesTotest = dao
				.load(LoadModeEnum.ALL);
		assertEquals(channel2Categories, channel2CategoriesTotest);
	}

	@Test
	public final void testLoadNamespaceQualifiedGrabConfigFixture() throws IOException {
		final String fixture = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
				+ "<grabConfig xmlns=\"http://www.dabi.com/habitv/grabconfig/entities\">\n"
				+ "  <plugins>\n"
				+ "    <plugin>\n"
				+ "      <name>channel1</name>\n"
				+ "      <categories>\n"
				+ "        <category>\n"
				+ "          <id>cat1I</id>\n"
				+ "          <name>cat1</name>\n"
				+ "          <download>true</download>\n"
				+ "          <downloadable>true</downloadable>\n"
				+ "        </category>\n"
				+ "      </categories>\n"
				+ "      <status>EXIST</status>\n"
				+ "    </plugin>\n"
				+ "  </plugins>\n"
				+ "</grabConfig>\n";
		Files.write(new File(XML_FILE).toPath(),
				fixture.getBytes(StandardCharsets.UTF_8));
		final Map<String, CategoryDTO> channel2CategoriesTotest = dao
				.load(LoadModeEnum.ALL);
		assertNotNull(channel2CategoriesTotest);
		assertTrue(channel2CategoriesTotest.containsKey("channel1"));
		assertEquals("cat1I", channel2CategoriesTotest.get("channel1")
				.getSubCategories().iterator().next().getId());
	}

	@Test
	public final void testUpdateGrabConfig() {
		Map<String, CategoryDTO> channel2Categories = buildChannelMap(true,
				false);
		assertFalse(dao.exist());
		dao.saveGrabConfig(channel2Categories);
		assertTrue((new File(XML_FILE)).exists());
		channel2Categories = buildChannelMap(false, true);
		dao.updateGrabConfig(channel2Categories);
		final Map<String, CategoryDTO> channel2CategoriesTotest = dao
				.load(LoadModeEnum.ALL);
		final CategoryDTO category = channel2CategoriesTotest.get("channel1")
				.getSubCategories().iterator().next();
		assertEquals(category.getExclude().iterator().next(), "exc1");
		assertEquals(category.getInclude().iterator().next(), "inc1");
		assertTrue(category.getSubCategories().iterator().next().getName().equals("sub"));
	}

	@Test
	public final void testLoadInvalidGrabConfigFailsWithContext() throws IOException {
		final String invalidFixture = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
				+ "<grabConfig>\n"
				+ "  <plugins/>\n"
				+ "</grabConfig>\n";
		Files.write(new File(XML_FILE).toPath(),
				invalidFixture.getBytes(StandardCharsets.UTF_8));
		try {
			dao.load(LoadModeEnum.ALL);
			fail("Expected TechnicalException");
		} catch (final TechnicalException e) {
			assertNotNull(e.getCause());
			assertTrue(String.valueOf(e.getMessage())
					.contains("UnmarshalException"));
		}
	}

	private Map<String, CategoryDTO> buildChannelMap(final boolean inc,
			final boolean sup) {
		final Map<String, CategoryDTO> channel2Categories = new HashMap<>();
		Set<CategoryDTO> categories = new LinkedHashSet<>();
		List<String> includeList = null;
		List<String> excludeList = null;
		if (inc) {
			includeList = Arrays.asList(new String[] { "inc1", "inc2" });
			excludeList = Arrays.asList(new String[] { "exc1", "exc2" });
		}
		CategoryDTO category = new CategoryDTO("channel1", "cat1", "cat1I",
				includeList, excludeList, "ext");
		category.setState(StatusEnum.EXIST);
		CategoryDTO subCategory = new CategoryDTO("sub", "sub", "sub", "sub");
		subCategory.setState(StatusEnum.EXIST);
		category.addSubCategory(subCategory);
		categories.add(category);
		category = new CategoryDTO("channel1", "cat2", "cat2I", includeList,
				excludeList, "ext2");
		if (sup) {
			category.addSubCategory(new CategoryDTO("sub2", "sub2", "sub2",
					"sub2"));
		}
		categories.add(category);
		channel2Categories.put("channel1", new CategoryDTO("channel1",
				categories));
		categories = new LinkedHashSet<>();
		category = new CategoryDTO("channel2", "cat3", "cat3I", includeList,
				excludeList, "ext");
		categories.add(category);
		channel2Categories.put("channel2", new CategoryDTO("channel2",
				categories));
		return channel2Categories;
	}
}
