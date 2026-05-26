package ai.hanka.routing.exception;

/**
 * Thrown when a land route between two countries cannot be computed —
 * either because one of the codes is unknown or the origin and destination
 * are not connected by land (e.g. islands).
 */
public class NoRouteFoundException extends RuntimeException {

    public NoRouteFoundException(String message) {
        super(message);
    }
}
