package Services;

import Model.User;
import Repositories.UsersRepository;
import Dto.UserResponse;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UsersService {
    private final UsersRepository repository;

    public UsersService() {
        this(new UsersRepository());
    }

    public UsersService(UsersRepository repository) {
        this.repository = repository;
    }

    public List<User> findAll() throws SQLException {
        return repository.findAll();
    }

    public Optional<User> findById(String userId) throws SQLException {
        ServiceValidator.requireText(userId, "userId");
        return repository.findById(userId);
    }

    public UserResponse findByIdRequired(String userId) throws SQLException {
        User user = findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng id = " + userId));
        return UserResponse.from(user);
    }

    public Optional<User> findByUsername(String username) throws SQLException {
        ServiceValidator.requireText(username, "username");
        return repository.findByUsername(username);
    }

    public Optional<User> findByEmail(String email) throws SQLException {
        ServiceValidator.requireEmail(email, "email");
        return repository.findByEmail(email);
    }

    public void create(User user) throws SQLException {
        validate(user);
        repository.insert(user);
    }

    public boolean update(User user) throws SQLException {
        validate(user);
        return repository.update(user);
    }

    public boolean deleteById(String userId) throws SQLException {
        ServiceValidator.requireText(userId, "userId");
        return repository.deleteById(userId);
    }

    private static void validate(User user) {
        if (user == null) {
            throw new IllegalArgumentException("user must not be null.");
        }
        ServiceValidator.requireText(user.getUserId(), "userId");
        ServiceValidator.requireText(user.getUsername(), "username");
        ServiceValidator.requireEmail(user.getEmail(), "email");
        ServiceValidator.requireText(user.getPasswordHash(), "passwordHash");
        ServiceValidator.requireText(user.getFullName(), "fullName");
    }
}
