package zcla71.baudoze.biblia.dto.nv;

import lombok.Data;
import zcla71.baudoze.biblia.entity.NovaVulgata;

@Data
public class NvCapitulo {
	private static final Integer ORDEM_GENESIS_1 = 1;
	private static final Integer ORDEM_APOCALIPSE_22 = 35740;
	private static final Integer PAGINA_PDF_GENESIS_1 = 35;
	private static final Integer PAGINA_PDF_APOCALIPSE_22 = 2335;

	private String numero;
	private String numeroDisplay;
	private Integer paginaPdf;

	public NvCapitulo(NovaVulgata nv) {
		this.numero = nv.getCapitulo();
		this.numeroDisplay = this.numero.isEmpty() ? "(único)" : this.numero;
		this.paginaPdf = estimaPaginaPdf(nv.getOrdem());
	}

	private int estimaPaginaPdf(long ordem) {
		long intervaloOrdens = ORDEM_APOCALIPSE_22 - ORDEM_GENESIS_1;
		long ordemLimitada = Math.max(ORDEM_GENESIS_1, Math.min(ordem, ORDEM_APOCALIPSE_22));
		double proporcao = (double) (ordemLimitada - ORDEM_GENESIS_1) / intervaloOrdens;
		return PAGINA_PDF_GENESIS_1 + (int) Math.round(
				proporcao * (PAGINA_PDF_APOCALIPSE_22 - PAGINA_PDF_GENESIS_1));
	}
}
