package com.roadissue.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Stores Java local timestamps in the same text shape SQLite uses for SQLAlchemy DateTime values. */
@Converter
public class SqliteLocalDateTimeConverter implements AttributeConverter<LocalDateTime, String> {

    private static final DateTimeFormatter SQLITE_DATETIME = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss.SSSSSS");

    @Override
    public String convertToDatabaseColumn(LocalDateTime value) {
        return value == null ? null : SQLITE_DATETIME.format(value);
    }

    @Override
    public LocalDateTime convertToEntityAttribute(String value) {
        return value == null ? null : LocalDateTime.parse(value, SQLITE_DATETIME);
    }
}
