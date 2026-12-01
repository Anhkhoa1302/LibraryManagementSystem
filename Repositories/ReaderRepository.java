package Repositories;

import Model.Reader;
import Infrastructure.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReaderRepository {
    private static final String COLUMNS =
            "[readerId], [userId], [registeredAt], [borrowingBlocked]";

    public List<Reader> findAll() throws SQLException {
        return query("SELECT " + COLUMNS + " FROM [Readers]");
    }

    public Optional<Reader> findById(String readerId) throws SQLException {
        return first(query("SELECT " + COLUMNS + " FROM [Readers] WHERE [readerId] = ?", readerId));
    }

    public Optional<Reader> findByUserId(String userId) throws SQLException {
        return first(query("SELECT " + COLUMNS + " FROM [Readers] WHERE [userId] = ?", userId));
    }

    public void insert(Reader reader) throws SQLException {
        String sql = "INSERT INTO [Readers] (" + COLUMNS + ") VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, reader);
            statement.executeUpdate();
        }
    }

    public boolean update(Reader reader) throws SQLException {
        String sql = "UPDATE [Readers] SET [userId] = ?, [registeredAt] = ?, "
                + "[borrowingBlocked] = ? WHERE [readerId] = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, reader.getUserId());
            statement.setObject(2, reader.getRegisteredAt());
            statement.setBoolean(3, reader.isBorrowingBlocked());
            statement.setString(4, reader.getReaderId());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteById(String readerId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM [Readers] WHERE [readerId] = ?")) {
            statement.setString(1, readerId);
            return statement.executeUpdate() > 0;
        }
    }

    private static List<Reader> query(String sql, String... parameters) throws SQLException {
        List<Reader> readers = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) {
                statement.setString(i + 1, parameters[i]);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    readers.add(mapRow(resultSet));
                }
            }
        }
        return readers;
    }

    private static Optional<Reader> first(List<Reader> readers) {
        return readers.isEmpty() ? Optional.empty() : Optional.of(readers.get(0));
    }

    private static Reader mapRow(ResultSet rs) throws SQLException {
        Reader reader = new Reader();
        reader.setReaderId(rs.getString("readerId"));
        reader.setUserId(rs.getString("userId"));
        java.sql.Date registeredAt = rs.getDate("registeredAt");
        reader.setRegisteredAt(registeredAt == null ? null : registeredAt.toLocalDate());
        reader.setBorrowingBlocked(rs.getBoolean("borrowingBlocked"));
        return reader;
    }

    private static void bind(PreparedStatement statement, Reader reader) throws SQLException {
        statement.setString(1, reader.getReaderId());
        statement.setString(2, reader.getUserId());
        statement.setObject(3, reader.getRegisteredAt());
        statement.setBoolean(4, reader.isBorrowingBlocked());
    }
}
