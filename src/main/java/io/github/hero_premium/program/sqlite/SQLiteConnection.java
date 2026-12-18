package io.github.hero_premium.program.sqlite;

import io.github.hero_premium.program.sqlite.schemes.TableScheme;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.UnmodifiableView;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.*;

class SQLiteConnection {

    private static final Logger LOGGER = LoggerFactory.getLogger(SQLiteConnection.class);
    private final Connection connection;
    final String url;

    SQLiteConnection(String url) {
        this.url = Objects.requireNonNull(url, "url cannot be null");
        try {
            connection = DriverManager.getConnection(url);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    synchronized void createTable(@NotNull TableScheme tableScheme) {
        try (Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE IF NOT EXISTS " + tableScheme);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    synchronized void close() throws SQLException {
        connection.close();
    }

    synchronized void save(@NotNull String tableName, @NotNull Map<TableScheme.Column, Object> values) {
        String command = getCommand(tableName, getColumnNames(values));
        LOGGER.debug(command);
        try (PreparedStatement ps = connection.prepareStatement(command)) {
            int i = 1;
            for (Object toAdd : values.values()) {
                ps.setObject(i++, toAdd);
                LOGGER.debug("added {}", toAdd);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    synchronized <T> List<T> loadColumn(String tableName, String columnName, Class<T> columnType) {
        try (PreparedStatement statement = connection.prepareStatement("SELECT %s FROM %s".formatted(columnName, tableName))) {
            return getResults(columnType, statement.executeQuery());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    synchronized void dropTable(String tableName) {
        try (Statement statement = connection.createStatement()) {
            statement.execute("DROP TABLE IF EXISTS " + tableName);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    synchronized <T> int deleteRow(String tableName, String columnName, T key) {
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM %s WHERE %s = ? ".formatted(tableName, columnName))) {
            statement.setObject(1, key);
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static <T> @UnmodifiableView @NotNull List<T> getResults(Class<T> columnType, @NonNull ResultSet resultSet) throws SQLException {
        List<T> list = new ArrayList<>();
        while (resultSet.next()) list.add(resultSet.getObject(1, columnType));
        return Collections.unmodifiableList(list);
    }

    private static String @NotNull [] getColumnNames(@NotNull Map<TableScheme.Column, Object> values) {
        return values.keySet().stream()
                .map(TableScheme.Column::name)
                .toList()
                .toArray(new String[0]);
    }

    private static @NotNull String getCommand(@NotNull String tableName, String @NotNull [] columns) {
        StringJoiner columnsNamesJoiner = new StringJoiner(", ", "(", ")");
        StringJoiner valuesJoiner = new StringJoiner(", ", "(", ")");
        for (String column : columns) {
            columnsNamesJoiner.add(column);
            valuesJoiner.add("?");
        }
        return "INSERT INTO %s %s VALUES %s".formatted(tableName, columnsNamesJoiner, valuesJoiner);
    }
}
