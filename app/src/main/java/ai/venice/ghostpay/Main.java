package ai.venice.ghostpay;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

public final class Main extends Activity {
    private TextView statusView;
    private TextView logView;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(22), dp(28), dp(22), dp(24));
        content.setBackgroundColor(Color.rgb(13, 18, 28));

        TextView title = text("GHOSTPAY SUPREME 5.0", 22, Color.WHITE);
        title.setGravity(Gravity.CENTER);
        content.addView(title, matchWrap());

        TextView subtitle = text("LABORATÓRIO DE ESTADO LOCAL", 12, Color.rgb(115, 190, 255));
        subtitle.setGravity(Gravity.CENTER);
        content.addView(subtitle, matchWrap());

        TextView scope = text(
            "Este build altera exclusivamente SharedPreferences privadas deste próprio app. " +
            "Não acessa pacotes externos, dados de outros apps ou serviços de cobrança.",
            14,
            Color.rgb(210, 218, 230)
        );
        scope.setPadding(0, dp(22), 0, dp(22));
        content.addView(scope, matchWrap());

        statusView = text("", 18, Color.WHITE);
        statusView.setPadding(dp(14), dp(16), dp(14), dp(16));
        statusView.setBackgroundColor(Color.rgb(28, 39, 56));
        content.addView(statusView, matchWrap());

        Button active = button("Definir estado simulado: ACTIVE");
        active.setOnClickListener(v -> changeState(true));
        content.addView(active, matchWrap());

        Button inactive = button("Definir estado simulado: INACTIVE");
        inactive.setOnClickListener(v -> changeState(false));
        content.addView(inactive, matchWrap());

        Button clear = button("Limpar estado de teste");
        clear.setOnClickListener(v -> clearState());
        content.addView(clear, matchWrap());

        TextView logTitle = text("REGISTRO DE AUDITORIA", 13, Color.rgb(115, 190, 255));
        logTitle.setPadding(0, dp(24), 0, dp(8));
        content.addView(logTitle, matchWrap());

        logView = text("Nenhuma operação registrada.", 12, Color.rgb(190, 200, 214));
        logView.setPadding(dp(12), dp(12), dp(12), dp(12));
        logView.setBackgroundColor(Color.rgb(20, 27, 39));
        content.addView(logView, matchWrap());

        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        setContentView(scroll);
        refresh();
        loadLog();
    }

    private void changeState(boolean active) {
        String entry = PrefsPatcher.setOwnLabState(this, active);
        appendLog(entry);
        refresh();
    }

    private void clearState() {
        getSharedPreferences(Seed.PREFS_NAME, MODE_PRIVATE)
            .edit()
            .clear()
            .apply();
        String entry = System.currentTimeMillis() + " | estado de teste limpo";
        appendLog(entry);
        refresh();
    }

    private void refresh() {
        Status status = SubscriptionInspector.inspectOwnLabState(this);
        String value = status == Status.SUBSCRIBED ? "ACTIVE (SIMULADO)"
            : status == Status.NOT_SUBSCRIBED ? "INACTIVE (SIMULADO)"
            : "UNKNOWN (SEM ESTADO)";
        statusView.setText("Estado local: " + value
            + "\nPacote sob teste: " + getPackageName());
    }

    private void appendLog(String entry) {
        try (FileOutputStream out = openFileOutput("audit.log", MODE_APPEND)) {
            out.write((entry + "\n").getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            entry += " | falha ao gravar log: " + e.getClass().getSimpleName();
        }
        loadLog();
    }

    private void loadLog() {
        try {
            byte[] bytes = new byte[(int) getFileStreamPath("audit.log").length()];
            try (java.io.FileInputStream in = openFileInput("audit.log")) {
                int read = in.read(bytes);
                logView.setText(read > 0
                    ? new String(bytes, 0, read, StandardCharsets.UTF_8)
                    : "Nenhuma operação registrada.");
            }
        } catch (Exception e) {
            logView.setText("Nenhuma operação registrada.");
        }
    }

    private Button button(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);
        button.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(Color.rgb(35, 92, 145))
        );
        return button;
    }

    private TextView text(String value, float size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        return view;
    }

    private LinearLayout.LayoutParams matchWrap() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.bottomMargin = dp(10);
        return params;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
