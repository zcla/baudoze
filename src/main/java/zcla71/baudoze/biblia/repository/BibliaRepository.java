package zcla71.baudoze.biblia.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.lang.NonNull;

import zcla71.baudoze.biblia.dto.BibliaLista;
import zcla71.baudoze.biblia.entity.Biblia;

public interface BibliaRepository extends JpaRepository<Biblia, Long> {
	public Biblia findByCodigo(String codigo);

	public @NonNull Optional<Biblia> findById(@NonNull Long id);

	@Query("""
			SELECT new zcla71.baudoze.biblia.dto.BibliaLista(
				b.id, b.nome, b.idioma, SIZE(b.livros), b.fonte
			)
			FROM Biblia b
			ORDER BY b.nome
			""")
	public List<BibliaLista> findListaOrderByNome();
}
