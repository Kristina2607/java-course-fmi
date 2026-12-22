package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.exception;

public class CourseNotEnlistedException extends RuntimeException {
    public CourseNotEnlistedException(String message) {
        super(message);
    }

    public CourseNotEnlistedException(String message, Throwable cause) {
        super(message, cause);
    }
}
