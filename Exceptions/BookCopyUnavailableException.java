package Exceptions;

public class BookCopyUnavailableException extends LibraryBusinessException {
    public BookCopyUnavailableException(String copyId) {
        super("Bản sao " + copyId + " hiện không sẵn sàng để mượn.");
    }
}
