package co.com.bancolombia.usecase.user;

import co.com.bancolombia.model.user.User;
import co.com.bancolombia.model.user.exception.EmailAlreadyRegisteredException;
import co.com.bancolombia.model.user.gateways.UserRepository;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class UserUseCase {
    private final UserRepository repository;

    public Mono<User> registrar(User user) {
        String email = user.getCorreoElectronico().trim().toLowerCase(Locale.ROOT);
        User normalized = user.toBuilder().id(null).nombres(user.getNombres().trim())
                .apellidos(user.getApellidos().trim()).correoElectronico(email).build();
        return repository.existsByEmail(email)
                .flatMap(exists -> exists ? Mono.error(new EmailAlreadyRegisteredException())
                        : repository.save(normalized));
    }
}
