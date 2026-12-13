package ai.venice.ghostpay;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public final class Receiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        // Intencionalmente sem ação: o laboratório não executa tarefas em segundo plano.
    }
}
