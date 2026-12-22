package zcla71.baudoze.biblia.dto.nv;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;
import zcla71.baudoze.biblia.entity.NovaVulgata;

@Data
public class NvLivro {
	private String sigla;
	private List<NvCapitulo> capitulos;

	public NvLivro(NovaVulgata nv) {
		this.sigla = nv.getLivro();
		this.capitulos = new ArrayList<>();
	}
}
