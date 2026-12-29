package com.example.websupport;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/** Writes records as a file for spreadsheets. */
final class Csv {

    private Csv() {
    }

    static <T> ResponseEntity<byte[]> file(String name, Class<T> type, List<T> rows) {
        RecordComponent[] parts = type.getRecordComponents();
        StringBuilder text = new StringBuilder("\uFEFF"); // so that Excel reads it as UTF-8
        text.append(Arrays.stream(parts).map(RecordComponent::getName).collect(Collectors.joining(","))).append("\r\n");
        for (T row : rows) {
            text.append(Arrays.stream(parts).map(part -> cell(read(part, row))).collect(Collectors.joining(","))).append("\r\n");
        }
        return ResponseEntity.ok().contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(name + ".csv").build().toString())
                .body(text.toString().getBytes(StandardCharsets.UTF_8));
    }

    static String cell(Object value) {
        if (value == null) {
            return "";
        }
        String text = value.toString();
        // A spreadsheet would run a name such as "=HYPERLINK(...)" as a formula
        if (!(value instanceof Number) && !text.isEmpty() && "=+-@\t\r".indexOf(text.charAt(0)) >= 0) {
            text = "'" + text;
        }
        return text.matches("(?s).*[,\"\r\n].*") ? '"' + text.replace("\"", "\"\"") + '"' : text;
    }

    private static Object read(RecordComponent part, Object row) {
        Method accessor = part.getAccessor();
        accessor.setAccessible(true);
        return ReflectionUtils.invokeMethod(accessor, row);
    }
}
