package zcla71.baudoze.auth_user.entity;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URLConnection;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Transient;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Data
@NoArgsConstructor
@Entity
@Slf4j
public class AuthUser implements OidcUser {
	// OidcUser

	@Transient
	private OidcUser delegate;

	public void setDelegate(String provider, OidcUser delegate) {
		this.provider = provider;
		this.delegate = delegate;
		this.subject = delegate.getSubject();
		this.nome = delegate.getFullName();
		this.email = delegate.getEmail();
		this.urlImagem = delegate.getPicture();

		// Faz o download da imagem
		try {
			HttpClient client = HttpClient.newHttpClient();
			HttpRequest request = HttpRequest.newBuilder()
					.uri(URI.create(this.urlImagem))
					.build();
			HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
			this.imagem = response.body();
			this.imagemContentType = response
					.headers()
					.firstValue("Content-Type")
					.orElse(URLConnection.guessContentTypeFromStream(new ByteArrayInputStream(this.imagem)));
		} catch (IOException | InterruptedException e) {
			log.warn("Erro ao baixar a url do usuário", e);
		}
	}

	@Override
	@Transient
	public Map<String, Object> getAttributes() {
		return delegate.getAttributes();
	}

	@Override
	@Transient
	public Collection<? extends GrantedAuthority> getAuthorities() {
		Set<GrantedAuthority> result = new LinkedHashSet<>();
		if (delegate != null) {
			result.addAll(delegate.getAuthorities());
		}
		for (AuthRole role : this.roles) {
			result.add(new SimpleGrantedAuthority(role.getAuthority()));
		}
		return result;
	}

	@Override
	@Transient
	public String getName() {
		return delegate.getName();
	}

	@Override
	@Transient
	public Map<String, Object> getClaims() {
		return delegate.getClaims();
	}

	@Override
	@Transient
	public OidcUserInfo getUserInfo() {
		return delegate.getUserInfo();
	}

	@Override
	@Transient
	public OidcIdToken getIdToken() {
		return delegate.getIdToken();
	}

	// AuthUser

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(
			name = "auth_user_role",
			joinColumns = @JoinColumn(name = "auth_user_id"),
			inverseJoinColumns = @JoinColumn(name = "role"))
	private Set<AuthRole> roles = new LinkedHashSet<>();

	private String provider; // Provedor: google, keycloak, github, ...

	private String subject;  // ID interno do usuário no provedor (imutável)

	private String nome;

	private String email;

	private String urlImagem;

	@JdbcTypeCode(SqlTypes.VARBINARY)
	private byte[] imagem;

	private String imagemContentType;

	private Instant criadoEm;

	private Instant ultimoLoginEm;

	// Só é chamado no primeiro login
	public AuthUser(String provider, OidcUser delegate) {
		this.setDelegate(provider, delegate);
		criadoEm = Instant.now();
	}

	public void registrarLogin() {
		this.ultimoLoginEm = Instant.now();
	}
}
