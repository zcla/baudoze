package zcla71.baudoze.biblia.dto.nv;

import lombok.Data;
import zcla71.baudoze.biblia.entity.NovaVulgata;

@Data
public class NvCapitulo {
	private String numero;
	private String numeroDisplay;

	public NvCapitulo(NovaVulgata nv) {
		this.numero = nv.getCapitulo();
		this.numeroDisplay = this.numero.isEmpty() ? "(único)" : this.numero;
	}
}
