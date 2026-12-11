package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import java.util.Locale;

import org.junit.Test;

public class LauncherLocaleTest {
    @Test
    public void englishAndGermanFollowTheTvRegion() {
        assertEquals(Locale.UK, LauncherLocale.forSystem(Locale.UK));
        Locale austrianGerman = Locale.forLanguageTag("de-AT");
        assertEquals(austrianGerman, LauncherLocale.forSystem(austrianGerman));
    }

    @Test
    public void otherSystemLanguagesFallBackToEnglish() {
        assertEquals(Locale.ENGLISH, LauncherLocale.forSystem(Locale.FRENCH));
        assertEquals(Locale.ENGLISH, LauncherLocale.forSystem(Locale.JAPAN));
        assertEquals(Locale.ENGLISH, LauncherLocale.forSystem(null));
    }

    @Test
    public void manualLanguageOverridesTheTvLanguage() {
        assertEquals(Locale.GERMAN, LauncherLocale.resolve(LauncherLocale.GERMAN, Locale.UK));
        assertEquals(Locale.ENGLISH, LauncherLocale.resolve(LauncherLocale.ENGLISH, Locale.GERMANY));
        assertEquals(Locale.UK, LauncherLocale.resolve(LauncherLocale.ENGLISH, Locale.UK));
    }

    @Test
    public void systemChoiceKeepsTheTvLanguageAndFallback() {
        assertEquals(Locale.GERMANY, LauncherLocale.resolve(LauncherLocale.SYSTEM, Locale.GERMANY));
        assertEquals(Locale.ENGLISH, LauncherLocale.resolve(LauncherLocale.SYSTEM, Locale.FRENCH));
        assertEquals(Locale.GERMANY, LauncherLocale.resolve("fr", Locale.GERMANY));
    }
}
