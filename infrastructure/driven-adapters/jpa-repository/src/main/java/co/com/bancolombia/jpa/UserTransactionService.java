package co.com.bancolombia.jpa;

import co.com.bancolombia.model.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserTransactionService {
    private final JPARepository repository;

    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return repository.existsByCorreoElectronico(email);
    }

    @Transactional
    public User save(User user) {
        UserEntity entity = UserEntity.builder()
                .nombres(user.getNombres()).apellidos(user.getApellidos())
                .fechaNacimiento(user.getFechaNacimiento()).direccion(user.getDireccion())
                .telefono(user.getTelefono()).correoElectronico(user.getCorreoElectronico())
                .salarioBase(user.getSalarioBase()).build();
        UserEntity saved = repository.saveAndFlush(entity);
        return user.toBuilder().id(saved.getId()).build();
    }
}
