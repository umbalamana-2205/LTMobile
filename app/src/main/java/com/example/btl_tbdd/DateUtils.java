package com.example.btl_tbdd;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class DateUtils {
    public static String ngayCachHomNay(int offset) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_MONTH, offset);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime());
    }

    public static String homNay() { return ngayCachHomNay(0); }

    public static String hienThi(String ngay) {
        return ngay.substring(8, 10) + "/" + ngay.substring(5, 7) + "/" + ngay.substring(0, 4);
    }

    public static String dinhDang(int nam, int thang, int ngay) {
        return String.format(Locale.US, "%04d-%02d-%02d", nam, thang + 1, ngay);
    }
}
