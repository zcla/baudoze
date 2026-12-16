package zcla71.baudoze.estudos.biblia.minhas.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.exc.StreamReadException;
import com.fasterxml.jackson.databind.DatabindException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.AllArgsConstructor;
import zcla71.baudoze.BauDoZeProperties;
import zcla71.baudoze.estudos.biblia.minhas.dto.MinhaBiblia;
import zcla71.baudoze.estudos.biblia.minhas.dto.TabelaLinha;
import zcla71.baudoze.estudos.biblia.minhas.dto.Volume;

@AllArgsConstructor
@Service
public class MinhasBibliasService {
	final private BauDoZeProperties appProperties;

	private List<MinhaBiblia> listaTodas() throws StreamReadException, DatabindException, IOException {
		List<MinhaBiblia> result = new ArrayList<>();

		String basePath = appProperties.getDadosLocal() + "/estudos/biblia/minhas";
		InputStream isArquivos = getClass().getResourceAsStream(basePath);
		BufferedReader br = new BufferedReader(new InputStreamReader(isArquivos));
		String arquivo;
		while ((arquivo = br.readLine()) != null) {
			if (arquivo.startsWith("_")) {
				continue;
			}
			InputStream isArquivo = getClass().getResourceAsStream(basePath + "/" + arquivo);
			result.add(new ObjectMapper().readValue(isArquivo, MinhaBiblia.class));
		}

		result.sort(new Comparator<MinhaBiblia>() {
			@Override
			public int compare(MinhaBiblia b1, MinhaBiblia b2) {
				return b1.getCodigo().compareTo(b2.getCodigo());
			}
		});

		return result;
	}

	public MinhaBiblia buscaPorCodigo(String codigo) throws StreamReadException, DatabindException, IOException {
		return listaTodas().stream().filter(b -> b.getCodigo().equals(codigo)).findFirst().orElseThrow();
	}

	public List<TabelaLinha> getTabela() throws StreamReadException, DatabindException, IOException {
		List<MinhaBiblia> minhasBiblias = listaTodas();

		MinhaBiblia ultBiblia = null;
		TabelaLinha ultLinha = null;

		List<TabelaLinha> result = new ArrayList<>();
		for (MinhaBiblia biblia : minhasBiblias) {
			if (biblia.getCodigo().isBlank()) {
				continue;
			}
			for (Volume volume : biblia.getVolumes()) {
				TabelaLinha linha = new TabelaLinha();

				if (biblia == ultBiblia) {
					Objects.requireNonNull(ultLinha).setBibliaRowspan(ultLinha.getBibliaRowspan() + 1);
				} else {
					linha.setCodigo(biblia.getCodigo());
					linha.setNome(biblia.getNome());
					ultBiblia = biblia;
					ultLinha = linha;
				}
				linha.setNomeVolume(volume.getNome());
				if (volume.getLivros() != null) {
					linha.setQtdLivros(volume.getLivros().size());
				}
				linha.setEditoras(volume.getEditoras());
				linha.setEdicao(volume.getEdicao());
				linha.setPublicacao(volume.getPublicacao());
				linha.setIdiomas(volume.getIdiomas());
				linha.setIsbn(volume.getIsbn());
				linha.setFormato(volume.getFormatoDisplay());

				result.add(linha);
			}
		}

		return result;
	}
}
