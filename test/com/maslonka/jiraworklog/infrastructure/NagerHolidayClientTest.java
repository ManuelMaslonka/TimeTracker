package com.maslonka.jiraworklog.infrastructure;

import org.junit.Test;
import static org.junit.Assert.*;

public class NagerHolidayClientTest {
    @Test
    public void onlyNationwidePublicHolidaysReduceCapacityAfterCacheRoundTrip() {
        var items = NagerHolidayClient.decode("""
                [
                  {"date":"2026-04-03","name":"Good Friday","countryCode":"SK","global":true,"types":["Public"]},
                  {"date":"2026-05-08","name":"Victory Day","countryCode":"SK","global":true,"types":["Observance"]},
                  {"date":"2026-06-01","name":"Regional holiday","countryCode":"SK","global":false,"types":["Public"]}
                ]
                """, "SK", 2026);
        var cached = NagerHolidayClient.decode(NagerHolidayClient.encode(items), "SK", 2026);
        assertEquals(items, cached);
        assertTrue(cached.get(0).dayOff());
        assertFalse(cached.get(1).dayOff());
        assertFalse(cached.get(2).dayOff());
        assertTrue(NagerHolidayClient.decode("[]", "SK", 2026).isEmpty());
    }

    @Test
    public void rejectsCalendarForTheWrongCountry() {
        assertThrows(IllegalArgumentException.class, () -> NagerHolidayClient.decode("""
                [{"date":"2026-04-03","name":"Good Friday","countryCode":"CZ","global":true,"types":["Public"]}]
                """, "SK", 2026));
    }
}
