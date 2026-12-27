package zcla71.baudoze.biblia.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import zcla71.baudoze.biblia.dto.CapituloNavegacao;
import zcla71.baudoze.biblia.entity.Capitulo;

public interface CapituloRepository extends JpaRepository<Capitulo, Long> {
	@Query("""
			SELECT new zcla71.baudoze.biblia.dto.CapituloNavegacao(c.id, l.id, c.numero)
			FROM Capitulo c
			JOIN c.livro l
			WHERE l.biblia.id = :idBiblia
			ORDER BY c.id
			""")
	public List<CapituloNavegacao> findNavegacaoByBibliaId(@Param("idBiblia") Long idBiblia);
}
