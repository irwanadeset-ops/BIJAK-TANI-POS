
package id.co.bijaktani;

import android.app.*;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.view.*;
import android.widget.*;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.text.InputType;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {

    DBHelper db;
    LinearLayout root, body;
    LinearLayout currentStatRow;
    WebView printWebView;

    String customerType = "Umum";
    ArrayList<DBHelper.CartLine> cart = new ArrayList<>();

    final int GREEN = Color.rgb(20, 91, 58);
    final int DARK_GREEN = Color.rgb(12, 62, 41);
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
        return (int) (value *
            getResources().getDisplayMetrics().density + 0.5f);
    }

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    TextView text(String value, int size,
                  boolean bold, int color) {

        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);

        if (bold) {
            t.setTypeface(null, Typeface.BOLD);
        }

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

    void space(LinearLayout target, int height) {
        View v = new View(this);
        target.addView(v, params(1, dp(height)));
    }

    Button button(String label, Runnable action,
                  boolean primary) {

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

    String money(double value) {
        return rupiah.format(value).replace(",00", "");
    }

    double number(String value) {
        try {
            return Double.parseDouble(
                value.trim().replace(",", ".")
            );
        } catch (Exception e) {
            return 0;
        }
    }

    EditText field(String hint, String value,
                   boolean numeric) {

        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setTextSize(14);
        e.setHint(hint);

        if (numeric) {
            e.setInputType(
                InputType.TYPE_CLASS_NUMBER |
                InputType.TYPE_NUMBER_FLAG_DECIMAL
            );
        }

        if (value != null) {
            e.setText(value);
        }

        return e;
    }

    void base(String title, String active) {

        root = column();
        root.setBackgroundColor(LIGHT);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(
                view.getPaddingLeft(),
                insets.getSystemWindowInsetTop(),
                view.getPaddingRight(),
                insets.getSystemWindowInsetBottom()
            );
            return insets;
        });
        setContentView(root);

        LinearLayout header = column();
        header.setPadding(
            dp(20), dp(17), dp(20), dp(18)
        );
        header.setBackground(shape(DARK_GREEN, 0));

        header.addView(
            text("BIJAK TANI", 23, true, WHITE)
        );

        header.addView(
            text("POINT OF SALE  |  TOKO PERTANIAN",
                10, true, Color.rgb(204, 231, 211))
        );

        root.addView(header, params(-1, -2));

        LinearLayout titleBox = column();
        titleBox.setPadding(
            dp(18), dp(15), dp(18), dp(8)
        );
        titleBox.setBackgroundColor(WHITE);

        titleBox.addView(
            text(title, 20, true, DARK)
        );

        root.addView(titleBox);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(LIGHT);

        body = column();
        body.setPadding(
            dp(16), dp(5), dp(16), dp(22)
        );
        body.setBackgroundColor(LIGHT);

        scroll.addView(body);

        root.addView(
            scroll,
            new LinearLayout.LayoutParams(-1, 0, 1)
        );

        LinearLayout nav = row();
        nav.setBackgroundColor(WHITE);
        nav.setPadding(
            dp(4), dp(7), dp(4), dp(7)
        );
        nav.setElevation(dp(8));

        addNav(nav, "Beranda", active, this::showHome);
        addNav(nav, "Kasir", active, this::showCashier);
        addNav(nav, "Produk", active, this::showProducts);
        addNav(nav, "Laporan", active, this::showReports);

        root.addView(nav, params(-1, -2));
    }

    void addNav(LinearLayout nav, String label,
                String active, Runnable action) {

        TextView t = text(label, 11, true,
            label.equals(active) ? GREEN : MUTED);

        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(3), dp(10), dp(3), dp(10));

        if (label.equals(active)) {
            t.setBackground(shape(LIGHT, 12));
        }

        t.setOnClickListener(v -> action.run());

        nav.addView(
            t, new LinearLayout.LayoutParams(0, -2, 1)
        );
    }

    void panel(String title, String detail) {

        LinearLayout c = column();
        c.setPadding(
            dp(16), dp(14), dp(16), dp(14)
        );
        c.setBackground(shape(WHITE, 16));
        c.setElevation(dp(2));

        c.addView(text(title, 15, true, GREEN));
        space(c, 7);

        TextView description = text(
            detail, 13, false, DARK
        );
        description.setGravity(Gravity.TOP);

        c.addView(description);

        LinearLayout.LayoutParams lp = params(-1, -2);
        lp.setMargins(0, 0, 0, dp(12));

        body.addView(c, lp);
    }

    void stat(String title, String value, String note) {

        LinearLayout c = column();
        c.setPadding(
            dp(13), dp(13), dp(10), dp(13)
        );
        c.setBackground(shape(WHITE, 15));
        c.setElevation(dp(2));

        c.addView(text(title, 11, true, MUTED));
        space(c, 6);
        c.addView(text(value, 18, true, GREEN));
        space(c, 4);
        c.addView(text(note, 10, false, MUTED));

        LinearLayout.LayoutParams lp =
            new LinearLayout.LayoutParams(0, -2, 1);

        lp.setMargins(
            dp(3), dp(3), dp(3), dp(8)
        );

        currentStatRow.addView(c, lp);
    }

    // ================= DASHBOARD =================

    void showHome() {

        base("Dashboard", "Beranda");

        Cursor p = db.products();
        int count = p.getCount();
        p.close();

        Cursor low = db.lowStock();
        int lowCount = low.moveToFirst()
            ? low.getInt(0) : 0;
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
        stat("OMZET HARI INI", money(omzet),
            "Penjualan hari ini");
        stat("TRANSAKSI", String.valueOf(trx),
            "Transaksi hari ini");
        body.addView(currentStatRow);

        currentStatRow = row();
        stat("TOTAL PRODUK", String.valueOf(count),
            "Produk terdaftar");
        stat("STOK MENIPIS", String.valueOf(lowCount),
            "Perlu diperiksa");
        body.addView(currentStatRow);

        space(body, 5);

        FrameLayout welcome = new FrameLayout(this);
        welcome.setBackground(shape(GREEN, 18));
        welcome.setClipToOutline(true);

        ImageView landscape = new ImageView(this);
        landscape.setImageResource(R.drawable.field_mountains);
        landscape.setScaleType(ImageView.ScaleType.CENTER_CROP);
        welcome.addView(
            landscape, new FrameLayout.LayoutParams(-1, -1)
        );

        View shade = new View(this);
        shade.setBackground(shape(Color.argb(120, 7, 43, 27), 18));
        welcome.addView(
            shade, new FrameLayout.LayoutParams(-1, -1)
        );

        LinearLayout welcomeText = column();
        welcomeText.setPadding(
            dp(18), dp(18), dp(18), dp(18)
        );

        welcomeText.addView(
            text("Selamat datang di", 13, false,
                Color.rgb(220, 241, 225))
        );

        space(welcomeText, 4);

        welcomeText.addView(
            text("BIJAK TANI POS", 22, true, WHITE)
        );

        space(welcomeText, 5);

        welcomeText.addView(
            text("Kelola penjualan toko pertanian dengan mudah.",
                12, false, WHITE)
        );

        FrameLayout.LayoutParams welcomeTextParams =
            new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
        welcome.addView(welcomeText, welcomeTextParams);

        LinearLayout.LayoutParams wp = params(-1, -2);
        wp.height = dp(190);
        wp.setMargins(0, 0, 0, dp(14));

        body.addView(welcome, wp);

        panel("Status sistem",
            "Mode offline aktif\n" +
            "Data transaksi tersimpan di perangkat\n" +
            "Antrean sinkronisasi: " + db.pendingSync()
        );

        body.addView(
            button("+ Tambah Produk",
                this::productDialog, true)
        );

        space(body, 8);

        body.addView(
            button("Mulai Transaksi Kasir",
                this::showCashier, false)
        );
    }

    // ================= KASIR =================

    void showCashier() {

        base("Kasir Penjualan", "Kasir");

        TextView customerLabel =
            text("Jenis pelanggan", 14, true, DARK);

        body.addView(customerLabel);
        space(body, 5);

        Spinner customer = new Spinner(this);

        String[] types = {"Umum", "Toko"};

        ArrayAdapter<String> adapter =
            new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                types
            );

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        );

        customer.setAdapter(adapter);
        customer.setSelection(
            customerType.equals("Toko") ? 1 : 0
        );

        customer.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(
                    android.widget.AdapterView<?> parent,
                    View view, int position, long id) {

                    customerType = types[position];
                    cart.clear();
                    renderCart();
                }

                @Override
                public void onNothingSelected(
                    android.widget.AdapterView<?> parent) {}
            }
        );

        body.addView(customer);
        space(body, 12);

        body.addView(
            text("Pilih produk", 16, true, GREEN)
        );

        space(body, 8);

        Cursor products = db.products();

        if (products.moveToFirst()) {
            do {
                long id = products.getLong(0);
                String name = products.getString(2);
                String unit = products.getString(4);
                double cost = products.getDouble(5);

                double price = customerType.equals("Toko")
                    ? products.getDouble(6)
                    : products.getDouble(7);

                double stock = products.getDouble(8);

                LinearLayout item = row();
                item.setPadding(
                    dp(12), dp(10), dp(8), dp(10)
                );
                item.setBackground(shape(WHITE, 12));

                LinearLayout info = column();

                info.addView(
                    text(name, 14, true, DARK)
                );

                info.addView(
                    text(money(price) + " / " + unit +
                        "  •  Stok: " + stock,
                        11, false, MUTED)
                );

                item.addView(
                    info,
                    new LinearLayout.LayoutParams(0, -2, 1)
                );

                item.addView(
                    button("+", () -> addCart(
                        id, name, cost, price, stock
                    ), true)
                );

                LinearLayout.LayoutParams lp =
                    params(-1, -2);

                lp.setMargins(0, 0, 0, dp(8));

                body.addView(item, lp);

            } while (products.moveToNext());
        } else {
            panel("Belum ada produk",
                "Tambahkan produk terlebih dahulu.");
        }

        products.close();

        space(body, 10);

        body.addView(
            text("Keranjang Belanja", 17, true, GREEN)
        );

        space(body, 8);

        renderCart();
    }

    void addCart(long id, String name,
                 double cost, double price,
                 double stock) {

        for (DBHelper.CartLine item : cart) {
            if (item.id == id) {
                if (item.qty + 1 > stock) {
                    toast("Stok tidak mencukupi");
                    return;
                }

                item.qty++;
                renderCart();
                return;
            }
        }

        if (stock < 1) {
            toast("Stok produk habis");
            return;
        }

        cart.add(
            new DBHelper.CartLine(
                id, name, 1, price, cost
            )
        );

        renderCart();
    }

    void renderCart() {

        if (body == null) return;

        // Cari dan tampilkan keranjang pada halaman kasir.
        TextView empty = text(
            cart.isEmpty()
                ? "Keranjang masih kosong"
                : "Jumlah item: " + cart.size(),
            13, false, MUTED
        );

        body.addView(empty);

        double total = 0;

        for (DBHelper.CartLine item : cart) {

            double subtotal = item.qty * item.price;
            total += subtotal;

            LinearLayout r = row();

            LinearLayout info = column();

            info.addView(
                text(item.name, 13, true, DARK)
            );

            info.addView(
                text(item.qty + " x " + money(item.price),
                    11, false, MUTED)
            );

            r.addView(
                info,
                new LinearLayout.LayoutParams(0, -2, 1)
            );

            r.addView(
                text(money(subtotal), 12, true, GREEN)
            );

            r.addView(
                button("-", () -> {
                    item.qty--;
                    if (item.qty <= 0) {
                        cart.remove(item);
                    }
                    showCashier();
                }, false)
            );

            body.addView(r);
        }

        space(body, 10);

        panel("TOTAL BELANJA", money(total));

        body.addView(
            button("Bayar Sekarang",
                this::payment, true)
        );
    }

    void payment() {

        if (cart.isEmpty()) {
            toast("Keranjang masih kosong");
            return;
        }

        double subtotal = 0;

        for (DBHelper.CartLine item : cart) {
            subtotal += item.qty * item.price;
        }
        final double finalSubtotal = subtotal;

        LinearLayout form = column();
        form.setPadding(dp(10), dp(5), dp(10), dp(5));

        form.addView(
            text("Total: " + money(subtotal),
                16, true, GREEN)
        );

        EditText discount = field(
            "Diskon (Rp)", "0", true
        );

        EditText cash = field(
            "Uang diterima (Rp)", "", true
        );

        form.addView(discount);
        form.addView(cash);

        new AlertDialog.Builder(this)
            .setTitle("Pembayaran")
            .setView(form)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan Transaksi",
                (dialog, which) -> {

                    double disc = number(
                        discount.getText().toString()
                    );

                    double paid = number(
                        cash.getText().toString()
                    );

                    try {
                        long saleId = db.checkout(
                            customerType, cart, disc, paid
                        );

                        double change = paid -
                            (finalSubtotal - disc);

                        cart.clear();

                        new AlertDialog.Builder(this)
                            .setTitle("Transaksi Berhasil")
                            .setMessage(
                                "Kembalian: " + money(change)
                            )
                            .setPositiveButton("Cetak Nota",
                                (d, w) -> {
                                    showHome();
                                    printReceipt(saleId);
                                })
                            .setNegativeButton("Selesai",
                                (d, w) -> showHome())
                            .show();

                    } catch (Exception e) {
                        toast(e.getMessage());
                    }
                })
            .show();
    }

    void printReceipt(long saleId) {
        Cursor sale = db.sale(saleId);

        if (!sale.moveToFirst()) {
            sale.close();
            toast("Data transaksi tidak ditemukan");
            return;
        }

        String date = sale.getString(1);
        String customer = sale.getString(2);
        double subtotal = sale.getDouble(3);
        double discount = sale.getDouble(4);
        double total = sale.getDouble(5);
        double cash = sale.getDouble(6);
        double change = sale.getDouble(7);
        sale.close();

        StringBuilder html = new StringBuilder();
        html.append("<!doctype html><html><head><meta charset=\"utf-8\">")
            .append("<style>")
            .append("@page{margin:3mm}")
            .append("body{font-family:monospace;font-size:12px;width:74mm}")
            .append("h2,p{text-align:center;margin:4px 0}")
            .append("table{width:100%;border-collapse:collapse}")
            .append("td{padding:3px 0;vertical-align:top}")
            .append(".right{text-align:right}")
            .append(".line{border-top:1px dashed #000}")
            .append("</style></head><body>")
            .append("<h2>BIJAK TANI</h2>")
            .append("<p>NOTA PENJUALAN</p>")
            .append("<p>#").append(saleId).append("</p>")
            .append("<p>").append(htmlEscape(date)).append("</p>")
            .append("<p>Pelanggan: ").append(htmlEscape(customer))
            .append("</p><table>");

        Cursor items = db.saleItems(saleId);
        if (items.moveToFirst()) {
            do {
                html.append("<tr><td colspan=\"2\">")
                    .append(htmlEscape(items.getString(0)))
                    .append("</td></tr><tr><td>")
                    .append(items.getDouble(1)).append(" x ")
                    .append(money(items.getDouble(2)))
                    .append("</td><td class=\"right\">")
                    .append(money(items.getDouble(3)))
                    .append("</td></tr>");
            } while (items.moveToNext());
        }
        items.close();

        html.append("<tr class=\"line\"><td>Subtotal</td><td class=\"right\">")
            .append(money(subtotal))
            .append("</td></tr><tr><td>Diskon</td><td class=\"right\">")
            .append(money(discount))
            .append("</td></tr><tr><td><b>Total</b></td><td class=\"right\"><b>")
            .append(money(total))
            .append("</b></td></tr><tr><td>Tunai</td><td class=\"right\">")
            .append(money(cash))
            .append("</td></tr><tr><td>Kembalian</td><td class=\"right\">")
            .append(money(change))
            .append("</td></tr></table><p>Terima kasih</p></body></html>");

        PrintManager printManager =
            (PrintManager) getSystemService(PRINT_SERVICE);
        if (printManager == null) {
            toast("Layanan cetak tidak tersedia");
            return;
        }

        String jobName = "Nota BIJAK TANI #" + saleId;
        printWebView = new WebView(this);
        printWebView.setWebViewClient(new WebViewClient() {
            private boolean printStarted;

            @Override
            public void onPageFinished(WebView view, String url) {
                if (printStarted) return;
                printStarted = true;
                PrintDocumentAdapter adapter =
                    view.createPrintDocumentAdapter(jobName);
                printManager.print(
                    jobName,
                    adapter,
                    new PrintAttributes.Builder()
                        .setMediaSize(
                            PrintAttributes.MediaSize.UNKNOWN_PORTRAIT)
                        .build()
                );
            }
        });
        printWebView.loadDataWithBaseURL(
            null, html.toString(), "text/HTML", "UTF-8", null
        );
    }

    String htmlEscape(String value) {
        return value == null ? "" : value
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }

    // ================= PRODUK =================

    void showProducts() {

        base("Manajemen Produk", "Produk");

        body.addView(
            button("+ Tambah Produk",
                this::productDialog, true)
        );

        space(body, 12);

        Cursor c = db.products();

        if (c.moveToFirst()) {

            do {
                long id = c.getLong(0);
                String code = c.getString(1);
                String name = c.getString(2);
                String category = c.getString(3);
                String unit = c.getString(4);
                double cost = c.getDouble(5);
                double store = c.getDouble(6);
                double pub = c.getDouble(7);
                double stock = c.getDouble(8);
                double min = c.getDouble(9);

                LinearLayout card = column();

                card.setPadding(
                    dp(14), dp(12), dp(14), dp(12)
                );
                card.setBackground(shape(WHITE, 14));
                card.setElevation(dp(2));

                card.addView(
                    text(name, 15, true, GREEN)
                );

                card.addView(
                    text("Kode: " + code +
                        "  •  " + category,
                        11, false, MUTED)
                );

                card.addView(
                    text("Stok: " + stock + " " + unit,
                        13, true, DARK)
                );

                card.addView(
                    text("Harga toko: " + money(store) +
                        "\nHarga umum: " + money(pub),
                        12, false, DARK)
                );

                if (stock <= min) {
                    card.addView(
                        text("PERINGATAN STOK MENIPIS",
                            11, true, Color.RED)
                    );
                }

                space(card, 7);

                card.addView(
                    button("Edit Produk",
                        () -> productDialog(
                            id, code, name, category, unit,
                            cost, store, pub, stock, min
                        ), false)
                );

                LinearLayout.LayoutParams lp =
                    params(-1, -2);

                lp.setMargins(0, 0, 0, dp(10));

                body.addView(card, lp);

            } while (c.moveToNext());

        } else {
            panel("Belum ada produk",
                "Silakan tambahkan produk.");
        }

        c.close();
    }

    void productDialog() {
        productDialog(
            0, "", "", "", "kg",
            0, 0, 0, 0, 0
        );
    }

    void productDialog(
        long id,
        String code,
        String name,
        String category,
        String unit,
        double cost,
        double store,
        double pub,
        double stock,
        double min
    ) {

        LinearLayout form = column();

        form.setPadding(
            dp(16), dp(5), dp(16), dp(5)
        );

        EditText fCode = field("Kode produk", code, false);
        EditText fName = field("Nama produk", name, false);
        EditText fCategory = field("Kategori", category, false);
        EditText fUnit = field("Satuan (kg, botol, dll)", unit, false);

        EditText fCost = field("Harga modal", String.valueOf(cost), true);
        EditText fStore = field("Harga toko", String.valueOf(store), true);
        EditText fPublic = field("Harga umum", String.valueOf(pub), true);
        EditText fStock = field("Jumlah stok", String.valueOf(stock), true);
        EditText fMin = field("Stok minimum", String.valueOf(min), true);

        form.addView(fCode);
        form.addView(fName);
        form.addView(fCategory);
        form.addView(fUnit);
        form.addView(fCost);
        form.addView(fStore);
        form.addView(fPublic);
        form.addView(fStock);
        form.addView(fMin);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(form);

        new AlertDialog.Builder(this)
            .setTitle(id > 0 ? "Edit Produk" : "Tambah Produk")
            .setView(scroll)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan",
                (dialog, which) -> {

                    String productCode =
                        fCode.getText().toString().trim();

                    String productName =
                        fName.getText().toString().trim();

                    if (productCode.isEmpty() ||
                        productName.isEmpty()) {
                        toast("Kode dan nama produk wajib diisi");
                        return;
                    }

                    try {
                        db.saveProduct(
                            id,
                            productCode,
                            productName,
                            fCategory.getText().toString().trim(),
                            fUnit.getText().toString().trim(),
                            number(fCost.getText().toString()),
                            number(fStore.getText().toString()),
                            number(fPublic.getText().toString()),
                            number(fStock.getText().toString()),
                            number(fMin.getText().toString())
                        );

                        toast("Produk berhasil disimpan");
                        showProducts();

                    } catch (Exception e) {
                        toast("Gagal menyimpan: " + e.getMessage());
                    }
                })
            .show();
    }

    // ================= LAPORAN =================

    void showReports() {

        base("Laporan Penjualan", "Laporan");

        addReportPeriod("daily", "Laporan Harian (Hari Ini)");
        addReportPeriod("monthly", "Laporan Bulanan (Bulan Ini)");
        addReportPeriod("yearly", "Laporan Tahunan (Tahun Ini)");
        panel("Perhitungan Laba",
            "Laba kotor = total penjualan setelah diskon dikurangi " +
            "modal barang. Belum termasuk biaya operasional."
        );

        body.addView(
            text("Riwayat Transaksi",
                17, true, GREEN)
        );

        space(body, 8);

        SQLiteDatabase database =
            db.getReadableDatabase();

        Cursor sales = database.rawQuery(
            "SELECT s.id, s.created_at, s.customer_type, " +
            "s.subtotal, s.discount, s.total, " +
            "(s.total-COALESCE((" +
            "SELECT SUM(i.cost*i.qty) FROM sale_items i " +
            "WHERE i.sale_id=s.id),0)) " +
            "FROM sales s ORDER BY s.id DESC LIMIT 50",
            null
        );

        if (sales.moveToFirst()) {

            do {
                long id = sales.getLong(0);
                String date = sales.getString(1);
                String type = sales.getString(2);
                double subtotal = sales.getDouble(3);
                double discount = sales.getDouble(4);
                double total = sales.getDouble(5);
                double profit = sales.getDouble(6);

                LinearLayout transaction = column();
                transaction.setPadding(
                    dp(14), dp(12), dp(14), dp(12)
                );
                transaction.setBackground(shape(WHITE, 14));
                transaction.setElevation(dp(2));
                transaction.addView(
                    text("Transaksi #" + id, 15, true, GREEN)
                );
                transaction.addView(
                    text("Tanggal: " + date +
                        "\nPelanggan: " + type +
                        "\nSubtotal: " + money(subtotal) +
                        "\nDiskon: " + money(discount) +
                        "\nTotal: " + money(total) +
                        "\nLaba kotor: " + money(profit),
                        12, false, DARK)
                );
                space(transaction, 8);
                transaction.addView(
                    button("Cetak Nota",
                        () -> printReceipt(id), false)
                );

                LinearLayout.LayoutParams transactionParams =
                    params(-1, -2);
                transactionParams.setMargins(0, 0, 0, dp(10));
                body.addView(transaction, transactionParams);

            } while (sales.moveToNext());

        } else {
            panel("Belum ada transaksi",
                "Transaksi penjualan akan muncul di sini.");
        }

        sales.close();
    }

    void addReportPeriod(String period, String title) {
        Cursor report = db.salesReport(period);

        int count = 0;
        double omzet = 0;
        double profit = 0;

        if (report.moveToFirst()) {
            count = report.getInt(0);
            omzet = report.getDouble(1);
            profit = report.getDouble(2);
        }
        report.close();

        panel(title,
            "Jumlah transaksi: " + count +
            "\nOmzet: " + money(omzet) +
            "\nLaba kotor: " + money(profit)
        );
    }

    void toast(String message) {
        Toast.makeText(
            this, message, Toast.LENGTH_LONG
        ).show();
    }
}
