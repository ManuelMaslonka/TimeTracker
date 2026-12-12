package com.maslonka.jiraworklog.ui;

import com.maslonka.jiraworklog.i18n.Texts;
import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;
import java.util.stream.Stream;

final class HolidayCountryOptions {
    private HolidayCountryOptions() {}

    static Option[] options(Stream<String> codes, String selected) {
        var collator = Collator.getInstance(Texts.locale());
        var countries = Stream.concat(codes, Stream.of(selected)).filter(code -> !code.isEmpty()).distinct()
                .map(HolidayCountryOptions::option).sorted(Comparator.comparing(Option::name, collator));
        return Stream.concat(Stream.of(option("")), countries).toArray(Option[]::new);
    }

    static Option option(String code) {
        String name = code.isEmpty() ? Texts.text("capacity.calendar.none")
                : new Locale.Builder().setRegion(code).build().getDisplayCountry(Texts.locale());
        return new Option(code, name);
    }

    record Option(String code, String name) {
        @Override public String toString() { return name; }
    }
}
