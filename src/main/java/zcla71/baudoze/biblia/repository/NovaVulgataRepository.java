package zcla71.baudoze.biblia.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import zcla71.baudoze.biblia.entity.NovaVulgata;

public interface NovaVulgataRepository extends JpaRepository<NovaVulgata, Long> {
	List<NovaVulgata> findAllByOrderByOrdemAscIdAsc();

	List<NovaVulgata> findByLivroAndCapituloOrderByIdAsc(String livro, String capitulo);
}
