package zcla71.baudoze.biblia.repository;

import java.util.List;

import org.springframework.data.repository.Repository;

import zcla71.baudoze.biblia.entity.NovaVulgataPdf;

public interface NovaVulgataPdfRepository extends Repository<NovaVulgataPdf, NovaVulgataPdf.Chave> {
	List<NovaVulgataPdf> findAll();
}
