package de.hda.stdalacro.openlibrary.core;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

@SpringBootApplication(exclude = {
        DataSourceAutoConfiguration.class
})
public class OpenLibraryApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpenLibraryApplication.class, args);
    }

}
