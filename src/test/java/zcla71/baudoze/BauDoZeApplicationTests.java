package zcla71.baudoze;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.MockMvc;

import zcla71.baudoze.biblia.entity.NovaVulgataPdf;
import zcla71.baudoze.biblia.repository.NovaVulgataPdfRepository;

@AutoConfigureMockMvc
@SpringBootTest
class BauDoZeApplicationTests {
	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private NovaVulgataPdfRepository novaVulgataPdfRepository;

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
	void chapterButtonsRenderStoredPdfPagesWithoutEditorControls() throws Exception {
		NovaVulgataPdf mapeamento = novaVulgataPdfRepository.findAll().stream()
				.findFirst()
				.orElseThrow();
		MvcResult result = mockMvc.perform(get("/biblias/nv"))
				.andExpect(status().isOk())
				.andReturn();
		Document document = Jsoup.parse(result.getResponse().getContentAsString());
		Element chapterButton = document.select(".accordion-body button[data-livro]").stream()
				.filter(button -> button.attr("data-livro").equals(mapeamento.getLivro())
						&& button.attr("data-capitulo").equals(mapeamento.getCapitulo()))
				.findFirst()
				.orElse(null);

		assertNotNull(chapterButton);
		assertEquals(mapeamento.getPagina().toString(), chapterButton.attr("data-pagina-pdf"));
		assertNull(document.getElementById("paginaPdfInput"));
		assertNull(document.getElementById("salvarPaginaPdf"));
		assertNull(document.getElementById("paginaPdfStatus"));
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
