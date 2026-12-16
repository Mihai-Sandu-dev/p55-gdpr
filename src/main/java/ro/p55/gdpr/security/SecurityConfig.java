package ro.p55.gdpr.security;

import java.io.IOException;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration(proxyBeanMethods = false)
public class SecurityConfig {

	// D-021: no inline script or style, no other origin, no framing.
	static final String CONTENT_SECURITY_POLICY = "default-src 'self'; script-src 'self'; style-src 'self'; "
			+ "img-src 'self' data:; font-src 'self'; object-src 'none'; base-uri 'self'; form-action 'self'; "
			+ "frame-ancestors 'none'";

	static final long HSTS_MAX_AGE_SECONDS = 31_536_000; // one year

	static final String[] STAFF = { "OPERATOR", "RESPONSIBLE", "ADMIN" };

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, LoginRateLimit rateLimit, ClientAddress clientAddress)
			throws Exception {
		return http
			// D-019: per path, no role hierarchy, anything not listed is denied.
			// Which role sees which page is provisional until the interview (Q-019).
			.authorizeHttpRequests(auth -> auth
				.requestMatchers("/login", "/health", "/health/**", "/error").permitAll()
				.requestMatchers("/requests/*/erasure/approve").hasRole("RESPONSIBLE") // M-09: "responsabil (aprobare)"
				.requestMatchers("/requests/**", "/audit/**", "/statistics/**").hasAnyRole(STAFF)
				.requestMatchers("/compliance/**").hasAnyRole("RESPONSIBLE", "ADMIN")
				.requestMatchers("/systems/**", "/admin/**").hasRole("ADMIN")
				.requestMatchers("/").hasAnyRole(STAFF)
				.anyRequest().denyAll())
			.formLogin(form -> form.loginPage("/login").permitAll()
				.successHandler(clearsTheCounter(rateLimit, clientAddress))
				.failureHandler(countsTheFailure(rateLimit, clientAddress)))
			.addFilterBefore(refusesLockedLogins(rateLimit, clientAddress), UsernamePasswordAuthenticationFilter.class)
			.logout(logout -> logout.permitAll())
			.exceptionHandling(errors -> errors
				.authenticationEntryPoint(loginPageForBrowsersElse401())
				.accessDeniedHandler(staleFormGoesBackToLogin()))
			.headers(headers -> headers
				.contentSecurityPolicy(csp -> csp.policyDirectives(CONTENT_SECURITY_POLICY))
				.httpStrictTransportSecurity(hsts -> hsts
					.maxAgeInSeconds(HSTS_MAX_AGE_SECONDS)
					.includeSubDomains(true)
					.preload(false))
				.referrerPolicy(referrer -> referrer.policy(ReferrerPolicy.NO_REFERRER))
				.frameOptions(frame -> frame.deny()))
			// CORS stays closed (D-021): no CorsConfigurationSource, so no other origin is allowed.
			.build();
	}

	/**
	 * Without a login, a browser goes to the login page; a request that does not accept
	 * HTML (an API call, a script) gets 401 (D-019). No Accept header counts as a browser.
	 */
	private static AuthenticationEntryPoint loginPageForBrowsersElse401() {
		AuthenticationEntryPoint loginPage = new LoginUrlAuthenticationEntryPoint("/login");
		MediaTypeRequestMatcher acceptsHtml = new MediaTypeRequestMatcher(MediaType.TEXT_HTML);
		return (request, response, exception) -> {
			if (acceptsHtml.matches(request)) {
				loginPage.commence(request, response, exception);
			}
			else {
				response.sendError(HttpStatus.UNAUTHORIZED.value());
			}
		};
	}

	/** A locked login (D-020) is refused before the password is checked, the same way for every email. */
	private static OncePerRequestFilter refusesLockedLogins(LoginRateLimit rateLimit, ClientAddress clientAddress) {
		return new OncePerRequestFilter() {
			@Override
			protected boolean shouldNotFilter(HttpServletRequest request) {
				return !("POST".equals(request.getMethod())
						&& request.getRequestURI().substring(request.getContextPath().length()).equals("/login"));
			}

			@Override
			protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
					throws ServletException, IOException {
				if (rateLimit.isLocked(request.getParameter("username"), clientAddress.of(request))) {
					response.sendRedirect(request.getContextPath() + "/login?locked");
					return;
				}
				chain.doFilter(request, response);
			}
		};
	}

	private static AuthenticationFailureHandler countsTheFailure(LoginRateLimit rateLimit, ClientAddress clientAddress) {
		AuthenticationFailureHandler toLoginError = new SimpleUrlAuthenticationFailureHandler("/login?error");
		return (request, response, exception) -> {
			rateLimit.recordFailure(request.getParameter("username"), clientAddress.of(request));
			toLoginError.onAuthenticationFailure(request, response, exception);
		};
	}

	private static AuthenticationSuccessHandler clearsTheCounter(LoginRateLimit rateLimit, ClientAddress clientAddress) {
		AuthenticationSuccessHandler toSavedPage = new SavedRequestAwareAuthenticationSuccessHandler();
		return (request, response, authentication) -> {
			rateLimit.recordSuccess(request.getParameter("username"), clientAddress.of(request));
			toSavedPage.onAuthenticationSuccess(request, response, authentication);
		};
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
