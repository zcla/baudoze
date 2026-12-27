package zcla71.baudoze.biblia.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import zcla71.baudoze.biblia.dto.BibliaLista;
import zcla71.baudoze.biblia.dto.CapituloNavegacao;
import zcla71.baudoze.biblia.dto.LivroNavegacao;
import zcla71.baudoze.biblia.dto.VersiculoLista;
import zcla71.baudoze.biblia.entity.Livro;
import zcla71.baudoze.biblia.repository.BibliaRepository;
import zcla71.baudoze.biblia.repository.CapituloRepository;
import zcla71.baudoze.biblia.repository.LivroRepository;
import zcla71.baudoze.biblia.repository.VersiculoRepository;

@RequiredArgsConstructor
@Service
public class BibliaListaService {
	// BibliaLista

	final private BibliaRepository bibliaRepository;

	public List<BibliaLista> listarBiblias() {
		return this.bibliaRepository.findListaOrderByNome();
	}

	public BibliaLista buscarBiblia(Long idBiblia) {
		return listarBiblias().stream()
				.filter(b -> b.getId().equals(idBiblia))
				.findFirst()
				.orElse(null);
	}

	// Livro

	final private LivroRepository livroRepository;
	final private CapituloRepository capituloRepository;

	public List<Livro> listarLivros(Long idBiblia) {
		return this.livroRepository.findByBiblia_IdOrderByIdAsc(idBiblia);
	}

	public List<LivroNavegacao> listarLivrosNavegacao(Long idBiblia) {
		List<Livro> livros = listarLivros(idBiblia);
		Map<Long, List<CapituloNavegacao>> capitulosPorLivro = new HashMap<>();
		livros.forEach(livro -> capitulosPorLivro.put(livro.getId(), new ArrayList<>()));
		this.capituloRepository.findNavegacaoByBibliaId(idBiblia)
				.forEach(capitulo -> capitulosPorLivro.get(capitulo.livroId()).add(capitulo));
		return livros.stream()
				.map(livro -> new LivroNavegacao(
						livro.getId(),
						livro.getSigla(),
						livro.getNome(),
						capitulosPorLivro.get(livro.getId())))
				.toList();
	}

	// VersiculoLista

	final private VersiculoRepository versiculoRepository;

	public List<VersiculoLista> listarVersiculos(Long idCapitulo) {
		return this.versiculoRepository.findListaByCapituloId(idCapitulo);
	}
}
