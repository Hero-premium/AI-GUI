package io.github.hero_premium.program.sqlite;

import io.github.hero_premium.program.sqlite.schemes.TableScheme;
import org.intellij.lang.annotations.Language;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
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
    public void save(Map<TableScheme.Column, Object> toAddToColumns) {
        ConnectionsPool.get(url).ifPresentOrElse(
                connection -> save(connection,
                        Objects.requireNonNull(toAddToColumns, "columnsNames must not be null")),
                () -> LOGGER.error("this connection is closed, cannot save to table"));
    }


    private void save(@NotNull SQLiteConnection sqLiteConnection, @NotNull Map<TableScheme.Column, Object> toAddToColumns) {
        for (Map.Entry<TableScheme.Column, Object> columnsName : toAddToColumns.entrySet()) {
            TableScheme.Column column = Objects.requireNonNull(columnsName.getKey());
            Object value = columnsName.getValue();

            if (!column.value().type.isInstance(value))
                throw new IllegalArgumentException("value type " + (value == null ? "null" : value.getClass()) + " is not the expected type " + column.value().type);

            boolean noneMatch = tableScheme.columns.stream()
                    .noneMatch(columns -> columns.name().equals(column.name()));
            if (noneMatch)
                throw new IllegalArgumentException("column  " + columnsName + " does not exist in this table");
        }

        sqLiteConnection.save(tableScheme.name, toAddToColumns);
    }

    public <T> List<T> loadColumn(TableScheme.@NonNull Column column, Class<T> type) {
        Objects.requireNonNull(column, "column must not be null");
        if (column.value().type != type)
            throw new IllegalArgumentException(column.name() + " is " + column.value().type + ", not " + type);
        return ConnectionsPool.get(url)
                .map(connection -> connection.loadColumn(tableScheme.name, column.name(), type))
                .orElseGet(() -> {
                    LOGGER.error("couldn't load column because connection was not found");
                    return List.of();
                });
    }


    /// used for tests, temporarily, do not call
    Object runAction(@NotNull @Language("sql") String sql) {
        return ConnectionsPool.get(url).map(connection -> connection.runAction(sql))
                .orElseGet(() -> {
                    LOGGER.error("Connection not found");
                    return null;
                });
    }

    /**
     * closes all live connections, meant to be called before closing the application
     */
    public static void closeAll() {
        ConnectionsPool.closeAll();
    }
}