package ua.kite.bank.shared;

import java.util.List;

/** Сторінка списку в API. {@code page} — з нуля. */
public record PageResponse<T>(List<T> items, int page, int size, long total) {
}
