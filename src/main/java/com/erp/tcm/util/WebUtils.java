package com.erp.tcm.util;

import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public class WebUtils {

    public static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static String asNullable(String val){
        return StringUtils.hasText(val) ? val : null;
    }

    public static Long convertTimeStamp(LocalDateTime dateTime){
        return dateTime.toEpochSecond(ZoneOffset.of("+8"));
    }

    public static Long parseBeginTime(String dateTime){
        if(!StringUtils.hasText(dateTime)){
            LocalDateTime nowDayBegin = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
            return convertTimeStamp(nowDayBegin);
        }
        LocalDate localDate = LocalDate.parse(dateTime, FORMATTER);
        return convertTimeStamp(LocalDateTime.of(localDate, LocalTime.MIN));
    }

    public static Long parseEndTime(String dateTime){
        if(!StringUtils.hasText(dateTime)){
            LocalDateTime nowDayBegin = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
            return convertTimeStamp(nowDayBegin);
        }
        LocalDate localDate = LocalDate.parse(dateTime, FORMATTER);
        return convertTimeStamp(LocalDateTime.of(localDate, LocalTime.MAX));
    }
}
