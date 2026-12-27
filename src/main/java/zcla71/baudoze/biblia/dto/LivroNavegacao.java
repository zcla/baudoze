package zcla71.baudoze.biblia.dto;

import java.util.List;

public record LivroNavegacao(Long id, String sigla, String nome, List<CapituloNavegacao> capitulos) {
}
