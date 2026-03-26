package com.rosino.cm.effi.layer.common.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;


/**
 * @author pengxuejian
 */
public class DateUtil {

    public static final String TIME_MONTH = "MONTH";

    public static final String TIME_DAY = "DAY";

    public static final String TIME_YEAR = "YEAR";

    public static final String FORMAT_YEAR = "yyyy";
    public static final String FORMAT_YMD = "yyyy-MM-dd";
    public static final String FORMAT_CHINA_YMD = "yyyy年MM月dd日";
    public static final String FORMAT_YMD_TIME = "yyyy-MM-dd HH:mm:ss";


    /**
     * 获取当前时间减去remindDay天的日期
     *
     * @param remindDay
     * @return
     */
    public static Date getCurrentDateRemindDateAsDate(LocalDate currentDate, Integer remindDay) {

        // 获取当前时间减去remindDay天的日期
        LocalDate remindDate = currentDate.minusDays(remindDay);
        // 将remindDate转换为Date类型
        Date remindDateAsDate = Date.from(remindDate.atStartOfDay()
                .atZone(ZoneId.systemDefault())
                .toInstant());
        return remindDateAsDate;
    }


    /**
     * @param date
     * @param format
     * @return java.lang.String
     * @Author sunqifan
     * @Date 2024/10/25
     * @Description 转换日期类型变量为字符串
     * @Since version-1.0
     */
    public static String formatToStr(Date date, String format) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(format);
        return sdf.format(date);

    }

    public static boolean isYesterday(Date actualDate) {

        Calendar calendar = Calendar.getInstance();

        // 获取昨天的0点0分0秒
        calendar.add(Calendar.DAY_OF_MONTH, -1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date startOfYesterday = calendar.getTime();

        // 获取昨天的23点59分59秒
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        Date endOfYesterday = calendar.getTime();

        // 判断actualDate是否在昨天的时间范围内
        return actualDate.compareTo(startOfYesterday) >= 0 && actualDate.compareTo(endOfYesterday) <= 0;
    }

    /**
     * 判断日期是否为当年
     *
     * @param date
     * @return
     */
    public static boolean isCurrentYear(LocalDateTime date) {
        if (date == null) {
            return false;
        }
        return Year.from(date).equals(Year.now());
    }
}
