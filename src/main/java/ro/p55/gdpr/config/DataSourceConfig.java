package ro.p55.gdpr.config;

import com.zaxxer.hikari.HikariDataSource;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Builds the DataSource from the validated secrets, so a missing DB_* variable is
 * reported by name before anything tries to connect.
 */
@Configuration(proxyBeanMethods = false)
class DataSourceConfig {

	@Bean
	@ConfigurationProperties("spring.datasource.hikari")
	HikariDataSource dataSource(RequiredSecrets.Db db) {
		return DataSourceBuilder.create()
			.type(HikariDataSource.class)
			.url(db.url())
			.username(db.username())
			.password(db.password())
			.build();
	}

}
