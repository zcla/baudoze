package zcla71.baudoze.biblia.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VersiculoLista {
	private Long id;
	private Long bibliaId;
	private Long livroId;
	private Long capituloId;
	private String numero;
	private String texto;
}
