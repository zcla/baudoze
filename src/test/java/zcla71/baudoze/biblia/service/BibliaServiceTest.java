package zcla71.baudoze.biblia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import zcla71.baudoze.biblia.dto.nv.NvCapitulo;
import zcla71.baudoze.biblia.dto.nv.NvCapituloSelecao;
import zcla71.baudoze.biblia.dto.nv.NvLivro;
import zcla71.baudoze.biblia.dto.nv.NvLivroSelecao;
import zcla71.baudoze.biblia.entity.NovaVulgata;
import zcla71.baudoze.biblia.entity.NovaVulgataPdf;
import zcla71.baudoze.biblia.repository.BibliaRepository;
import zcla71.baudoze.biblia.repository.NovaVulgataPdfRepository;
import zcla71.baudoze.biblia.repository.NovaVulgataRepository;

class BibliaServiceTest {
	private final NovaVulgataRepository novaVulgataRepository = mock(NovaVulgataRepository.class);
	private final NovaVulgataPdfRepository novaVulgataPdfRepository = mock(NovaVulgataPdfRepository.class);
	private final BibliaService service = new BibliaService(
			mock(BibliaRepository.class),
			novaVulgataRepository,
			novaVulgataPdfRepository);

	@Test
	void leavesUnmappedChapterWithoutAnEstimatedPdfPage() {
		when(novaVulgataPdfRepository.findAll()).thenReturn(List.of());
		when(novaVulgataRepository.findAllByOrderByOrdemAscIdAsc()).thenReturn(List.of(
				novaVulgata(1L, "Gen", "1", 1L)));

		List<NvLivro> livros = service.buscaNovaVulgata();

		assertNull(capitulo(livros, "Gen", "1").getPaginaPdf());
	}

	@Test
	void usesSavedPdfPage() {
		when(novaVulgataPdfRepository.findAll()).thenReturn(List.of(
				new NovaVulgataPdf("Gen", "1", 42)));
		when(novaVulgataRepository.findAllByOrderByOrdemAscIdAsc()).thenReturn(List.of(
				novaVulgata(1L, "Gen", "1", 1L)));

		List<NvLivro> livros = service.buscaNovaVulgata();

		NvCapitulo capitulo = capitulo(livros, "Gen", "1");
		assertEquals(42, capitulo.getPaginaPdf());
	}

	@Test
	void groupsNovaVulgataChaptersForSelectionInCanonicalOrder() {
		when(novaVulgataRepository.findCapitulosSelecao()).thenReturn(List.of(
				new NvCapituloSelecao("Gen", "1", 1L),
				new NvCapituloSelecao("Gen", "2", 51L),
				new NvCapituloSelecao("Ex", "1", 1546L),
				new NvCapituloSelecao("Abd", "", 24800L)));

		assertEquals(List.of(
				new NvLivroSelecao("Gen", List.of("1", "2")),
				new NvLivroSelecao("Ex", List.of("1")),
				new NvLivroSelecao("Abd", List.of(""))),
				service.buscaNovaVulgataSelecao());
	}

	private static NovaVulgata novaVulgata(Long id, String livro, String capitulo, Long ordem) {
		return new NovaVulgata(id, livro, capitulo, "1", "Texto", ordem);
	}

	private static NvCapitulo capitulo(List<NvLivro> livros, String siglaLivro, String numeroCapitulo) {
		return livros.stream()
				.filter(livro -> livro.getSigla().equals(siglaLivro))
				.flatMap(livro -> livro.getCapitulos().stream())
				.filter(capitulo -> capitulo.getNumero().equals(numeroCapitulo))
				.findFirst()
				.orElseThrow();
	}
}
