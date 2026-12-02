package cl.levelup.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class AppConfig {

    /** Reloj único de la aplicación (zona de Chile); los tests lo reemplazan por uno fijo. */
    @Bean
    public Clock clock() {
        return Clock.system(ZoneId.of("America/Santiago"));
    }
}
