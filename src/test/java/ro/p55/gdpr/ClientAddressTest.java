package ro.p55.gdpr;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.filter.ForwardedHeaderFilter;

import jakarta.servlet.http.HttpServletRequest;

import ro.p55.gdpr.security.ClientAddress;

/** Where the login rate limit takes the client's address from (D-020, Q-024). */
@ExtendWith(OutputCaptureExtension.class)
class ClientAddressTest {

	static ClientAddress in(String... profiles) {
		MockEnvironment environment = new MockEnvironment();
		environment.setActiveProfiles(profiles);
		return new ClientAddress(environment);
	}

	static MockHttpServletRequest request() {
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/login");
		request.setRemoteAddr("192.0.2.10");
		request.addHeader("X-Forwarded-For", "203.0.113.7");
		return request;
	}

	/** The request as the app sees it behind ForwardedHeaderFilter (forward-headers-strategy: framework). */
	static HttpServletRequest forwarded(MockHttpServletRequest request) throws Exception {
		HttpServletRequest[] seen = new HttpServletRequest[1];
		new ForwardedHeaderFilter().doFilter(request, new org.springframework.mock.web.MockHttpServletResponse(),
				(req, res) -> seen[0] = (HttpServletRequest) req);
		return seen[0];
	}

	@Test
	void trueClientIpWinsInEveryProfile() throws Exception {
		MockHttpServletRequest request = request();
		request.addHeader("True-Client-IP", "198.51.100.4");
		assertThat(in("prod").of(forwarded(request))).contains("198.51.100.4");
		assertThat(in().of(forwarded(request))).contains("198.51.100.4");
	}

	@Test
	void outsideProductionTheConnectionAddressIsUsedNeverXForwardedFor() throws Exception {
		HttpServletRequest request = forwarded(request());
		assertThat(request.getRemoteAddr()).isEqualTo("203.0.113.7"); // what Spring resolves
		assertThat(in().of(request)).contains("192.0.2.10");
	}

	@Test
	void inProductionWithoutTrueClientIpThereIsNoAddressAndAWarningWithoutIt(CapturedOutput output) throws Exception {
		assertThat(in("prod").of(forwarded(request()))).isEmpty();
		assertThat(output).contains("True-Client-IP")
			.doesNotContain("192.0.2.10")
			.doesNotContain("203.0.113.7");
	}

}
