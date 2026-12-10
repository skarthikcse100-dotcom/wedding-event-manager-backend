package com.wedding.eventmanager.util;

import java.util.Collection;
import java.util.Comparator;
import java.util.function.Function;

/**
 * Generates ids in the same style the React app uses (BK-1002, PAY-0003 ...)
 * and sorts records by the numeric part of their id.
 */
public final class IdUtil {

    private IdUtil() {
    }

    public static String next(String prefix, Collection<String> existingIds) {
        String start = prefix + "-";
        int max = 0;
        for (String id : existingIds) {
            if (id != null && id.startsWith(start)) {
                try {
                    max = Math.max(max, Integer.parseInt(id.substring(start.length())));
                } catch (NumberFormatException ignored) {
                    // not a generated id, skip it
                }
            }
        }
        return start + String.format("%04d", max + 1);
    }

    public static int number(String id) {
        if (id == null) {
            return Integer.MAX_VALUE;
        }
        int dash = id.lastIndexOf('-');
        if (dash < 0) {
            return Integer.MAX_VALUE;
        }
        try {
            return Integer.parseInt(id.substring(dash + 1));
        } catch (NumberFormatException e) {
            return Integer.MAX_VALUE;
        }
    }

    public static <T> Comparator<T> byId(Function<T, String> idGetter) {
        return Comparator.<T>comparingInt(item -> number(idGetter.apply(item)))
                .thenComparing(idGetter);
    }
}
