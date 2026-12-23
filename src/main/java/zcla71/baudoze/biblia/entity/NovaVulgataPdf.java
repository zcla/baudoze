package zcla71.baudoze.biblia.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@IdClass(NovaVulgataPdf.Chave.class)
@Table(name = "nova_vulgata_pdf")
public class NovaVulgataPdf {
	@Id
	private String livro;

	@Id
	private String capitulo;

	private Integer pagina;

	@NoArgsConstructor
	@AllArgsConstructor
	@EqualsAndHashCode
	public static class Chave implements java.io.Serializable {
		private static final long serialVersionUID = 1L;

		private String livro;

		private String capitulo;
	}
}
