package zcla71.baudoze.biblia.dto.nv;

import lombok.Data;
import zcla71.baudoze.biblia.entity.NovaVulgata;

@Data
public class NvVersiculo {
	private String numero;
	private String texto;

	public NvVersiculo(NovaVulgata nv) {
		this.numero = nv.getVersiculo();
		this.texto = nv.getTexto();
	}
}
