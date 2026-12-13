package ai.venice.ghostpay;

import android.content.Context;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class PrefsPatcher {
    private PrefsPatcher() {}

    public static String setOwnLabState(Context context, boolean active) {
        if (context == null) {
            throw new IllegalArgumentException("Context obrigatório");
        }

        String timestamp = new SimpleDateFormat(
            "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
            Locale.US
        ).format(new Date());

        SharedPreferences preferences = context.getSharedPreferences(
            Seed.PREFS_NAME,
            Context.MODE_PRIVATE
        );

        preferences.edit()
            .putBoolean(Seed.SUBSCRIPTION_ACTIVE, active)
            .putString(Seed.LAST_CHANGE, timestamp)
            .apply();

        return timestamp + " | estado simulado alterado para "
            + (active ? "ACTIVE" : "INACTIVE")
            + " | pacote=" + context.getPackageName();
    }
}
