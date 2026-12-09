package ro.p55.gdpr;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import ro.p55.gdpr.config.ProductionProfileCheck;

class ProductionProfileCheckTest {

	final ApplicationContextRunner runner = new ApplicationContextRunner()
		.withUserConfiguration(ProductionProfileCheck.class);

	@Test
	void refusesToStartOnRenderWithoutTheProdProfile() {
		runner.withPropertyValues("RENDER=true").run(context -> {
			assertThat(context).hasFailed();
			assertThat(context.getStartupFailure()).rootCause().hasMessageContaining("SPRING_PROFILES_ACTIVE=prod");
		});
	}

	@Test
	void startsOnRenderWithTheProdProfile() {
		runner.withPropertyValues("RENDER=true")
			.withInitializer(context -> context.getEnvironment().setActiveProfiles("prod"))
			.run(context -> assertThat(context).hasNotFailed());
	}

	@Test
	void startsLocallyWithoutAProfile() {
		runner.run(context -> assertThat(context).hasNotFailed());
	}

}
