package zcla71.baudoze.auth_user.service;

import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import zcla71.baudoze.auth_user.entity.AuthRole;
import zcla71.baudoze.auth_user.entity.AuthUser;
import zcla71.baudoze.auth_user.repository.AuthRoleRepository;
import zcla71.baudoze.auth_user.repository.AuthUserRepository;

@Service
public class AuthUserService {
	private final AuthUserRepository authUserRepository;
	private final AuthRoleRepository authRoleRepository;

	public AuthUserService(AuthUserRepository authUserRepository, AuthRoleRepository authRoleRepository) {
		this.authUserRepository = authUserRepository;
		this.authRoleRepository = authRoleRepository;
	}

	// Só é usado no login
	@Transactional
	public AuthUser buscarPorProviderEOidcUser(String provider, OidcUser oidcUser) {
		AuthUser result = authUserRepository.findByProviderAndSubject(provider, oidcUser.getSubject()).orElse(null);
		if (result == null) {
			result = new AuthUser(provider, oidcUser);
		} else {
			result.setDelegate(provider, oidcUser);
		}
		result.registrarLogin();
		result = authUserRepository.saveAndFlush(result);
		garantirAdministradorInicial();
		return result;
	}

	private void garantirAdministradorInicial() {
		if (authUserRepository.existsByRoles_Role(AuthRole.ADMIN)) {
			return;
		}

		AuthUser usuarioMaisAntigo = authUserRepository.findFirstByOrderByIdAsc()
				.orElseThrow(() -> new IllegalStateException("Não há usuário para receber o papel ADMIN."));
		AuthRole papelAdmin = authRoleRepository.findById(AuthRole.ADMIN)
				.orElseThrow(() -> new IllegalStateException("O papel ADMIN não foi inicializado."));
		usuarioMaisAntigo.getRoles().add(papelAdmin);
	}
}
