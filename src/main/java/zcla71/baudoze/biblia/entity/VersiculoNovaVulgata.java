package zcla71.baudoze.biblia.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "versiculo_nova_vulgata", uniqueConstraints = @UniqueConstraint(
		name = "uk_versiculo_nova_vulgata",
		columnNames = {"versiculo_id", "nova_vulgata_id"}))
public class VersiculoNovaVulgata {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = true)
	@JoinColumn(name = "versiculo_id", referencedColumnName = "id", nullable = true)
	private Versiculo versiculo;

	@ManyToOne(fetch = FetchType.LAZY, optional = true)
	@JoinColumn(name = "nova_vulgata_id", referencedColumnName = "id", nullable = true)
	private NovaVulgata novaVulgata;
}
