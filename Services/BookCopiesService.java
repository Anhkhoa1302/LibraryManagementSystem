package Services;

import Model.BookCopy;
import Repositories.BookCopiesRepository;
import Exceptions.BookCopyNotFoundException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class BookCopiesService {
    private final BookCopiesRepository repository;

    public BookCopiesService() {
        this(new BookCopiesRepository());
    }

    public BookCopiesService(BookCopiesRepository repository) {
        this.repository = repository;
    }

    public List<BookCopy> findAll() throws SQLException {
        return repository.findAll();
    }

    public Optional<BookCopy> findById(String copyId) throws SQLException {
        ServiceValidator.requireText(copyId, "copyId");
        return repository.findById(copyId);
    }

    public BookCopy findByIdRequired(String copyId) throws SQLException {
        return findById(copyId)
                .orElseThrow(() -> new BookCopyNotFoundException(copyId));
    }

    public List<BookCopy> findByBookId(String bookId) throws SQLException {
        ServiceValidator.requireText(bookId, "bookId");
        return repository.findByBookId(bookId);
    }

    public Optional<BookCopy> findByBarcode(String barcode) throws SQLException {
        ServiceValidator.requireText(barcode, "barcode");
        return repository.findByBarcode(barcode);
    }

    public void create(BookCopy copy) throws SQLException {
        validate(copy);
        repository.insert(copy);
    }

    public boolean update(BookCopy copy) throws SQLException {
        validate(copy);
        return repository.update(copy);
    }

    public boolean deleteById(String copyId) throws SQLException {
        ServiceValidator.requireText(copyId, "copyId");
        return repository.deleteById(copyId);
    }

    private static void validate(BookCopy copy) {
        if (copy == null) {
            throw new IllegalArgumentException("copy must not be null.");
        }
        ServiceValidator.requireText(copy.getCopyId(), "copyId");
        ServiceValidator.requireText(copy.getBookId(), "bookId");
        ServiceValidator.requireText(copy.getStatus(), "status");
    }
    public static void main(String[] args) {
        BookCopiesService service = new BookCopiesService();
        try {
            List<BookCopy> copies = service.findAll();
            for (BookCopy copy : copies) {
                System.out.println(copy);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        try {
            List<BookCopy> copies = service.findByBookId("B001");
            for (BookCopy copy : copies) {
                System.out.println(copy);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        

    }
}
