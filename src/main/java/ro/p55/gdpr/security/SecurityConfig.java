package ro.p55.gdpr.security;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
public class SecurityConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		return http
			.authorizeHttpRequests(auth -> auth
				.requestMatchers("/login", "/health", "/health/**", "/error").permitAll()
				.anyRequest().authenticated())
			.formLogin(form -> form.loginPage("/login").permitAll())
			.logout(logout -> logout.permitAll())
			.exceptionHandling(errors -> errors.accessDeniedHandler(staleFormGoesBackToLogin()))
			.build();
	}

	/**
	 * A login or logout form opened before a restart or after the session expired
	 * carries a CSRF token the server no longer knows. Send the user back to the login
	 * page instead of a 403 page; every other denial keeps the default 403.
	 */
	private static AccessDeniedHandler staleFormGoesBackToLogin() {
		AccessDeniedHandler forbidden = new AccessDeniedHandlerImpl();
		return (request, response, denied) -> {
			if (denied instanceof CsrfException && "POST".equals(request.getMethod())) {
				String path = request.getRequestURI().substring(request.getContextPath().length());
				if (path.equals("/login")) {
					response.sendRedirect(request.getContextPath() + "/login?expired");
					return;
				}
				if (path.equals("/logout")) {
					response.sendRedirect(request.getContextPath() + "/login?logout");
					return;
				}
			}
			forbidden.handle(request, response, denied);
		};
	}

	@Bean
	JdbcUserDetailsManager userDetailsService(DataSource dataSource) {
		JdbcUserDetailsManager users = new JdbcUserDetailsManager(dataSource);
		users.setUsersByUsernameQuery("select email, password_hash, true from users where email = ?");
		users.setAuthoritiesByUsernameQuery("select email, 'ROLE_' || role from users where email = ?");
		return users;
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

}
