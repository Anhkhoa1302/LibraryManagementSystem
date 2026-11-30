package Exceptions;

public class BookNotFoundException extends LibraryBusinessException {
    public BookNotFoundException(String bookId) {
        super("Không tìm thấy sách có id = " + bookId);
    }
}
