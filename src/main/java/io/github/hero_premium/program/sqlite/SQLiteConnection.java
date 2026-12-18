package io.github.hero_premium.program.sqlite;

import io.github.hero_premium.program.sqlite.schemes.TableScheme;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;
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
        String command = getInsertCommand(tableName, getColumnNames(values.keySet()));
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

    synchronized int deleteRow(String tableName, String columnName, Object key) {
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM %s WHERE %s = ? ".formatted(tableName, columnName))) {
            statement.setObject(1, key);
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    synchronized int updateInRow(String tableName, @NotNull Map<TableScheme.Column, Object> toUpdate, String name, Object key) {
        List<TableScheme.Column> columns = List.copyOf(toUpdate.keySet()); // copied to a list to preserve order
        try (PreparedStatement statement = connection.prepareStatement(getUpdateCommand(tableName, getColumnNames(columns), name))) {
            // starts at one because that's how sql work
            int index = 1;
            for (TableScheme.Column column : columns) {
                // to get the item associated with that column, also to preserve order.
                statement.setObject(index++, toUpdate.get(column));
            }
            // sets the column condition here, reuse index because index is the last '?' there
            statement.setObject(index, key);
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

    private static @NonNull @Unmodifiable List<String> getColumnNames(@NotNull Collection<TableScheme.Column> values) {
        return values.stream()
                .map(TableScheme.Column::name)
                .toList();
    }

    private static @NotNull String getInsertCommand(@NotNull String tableName, @NonNull List<String> columns) {
        StringJoiner columnsNamesJoiner = new StringJoiner(", ", "(", ")");
        StringJoiner valuesJoiner = new StringJoiner(", ", "(", ")");
        for (String column : columns) {
            columnsNamesJoiner.add(column);
            valuesJoiner.add("?");
        }
        return "INSERT INTO %s %s VALUES %s".formatted(tableName, columnsNamesJoiner, valuesJoiner);
    }

    private static @NonNull String getUpdateCommand(String tableName, @NotNull List<String> columnsNames, String name) {
        StringJoiner columnsNamesJoiner = new StringJoiner(", ", "(", ")");
        StringJoiner valuesJoiner = new StringJoiner(", ", "(", ")");
        for (String columnName : columnsNames) {
            columnsNamesJoiner.add(columnName);
            valuesJoiner.add("?");
        }
        return "UPDATE %s SET %s = %s WHERE %s = ? ".formatted(tableName, columnsNamesJoiner, valuesJoiner, name);
    }
}
