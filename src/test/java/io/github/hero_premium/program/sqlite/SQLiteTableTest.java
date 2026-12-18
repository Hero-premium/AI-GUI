package io.github.hero_premium.program.sqlite;

import io.github.hero_premium.program.sqlite.schemes.TableScheme;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SQLiteTableTest {

    @Test
    void save() {
        SQLiteTable sqLiteTable = new SQLiteTable(TableScheme.tableBuilder()
                .name("Test1")
                .column("ID", TableScheme.ColumnType.INTEGER)
                .column("NAME", TableScheme.ColumnType.TEXT)
                .build(), "jdbc:sqlite::memory:");
        sqLiteTable.save(Map.of(sqLiteTable.tableScheme.columns.get(1), "hi"));
        String string = sqLiteTable.loadColumn(sqLiteTable.tableScheme.columns.get(1), String.class).getFirst();
        assertEquals("hi", string);
    }

    @Test
    void load() {
        SQLiteTable sqLiteTable = new SQLiteTable(TableScheme.tableBuilder()
                .name("Test2")
                .column("ID", TableScheme.ColumnType.INTEGER)
                .column("NAME", TableScheme.ColumnType.TEXT)
                .build(), Constants.TO_MEMORY_URL);

        for (String s : Arrays.asList("hi", "i", "hope", "you")) {
            sqLiteTable.save(Map.of(sqLiteTable.tableScheme.columns.get(1), s));
        }

        List<String> strings = sqLiteTable.loadColumn(sqLiteTable.tableScheme.columns.get(1), String.class);
        assertEquals("hi", strings.getFirst());
        assertEquals("i", strings.get(1));
        assertEquals("hope", strings.get(2));
        assertEquals("you", strings.get(3));
    }

    @Test
    void throwsException() {
        SQLiteTable sqLiteTable = new SQLiteTable(TableScheme.tableBuilder()
                .name("Test3")
                .column("ID", TableScheme.ColumnType.INTEGER)
                .column("NAME", TableScheme.ColumnType.TEXT)
                .build(), Constants.TO_MEMORY_URL);
        assertThrows(IllegalArgumentException.class, () ->
                sqLiteTable.loadColumn(sqLiteTable.tableScheme.columns.getFirst(), String.class));
    }

    @Test
    void dropsTable() {
        SQLiteTable sqLiteTable = new SQLiteTable(TableScheme.tableBuilder()
                .name("Test4")
                .column("ID", TableScheme.ColumnType.INTEGER)
                .column("NAME", TableScheme.ColumnType.TEXT)
                .build(), Constants.TO_MEMORY_URL);

        sqLiteTable.dropTable();
        try {
            sqLiteTable.loadColumn(sqLiteTable.tableScheme.columns.get(1), String.class);
            throw new AssertionError("Should have thrown exception");
        } catch (RuntimeException e) {
            assertEquals(org.sqlite.SQLiteException.class, e.getCause().getClass());
        }
    }

    @Test
    void deleteRow() {
        SQLiteTable sqLiteTable = new SQLiteTable(TableScheme.tableBuilder()
                .name("Test5")
                .column("ID", TableScheme.ColumnType.INTEGER)
                .column("NAME", TableScheme.ColumnType.TEXT)
                .build(), Constants.TO_MEMORY_URL);

        List<TableScheme.Column> columns = sqLiteTable.tableScheme.columns;
        sqLiteTable.save(Map.of(columns.getFirst(), 1L, columns.get(1), "hi!"));
        sqLiteTable.save(Map.of(columns.getFirst(), 2L, columns.get(1), "bye!"));
        List<Long> ids = sqLiteTable.loadColumn(sqLiteTable.tableScheme.columns.getFirst(), Long.class);
        List<String> names = sqLiteTable.loadColumn(sqLiteTable.tableScheme.columns.get(1), String.class);
        assertEquals(2, ids.size());
        assertEquals(2, names.size());
        sqLiteTable.deleteRow(columns.get(1), "hi!");
        ids = sqLiteTable.loadColumn(columns.getFirst(), Long.class);
        names = sqLiteTable.loadColumn(columns.get(1), String.class);
        assertEquals(1, ids.size());
        assertEquals(1, names.size());
        assertEquals(2, ids.getFirst());
        assertEquals("bye!", names.getFirst());
    }

    @Test
    void updateRow() {
        SQLiteTable sqLiteTable = new SQLiteTable(TableScheme.tableBuilder()
                .name("Test6")
                .column("ID", TableScheme.ColumnType.INTEGER)
                .column("NAME", TableScheme.ColumnType.TEXT)
                .build(), Constants.TO_MEMORY_URL);

        List<TableScheme.Column> columns = sqLiteTable.tableScheme.columns;
        sqLiteTable.save(Map.of(columns.getFirst(), 1L, columns.get(1), "hi!"));
        sqLiteTable.save(Map.of(columns.getFirst(), 2L, columns.get(1), "bye!"));
        List<Long> ids = sqLiteTable.loadColumn(sqLiteTable.tableScheme.columns.getFirst(), Long.class);
        List<String> names = sqLiteTable.loadColumn(sqLiteTable.tableScheme.columns.get(1), String.class);
        assertEquals(2, ids.size());
        assertEquals(2, names.size());
        sqLiteTable.updateRow(Map.of(columns.getFirst(), 10L, columns.get(1), "cats"), columns.get(1), "hi!");
        ids = sqLiteTable.loadColumn(columns.getFirst(), Long.class);
        names = sqLiteTable.loadColumn(columns.get(1), String.class);
        assertEquals(2, ids.size());
        assertEquals(2, names.size());
        assertEquals(10L, ids.getFirst());
        assertEquals("cats", names.getFirst());
    }
}