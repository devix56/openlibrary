package de.hda.stdalacro.openlibrary.common.rest;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
@Getter
public class RestConfig {

    @Value("${USER_SERVICE_URL:http://localhost:8081}")
    private String userServiceUrl;

    @Value("${LOAN_SERVICE_URL:http://localhost:8082}")
    private String loanServiceUrl;

    @Value("${BOOK_SERVICE_URL:http://localhost:8083}")
    private String bookServiceUrl;

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
