package zcla71.baudoze;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import jakarta.persistence.EntityManager;
import zcla71.baudoze.auth_user.entity.AuthRole;
import zcla71.baudoze.auth_user.entity.AuthUser;
import zcla71.baudoze.auth_user.repository.AuthRoleRepository;
import zcla71.baudoze.auth_user.repository.AuthUserRepository;
import zcla71.baudoze.auth_user.service.AuthUserService;
import zcla71.baudoze.biblia.controller.BibliaController;
import zcla71.baudoze.biblia.dto.BibliaLista;
import zcla71.baudoze.biblia.dto.CapituloNavegacao;
import zcla71.baudoze.biblia.dto.LivroNavegacao;
import zcla71.baudoze.biblia.dto.VersiculoLista;
import zcla71.baudoze.biblia.entity.NovaVulgataPdf;
import zcla71.baudoze.biblia.repository.LivroRepository;
import zcla71.baudoze.biblia.repository.NovaVulgataPdfRepository;
import zcla71.baudoze.biblia.service.BibliaListaService;

@AutoConfigureMockMvc
@SpringBootTest
class BauDoZeApplicationTests {
	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private NovaVulgataPdfRepository novaVulgataPdfRepository;

	@Autowired
	private LivroRepository livroRepository;

	@Autowired
	private BibliaListaService bibliaListaService;

	@Autowired
	private BibliaController bibliaController;

	@Autowired
	private AuthUserRepository authUserRepository;

	@Autowired
	private AuthRoleRepository authRoleRepository;

	@Autowired
	private AuthUserService authUserService;

	@Autowired
	private EntityManager entityManager;

	@Autowired
	private RequestMappingHandlerMapping requestMappingHandlerMapping;

	@Test
	void contextLoads() {
	}

	@Test
	void biblePageRendersAllChaptersInDatabaseOrder() throws Exception {
		BibliaLista biblia = bibliaListaService.listarBiblias().get(0);
		List<LivroNavegacao> livrosEsperados = bibliaListaService.listarLivrosNavegacao(biblia.getId());
		List<CapituloNavegacao> capitulosEsperados = livrosEsperados.stream()
				.flatMap(livro -> livro.capitulos().stream())
				.toList();
		assertFalse(capitulosEsperados.isEmpty());

		MvcResult result = mockMvc.perform(get("/biblias/" + biblia.getId()))
				.andExpect(status().isOk())
				.andReturn();
		Document document = Jsoup.parse(result.getResponse().getContentAsString());
		List<Element> botoesCapitulos = document.select("#listaLivros button[data-capitulo-id]").stream().toList();
		List<Long> capitulosRenderizados = botoesCapitulos.stream()
				.map(button -> Long.valueOf(button.attr("data-capitulo-id")))
				.toList();
		List<String> numerosRenderizados = botoesCapitulos.stream()
				.map(botao -> botao.text())
				.toList();

		assertEquals(capitulosEsperados.stream().map(capitulo -> capitulo.id()).toList(), capitulosRenderizados);
		assertEquals(capitulosEsperados.stream().map(capitulo -> capitulo.numero()).toList(), numerosRenderizados);

		CapituloNavegacao primeiroCapitulo = capitulosEsperados.get(0);
		LivroNavegacao livroEsperado = livrosEsperados.stream()
				.filter(livro -> livro.id().equals(primeiroCapitulo.livroId()))
				.findFirst()
				.orElseThrow();
		Element botaoCapitulo = document.selectFirst(
				"#listaLivros button[data-capitulo-id=" + primeiroCapitulo.id() + "]");
		Element accordionItem = botaoCapitulo.closest(".accordion-item");
		assertEquals(livroEsperado.nome(),
				accordionItem.selectFirst(".accordion-body .nome-livro").text());
	}

