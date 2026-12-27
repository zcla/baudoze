package zcla71.baudoze.biblia.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import zcla71.baudoze.biblia.dto.BibliaLista;
import zcla71.baudoze.biblia.dto.CapituloNavegacao;
import zcla71.baudoze.biblia.dto.LivroLista;
import zcla71.baudoze.biblia.dto.LivroNavegacao;
import zcla71.baudoze.biblia.dto.VersiculoLista;
import zcla71.baudoze.biblia.repository.BibliaListaRepository;
import zcla71.baudoze.biblia.repository.CapituloRepository;
import zcla71.baudoze.biblia.repository.LivroListaRepository;
import zcla71.baudoze.biblia.repository.VersiculoListaRepository;

@RequiredArgsConstructor
@Service
public class BibliaListaService {
	// BibliaLista

	final private BibliaListaRepository bibliaListaRepository;

	public List<BibliaLista> listarBiblias() {
		return this.bibliaListaRepository.findAll();
	}

	public BibliaLista buscarBiblia(Long idBiblia) {
		return listarBiblias().stream()
				.filter(b -> b.getId().equals(idBiblia))
				.findFirst()
				.orElse(null);
	}

	// LivroLista

	final private LivroListaRepository livroListaRepository;
	final private CapituloRepository capituloRepository;

	public List<LivroLista> listarLivros(Long idBiblia) {
		return this.livroListaRepository.findByBibliaId(idBiblia);
	}

	public List<LivroNavegacao> listarLivrosNavegacao(Long idBiblia) {
		List<LivroLista> livros = listarLivros(idBiblia);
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

	final private VersiculoListaRepository versiculoListaRepository;

	public List<VersiculoLista> listarVersiculos(Long idCapitulo) {
		return this.versiculoListaRepository.findByCapituloId(idCapitulo);
	}
}
