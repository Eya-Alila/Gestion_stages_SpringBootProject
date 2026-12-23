package spring.stages.exception;

/** Ressource introuvable (traduite en HTTP 404 par la couche web / REST). */
public class ResourceNotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public ResourceNotFoundException(String message) {
		super(message);
	}

	public ResourceNotFoundException(String ressource, Object id) {
		super(ressource + " introuvable (id = " + id + ")");
	}
}