	@Test
	void biblePageOffersNovaVulgataBookAndChapterSelections() throws Exception {
		BibliaLista biblia = bibliaListaService.listarBiblias().get(0);
		MvcResult result = mockMvc.perform(get("/biblias/" + biblia.getId()))
				.andExpect(status().isOk())
				.andReturn();
		Document document = Jsoup.parse(result.getResponse().getContentAsString());

		assertFalse(document.select("#livroNovaVulgata option[data-capitulos]").isEmpty());
		Element capituloUnico = document.selectFirst("#livroNovaVulgata option[value=Abd]");
		assertNotNull(capituloUnico);
		assertEquals("", capituloUnico.attr("data-capitulos"));
		assertTrue(document.getElementById("capituloNovaVulgata").hasAttr("disabled"));
		Element sincronizacao = document.getElementById("sincronizarCapitulos");
		assertNotNull(sincronizacao);
		assertTrue(sincronizacao.hasAttr("checked"));
		assertTrue(sincronizacao.hasAttr("disabled"));
		assertNotNull(document.selectFirst("#mapeamento #sincronizarCapitulos"));
		assertNull(document.selectFirst("#novaVulgata #sincronizarCapitulos"));
		assertNull(document.getElementById("statusSincronizacaoCapitulos"));
	}

	@Test
	void biblePageEnablesMappingEditorOnlyForAdminRole() {
		long idBiblia = bibliaListaService.listarBiblias().get(0).getId().longValue();
		AuthUser admin = new AuthUser();
		admin.setId(42L);
		admin.setRoles(Set.of(new AuthRole(AuthRole.ADMIN)));
		AuthUser regularUser = new AuthUser();
		regularUser.setId(1L);
		regularUser.setRoles(Set.of());

		assertEquals(Boolean.TRUE, biblePageData(idBiblia, admin).get("podeEditarMapeamento"));
		assertEquals(Boolean.FALSE, biblePageData(idBiblia, regularUser).get("podeEditarMapeamento"));
		assertEquals(Boolean.FALSE, biblePageData(idBiblia, null).get("podeEditarMapeamento"));
	}

	@Test
	void authUserAuthoritiesPreserveOidcAuthoritiesAndAddApplicationRoles() {
		AuthUser authUser = new AuthUser();
		authUser.setRoles(Set.of(new AuthRole(AuthRole.ADMIN)));
		OidcUser oidcUser = mock(OidcUser.class);
		doReturn(List.of(new SimpleGrantedAuthority("SCOPE_profile")))
				.when(oidcUser).getAuthorities();
		ReflectionTestUtils.setField(authUser, "delegate", oidcUser);

		Set<String> authorities = new java.util.HashSet<>();
		for (GrantedAuthority authority : authUser.getAuthorities()) {
			authorities.add(authority.getAuthority());
		}

		assertEquals(Set.of("SCOPE_profile", "ROLE_ADMIN"), authorities);
	}

