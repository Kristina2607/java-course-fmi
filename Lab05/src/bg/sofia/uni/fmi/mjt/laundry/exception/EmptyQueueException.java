package bg.sofia.uni.fmi.mjt.laundry.exception;

public class EmptyQueueException extends RuntimeException {
    public EmptyQueueException(String message, Throwable cause) {
        super(message, cause);
    }

    public EmptyQueueException(String message) {
        super(message);  
    }
}
