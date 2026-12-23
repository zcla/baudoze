package zcla71.baudoze;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.hamcrest.Matchers;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
@SpringBootTest
class BauDoZeApplicationTests {
	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void onlyNovaVulgataPdfAllowsSameOriginFraming() throws Exception {
		mockMvc.perform(head("/biblias/nv/pdf/NV-BSE-ETA-1986.pdf"))
				.andExpect(status().isOk())
				.andExpect(header().string("X-Frame-Options", "SAMEORIGIN"));

		mockMvc.perform(get("/"))
				.andExpect(status().isOk())
				.andExpect(header().string("X-Frame-Options", "DENY"));
	}

	@Test
	void chapterButtonsRenderTheirEstimatedPdfPages() throws Exception {
		mockMvc.perform(get("/biblias/nv"))
				.andExpect(status().isOk())
				.andExpect(content().string(Matchers.containsString(
						"data-livro=\"Gn\" data-capitulo=\"1\" data-pagina-pdf=\"35\"")))
				.andExpect(content().string(Matchers.containsString(
						"data-livro=\"Apc\" data-capitulo=\"22\" data-pagina-pdf=\"2335\"")));
	}

	@Test
	void chapterAccordionIdsNormalizeSpacedBookAbbreviations() throws Exception {
		MvcResult result = mockMvc.perform(get("/biblias/nv"))
				.andExpect(status().isOk())
				.andReturn();
		Document document = Jsoup.parse(result.getResponse().getContentAsString());
		Element accordionItem = document.select(".accordion-item").stream()
				.filter(item -> item.select(".accordion-body button[data-livro]").stream()
						.anyMatch(button -> button.attr("data-livro").equals("1 Sam")))
				.findFirst()
				.orElse(null);

		assertNotNull(accordionItem);
		Element trigger = accordionItem.selectFirst(".accordion-header button");
		Element panel = accordionItem.selectFirst(".accordion-collapse");
		assertEquals("livro1_Sam", panel.id());
		assertEquals("#" + panel.id(), trigger.attr("data-bs-target"));
		assertEquals(panel.id(), trigger.attr("aria-controls"));
	}

	@Test
	void booksWithoutChaptersReturnVersesForAnEmptyChapterParameter() throws Exception {
		mockMvc.perform(get("/biblias/nv/texto").param("livro", "Abd").param("capitulo", ""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].texto").isNotEmpty());

		mockMvc.perform(get("/biblias/nv/texto").param("livro", "Ids").param("capitulo", ""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].texto").isNotEmpty());
	}

}
