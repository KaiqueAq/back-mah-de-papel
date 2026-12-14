package senai.mah.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.Map;
import java.util.TreeMap;

@RestControllerAdvice
public class GlobalExceptionHandler {
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<Map<String, Object>> naoEncontrado(ResourceNotFoundException ex) {
		return erro(HttpStatus.NOT_FOUND, ex.getMessage());
	}
	@ExceptionHandler(InvalidCredentialsException.class)
	public ResponseEntity<Map<String, Object>> credenciaisInvalidas(InvalidCredentialsException ex) {
		return erro(HttpStatus.UNAUTHORIZED, ex.getMessage());
	}
	@ExceptionHandler({UnavailableDateException.class, DuplicateProductException.class})
	public ResponseEntity<Map<String, Object>> conflitoRegra(BusinessRuleException ex) {
		return erro(HttpStatus.CONFLICT, ex.getMessage());
	}
	@ExceptionHandler(BusinessRuleException.class)
	public ResponseEntity<Map<String, Object>> regraNegocio(BusinessRuleException ex) {
		return erro(HttpStatus.BAD_REQUEST, ex.getMessage());
	}
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> validacao(MethodArgumentNotValidException ex) {
		Map<String, String> campos = new TreeMap<>();
		for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) campos.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
		return ResponseEntity.badRequest().body(Map.of("status", 400, "erro", "Dados inválidos", "campos", campos));
	}
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<Map<String, Object>> corpoInvalido(HttpMessageNotReadableException ex) {
		return erro(HttpStatus.BAD_REQUEST, "Corpo da requisição inválido");
	}
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<Map<String, Object>> conflitoBanco(DataIntegrityViolationException ex) {
		return erro(HttpStatus.CONFLICT, "A operação conflita com dados existentes");
	}
	private ResponseEntity<Map<String, Object>> erro(HttpStatus status, String mensagem) {
		return ResponseEntity.status(status).body(Map.of("status", status.value(), "erro", mensagem));
	}
}
