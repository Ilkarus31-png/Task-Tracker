package Task_Tracker.src.exceptions;

public class ManagerSaveException extends RuntimeException{
    public ManagerSaveException (String message, Throwable cause) {
        super(message, cause);
    }
}
