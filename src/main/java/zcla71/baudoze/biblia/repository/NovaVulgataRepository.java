package zcla71.baudoze.biblia.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import zcla71.baudoze.biblia.dto.nv.NvCapituloSelecao;
import zcla71.baudoze.biblia.entity.NovaVulgata;

public interface NovaVulgataRepository extends JpaRepository<NovaVulgata, Long> {
	List<NovaVulgata> findAllByOrderByOrdemAscIdAsc();

	List<NovaVulgata> findByLivroAndCapituloOrderByIdAsc(String livro, String capitulo);

	@Query("""
			SELECT new zcla71.baudoze.biblia.dto.nv.NvCapituloSelecao(
				n.livro, n.capitulo, MIN(n.ordem)
			)
			FROM NovaVulgata n
			GROUP BY n.livro, n.capitulo
			ORDER BY MIN(n.ordem)
			""")
	List<NvCapituloSelecao> findCapitulosSelecao();
}
