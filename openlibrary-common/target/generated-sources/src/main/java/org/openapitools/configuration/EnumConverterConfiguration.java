package org.openapitools.configuration;

import de.hda.stdalacro.openlibrary.generated.model.BookStatus;
import de.hda.stdalacro.openlibrary.generated.model.LoanStatus;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;

/**
 * This class provides Spring Converter beans for the enum models in the OpenAPI specification.
 *
 * By default, Spring only converts primitive types to enums using Enum::valueOf, which can prevent
 * correct conversion if the OpenAPI specification is using an `enumPropertyNaming` other than
 * `original` or the specification has an integer enum.
 */
@Configuration(value = "org.openapitools.configuration.enumConverterConfiguration")
public class EnumConverterConfiguration {

    @Bean(name = "org.openapitools.configuration.EnumConverterConfiguration.bookStatusConverter")
    Converter<String, BookStatus> bookStatusConverter() {
        return new Converter<String, BookStatus>() {
            @Override
            public BookStatus convert(String source) {
                return BookStatus.fromValue(source);
            }
        };
    }
    @Bean(name = "org.openapitools.configuration.EnumConverterConfiguration.loanStatusConverter")
    Converter<String, LoanStatus> loanStatusConverter() {
        return new Converter<String, LoanStatus>() {
            @Override
            public LoanStatus convert(String source) {
                return LoanStatus.fromValue(source);
            }
        };
    }

}
