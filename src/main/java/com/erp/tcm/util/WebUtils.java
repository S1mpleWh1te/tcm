package com.erp.tcm.util;

import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class WebUtils {

    public static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final int MAX_PAGE_SIZE = 200;

    public static String asNullable(String val){
        return StringUtils.hasText(val) ? val : null;
    }

    public static Long convertTimeStamp(LocalDateTime dateTime){
        // 与 record_time 字符串保持一致：两者都使用服务器本地时区，
        // 避免服务器时区不是东八区时按时间筛选查不到数据。
        return dateTime.atZone(ZoneId.systemDefault()).toEpochSecond();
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

    public static int normalizeCurrent(Integer current) {
        return current == null || current < 1 ? 1 : current;
    }

    public static int normalizePageSize(Integer pageSize) {
        if (pageSize == null || pageSize < 1)
            return 10;
        return Math.min(pageSize, MAX_PAGE_SIZE);
    }
}
