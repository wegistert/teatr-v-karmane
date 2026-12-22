package com.example.teatr.demo;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.Buffer;

/**
 * Локальный источник данных для демосборки. Запросы Retrofit заканчиваются
 * здесь, до DNS и сети. У каждого экземпляра свой набор данных в памяти.
 */
public final class DemoBackend implements Interceptor {
    private final Map<String, List<JsonObject>> tables = new HashMap<>();
    private final Calendar today = Calendar.getInstance();
    private long nextId = 1000;

    public DemoBackend() {
        for (String key : Arrays.asList("users", "theaters", "halls", "plays", "sessions",
                "seats", "bookings", "favorites", "reviews")) {
            tables.put(key, new ArrayList<>());
        }
        add("users", "id", "guest", "username", "Гость", "email", "guest@example.invalid");
        add("theaters", "id", 1, "name", "Пятый театр");
        add("theaters", "id", 2, "name", "Малая сцена");
        for (int hall = 1; hall <= 2; hall++) {
            add("halls", "id", hall, "theater_id", hall, "name", "Зал " + hall);
            for (int i = 0; i < 60; i++) {
                add("seats", "id", hall * 100 + i + 1, "hall_id", hall,
                        "row_num", i / 10 + 1, "seat_num", i % 10 + 1);
            }
        }
        play(1, "Джейн Эйр. На краю бездны", "Драма", "16+", "Ирина Светлова", 135, 1200,
                "В доме Торнфилд каждую ночь слышен смех. Молодая гувернантка Джейн ищет его источник и узнаёт тайну хозяина поместья.",
                "Сцена грозы почти без декораций, один свет и голоса. Очень запомнилась.");
        play(2, "Доктор Айболит", "Комедия", "6+", "Семён Львов", 65, 600,
                "Доктор и его музыкальная команда собираются в путь. Зрители помогают им прокладывать маршрут через океан.",
                "Дети подхватили песню уже ко второму куплету.");
        play(3, "Чайка", "Драма", "12+", "Анна Белова", 120, 950,
                "На берегу озера репетируют новую пьесу. Для Нины это первая роль, для Константина — попытка наконец быть услышанным.",
                "В финале весь зал сидел затаив дыхание.");
        play(4, "Летний сад", "Балет", "6+", "Марк Рощин", 95, 1400,
                "История одного лета в старом саду. С каждым танцем меняется свет, а герои становятся ближе друг к другу.",
                "Интересно, как ансамбль передал смену времён года.");
        play(5, "Последний поезд", "Трагедия", "16+", "Вера Новикова", 105, 850,
                "Два человека встречаются на вокзале. До отправления осталось сорок минут, и за это время им нужно решить, как жить дальше.",
                "Выразительная работа актёров, особенно в сцене прощания.");
        play(6, "Ночь за кулисами", "Комедия", "12+", "Михаил Зорин", 100, 750,
                "Костюмы перепутаны, суфлёр исчез, а публика уже в зале. Труппа пытается спасти премьеру на ходу.",
                "До сих пор смеюсь, когда вспоминаю выход суфлёра.");
    }

    private JsonObject add(String table, Object... fields) {
        JsonObject row = new JsonObject();
        for (int i = 0; i < fields.length; i += 2) {
            String name = (String) fields[i];
            Object value = fields[i + 1];
            if (value instanceof Number) row.addProperty(name, (Number) value);
            else row.addProperty(name, (String) value);
        }
        tables.get(table).add(row);
        return row;
    }