	@Test
	@Transactional
	void authUserRolesArePersistedAndLoadedWithTheUser() {
		AuthRole adminRole = authRoleRepository.findById(AuthRole.ADMIN).orElseThrow();
		AuthUser authUser = new AuthUser();
		authUser.setProvider("test");
		authUser.setSubject(UUID.randomUUID().toString());
		authUser.setCriadoEm(Instant.now());
		authUser.setRoles(Set.of(adminRole));
		authUserRepository.saveAndFlush(authUser);
		entityManager.clear();

		AuthUser loadedUser = authUserRepository
				.findByProviderAndSubject(authUser.getProvider(), authUser.getSubject())
				.orElseThrow();

		assertTrue(loadedUser.getRoles().stream().anyMatch(role -> AuthRole.ADMIN.equals(role.getRole())));
		assertTrue(loadedUser.getAuthorities().stream()
				.anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority())));
	}

	@Test
	@Transactional
	void firstLoginPromotesOldestUserOnlyWhenNoAdminExists() {
		assertTrue(authRoleRepository.existsById(AuthRole.ADMIN));
		entityManager.createNativeQuery("DELETE FROM auth_user_role").executeUpdate();
		entityManager.flush();
		entityManager.clear();
		authUserRepository.deleteAllInBatch();
		entityManager.flush();
		entityManager.clear();

		AuthUser oldestUser = new AuthUser();
		oldestUser.setProvider("bootstrap-test");
		oldestUser.setSubject(UUID.randomUUID().toString());
		oldestUser.setCriadoEm(Instant.now());
		oldestUser = authUserRepository.saveAndFlush(oldestUser);

		AuthUser loggingInUser = new AuthUser();
		loggingInUser.setProvider("bootstrap-test");
		loggingInUser.setSubject(UUID.randomUUID().toString());
		loggingInUser.setCriadoEm(Instant.now());
		loggingInUser = authUserRepository.saveAndFlush(loggingInUser);

		OidcUser oidcUser = mock(OidcUser.class);
		doReturn(loggingInUser.getSubject()).when(oidcUser).getSubject();
		doReturn("http://127.0.0.1:1/profile").when(oidcUser).getPicture();

		AuthUser loggedIn = authUserService.buscarPorProviderEOidcUser("bootstrap-test", oidcUser);
		authUserService.buscarPorProviderEOidcUser("bootstrap-test", oidcUser);
		entityManager.flush();
		entityManager.clear();

		AuthUser promotedUser = authUserRepository
				.findById(Objects.requireNonNull(oldestUser.getId()))
				.orElseThrow();
		AuthUser unchangedUser = authUserRepository
				.findById(Objects.requireNonNull(loggingInUser.getId()))
				.orElseThrow();
		assertTrue(promotedUser.getRoles().stream().anyMatch(role -> AuthRole.ADMIN.equals(role.getRole())));
		assertTrue(unchangedUser.getRoles().isEmpty());
		assertEquals(loggingInUser.getId(), loggedIn.getId());
	}

	@Test
	void bibleListsKeepTheirExplicitOrder() {
		List<BibliaLista> biblias = bibliaListaService.listarBiblias();
		List<String> nomesBiblias = biblias.stream()
				.map(biblia -> biblia.getNome())
				.toList();
		assertEquals(nomesBiblias.stream().sorted().toList(), nomesBiblias);
		for (BibliaLista biblia : biblias) {
			assertEquals((long) livroRepository.findByBiblia_IdOrderByIdAsc(biblia.getId()).size(),
					biblia.getLivros().longValue());
		}

		List<LivroNavegacao> livros = bibliaListaService.listarLivrosNavegacao(biblias.get(0).getId());
		List<Long> idsLivros = livros.stream()
				.map(livro -> livro.id())
				.toList();
		assertEquals(idsLivros.stream().sorted().toList(), idsLivros);

		CapituloNavegacao capitulo = livros.stream()
				.flatMap(livro -> livro.capitulos().stream())
				.findFirst()
				.orElseThrow();
		Long idCapitulo = capitulo.id();
		List<VersiculoLista> versiculos = bibliaListaService.listarVersiculos(idCapitulo);
		assertFalse(versiculos.isEmpty());
		VersiculoLista primeiroVersiculo = versiculos.get(0);
		assertEquals(capitulo.id(), primeiroVersiculo.getCapituloId());
		assertEquals(capitulo.livroId(), primeiroVersiculo.getLivroId());
		assertEquals(biblias.get(0).getId(), primeiroVersiculo.getBibliaId());

		List<Long> idsVersiculos = versiculos.stream()
				.map(versiculo -> versiculo.getId())
				.toList();
		assertEquals(idsVersiculos.stream().sorted().toList(), idsVersiculos);
	}

	private Map<?, ?> biblePageData(long idBiblia, AuthUser authUser) {
		Object data = bibliaController
				.bibliaId(Objects.requireNonNull(Long.valueOf(idBiblia)), authUser)
				.getModel()
				.get("data");
		assertTrue(data instanceof Map<?, ?>);
		return (Map<?, ?>) data;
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
	void removedBookPageRouteIsNotRegistered() {
		assertFalse(requestMappingHandlerMapping.getHandlerMethods().keySet().stream()
				.map(mapping -> mapping.getPatternValues())
				.anyMatch(patterns -> patterns.contains("/biblias/livro/{idLivro}")));
	}

	@Test
	void removedChapterPageRouteIsNotRegistered() {
		assertFalse(requestMappingHandlerMapping.getHandlerMethods().keySet().stream()
				.map(mapping -> mapping.getPatternValues())
				.anyMatch(patterns -> patterns.contains("/biblias/livro/capitulo/{idCapitulo}")));
	}

	@Test
	void chapterTextEndpointUsesTheShortRoute() {
		assertFalse(requestMappingHandlerMapping.getHandlerMethods().keySet().stream()
				.map(mapping -> mapping.getPatternValues())
				.anyMatch(patterns -> patterns.contains("/biblias/livro/capitulo/{idCapitulo}/texto")));
		assertTrue(requestMappingHandlerMapping.getHandlerMethods().keySet().stream()
				.map(mapping -> mapping.getPatternValues())
				.anyMatch(patterns -> patterns.contains("/biblias/capitulo/{idCapitulo}")));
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
