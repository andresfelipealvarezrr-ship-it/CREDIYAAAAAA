package co.com.bancolombia.api;

import co.com.bancolombia.usecase.user.UserUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
public class ApiRest {
    private static final Logger log = LoggerFactory.getLogger(ApiRest.class);
    private final UserUseCase useCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<UserResponse> registrar(@Valid @RequestBody UserRequest request) {
        log.info("Solicitud de registro de usuario recibida");
        return useCase.registrar(request.toDomain())
                .map(UserResponse::fromDomain)
                .doOnSuccess(result -> log.info("Usuario registrado correctamente"))
                .doOnError(error -> log.warn("No se pudo registrar el usuario: {}", error.getClass().getSimpleName()));
    }
}
