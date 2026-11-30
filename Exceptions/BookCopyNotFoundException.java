package Exceptions;

public class BookCopyNotFoundException extends LibraryBusinessException {
    public BookCopyNotFoundException(String copyId) {
        super("Không tìm thấy bản sao có id = " + copyId);
    }
}
