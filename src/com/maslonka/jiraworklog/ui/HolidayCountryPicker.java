package com.maslonka.jiraworklog.ui;

import com.intellij.ide.util.PropertiesComponent;
import com.maslonka.jiraworklog.infrastructure.HolidayCountryDirectory;
import java.util.Arrays;
import javax.swing.*;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class HolidayCountryPicker extends JComboBox<HolidayCountryOptions.Option> {
    private static final String CACHE = "jiraWorklog.holidayCalendar.availableCountries";

    HolidayCountryPicker(String selected) {
        install(PropertiesComponent.getInstance().getValue(CACHE, ""), selected);
        setToolTipText(text("capacity.country.loading"));
        HolidayCountryDirectory.fetch().whenComplete((codes, error) -> SwingUtilities.invokeLater(() -> {
            if (error == null) {
                String stored = String.join(" ", codes);
                PropertiesComponent.getInstance().setValue(CACHE, stored);
                install(stored, country());
            }
            setToolTipText(error == null ? null : text("capacity.country.offline"));
        }));
    }

    String country() {
        return getSelectedItem() instanceof HolidayCountryOptions.Option option ? option.code() : "";
    }

    private void install(String stored, String selected) {
        var codes = Arrays.stream(stored.split(" ")).filter(code -> code.matches("[A-Z]{2}"));
        setModel(new DefaultComboBoxModel<>(HolidayCountryOptions.options(codes, selected)));
        setSelectedItem(HolidayCountryOptions.option(selected));
    }
}
