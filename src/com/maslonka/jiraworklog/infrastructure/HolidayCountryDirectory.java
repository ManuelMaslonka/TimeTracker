package com.maslonka.jiraworklog.infrastructure;

import com.google.gson.Gson;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

public final class HolidayCountryDirectory {
    private HolidayCountryDirectory() {}

    public static CompletableFuture<List<String>> fetch() {
        return NagerHolidayClient.get("AvailableCountries").thenApply(HolidayCountryDirectory::decode);
    }

    static List<String> decode(String response) {
        var countries = new Gson().fromJson(response, Country[].class);
        if (countries == null) throw new IllegalArgumentException("Invalid country directory");
        var codes = Arrays.stream(countries).filter(Objects::nonNull).map(Country::countryCode)
                .filter(Objects::nonNull).filter(code -> code.matches("[A-Z]{2}")).distinct().toList();
        if (codes.isEmpty()) throw new IllegalArgumentException("Empty country directory");
        return codes;
    }

    private record Country(String countryCode) {}
}
