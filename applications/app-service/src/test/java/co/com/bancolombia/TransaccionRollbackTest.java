package co.com.bancolombia;

import co.com.bancolombia.jpa.JPARepository;
import co.com.bancolombia.jpa.UserTransactionService;
import co.com.bancolombia.model.user.User;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:testregistros;DB_CLOSE_DELAY=-1"
        }
)
class TransaccionRollbackTest {

    @Autowired
    private UserTransactionService userTransactionService;

    @Autowired
    private JPARepository repository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    void revierteElRegistroSiLaTransaccionFalla() {
        String correo = "rollback-prueba@example.com";

        User usuario = User.builder()
                .nombres("Prueba")
                .apellidos("Rollback")
                .correoElectronico(correo)
                .salarioBase(BigDecimal.valueOf(1000000))
                .build();

        assertFalse(repository.existsByCorreoElectronico(correo));

        TransactionTemplate transaction =
                new TransactionTemplate(transactionManager);

        assertThrows(IllegalStateException.class, () ->
                transaction.executeWithoutResult(status -> {
                    userTransactionService.save(usuario);

                    // Se provoca un fallo para comprobar el rollback.
                    throw new IllegalStateException("Fallo de prueba");
                })
        );

        assertFalse(repository.existsByCorreoElectronico(correo));
    }
}
