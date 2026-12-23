package zcla71.baudoze;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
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
						"data-livro=\"Gen\" data-capitulo=\"1\" data-pagina-pdf=\"35\"")))
				.andExpect(content().string(Matchers.containsString(
						"data-livro=\"Ap\" data-capitulo=\"22\" data-pagina-pdf=\"2335\"")));
	}

	@Test
	void booksWithoutChaptersReturnVersesForAnEmptyChapterParameter() throws Exception {
		mockMvc.perform(get("/biblias/nv/texto").param("livro", "Abd").param("capitulo", ""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].texto").isNotEmpty());

		mockMvc.perform(get("/biblias/nv/texto").param("livro", "Iud").param("capitulo", ""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].texto").isNotEmpty());
	}

}
