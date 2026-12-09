package ro.p55.gdpr;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;

/** The whole app starts, creates the admin, and the password never reaches the log. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "logging.level.root=DEBUG")
@DirtiesContext
@ExtendWith(OutputCaptureExtension.class)
class AdminPasswordNotLoggedTest {

	@Test
	void theAdminPasswordIsNeverLogged(CapturedOutput output) {
		assertThat(output).contains("Created the first admin account");
		assertThat(output).doesNotContain(TestcontainersConfiguration.ADMIN_PASSWORD);
	}

}
