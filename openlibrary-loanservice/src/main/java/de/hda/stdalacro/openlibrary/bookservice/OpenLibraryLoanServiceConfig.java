package de.hda.stdalacro.openlibrary.bookservice;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories
@ComponentScan(basePackages = "de.hda.stdalacro.openlibrary")
public class OpenLibraryLoanServiceConfig {
}
