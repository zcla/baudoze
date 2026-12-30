package zcla71.baudoze.auth_user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@EqualsAndHashCode(of = "role")
@Entity
@Table(name = "auth_role")
public class AuthRole {
	public static final String ADMIN = "ADMIN";

	@Id
	@Column(name = "role")
	private String role;

	public AuthRole(String role) {
		this.role = role;
	}

	public String getAuthority() {
		return "ROLE_" + this.role;
	}
}
