package zcla71.baudoze.biblia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import zcla71.baudoze.biblia.repository.BibliaRepository;
import zcla71.baudoze.biblia.repository.CapituloRepository;
import zcla71.baudoze.biblia.repository.LivroRepository;
import zcla71.baudoze.biblia.repository.NovaVulgataRepository;

class BibliaServiceTest {
	private final NovaVulgataRepository novaVulgataRepository = mock(NovaVulgataRepository.class);
	private final BibliaService service = new BibliaService(
			mock(BibliaRepository.class),
			novaVulgataRepository,
			mock(LivroRepository.class),
			mock(CapituloRepository.class));

	@Test
	void estimatesChapterPagesFromTheVerseOrder() {
		when(novaVulgataRepository.findAllByOrderByOrdemAscIdAsc()).thenReturn(List.of(
				novaVulgata(1L, "Gen", "1", 1L),
				novaVulgata(2L, "Gen", "2", 17870L),
				novaVulgata(3L, "Ap", "22", 35740L)));

		List<NvLivro> livros = service.buscaNovaVulgata();

		assertEquals(35, pagina(livros, "Gen", "1"));
		assertEquals(1185, pagina(livros, "Gen", "2"));
		assertEquals(2335, pagina(livros, "Ap", "22"));
	}

	private static NovaVulgata novaVulgata(Long id, String livro, String capitulo, Long ordem) {
		return new NovaVulgata(id, livro, capitulo, "1", "Texto", ordem);
	}

	private static int pagina(List<NvLivro> livros, String siglaLivro, String numeroCapitulo) {
		return livros.stream()
				.filter(livro -> livro.getSigla().equals(siglaLivro))
				.flatMap(livro -> livro.getCapitulos().stream())
				.filter(capitulo -> capitulo.getNumero().equals(numeroCapitulo))
				.mapToInt(NvCapitulo::getPaginaPdf)
				.findFirst()
				.orElseThrow();
	}
}
