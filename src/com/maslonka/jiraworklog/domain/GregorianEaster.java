package com.maslonka.jiraworklog.domain;

import java.time.LocalDate;

final class GregorianEaster {
    private GregorianEaster() {}

    // Meeus/Jones/Butcher Gregorian computus.
    static LocalDate sunday(int year) {
        int lunarCycle = year % 19;
        int century = year / 100;
        int centuryYear = year % 100;
        int lunarCorrection = (century - (century + 8) / 25 + 1) / 3;
        int epact = (19 * lunarCycle + century - century / 4 - lunarCorrection + 15) % 30;
        int weekday = (32 + 2 * (century % 4) + 2 * (centuryYear / 4) - epact - centuryYear % 4) % 7;
        int correction = (lunarCycle + 11 * epact + 22 * weekday) / 451;
        int date = epact + weekday - 7 * correction + 114;
        return LocalDate.of(year, date / 31, date % 31 + 1);
    }
}
