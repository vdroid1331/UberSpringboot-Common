package com.example.websupport;

import com.example.contracts.PageOf;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.util.ClassUtils;
import org.springframework.web.server.ResponseStatusException;

import java.lang.reflect.Constructor;
import java.lang.reflect.RecordComponent;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Reads a table of the admin app: search, filters, sorting and pages.
 * Conditions and columns come from the code. What the caller sends is only ever a parameter.
 *
 * @param <T> a record. {@code createdAt} is read from the column {@code created_at}. Times are stored in UTC
 */
public final class TableQuery<T> {

    private static final int MAX_EXPORT = 10_000;

    private final Class<T> type;
    private final String select;
    private final String unique;
    private final Map<String, String> sortable = new HashMap<>();
    private final List<String> conditions = new ArrayList<>();
    private final List<Object> values = new ArrayList<>();

    private TableQuery(Class<T> type, String select, String unique) {
        this.type = type;
        this.select = select;
        this.unique = unique;
    }

    /** {@code unique} is the column that decides when nothing else does, newest first. Otherwise pages could overlap. */
    public static <T> TableQuery<T> of(Class<T> type, String select, String unique) {
        return new TableQuery<>(type, select, unique);
    }

    /** Left out if a value is missing, so that filters can be passed on as they are. */
    public TableQuery<T> where(String condition, Object... params) {
        if (Arrays.stream(params).noneMatch(value -> value == null || value instanceof String text && text.isBlank())) {
            conditions.add("(" + condition + ")");
            Arrays.stream(params).map(value -> value instanceof Enum<?> name ? name.name() : value).forEach(values::add);
        }
        return this;
    }

    public TableQuery<T> sortable(String name, String column) {
        sortable.put(name, column);
        return this;
    }

    /** For {@code like}, with the special characters of the text taken literally. */
    public static String contains(String text) {
        return text == null || text.isBlank() ? null : "%" + text.trim().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
    }

    /** The number in a search such as {@code 12} or {@code #12}, or -1, which no ID is. */
    public static Long id(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String digits = text.trim().replaceFirst("^#", "");
        return digits.matches("[0-9]{1,18}") ? Long.valueOf(digits) : -1L;
    }

    public PageOf<T> page(JdbcClient db, TableRequest request) {
        List<T> rows = read(db, request.sort(), request.size() + 1, (long) request.page() * request.size());
        boolean more = rows.size() > request.size();
        return new PageOf<>(more ? rows.subList(0, request.size()) : rows, request.page(), more);
    }

    /** As a file for spreadsheets, with at most 10,000 rows. */
    public ResponseEntity<byte[]> csv(JdbcClient db, TableRequest request, String name) {
        return Csv.file(name, type, read(db, request.sort(), MAX_EXPORT, 0));
    }

    private List<T> read(JdbcClient db, String sort, int limit, long offset) {
        boolean down = sort.startsWith("-");
        String column = sortable.get(down ? sort.substring(1) : sort);
        if (!sort.isEmpty() && column == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This table cannot be sorted by that.");
        }
        String sql = select + (conditions.isEmpty() ? "" : " where " + String.join(" and ", conditions))
                + " order by " + (column == null ? "" : column + (down ? " desc, " : ", ")) + unique + " desc limit " + limit + " offset " + offset;
        return db.sql(sql).params(values).query(rows(type)).list();
    }

    /** Turns a row into a record. */
    public static <T> RowMapper<T> rows(Class<T> type) {
        RecordComponent[] parts = type.getRecordComponents();
        Constructor<T> constructor;
        try {
            constructor = type.getDeclaredConstructor(Arrays.stream(parts).map(RecordComponent::getType).toArray(Class<?>[]::new));
        } catch (NoSuchMethodException ex) {
            throw new IllegalArgumentException(ex);
        }
        constructor.setAccessible(true);
        return (row, number) -> {
            Object[] all = new Object[parts.length];
            for (int i = 0; i < parts.length; i++) {
                all[i] = value(row, parts[i].getName().replaceAll("([A-Z])", "_$1").toLowerCase(Locale.ROOT), ClassUtils.resolvePrimitiveIfNecessary(parts[i].getType()));
            }
            return BeanUtils.instantiateClass(constructor, all);
        };
    }

    private static Object value(ResultSet row, String column, Class<?> type) throws SQLException {
        if (type == Instant.class) {
            LocalDateTime time = row.getObject(column, LocalDateTime.class);
            return time == null ? null : time.toInstant(ZoneOffset.UTC);
        }
        if (type.isEnum()) {
            String name = row.getString(column);
            return name == null ? null : Arrays.stream(type.getEnumConstants()).filter(value -> ((Enum<?>) value).name().equals(name)).findFirst().orElseThrow();
        }
        return row.getObject(column, type);
    }
}
