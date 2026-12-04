# CrediYA — Registro de usuarios

Microservicio desarrollado con Java y Spring Boot para registrar usuarios,
siguiendo una estructura de arquitectura hexagonal.

## Tecnologías

- Java 25 y Gradle.
- Spring WebFlux para recibir solicitudes HTTP.
- Spring Data JPA y H2 para persistencia.
- Lombok y JUnit.

JPA realiza operaciones bloqueantes. El adaptador usa `boundedElastic` para
ejecutarlas fuera de los hilos de atención de WebFlux.

## Estructura

- `domain/model`: modelo de usuario y contrato del repositorio.
- `domain/usecase`: lógica del registro.
- `infrastructure/entry-points/api-rest`: endpoint, validaciones y errores.
- `infrastructure/driven-adapters/jpa-repository`: entidad y persistencia JPA.
- `applications/app-service`: configuración y arranque.

## Ejecución

Desde la raíz del proyecto:

```bash
chmod +x gradlew
./gradlew test
./gradlew :app-service:bootRun
```

La aplicación inicia en el puerto 8080. H2 guarda los datos en un archivo local
dentro de `data/`; esa carpeta no se incluye en el repositorio.

## Registrar un usuario

Enviar una petición `POST` a:

```text
http://localhost:8080/api/v1/usuarios
```

Ejemplo de cuerpo:

```json
{
  "nombres": "Ana",
  "apellidos": "Perez",
  "fecha_nacimiento": "2000-01-01",
  "direccion": "Medellin",
  "telefono": "3001234567",
  "correo_electronico": "ana@example.com",
  "salario_base": 1500000
}
```

Nombres, apellidos, correo y salario son obligatorios. El correo debe ser
válido y no estar registrado. El salario debe estar entre 0 y 15000000,
incluyendo ambos valores.

- `201 Created`: usuario registrado.
- `400 Bad Request`: datos inválidos.
- `409 Conflict`: correo ya registrado.

## Pruebas y manejo de errores

Las pruebas incluyen registros válidos, correo duplicado, campos obligatorios,
salarios fuera de rango y datos con formato incorrecto.

También se comprueba el rollback mediante una transacción de prueba: se guarda
un usuario, se provoca un fallo y se verifica que el registro no permanezca.

La API responde con mensajes controlados y registra eventos de validación,
correo duplicado y errores inesperados.
