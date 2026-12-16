package com.coldstorage.util;

public final class TimeText {
    private TimeText() {}

    /** Formata ticks (20 = 1 s) como "2h 05min", "12min 30s" ou "45s". */
    public static String format(long ticks) {
        return formatSeconds(Math.max(0L, ticks) / 20L);
    }

    public static String formatSeconds(long totalSeconds) {
        long h = totalSeconds / 3600L;
        long m = (totalSeconds % 3600L) / 60L;
        long s = totalSeconds % 60L;
        if (h > 0) return String.format("%dh %02dmin", h, m);
        if (m > 0) return String.format("%dmin %02ds", m, s);
        return String.format("%ds", s);
    }
}
