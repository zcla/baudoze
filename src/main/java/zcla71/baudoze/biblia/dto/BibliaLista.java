package zcla71.baudoze.biblia.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BibliaLista {
	private Long id;
	private String nome;
	private String idioma;
	private Integer livros;
	private String fonte;

	public String getBandeira() {
		if (this.idioma == null) {
			return null;
		}
		String[] spl = this.idioma.split("-");
		return spl[spl.length - 1];
	}

	public String getFonteDominio() {
		return fonte.split("/")[2];
	}
}