    private void play(int id, String title, String genre, String age, String director,
                      int minutes, int price, String description, String comment) {
        int hall = id % 2 == 1 ? 1 : 2;
        JsonObject play = add("plays", "id", id, "title", title, "genre", genre,
                "director", director, "duration_min", minutes, "age_restriction", age,
                "description", description, "theater_id", hall);
        play.add("theaters", tables.get("theaters").get(hall - 1));
        add("reviews", "play_id", id, "user_id", "viewer", "rating", id % 2 == 1 ? 5 : 4,
                "comment", comment);
        for (int n = 0; n < 3; n++) {
            Calendar date = (Calendar) today.clone();
            date.add(Calendar.DAY_OF_YEAR, id + n * 7);
            String day = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(date.getTime());
            int session = id * 10 + n;
            add("sessions", "id", session, "play_id", id, "hall_id", hall, "session_date", day,
                    "session_time", n == 1 ? "15:00" : "19:00", "price", price + n * 100);
            for (int seat : new int[]{2, 3, 5, 6, 14, 17, 18, 22, 23, 24, 29, 38, 42, 43, 54}) {
                add("bookings", "user_id", "other", "session_id", session,
                        "seat_id", hall * 100 + seat + n, "status_id", 2);
            }
        }
    }

    @Override
    public synchronized Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        HttpUrl url = request.url();
        String path = url.encodedPath();
        String table = path.substring(path.lastIndexOf('/') + 1);
        List<JsonObject> rows = tables.get(table);
        if (!path.startsWith("/rest/v1/") || rows == null) return reply(request, 404, "{}");

        switch (request.method()) {
            case "GET":
                JsonArray data = new JsonArray();
                for (JsonObject row : rows) {
                    if (!matches(row, url)) continue;
                    data.add(row);
                    if ("1".equals(url.queryParameter("limit"))) break;
                }
                return reply(request, 200, data.toString());
            case "DELETE":
                if (!table.equals("favorites")) break;
                rows.removeIf(row -> matches(row, url));
                return reply(request, 200, "{}");
            case "PATCH":
                if (!table.equals("users")) break;
                JsonObject changes = body(request).getAsJsonObject();
                for (JsonObject row : rows) {
                    if (matches(row, url)) row.add("username", changes.get("username"));
                }
                return reply(request, 200, "{}");
            case "POST":
                if (table.equals("bookings")) return book(request, body(request).getAsJsonArray());
                if (table.equals("reviews") || table.equals("favorites")) {
                    rows.add(0, body(request).getAsJsonObject());
                    return reply(request, 201, "{}");
                }
        }
        return reply(request, 405, "{}");
    }

    private static boolean matches(JsonObject row, HttpUrl url) {
        for (String field : url.queryParameterNames()) {
            String value = url.queryParameter(field);
            if (value == null) continue;
            if (value.startsWith("eq.") && (!row.has(field)
                    || !row.get(field).getAsString().equals(value.substring(3)))) return false;
            if (value.startsWith("in.(") && !Arrays.asList(value.substring(4, value.length() - 1)
                    .split(",")).contains(row.get(field).getAsString())) return false;
        }
        return true;
    }

    private static String seatKey(JsonObject row) {
        return row.get("session_id") + "/" + row.get("seat_id");
    }

    private Response book(Request request, JsonArray batch) {
        Set<String> occupied = new HashSet<>();
        List<JsonObject> bookings = tables.get("bookings");
        for (JsonObject row : bookings) occupied.add(seatKey(row));
        // Проверяем всю группу перед записью, чтобы не оставить часть заказа.
        for (JsonElement element : batch) {
            if (!occupied.add(seatKey(element.getAsJsonObject()))) {
                return reply(request, 409, "{}");
            }
        }
        for (JsonElement element : batch) {
            JsonObject row = element.getAsJsonObject();
            row.addProperty("status_id", 2);
            row.addProperty("id", nextId++);
            bookings.add(row);
        }
        return reply(request, 201, "{}");
    }

    private static JsonElement body(Request request) throws IOException {
        Buffer buffer = new Buffer();
        request.body().writeTo(buffer);
        return JsonParser.parseString(buffer.readUtf8());
    }

    private static Response reply(Request request, int code, String json) {
        return new Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                .code(code).message("Demo")
                .body(ResponseBody.create(MediaType.get("application/json; charset=utf-8"), json))
                .build();
    }
}
