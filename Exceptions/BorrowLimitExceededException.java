package Exceptions;

public class BorrowLimitExceededException extends LibraryBusinessException {
    public BorrowLimitExceededException(int limit) {
        super("Độc giả đã đạt giới hạn " + limit + " cuốn đang mượn.");
    }
}
