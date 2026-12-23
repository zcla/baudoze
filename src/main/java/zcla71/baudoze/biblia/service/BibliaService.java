package zcla71.baudoze.biblia.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import zcla71.baudoze.biblia.dto.nv.NvCapitulo;
import zcla71.baudoze.biblia.dto.nv.NvLivro;
import zcla71.baudoze.biblia.dto.nv.NvVersiculo;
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

@RequiredArgsConstructor
@Service
public class BibliaService {
	final private BibliaRepository bibliaRepository;
	final private NovaVulgataRepository novaVulgataRepository;
	final private NovaVulgataPdfRepository novaVulgataPdfRepository;

	// Biblia

	@Transactional
	public void incluir(@NonNull Biblia biblia) {
		this.bibliaRepository.save(biblia);
	}

	public Biblia buscaBibliaPorCodigo(String codigo) {
		return this.bibliaRepository.findByCodigo(codigo);
	}

	public Biblia buscaBibliaPorId(@NonNull Long id) {
		return this.bibliaRepository.findById(id).orElse(null);
	}

	// Livro

	final private LivroRepository livroRepository;

	public Livro buscaLivroPorId(@NonNull Long id) {
		return this.livroRepository.findById(id).orElse(null);
	}

	// Capítulo

	final private CapituloRepository capituloRepository;

	public Capitulo buscaCapituloPorId(@NonNull Long id) {
		return this.capituloRepository.findById(id).orElse(null);
	}

	// Nova Vulgata

	public List<NovaVulgata> listaNovaVulgata() {
		return this.novaVulgataRepository.findAllByOrderByOrdemAscIdAsc();
	}

	public List<NvLivro> buscaNovaVulgata() {
		List<NvLivro> result = new ArrayList<>();
		Map<String, Integer> paginasPdf = new HashMap<>();
		for (NovaVulgataPdf mapeamento : this.novaVulgataPdfRepository.findAll()) {
			paginasPdf.put(chaveCapitulo(mapeamento.getLivro(), mapeamento.getCapitulo()), mapeamento.getPagina());
		}

		List<NovaVulgata> lista = listaNovaVulgata();
		NvLivro ultLivro = null;
		NvCapitulo ultCapitulo = null;
		for (NovaVulgata nv : lista) {
			// Livros
			if (ultLivro == null || !nv.getLivro().equals(ultLivro.getSigla())) {
				ultLivro = new NvLivro(nv);
				result.add(ultLivro);
				ultCapitulo = null;
			}

			// Capítulos
			if (ultCapitulo == null || !nv.getCapitulo().equals(ultCapitulo.getNumero())) {
				ultCapitulo = new NvCapitulo(nv, paginasPdf.get(chaveCapitulo(nv.getLivro(), nv.getCapitulo())));
				ultLivro.getCapitulos().add(ultCapitulo);
			}
		}

		return result;
	}

	private static String chaveCapitulo(String livro, String capitulo) {
		return livro + '\u0000' + capitulo;
	}

	public List<NvVersiculo> buscaNovaVulgata(String livro, String capitulo) {
		return this.novaVulgataRepository.findByLivroAndCapituloOrderByIdAsc(livro, capitulo).stream()
				.map(nv -> new NvVersiculo(nv))
				.toList();
	}

	public void incluir(NovaVulgata novaVulgata) {
		this.novaVulgataRepository.save(Objects.requireNonNull(novaVulgata));
	}
}
