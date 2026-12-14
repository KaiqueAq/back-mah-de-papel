package senai.mah.exception;

public class InvalidCredentialsException extends RuntimeException {
	public InvalidCredentialsException() { super("Usuário ou senha inválidos"); }
}
