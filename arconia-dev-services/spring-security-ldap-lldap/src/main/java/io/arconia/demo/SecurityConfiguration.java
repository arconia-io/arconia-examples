package io.arconia.demo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.ldap.core.support.BaseLdapPathContextSource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.config.ldap.LdapBindAuthenticationManagerFactory;
import org.springframework.security.ldap.userdetails.DefaultLdapAuthoritiesPopulator;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
class SecurityConfiguration {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		return http
			.authorizeHttpRequests(authorize -> authorize
				.requestMatchers(HttpMethod.GET, "/books").permitAll()
				.requestMatchers(HttpMethod.PUT, "/books/*/price").hasRole("ADMIN")
				.anyRequest().hasRole("USER"))
			.httpBasic(Customizer.withDefaults())
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.csrf(csrf -> csrf.disable())
			.build();
	}

	// Spring Boot configures the context source with the connection to the Dev Service.
	@Bean
	AuthenticationManager authenticationManager(BaseLdapPathContextSource contextSource) {
		var authenticationManagerFactory = new LdapBindAuthenticationManagerFactory(contextSource);
		authenticationManagerFactory.setUserDnPatterns("uid={0},ou=people");
		// Each LDAP group of the user becomes a role, such as "admin" and ROLE_ADMIN.
		authenticationManagerFactory.setLdapAuthoritiesPopulator(
				new DefaultLdapAuthoritiesPopulator(contextSource, "ou=groups"));
		return authenticationManagerFactory.createAuthenticationManager();
	}

}
