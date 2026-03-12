package com.legacy.inventory.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class DateUtil {
    public static final String DEFAULT_PATTERN = "yyyy-MM-dd";

    private DateUtil() {
    }

    public static Date parseDate(String value) {
        return parseDate(value, DEFAULT_PATTERN);
    }

    public static Date parseDate(String value, String pattern) {
        if (value == null || value.trim().length() == 0) {
            return null;
        }
        String actualPattern = pattern == null || pattern.trim().length() == 0 ? DEFAULT_PATTERN : pattern;
        SimpleDateFormat format = new SimpleDateFormat(actualPattern);
        format.setLenient(false);
        try {
            return format.parse(value.trim());
        } catch (ParseException e) {
            return null;
        }
    }

    public static String formatDate(Date date) {
        return formatDate(date, DEFAULT_PATTERN);
    }

    public static String formatDate(Date date, String pattern) {
        if (date == null) {
            return "N/A";
        }
        String actualPattern = pattern == null || pattern.trim().length() == 0 ? DEFAULT_PATTERN : pattern;
        SimpleDateFormat format = new SimpleDateFormat(actualPattern);
        return format.format(date);
    }

    public static Date startOfDay(Date date) {
        if (date == null) {
            return null;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    public static Date endOfDay(Date date) {
        if (date == null) {
            return null;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTime();
    }

    public static boolean isBetween(Date target, Date start, Date end) {
        if (target == null || start == null || end == null) {
            return false;
        }
        long t = target.getTime();
        return t >= start.getTime() && t <= end.getTime();
    }
}
