package Services;

import Model.Reader;
import Repositories.ReaderRepository;
import Exceptions.ReaderNotFoundException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ReadersService {
    private final ReaderRepository repository;

    public ReadersService() {
        this(new ReaderRepository());
    }

    public ReadersService(ReaderRepository repository) {
        this.repository = repository;
    }

    public List<Reader> findAll() throws SQLException {
        return repository.findAll();
    }

    public Optional<Reader> findById(String readerId) throws SQLException {
        ServiceValidator.requireText(readerId, "readerId");
        return repository.findById(readerId);
    }

    public Reader findByIdRequired(String readerId) throws SQLException {
        return findById(readerId)
                .orElseThrow(() -> new ReaderNotFoundException(readerId));
    }

    public Optional<Reader> findByUserId(String userId) throws SQLException {
        ServiceValidator.requireText(userId, "userId");
        return repository.findByUserId(userId);
    }

    public void create(Reader reader) throws SQLException {
        validate(reader);
        if (reader.getRegisteredAt() == null) {
            reader.setRegisteredAt(LocalDate.now());
        }
        repository.insert(reader);
    }

    public boolean update(Reader reader) throws SQLException {
        validate(reader);
        return repository.update(reader);
    }

    public boolean deleteById(String readerId) throws SQLException {
        ServiceValidator.requireText(readerId, "readerId");
        return repository.deleteById(readerId);
    }

    private static void validate(Reader reader) {
        if (reader == null) {
            throw new IllegalArgumentException("reader must not be null.");
        }
        ServiceValidator.requireText(reader.getReaderId(), "readerId");
        ServiceValidator.requireText(reader.getUserId(), "userId");
    }
}
