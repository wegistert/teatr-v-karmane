package com.example.teatr;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;

public final class SessionDate {
    private SessionDate() {}

    public static String display(String isoDate) {
        if (isoDate == null || isoDate.isEmpty()) return "Дата уточняется";
        SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
        parser.setLenient(false);
        try {
            return new SimpleDateFormat("d MMMM yyyy", new Locale("ru")).format(parser.parse(isoDate));
        } catch (ParseException e) {
            return isoDate;
        }
    }
}
