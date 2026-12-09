package ro.p55.gdpr.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

/**
 * Render sets RENDER=true on every service. There the app must run with the prod
 * profile; without it, startup stops and says which variable to set.
 */
@Configuration(proxyBeanMethods = false)
public class ProductionProfileCheck {

	ProductionProfileCheck(Environment environment) {
		if ("true".equals(environment.getProperty("RENDER")) && !environment.matchesProfiles("prod")) {
			throw new IllegalStateException(
					"Running on Render without the prod profile: set SPRING_PROFILES_ACTIVE=prod (render.yaml)");
		}
	}

}
