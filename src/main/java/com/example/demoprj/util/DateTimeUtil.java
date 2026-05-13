package com.example.demoprj.util;

import java.time.format.DateTimeFormatter;

public class DateTimeUtil {
    public static final DateTimeFormatter SHOWTIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
}
