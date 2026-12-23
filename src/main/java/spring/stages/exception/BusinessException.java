package spring.stages.exception;

/**
 * Violation d'une règle métier (doublon, état incompatible, dates incohérentes...).
 * Traduite en HTTP 409 par l'API REST et en message d'erreur dans l'interface web.
 */
public class BusinessException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public BusinessException(String message) {
		super(message);
	}
}
