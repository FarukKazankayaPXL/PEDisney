package be.pxl.pedisney_api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Configuration class for beans that Spring cannot create by itself with an annotation such as {@code @Service}.
 * Each {@code @Bean} method creates one object that Spring manages and can inject anywhere.
 */
@Configuration
public class AppConfig {

    /**
     * Creates the {@link RestTemplate} the {@code DisneyApiClient} uses to call the external Disney API.
     * Available as a bean, so Spring can inject it into the {@code DisneyApiClient}.
     *
     * @return a new RestTemplate
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
