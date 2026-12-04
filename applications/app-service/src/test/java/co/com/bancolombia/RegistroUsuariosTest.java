package co.com.bancolombia;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"spring.datasource.url=jdbc:h2:mem:testregistros;DB_CLOSE_DELAY=-1"})
class RegistroUsuariosTest {
    @Value("${local.server.port}")
    int port;

    private WebTestClient client() {
        return WebTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }
    private String json(String email, String salario) {
        return """
                {"nombres":"Ana", "apellidos":"Ruiz", "fecha_nacimiento":"2000-01-01",
                 "direccion":"Medellín", "telefono":"3001234567", "correo_electronico":"%s", "salario_base":%s}
                """.formatted(email, salario);
    }
    @Test
    void registraYRechazaCorreoDuplicadoSinDistinguirMayusculas() {
        client().post().uri("/api/v1/usuarios").contentType(MediaType.APPLICATION_JSON)
                .bodyValue(json("ANA@ejemplo.com", "0")).exchange().expectStatus().isCreated()
                .expectBody().jsonPath("$.id").exists().jsonPath("$.correo_electronico").isEqualTo("ana@ejemplo.com");
        client().post().uri("/api/v1/usuarios").contentType(MediaType.APPLICATION_JSON)
                .bodyValue(json("ana@ejemplo.com", "100")).exchange().expectStatus().isEqualTo(409);
    }
    @Test
    void rechazaSalarioFueraDeRangoYCorreoInvalido() {
        client().post().uri("/api/v1/usuarios").contentType(MediaType.APPLICATION_JSON)
                .bodyValue(json("ana@example.com", "15000001")).exchange().expectStatus().isBadRequest();
        client().post().uri("/api/v1/usuarios").contentType(MediaType.APPLICATION_JSON)
                .bodyValue(json("invalido", "100")).exchange().expectStatus().isBadRequest();
    }
    @Test
    void rechazaCamposObligatoriosAusentes() {
        client().post().uri("/api/v1/usuarios").contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{}").exchange().expectStatus().isBadRequest();
    }
    @Test
    void conservaLaRutaDeEjemploDelProyectoBase() {
        client().get().uri("/api/usecase/path").exchange().expectStatus().isOk()
                .expectBody(String.class).isEqualTo("Value from use case v1");
    }
    @Test
    void mantieneLasCabecerasDeSeguridad() {
        client().post().uri("/api/v1/usuarios").contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{}").exchange().expectStatus().isBadRequest()
                .expectHeader().valueEquals("Content-Security-Policy", "default-src 'self'; frame-ancestors 'self'; form-action 'self'")
                .expectHeader().valueEquals("Strict-Transport-Security", "max-age=31536000; includeSubDomains; preload")
                .expectHeader().valueEquals("X-Content-Type-Options", "nosniff")
                .expectHeader().valueEquals("Cache-Control", "no-store")
                .expectHeader().valueEquals("Pragma", "no-cache")
                .expectHeader().valueEquals("Referrer-Policy", "strict-origin-when-cross-origin");
    }
    @Test
    void aceptaCorsParaElOrigenPermitido() {
        client().options().uri("/api/v1/usuarios")
                .header("Origin", "http://localhost:4200")
                .header("Access-Control-Request-Method", "POST")
                .exchange().expectStatus().isOk()
                .expectHeader().valueEquals("Access-Control-Allow-Origin", "http://localhost:4200");
    }
    @Test
    void rechazaCorsParaUnOrigenNoPermitido() {
        client().options().uri("/api/v1/usuarios")
                .header("Origin", "http://no-permitido.example")
                .header("Access-Control-Request-Method", "POST")
                .exchange().expectStatus().isForbidden();
    }

    @Test
    void rechazaSalarioNegativoYDatosMalformados() {
        client().post().uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(json("negativo@example.com", "-1"))
                .exchange()
                .expectStatus().isBadRequest();

        client().post().uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(json("texto@example.com", "\"abc\""))
                .exchange()
                .expectStatus().isBadRequest();

        client().post().uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                        json("fecha@example.com", "100")
                                .replace("2000-01-01", "fecha-invalida")
                )
                .exchange()
                .expectStatus().isBadRequest();

        client().post().uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{")
                .exchange()
                .expectStatus().isBadRequest();
    }
}
