package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.Gson;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class NagerHolidayClient {
    private static final Gson JSON = new Gson();
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();

    private NagerHolidayClient() {}

    public static CompletableFuture<List<NagerHoliday>> fetch(String country, int year) {
        if (!country.matches("[A-Z]{2}")) throw new IllegalArgumentException("Invalid country code");
        return get("PublicHolidays/" + year + "/" + country).thenApply(body -> decode(body, country, year));
    }

    static CompletableFuture<String> get(String path) {
        var request = HttpRequest.newBuilder(URI.create("https://date.nager.at/api/v3/" + path))
                .timeout(Duration.ofSeconds(15)).build();
        return HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenApply(response -> {
            if (response.statusCode() != 200) throw new IllegalStateException("Holiday API HTTP " + response.statusCode());
            return response.body();
        });
    }

    public static String encode(List<NagerHoliday> holidays) { return JSON.toJson(holidays); }

    public static List<NagerHoliday> decode(String body, String country, int year) {
        var items = JSON.fromJson(body, NagerHoliday[].class);
        if (items == null || !Arrays.stream(items).allMatch(item -> valid(item, country, year))) {
            throw new IllegalArgumentException("Invalid holiday calendar");
        }
        return List.of(items);
    }

    private static boolean valid(NagerHoliday item, String country, int year) {
        return item != null && country.equals(item.countryCode()) && item.date() != null
                && LocalDate.parse(item.date()).getYear() == year && item.name() != null && item.types() != null;
    }
}
