package zcla71.baudoze.biblia.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import zcla71.baudoze.biblia.dto.VersiculoLista;
import zcla71.baudoze.biblia.entity.Versiculo;

public interface VersiculoRepository extends Repository<Versiculo, Long> {
	@Query("""
			SELECT new zcla71.baudoze.biblia.dto.VersiculoLista(
				v.id, b.id, l.id, c.id, v.numero, v.texto
			)
			FROM Versiculo v
			JOIN v.capitulo c
			JOIN c.livro l
			JOIN l.biblia b
			WHERE c.id = :idCapitulo
			ORDER BY v.id
			""")
	public List<VersiculoLista> findListaByCapituloId(@Param("idCapitulo") Long idCapitulo);
}
