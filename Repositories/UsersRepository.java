package Repositories;

import Model.Role;
import Model.User;
import Infrastructure.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UsersRepository {
    private static final String COLUMNS = "[userId], [roleId], [username], [email], [passwordHash], "
            + "[fullName], [phone], [dateOfBirth], [active], [createdAt], [updatedAt]";

    public List<User> findAll() throws SQLException {
        return query("SELECT " + COLUMNS + " FROM [Users]");
    }

    public Optional<User> findById(String userId) throws SQLException {
        return first(query("SELECT " + COLUMNS + " FROM [Users] WHERE [userId] = ?", userId));
    }

    public Optional<User> findByUsername(String username) throws SQLException {
        return first(query("SELECT " + COLUMNS + " FROM [Users] WHERE [username] = ?", username));
    }

    public Optional<User> findByEmail(String email) throws SQLException {
        return first(query("SELECT " + COLUMNS + " FROM [Users] WHERE [email] = ?", email));
    }

    public void insert(User user) throws SQLException {
        String sql = "INSERT INTO [Users] (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, user);
            statement.executeUpdate();
        }
    }

    public boolean update(User user) throws SQLException {
        String sql = "UPDATE [Users] SET [roleId] = ?, [username] = ?, [email] = ?, "
                + "[passwordHash] = ?, [fullName] = ?, [phone] = ?, [dateOfBirth] = ?, "
                + "[active] = ?, [createdAt] = ?, [updatedAt] = ? WHERE [userId] = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bindUpdate(statement, user);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteById(String userId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM [Users] WHERE [userId] = ?")) {
            statement.setString(1, userId);
            return statement.executeUpdate() > 0;
        }
    }

    private static List<User> query(String sql, String... parameters) throws SQLException {
        List<User> users = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) {
                statement.setString(i + 1, parameters[i]);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    users.add(mapRow(resultSet));
                }
            }
        }
        return users;
    }

    private static Optional<User> first(List<User> users) {
        return users.isEmpty() ? Optional.empty() : Optional.of(users.get(0));
    }

    private static User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getString("userId"));
        String roleId = rs.getString("roleId");
        if (roleId != null) {
            Role role = new Role();
            role.setRoleId(roleId);
            user.setRole(role);
        }
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("passwordHash"));
        user.setFullName(rs.getString("fullName"));
        user.setPhone(rs.getString("phone"));
        java.sql.Date dateOfBirth = rs.getDate("dateOfBirth");
        user.setDateOfBirth(dateOfBirth == null ? null : dateOfBirth.toLocalDate());
        user.setActive(rs.getBoolean("active"));
        Timestamp createdAt = rs.getTimestamp("createdAt");
        user.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        Timestamp updatedAt = rs.getTimestamp("updatedAt");
        user.setUpdatedAt(updatedAt == null ? null : updatedAt.toLocalDateTime());
        return user;
    }

    private static void bind(PreparedStatement statement, User user) throws SQLException {
        statement.setString(1, user.getUserId());
        statement.setString(2, roleId(user));
        statement.setString(3, user.getUsername());
        statement.setString(4, user.getEmail());
        statement.setString(5, user.getPasswordHash());
        statement.setString(6, user.getFullName());
        statement.setString(7, user.getPhone());
        statement.setObject(8, user.getDateOfBirth());
        statement.setBoolean(9, user.isActive());
        statement.setObject(10, user.getCreatedAt());
        statement.setObject(11, user.getUpdatedAt());
    }

    private static void bindUpdate(PreparedStatement statement, User user) throws SQLException {
        statement.setString(1, roleId(user));
        statement.setString(2, user.getUsername());
        statement.setString(3, user.getEmail());
        statement.setString(4, user.getPasswordHash());
        statement.setString(5, user.getFullName());
        statement.setString(6, user.getPhone());
        statement.setObject(7, user.getDateOfBirth());
        statement.setBoolean(8, user.isActive());
        statement.setObject(9, user.getCreatedAt());
        statement.setObject(10, user.getUpdatedAt());
        statement.setString(11, user.getUserId());
    }

    private static String roleId(User user) {
        return user.getRole() == null ? null : user.getRole().getRoleId();
    }
}
