package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.exception;

public class CourseAlreadyEnrolledException extends RuntimeException {
    public CourseAlreadyEnrolledException(String message) {
        super(message);
    }

    public CourseAlreadyEnrolledException(String message, Throwable cause) {
        super(message, cause);
    }
}
