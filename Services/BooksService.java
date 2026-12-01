package Services;

import Model.Book;
import Repositories.BooksRepository;
import Exceptions.BookNotFoundException;
import Dto.BookResponse;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class BooksService {
    private final BooksRepository repository;

    public BooksService() {
        this(new BooksRepository());
    }

    public BooksService(BooksRepository repository) {
        this.repository = repository;
    }

    public List<Book> findAll() throws SQLException {
        return repository.findAll();
    }

    public Optional<Book> findById(String bookId) throws SQLException {
        ServiceValidator.requireText(bookId, "bookId");
        return repository.findById(bookId);
    }

    public BookResponse findByIdRequired(String bookId) throws SQLException {
        Book book = findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));
        return BookResponse.from(book);
    }

    public Optional<Book> findByIsbn(String isbn) throws SQLException {
        ServiceValidator.requireText(isbn, "isbn");
        return repository.findByIsbn(isbn);
    }

    public List<Book> searchByTitle(String title) throws SQLException {
        ServiceValidator.requireText(title, "title");
        return repository.searchByTitle("%" + title.trim() + "%");
    }

    public void create(Book book) throws SQLException {
        validate(book);
        repository.insert(book);
    }

    public boolean update(Book book) throws SQLException {
        validate(book);
        return repository.update(book);
    }

    public boolean deleteById(String bookId) throws SQLException {
        ServiceValidator.requireText(bookId, "bookId");
        return repository.deleteById(bookId);
    }

    private static void validate(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("book must not be null.");
        }
        ServiceValidator.requireText(book.getBookId(), "bookId");
        ServiceValidator.requireText(book.getTitle(), "title");
        ServiceValidator.requireNonNegative(book.getPublicationYear(), "publicationYear");
    }

    public static void main(String[] args) {
        BooksService booksService = new BooksService();
        try {
            booksService.deleteById("B001");
        } catch (SQLException e) {
            e.printStackTrace();

        }
    }
}
