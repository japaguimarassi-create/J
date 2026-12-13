package ai.venice.ghostpay;

import android.content.Context;
import android.content.SharedPreferences;

public final class SubscriptionInspector {
    private SubscriptionInspector() {}

    public static Status inspectOwnLabState(Context context) {
        if (context == null) {
            return Status.UNKNOWN;
        }

        SharedPreferences preferences = context.getSharedPreferences(
            Seed.PREFS_NAME,
            Context.MODE_PRIVATE
        );

        if (!preferences.contains(Seed.SUBSCRIPTION_ACTIVE)) {
            return Status.UNKNOWN;
        }

        return preferences.getBoolean(Seed.SUBSCRIPTION_ACTIVE, false)
            ? Status.SUBSCRIBED
            : Status.NOT_SUBSCRIBED;
    }
}
