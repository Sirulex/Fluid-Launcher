package com.gathin.tvhome;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import java.util.Locale;

/** Chooses the launcher's locale from its own language setting or the TV's system language. */
final class LauncherLocale {
    static final String PREFERENCE_KEY = "launcher_language";
    static final String SYSTEM = "system";
    static final String GERMAN = "de";
    static final String ENGLISH = "en";

    private LauncherLocale() {
    }

    static Locale forSystem(Locale system) {
        return system != null && !SYSTEM.equals(supportedChoice(system.getLanguage()))
                ? system : Locale.ENGLISH;
    }

    static String chosenLanguage(SharedPreferences preferences) {
        return supportedChoice(preferences.getString(PREFERENCE_KEY, SYSTEM));
    }

    private static String supportedChoice(String choice) {
        return GERMAN.equals(choice) || ENGLISH.equals(choice) ? choice : SYSTEM;
    }

    static Locale resolve(String choice, Locale system) {
        String language = supportedChoice(choice);
        if (SYSTEM.equals(language)) return forSystem(system);
        if (system != null && language.equals(system.getLanguage())) return system;
        return Locale.forLanguageTag(language);
    }

    static Context wrap(Context base) {
        SharedPreferences preferences = base.getSharedPreferences(Config.SETTINGS_NAME, Context.MODE_PRIVATE);
        Locale system = Resources.getSystem().getConfiguration().getLocales().get(0);
        Locale locale = resolve(preferences.getString(PREFERENCE_KEY, SYSTEM), system);
        // Formatters that take no Context (the clock's date, the lunar line) follow the default locale.
        Locale.setDefault(locale);
        Configuration c = new Configuration(base.getResources().getConfiguration());
        c.setLocale(locale);
        return base.createConfigurationContext(c);
    }
}
