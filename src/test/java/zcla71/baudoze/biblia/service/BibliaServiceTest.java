package zcla71.baudoze.biblia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import zcla71.baudoze.biblia.dto.nv.NvCapitulo;
import zcla71.baudoze.biblia.dto.nv.NvLivro;
import zcla71.baudoze.biblia.entity.Biblia;
import zcla71.baudoze.biblia.entity.Capitulo;
import zcla71.baudoze.biblia.entity.Livro;
import zcla71.baudoze.biblia.entity.NovaVulgata;
import zcla71.baudoze.biblia.entity.NovaVulgataPdf;
import zcla71.baudoze.biblia.repository.BibliaRepository;
import zcla71.baudoze.biblia.repository.CapituloRepository;
import zcla71.baudoze.biblia.repository.LivroRepository;
import zcla71.baudoze.biblia.repository.NovaVulgataRepository;
import zcla71.baudoze.biblia.repository.NovaVulgataPdfRepository;

class BibliaServiceTest {
	private final NovaVulgataRepository novaVulgataRepository = mock(NovaVulgataRepository.class);
	private final NovaVulgataPdfRepository novaVulgataPdfRepository = mock(NovaVulgataPdfRepository.class);
	private final BibliaService service = new BibliaService(
			mock(BibliaRepository.class),
			novaVulgataRepository,
			novaVulgataPdfRepository,
			mock(LivroRepository.class),
			mock(CapituloRepository.class));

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
