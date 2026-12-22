package zcla71.baudoze.common.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
	@Bean
	@Order(1)
	SecurityFilterChain novaVulgataPdfSecurityFilterChain(HttpSecurity http) throws Exception {
		http
			.securityMatcher("/biblias/nv/pdf/**")
			.authorizeHttpRequests(auth -> auth
				.anyRequest().permitAll()
			)
			.headers(headers -> headers
				.frameOptions(frameOptions -> frameOptions.sameOrigin())
			);

		return http.build();
	}

	@Bean
	@Order(2)
	SecurityFilterChain securityFilterChain(HttpSecurity http, CustomOidcUserService customOidcUserService) throws Exception {
		http
			.authorizeHttpRequests(auth -> auth
				// Arquivos estáticos
				.requestMatchers(
						"/",
						"/favicon.ico",
						"/3rdp/**",
						"/css/**",
						"/img/**",
						"/js/**").permitAll()
				// Páginas internas
				.requestMatchers("/_erro/**").permitAll()
				.requestMatchers("/error/**").permitAll()
				// Bíblia
				.requestMatchers("/biblias/**").permitAll()
				// Estudos
				.requestMatchers("/estudos/**").permitAll()
				// Download dos dados públicos
				.requestMatchers("/backupRestore/download").permitAll()
				// Todo o resto precisa de login
				.anyRequest().authenticated()
			)
			.oauth2Login(oauth2 -> oauth2
				.userInfoEndpoint(userInfo -> userInfo
					.oidcUserService(customOidcUserService)
				)
			);

		return http.build();
	}
}
