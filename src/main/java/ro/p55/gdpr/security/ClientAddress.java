package ro.p55.gdpr.security;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletRequestWrapper;
import jakarta.servlet.http.HttpServletRequest;

/**
 * The client's address for the login rate limit (D-020). Never the first X-Forwarded-For
 * value: Render appends to the header the client sent, so that value is the client's own
 * choice. True-Client-IP (set at Render's edge, Q-024) wins; without it, outside production
 * the connection's own address is used, and in production there is no address: the caller
 * applies only the per-email limit, with a fallback key.
 */
@Component
public class ClientAddress {

	static final String HEADER = "True-Client-IP";

	private static final Logger log = LoggerFactory.getLogger(ClientAddress.class);

	private final boolean production;

	public ClientAddress(Environment environment) {
		this.production = environment.matchesProfiles("prod");
	}

	public Optional<String> of(HttpServletRequest request) {
		String trueClientIp = request.getHeader(HEADER);
		if (trueClientIp != null && !trueClientIp.isBlank()) {
			return Optional.of(trueClientIp.strip());
		}
		if (production) {
			log.warn("Login without a {} header: only the per-email limit applies (Q-024)", HEADER);
			return Optional.empty();
		}
		return Optional.of(connection(request).getRemoteAddr());
	}

	/** The request under every wrapper, ForwardedHeaderFilter's included: its address is the socket's. */
	private static ServletRequest connection(ServletRequest request) {
		while (request instanceof ServletRequestWrapper wrapper) {
			request = wrapper.getRequest();
		}
		return request;
	}

}
