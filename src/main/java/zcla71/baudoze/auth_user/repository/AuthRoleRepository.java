package zcla71.baudoze.auth_user.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import zcla71.baudoze.auth_user.entity.AuthRole;

public interface AuthRoleRepository extends JpaRepository<AuthRole, String> {
}
