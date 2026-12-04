package co.com.bancolombia.api;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Ruta de ejemplo que ya venía en el proyecto base del profesor. */
@RestController
public class ExampleApiRest {
    @GetMapping(value = "/api/usecase/path", produces = MediaType.APPLICATION_JSON_VALUE)
    public String commandName() {
        return "Value from use case v1";
    }
}
