package fr.avenirsesr.portfolio.security.shared.infrastructure.configuration;

import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EntityScan(
    basePackages = {"fr.avenirsesr.portfolio.security", "fr.avenirsesr.portfolio.common.statistic"})
@EnableJpaRepositories(
    basePackages = {"fr.avenirsesr.portfolio.security", "fr.avenirsesr.portfolio.common.statistic"})
public class JpaConfig {}
