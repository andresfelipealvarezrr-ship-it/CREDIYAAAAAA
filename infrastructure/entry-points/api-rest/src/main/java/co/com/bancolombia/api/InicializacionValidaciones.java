package co.com.bancolombia.api;

import jakarta.validation.Validator;
import java.math.BigDecimal;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InicializacionValidaciones {

    @Bean
    ApplicationRunner prepararValidador(Validator validator) {
        return args -> {
            UserRequest ejemplo = new UserRequest(
                    "Inicial",
                    "Prueba",
                    null,
                    null,
                    null,
                    "prueba@example.com",
                    BigDecimal.ZERO
            );

            validator.validate(ejemplo);
        };
    }
}
