package com.spendly;

import androidx.room.TypeConverter;
import java.util.Date;

/**
 * Room type converter for java.util.Date <-> Long timestamps.
 */
public class DateConverter {
    @TypeConverter
    public static Date fromTimestamp(Long value) {
        return value == null ? null : new Date(value);
    }

    @TypeConverter
    public static Long dateToTimestamp(Date date) {
        return date == null ? null : date.getTime();
    }
}
