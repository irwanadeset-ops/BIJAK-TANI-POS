
package id.co.bijaktani;

import android.app.*;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.Intent;
import android.view.*;
import android.widget.*;
import android.database.Cursor;
import android.text.InputType;
import java.text.NumberFormat;
import java.util.*;

public class MainActivity extends Activity {
    DBHelper db;
    LinearLayout root, body;
    String customerType = "Umum";
    ArrayList<DBHelper.CartLine> cart = new ArrayList<>();

    final int GREEN = Color.rgb(20, 91, 58);
    final int DARK_GREEN = Color.rgb(12, 62, 41);
    final int LEAF = Color.rgb(45, 151, 91);
    final int LIGHT = Color.rgb(243, 248, 244);
    final int DARK = Color.rgb(35, 49, 40);
    final int MUTED = Color.rgb(112, 128, 117);
    final int WHITE = Color.WHITE;

    NumberFormat rupiah =
        NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        db = new DBHelper(this);
        getWindow().setStatusBarColor(DARK_GREEN);
        getWindow().setNavigationBarColor(DARK_GREEN);
        showHome();
    }

    int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    TextView text(String value, int size, boolean bold, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        t.setGravity(Gravity.CENTER_VERTICAL);
        return t;
    }

    LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    LinearLayout row() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    LinearLayout.LayoutParams params(int width, int height) {
        return new LinearLayout.LayoutParams(width, height);
    }

    Button button(String label, Runnable action, boolean primary) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(13);
        b.setAllCaps(false);
        b.setTypeface(null, Typeface.BOLD);
        b.setTextColor(primary ? WHITE : GREEN);
        b.setBackground(shape(primary ? GREEN : WHITE, 14));
        b.setPadding(dp(12), dp(10), dp(12), dp(10));
        b.setMinHeight(dp(48));
        b.setOnClickListener(v -> action.run());
        return b;
    }

    void space(LinearLayout target, int height) {
        View v = new View(this);
        target.addView(v, params(1, dp(height)));
    }

    void base(String title, String active) {
        root = column();
        root.setBackgroundColor(LIGHT);
        setContentView(root);

        LinearLayout header = column();
        header.setPadding(dp(20), dp(17), dp(20), dp(18));
        header.setBackground(shape(DARK_GREEN, 0));

        TextView brand = text("BIJAK TANI", 23, true, WHITE);
        header.addView(brand);

        TextView subtitle = text(
            "POINT OF SALE  |  TOKO PERTANIAN",
            10, true, Color.rgb(204, 231, 211)
        );
        header.addView(subtitle);
        root.addView(header, params(-1, -2));

        LinearLayout titleBox = column();
        titleBox.setPadding(dp(18), dp(15), dp(18), dp(8));
        titleBox.addView(text(title, 20, true, DARK));
        root.addView(titleBox);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);

        body = column();
        body.setPadding(dp(16), dp(5), dp(16), dp(22));
        scroll.addView(body);

        root.addView(scroll,
            new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout nav = row();
        nav.setBackgroundColor(WHITE);
        nav.setPadding(dp(4), dp(7), dp(4), dp(7));
        nav.setElevation(dp(8));

        addNav(nav, "Beranda", "Beranda".equals(active), this::showHome);
        addNav(nav, "Kasir", "Kasir".equals(active), this::showCashier);
        addNav(nav, "Produk", "Produk".equals(active), this::showProducts);
        addNav(nav, "Laporan", "Laporan".equals(active), this::showReports);

        root.addView(nav, params(-1, -2));
    }

    void addNav(LinearLayout nav, String label, boolean selected,
                Runnable action) {
        TextView t = text(label, 11, true,
            selected ? GREEN : MUTED);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(3), dp(10), dp(3), dp(10));
        if (selected) t.setBackground(shape(LIGHT, 12));
        t.setOnClickListener(v -> action.run());
        nav.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
    }

    String money(double value) {
        return rupiah.format(value).replace(",00", "");
    }

    void panel(String title, String detail) {
        LinearLayout c = column();
        c.setPadding(dp(16), dp(14), dp(16), dp(14));
        c.setBackground(shape(WHITE, 16));
        c.setElevation(dp(2));

        TextView heading = text(title, 15, true, GREEN);
        c.addView(heading);

        space(c, 7);
        TextView description = text(detail, 13, false, DARK);
        description.setGravity(Gravity.TOP);
        c.addView(description);

        LinearLayout.LayoutParams lp = params(-1, -2);
        lp.setMargins(0, 0, 0, dp(12));
        body.addView(c, lp);
    }

    void stat(String title, String value, String note) {
        LinearLayout c = column();
        c.setPadding(dp(13), dp(13), dp(10), dp(13));
        c.setBackground(shape(WHITE, 15));
        c.setElevation(dp(2));
        c.addView(text(title, 11, true, MUTED));
        space(c, 6);
        c.addView(text(value, 18, true, GREEN));
        space(c, 4);
        c.addView(text(note, 10, false, MUTED));

        LinearLayout.LayoutParams lp =
            new LinearLayout.LayoutParams(0, -2, 1);
        lp.setMargins(dp(3), dp(3), dp(3), dp(8));
        currentStatRow.addView(c, lp);
    }

    LinearLayout currentStatRow;

    void showHome() {
        base("Dashboard", "Beranda");

        Cursor p = db.products();
        int count = p.getCount();
        p.close();

        Cursor low = db.lowStock();
        int lowCount = low.moveToFirst() ? low.getInt(0) : 0;
        low.close();

        Cursor report = db.report();
        int trx = 0;
        double omzet = 0;

        if (report.moveToFirst()) {
            trx = report.getInt(0);
            omzet = report.getDouble(1);
        }
        report.close();

        currentStatRow = row();
        stat("OMZET HARI INI", money(omzet), "Penjualan hari ini");
        stat("TRANSAKSI", String.valueOf(trx), "Transaksi hari ini");
        body.addView(currentStatRow);

        currentStatRow = row();
        stat("TOTAL PRODUK", String.valueOf(count), "Produk terdaftar");
        stat("STOK MENIPIS", String.valueOf(lowCount), "Perlu diperiksa");
        body.addView(currentStatRow);

        space(body, 5);

        LinearLayout welcome = column();
        welcome.setPadding(dp(18), dp(18), dp(18), dp(18));
        welcome.setBackground(shape(GREEN, 18));

        welcome.addView(text("Selamat datang di", 13, false,
            Color.rgb(220, 241, 225)));
        space(welcome, 4);
        welcome.addView(text("BIJAK TANI POS", 22, true, WHITE));
        space(welcome, 5);
        welcome.addView(text(
            "Kelola penjualan toko pertanian dengan mudah.",
            12, false, WHITE
        ));

        LinearLayout.LayoutParams wp = params(-1, -2);
        wp.setMargins(0, 0, 0, dp(14));
        body.addView(welcome, wp);

        panel("Status sistem",
            "Mode offline aktif\nData transaksi tersimpan di perangkat\n"
            + "Antrean sinkronisasi: " + db.pendingSync());

        body.addView(button("+ Tambah Produk",
            this::productDialog, true));
        space(body, 8);
        body.addView(button("Mulai Transaksi Kasir",
            this::showCashier, false));
    }
}
