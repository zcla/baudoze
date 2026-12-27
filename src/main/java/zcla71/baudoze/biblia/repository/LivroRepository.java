package zcla71.baudoze.biblia.repository;

import java.util.List;

import org.springframework.data.repository.Repository;

import zcla71.baudoze.biblia.entity.Livro;

public interface LivroRepository extends Repository<Livro, Long> {
	public List<Livro> findByBiblia_IdOrderByIdAsc(Long idBiblia);
}
