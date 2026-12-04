package co.com.bancolombia.usecase.user;

import co.com.bancolombia.model.user.User;
import co.com.bancolombia.model.user.exception.EmailAlreadyRegisteredException;
import co.com.bancolombia.model.user.gateways.UserRepository;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class UserUseCaseTest {
    @Test
    void normalizaElCorreoAntesDeGuardar() {
        UserRepository repository = new UserRepository() {
            public Mono<Boolean> existsByEmail(String email) { return Mono.just(false); }
            public Mono<User> save(User user) { return Mono.just(user); }
        };
        User user = User.builder().nombres(" Ana ").apellidos(" Ruiz ").correoElectronico(" ANA@EJEMPLO.COM ").build();
        StepVerifier.create(new UserUseCase(repository).registrar(user))
                .expectNextMatches(saved -> saved.getCorreoElectronico().equals("ana@ejemplo.com")
                        && saved.getNombres().equals("Ana"))
                .verifyComplete();
    }
    @Test
    void rechazaUnCorreoRegistrado() {
        UserRepository repository = new UserRepository() {
            public Mono<Boolean> existsByEmail(String email) { return Mono.just(true); }
            public Mono<User> save(User user) { return Mono.error(new AssertionError("No debe guardar")); }
        };
        User user = User.builder().nombres("Ana").apellidos("Ruiz").correoElectronico("ana@ejemplo.com").build();
        StepVerifier.create(new UserUseCase(repository).registrar(user))
                .expectError(EmailAlreadyRegisteredException.class).verify();
    }
}
