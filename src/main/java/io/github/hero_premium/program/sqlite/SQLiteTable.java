package io.github.hero_premium.program.sqlite;

import io.github.hero_premium.program.sqlite.schemes.TableScheme;
import io.github.hero_premium.program.sqlite.schemes.TableScheme.Column;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import static io.github.hero_premium.program.sqlite.Constants.DEFAULT_URL;

public class SQLiteTable {

    private static final Logger LOGGER = LoggerFactory.getLogger(SQLiteTable.class);

    @NotNull
    private final String url;
    @NotNull
    public final TableScheme tableScheme;

    public SQLiteTable(@NotNull TableScheme tableScheme) {
        this(tableScheme, DEFAULT_URL);
    }

    /**
     * creates a new sql table, which opens a connection to the provided url,
     * unless that connection was opened previously
     * <p>
     * a sql table allows for simple sql operations, such as saving a row or dropping a table
     *
     * @param tableScheme the table scheme. see {@link TableScheme#tableBuilder()}
     * @param url         the url to connect to, this class currently only supports SQLite
     *                    a url maybe to a database on disk or in memory. use the links in {@link Constants}
     */
    public SQLiteTable(@NotNull TableScheme tableScheme, @NotNull String url) {
        this.url = Objects.requireNonNull(url, "url must not be null");
        this.tableScheme = Objects.requireNonNull(tableScheme, "tableScheme must not be null");
        ConnectionsPool.openConnection(url);
        createTable(tableScheme);
    }


    private void createTable(@NotNull TableScheme tableScheme) {
        ConnectionsPool.get(url).ifPresentOrElse(
                connection -> connection.createTable(tableScheme),
                () -> LOGGER.error("this connection is closed, cannot create table")
        );
    }

    /**
     * saves to the database, to whichever link was passed at the creation of this.
     *
     * @param toAddToColumns the key is the column and the value is whatever you want to add, value must match the column type.
     * @throws IllegalArgumentException if the column passed does not exist in this table.
     * @throws IllegalArgumentException if the object type does not match the type of column you are adding to.
     */
    public void save(Map<Column, Object> toAddToColumns) {
        Objects.requireNonNull(toAddToColumns, "columnsNames must not be null");
        ConnectionsPool.get(url).ifPresentOrElse(
                connection -> {
                    for (Map.Entry<Column, Object> columnsName : toAddToColumns.entrySet()) {
                        Column column = columnsName.getKey();
                        Object value = columnsName.getValue();
                        verifyColumnAndType(column, value);
                    }
                    connection.save(tableScheme.name, toAddToColumns);
                },
                () -> LOGGER.error("this connection is closed, cannot save to table")
        );
    }

    /**
     * loads the provided column in this table
     *
     * @param column the column to load
     * @param type   the type the caller expects back.
     * @return a list containing the full column
     * @throws NullPointerException     if column was null
     * @throws IllegalArgumentException if the column type the expected type does not match
     * @throws IllegalArgumentException if this table does not contain this column
     */
    public <T> List<T> loadColumn(@NonNull Column column, Class<T> type) {
        verifyColumnAndType(column, type);
        return ConnectionsPool.get(url)
                .map(connection -> connection.loadColumn(tableScheme.name, column.name(), type))
                .orElseGet(() -> {
                    LOGGER.error("this connection is closed or not found, cannot load columns");
                    return List.of();
                });
    }

    /**
     * deletes the row if {@code column} have this value
     *
     * @param column the target column
     * @param key    the thing to match for, must be the same as the column type
     * @return true if something was removed, else false
     * @throws IllegalArgumentException if {@code T} type does not match the column type
     * @throws IllegalArgumentException if {@code column} isn't part of this table
     */
    public boolean deleteRow(@NonNull Column column, @Nullable Object key) {
        verifyColumnAndType(column, key);
        Integer changed = ConnectionsPool.get(url)
                .map(connection -> connection.deleteRow(tableScheme.name, column.name(), key))
                .orElse(0);
        return changed != 0;
    }


    /**
     * updates cells to the new value if the target columns matches the key
     *
     * @param toUpdate     a map where the key is the column to update the value is the new value of that column
     * @param targetColumn the target that the condition is checked for
     * @param key          the condition, the key must perfectly match to be considered true
     * @return true if anything changed, else false
     * @throws NullPointerException     if {@code toUpdate} or {@code targetColumn} were null
     * @throws IllegalArgumentException if {@code targetColumn} type does not match the key
     * @throws IllegalArgumentException if one of the values in {@code toUpdate} does not match its column type
     */
    public boolean updateRow(Map<Column, Object> toUpdate, Column targetColumn, Object key) {
        Objects.requireNonNull(toUpdate, "toUpdate must not be null");
        if (toUpdate.isEmpty()) throw new IllegalArgumentException("toUpdate must not be empty");
        verifyColumnAndType(targetColumn, key);
        for (Map.Entry<Column, Object> columnsName : toUpdate.entrySet()) {
            verifyColumnAndType(columnsName.getKey(), columnsName.getValue());
        }
        Integer changed = ConnectionsPool.get(url)
                .map(connection -> connection.updateInRow(tableScheme.name, toUpdate, targetColumn.name(), key))
                .orElse(0);
        return changed != 0;
    }

    /**
     * drops this table.
     * a dropped table can no longer be used
     */
    public void dropTable() {
        ConnectionsPool.get(url).ifPresentOrElse(
                connection -> connection.dropTable(tableScheme.name),
                () -> LOGGER.error("this connection is closed or not found, cannot drop table")
        );
    }

    /**
     * closes all live connections, meant to be called before closing the application
     */
    public static void closeAll() {
        ConnectionsPool.closeAll();
    }

    private void verifyColumnAndType(@NonNull Column column, Object value) {
        Objects.requireNonNull(column, "column must not be null");
        // some methods use a Class<> for the check so we check for both
        if (value instanceof Class<?> clazz) {
            if (column.value().type != clazz)
                throw new IllegalArgumentException("value type " + value + " is not the expected type " + column.value().type);
        } else if (!column.value().type.isInstance(value))
            throw new IllegalArgumentException("value type " + value + " is not the expected type " + column.value().type);
        if (!tableScheme.columns.contains(column))
            throw new IllegalArgumentException("column " + column + " does not exist in this table");
    }
}