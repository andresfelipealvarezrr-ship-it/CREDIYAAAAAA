package co.com.bancolombia.model.user.exception;

public class EmailAlreadyRegisteredException extends RuntimeException {
    public EmailAlreadyRegisteredException() {
        super("El correo electrónico ya está registrado");
    }
}
