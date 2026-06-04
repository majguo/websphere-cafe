package cafe.config;

import java.util.Properties;

import javax.sql.DataSource;

import org.hibernate.cfg.AvailableSettings;
import org.hibernate.dialect.DB2Dialect;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.persistence.EntityManagerFactory;

/**
 * Spring application context for the standalone-Tomcat deployment.
 * <p>
 * Replaces the prior J2EE container's auto-configuration (JTA datasource
 * binding via JNDI {@code jdbc/WebSphereCafeDB} + container-managed EJB
 * persistence) with an app-managed HikariCP pool, an
 * {@link LocalContainerEntityManagerFactoryBean} bootstrapping Hibernate
 * against the {@code coffees} persistence unit, and a
 * {@link JpaTransactionManager} driving Spring's {@code @Transactional}.
 */
@Configuration
@EnableTransactionManagement
@ComponentScan(basePackages = "cafe")
@PropertySource("classpath:application.properties")
public class AppConfig {

	@Value("${db2.url}")
	private String jdbcUrl;

	@Value("${db2.user}")
	private String jdbcUser;

	@Value("${db2.password}")
	private String jdbcPassword;

	@Value("${db2.driver:com.ibm.db2.jcc.DB2Driver}")
	private String jdbcDriver;

	@Value("${hibernate.hbm2ddl.auto:update}")
	private String hbm2ddlAuto;

	@Value("${hibernate.show_sql:false}")
	private boolean showSql;

	@Bean
	public DataSource dataSource() {
		HikariConfig cfg = new HikariConfig();
		cfg.setDriverClassName(jdbcDriver);
		cfg.setJdbcUrl(jdbcUrl);
		cfg.setUsername(jdbcUser);
		cfg.setPassword(jdbcPassword);
		cfg.setPoolName("websphere-cafe-pool");
		cfg.setMaximumPoolSize(10);
		// Allow the app to start even if DB2 is unreachable at boot
		// (e.g. placeholder credentials in application.properties).
		// Real connection attempts happen lazily on first query.
		cfg.setInitializationFailTimeout(-1);
		return new HikariDataSource(cfg);
	}

	@Bean
	public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource) {
		LocalContainerEntityManagerFactoryBean emf = new LocalContainerEntityManagerFactoryBean();
		emf.setDataSource(dataSource);
		emf.setPackagesToScan("cafe.model.entity");
		emf.setPersistenceUnitName("coffees");

		HibernateJpaVendorAdapter adapter = new HibernateJpaVendorAdapter();
		adapter.setShowSql(showSql);
		emf.setJpaVendorAdapter(adapter);

		Properties props = new Properties();
		props.put(AvailableSettings.HBM2DDL_AUTO, hbm2ddlAuto);
		props.put(AvailableSettings.DIALECT, DB2Dialect.class.getName());
		props.put(AvailableSettings.SHOW_SQL, Boolean.toString(showSql));
		emf.setJpaProperties(props);

		return emf;
	}

	@Bean
	public PlatformTransactionManager transactionManager(EntityManagerFactory emf) {
		JpaTransactionManager tm = new JpaTransactionManager();
		tm.setEntityManagerFactory(emf);
		return tm;
	}
}
