package zcla71.baudoze.biblia.dto.nv;

import lombok.Data;
import zcla71.baudoze.biblia.entity.NovaVulgata;

@Data
public class NvCapitulo {
	private String numero;
	private String numeroDisplay;
	private Integer paginaPdf;

	public NvCapitulo(NovaVulgata nv, Integer paginaPdf) {
		this.numero = nv.getCapitulo();
		this.numeroDisplay = this.numero.isEmpty() ? "(único)" : this.numero;
		this.paginaPdf = paginaPdf;
	}
}
