package co.com.bancolombia.jpa;

import co.com.bancolombia.model.user.User;
import co.com.bancolombia.model.user.exception.EmailAlreadyRegisteredException;
import co.com.bancolombia.model.user.gateways.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Repository
@RequiredArgsConstructor
public class JPARepositoryAdapter implements UserRepository {
    private final UserTransactionService transactions;

    @Override
    public Mono<Boolean> existsByEmail(String email) {
        return Mono.fromCallable(() -> transactions.existsByEmail(email))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<User> save(User user) {
        return Mono.fromCallable(() -> transactions.save(user))
                .subscribeOn(Schedulers.boundedElastic())
                .onErrorResume(DataIntegrityViolationException.class, error ->
                        existsByEmail(user.getCorreoElectronico()).flatMap(exists -> exists
                                ? Mono.error(new EmailAlreadyRegisteredException()) : Mono.error(error)));
    }
}
