package co.com.bancolombia.jpa.helper;

import co.com.bancolombia.jpa.JPARepositoryAdapter;
import co.com.bancolombia.jpa.UserTransactionService;
import co.com.bancolombia.model.user.User;
import co.com.bancolombia.model.user.exception.EmailAlreadyRegisteredException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdapterOperationsTest {

    private final UserTransactionService transactions =
            mock(UserTransactionService.class);

    private final JPARepositoryAdapter adapter =
            new JPARepositoryAdapter(transactions);

    @Test
    void consultaSiElCorreoExiste() {
        String correo = "ana@ejemplo.com";

        when(transactions.existsByEmail(correo)).thenReturn(true);

        Boolean resultado = adapter.existsByEmail(correo).block();

        assertTrue(resultado);
        verify(transactions).existsByEmail(correo);
    }

    @Test
    void guardaElUsuario() {
        User usuario = User.builder()
                .nombres("Ana")
                .apellidos("Ruiz")
                .correoElectronico("ana@ejemplo.com")
                .build();

        User guardado = usuario.toBuilder()
                .id(1L)
                .build();

        when(transactions.save(usuario)).thenReturn(guardado);

        User resultado = adapter.save(usuario).block();

        assertSame(guardado, resultado);
        assertEquals(1L, resultado.getId());
        verify(transactions).save(usuario);
    }

    @Test
    void informaCuandoElCorreoEstaDuplicado() {
        User usuario = User.builder()
                .nombres("Ana")
                .apellidos("Ruiz")
                .correoElectronico("ana@ejemplo.com")
                .build();

        when(transactions.save(usuario))
                .thenThrow(new DataIntegrityViolationException("Correo duplicado"));

        when(transactions.existsByEmail("ana@ejemplo.com"))
                .thenReturn(true);

        assertThrows(
                EmailAlreadyRegisteredException.class,
                () -> adapter.save(usuario).block()
        );
    }
}