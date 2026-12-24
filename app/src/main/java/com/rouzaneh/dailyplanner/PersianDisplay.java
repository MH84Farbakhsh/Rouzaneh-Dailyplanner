package com.rouzaneh.dailyplanner;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public final class PersianDisplay {

    private static final char[] PERSIAN_DIGITS = {
            '۰', '۱', '۲', '۳', '۴',
            '۵', '۶', '۷', '۸', '۹'
    };

    private static final int[] GREGORIAN_MONTH_DAYS = {
            31, 28, 31, 30, 31, 30,
            31, 31, 30, 31, 30, 31
    };

    private PersianDisplay() {
        // کلاس کمکی است و نمونه‌سازی نمی‌شود.
    }

    /**
     * تاریخ میلادی با قالب yyyy-MM-dd را به تاریخ شمسی yyyy/MM/dd تبدیل می‌کند.
     * اگر ورودی نامعتبر باشد، همان مقدار ورودی برگردانده می‌شود.
     */
    public static String jalaliDate(String storedGregorianDate) {
        if (storedGregorianDate == null || storedGregorianDate.trim().isEmpty()) {
            return "";
        }

        SimpleDateFormat parser =
                new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        parser.setLenient(false);
        parser.setTimeZone(TimeZone.getTimeZone("UTC"));

        try {
            Date parsedDate = parser.parse(storedGregorianDate.trim());

            if (parsedDate == null) {
                return storedGregorianDate;
            }

            Calendar calendar = Calendar.getInstance(
                    TimeZone.getTimeZone("UTC"),
                    Locale.US
            );
            calendar.setTime(parsedDate);

            int gregorianYear = calendar.get(Calendar.YEAR);
            int gregorianMonth = calendar.get(Calendar.MONTH) + 1;
            int gregorianDay = calendar.get(Calendar.DAY_OF_MONTH);

            int[] jalali = gregorianToJalali(
                    gregorianYear,
                    gregorianMonth,
                    gregorianDay
            );

            String result = String.format(
                    Locale.US,
                    "%04d/%02d/%02d",
                    jalali[0],
                    jalali[1],
                    jalali[2]
            );

            return persianDigits(result);

        } catch (ParseException exception) {
            return storedGregorianDate;
        } catch (RuntimeException exception) {
            return storedGregorianDate;
        }
    }

    /**
     * تبدیل تاریخ میلادی به شمسی.
     * خروجی به‌ترتیب سال، ماه و روز است.
     */
    private static int[] gregorianToJalali(
            int gregorianYear,
            int gregorianMonth,
            int gregorianDay
    ) {
        int gy = gregorianYear - 1600;
        int gm = gregorianMonth - 1;
        int gd = gregorianDay - 1;

        int gregorianDayNumber =
                365 * gy
                        + (gy + 3) / 4
                        - (gy + 99) / 100
                        + (gy + 399) / 400;

        for (int month = 0; month < gm; month++) {
            gregorianDayNumber += GREGORIAN_MONTH_DAYS[month];
        }

        boolean gregorianLeapYear =
                (gregorianYear % 4 == 0 && gregorianYear % 100 != 0)
                        || gregorianYear % 400 == 0;

        if (gm > 1 && gregorianLeapYear) {
            gregorianDayNumber++;
        }

        gregorianDayNumber += gd;

        int jalaliDayNumber = gregorianDayNumber - 79;

        int cyclesOf33Years = jalaliDayNumber / 12053;
        jalaliDayNumber %= 12053;

        int jalaliYear = 979 + 33 * cyclesOf33Years
                + 4 * (jalaliDayNumber / 1461);

        jalaliDayNumber %= 1461;

        if (jalaliDayNumber >= 366) {
            jalaliYear += (jalaliDayNumber - 1) / 365;
            jalaliDayNumber = (jalaliDayNumber - 1) % 365;
        }

        int jalaliMonth;
        int jalaliDay;

        if (jalaliDayNumber < 186) {
            jalaliMonth = 1 + jalaliDayNumber / 31;
            jalaliDay = 1 + jalaliDayNumber % 31;
        } else {
            jalaliMonth = 7 + (jalaliDayNumber - 186) / 30;
            jalaliDay = 1 + (jalaliDayNumber - 186) % 30;
        }

        return new int[]{jalaliYear, jalaliMonth, jalaliDay};
    }

    /**
     * رقم‌های لاتین را به رقم فارسی تبدیل می‌کند.
     */
    public static String persianDigits(String value) {
        if (value == null) {
            return "";
        }

        StringBuilder result = new StringBuilder(value.length());

        for (int i = 0; i < value.length(); i++) {
            char current = value.charAt(i);

            if (current >= '0' && current <= '9') {
                result.append(PERSIAN_DIGITS[current - '0']);
            } else {
                result.append(current);
            }
        }

        return result.toString();
    }

    /**
     * ساعت ذخیره‌شده مثل 14:30 را با رقم فارسی نمایش می‌دهد.
     */
    public static String persianTime(String storedTime) {
        return persianDigits(storedTime);
    }
}