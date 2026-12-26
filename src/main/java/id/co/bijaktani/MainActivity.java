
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

        TextView subtitle = text("POINT OF SALE  |  TOKO PERTANIAN", 10, true,
            Color.rgb(204, 231, 211));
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

        root.addView(scroll, new LinearLayout.LayoutParams(
            -1, 0, 1
        ));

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
            new LinearLayout.LayoutParams(0, -1, 1);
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
        welcome.addView(text("Kelola penjualan toko pertanian dengan mudah.",
            12, false, WHITE));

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

    void showProducts() {
        base("Manajemen Produk", "Produk");

        body.addView(button("+ Tambah Produk",
            this::productDialog, true));
        space(body, 12);

        Cursor c = db.products();

        if (c.getCount() == 0) {
            panel("Belum ada produk",
                "Tekan tombol Tambah Produk untuk mulai memasukkan barang.");
        }

        while (c.moveToNext()) {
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

            String detail =
                "Kode: " + code
                + "\nKategori: " + category
                + "\nSatuan: " + unit
                + "\nHarga modal: " + money(cost)
                + "\nHarga toko: " + money(store)
                + "\nHarga umum: " + money(pub)
                + "\nStok: " + stock + " " + unit;

            if (stock <= min) {
                detail += "\nPERHATIAN: STOK MINIMUM";
            }

            panel(name, detail);

            LinearLayout.LayoutParams lp = params(-1, -2);
            lp.setMargins(0, 0, 0, dp(12));

            body.addView(button("Edit Produk",
                () -> productDialog(id, code, name, category, unit,
                    cost, store, pub, stock, min), false), lp);
        }

        c.close();
    }

    void productDialog() {
        productDialog(0, "", "", "", "pcs", 0, 0, 0, 0, 0);
    }

    void productDialog(long id, String code, String name,
                       String category, String unit,
                       double cost, double store, double pub,
                       double stock, double min) {

        LinearLayout form = column();
        form.setPadding(dp(12), dp(5), dp(12), dp(5));

        EditText eCode = field(form, "Kode barang", code, false);
        EditText eName = field(form, "Nama barang", name, false);
        EditText eCat = field(form, "Kategori", category, false);
        EditText eUnit = field(form, "Satuan", unit, false);
        EditText eCost = field(form, "Harga modal", String.valueOf(cost), true);
        EditText eStore = field(form, "Harga toko", String.valueOf(store), true);
        EditText ePub = field(form, "Harga umum", String.valueOf(pub), true);
        EditText eStock = field(form, "Stok", String.valueOf(stock), true);
        EditText eMin = field(form, "Batas stok minimum", String.valueOf(min), true);

        ScrollView sc = new ScrollView(this);
        sc.addView(form);

        new AlertDialog.Builder(this)
            .setTitle(id > 0 ? "Edit Produk" : "Tambah Produk")
            .setView(sc)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", (d, w) -> {
                try {
                    if (eName.getText().toString().trim().isEmpty()) {
                        toast("Nama produk harus diisi");
                        return;
                    }

                    db.saveProduct(
                        id,
                        eCode.getText().toString().trim(),
                        eName.getText().toString().trim(),
                        eCat.getText().toString().trim(),
                        eUnit.getText().toString().trim(),
                        num(eCost), num(eStore), num(ePub),
                        num(eStock), num(eMin)
                    );

                    toast("Produk berhasil disimpan");
                    showProducts();

                } catch (Exception ex) {
                    toast("Gagal menyimpan. Periksa kode barang dan angka.");
                }
            })
            .show();
    }

    EditText field(LinearLayout box, String hint,
                   String value, boolean numeric) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setTextSize(14);
        e.setHint(hint);
        e.setText(value);
        e.setPadding(dp(12), dp(8), dp(12), dp(8));
        e.setBackground(shape(LIGHT, 10));

        if (numeric) {
            e.setInputType(InputType.TYPE_CLASS_NUMBER
                | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        }

        LinearLayout.LayoutParams lp = params(-1, -2);
        lp.setMargins(0, dp(4), 0, dp(7));
        box.addView(e, lp);
        return e;
    }

    double num(EditText e) {
        String s = e.getText().toString().trim();
        return Double.parseDouble(s.isEmpty() ? "0" : s);
    }

    void showCashier() {
        base("Kasir Penjualan", "Kasir");

        panel("Pilih jenis pelanggan",
            "Pilih harga yang akan digunakan untuk transaksi.");

        Spinner type = new Spinner(this);
        String[] types = {"Umum", "Toko"};

        type.setAdapter(new ArrayAdapter<String>(
            this, android.R.layout.simple_spinner_dropdown_item, types
        ));

        type.setSelection(customerType.equals("Toko") ? 1 : 0);

        type.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {
                public void onNothingSelected(
                    android.widget.AdapterView<?> a) {}

                public void onItemSelected(
                    android.widget.AdapterView<?> a,
                    View v, int position, long id) {
                    customerType = types[position];
                }
            }
        );

        body.addView(type);
        space(body, 12);

        body.addView(button("+ Pilih Barang",
            this::chooseProduct, true));

        space(body, 12);
        renderCart();

        space(body, 5);
        body.addView(button("Proses Pembayaran",
            this::payment, true));
    }

    void chooseProduct() {
        Cursor c = db.products();

        ArrayList<Long> ids = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        while (c.moveToNext()) {
            ids.add(c.getLong(0));
            labels.add(c.getString(2) + " | Stok: " + c.getDouble(8));
        }
        c.close();

        if (labels.isEmpty()) {
            toast("Belum ada produk");
            return;
        }

        new AlertDialog.Builder(this)
            .setTitle("Pilih Produk")
            .setItems(labels.toArray(new String[0]), (d, which) -> {
                Cursor p = db.getReadableDatabase().rawQuery(
                    "SELECT id,name,cost,store_price,public_price,stock "
                    + "FROM products WHERE id=?",
                    new String[]{String.valueOf(ids.get(which))}
                );

                if (p.moveToFirst()) {
                    long id = p.getLong(0);
                    String name = p.getString(1);
                    double cost = p.getDouble(2);
                    double price = p.getDouble(
                        customerType.equals("Toko") ? 3 : 4
                    );
                    double stock = p.getDouble(5);

                    if (stock <= 0) {
                        toast("Stok kosong");
                    } else {
                        DBHelper.CartLine found = null;

                        for (DBHelper.CartLine item : cart) {
                            if (item.id == id) found = item;
                        }

                        if (found == null) {
                            cart.add(new DBHelper.CartLine(
                                id, name, 1, price, cost
                            ));
                        } else if (found.qty + 1 > stock) {
                            toast("Jumlah melebihi stok tersedia");
                        } else {
                            found.qty += 1;
                        }

                        showCashier();
                    }
                }

                p.close();
            })
            .show();
    }

    void renderCart() {
        if (cart.isEmpty()) {
            panel("Keranjang Belanja",
                "Belum ada barang yang dipilih. Tekan Pilih Barang untuk memulai.");
            return;
        }

        panel("Keranjang Belanja",
            "Jenis harga: " + customerType + "\n\n" + cartText());

        body.addView(button("Kosongkan Keranjang", () -> {
            cart.clear();
            showCashier();
        }, false));
    }

    String cartText() {
        StringBuilder s = new StringBuilder();
        double total = 0;

        for (DBHelper.CartLine item : cart) {
            double subtotal = item.qty * item.price;

            s.append(item.name)
                .append("\n")
                .append(item.qty)
                .append(" x ")
                .append(money(item.price))
                .append(" = ")
                .append(money(subtotal))
                .append("\n\n");

            total += subtotal;
        }

        s.append("TOTAL BELANJA: ").append(money(total));
        return s.toString();
    }

    void payment() {
        if (cart.isEmpty()) {
            toast("Keranjang masih kosong");
            return;
        }

        double total = 0;
        for (DBHelper.CartLine item : cart) {
            total += item.qty * item.price;
        }

        LinearLayout form = column();
        form.setPadding(dp(14), dp(5), dp(14), dp(5));

        TextView totalText = text(
            "TOTAL: " + money(total), 19, true, GREEN
        );
        form.addView(totalText);
        space(form, 8);

        EditText discount = field(
            form, "Diskon nominal (Rp)", "0", true
        );

        EditText paid = field(
            form, "Uang diterima (Rp)",
            String.valueOf((long) total), true
        );

        new AlertDialog.Builder(this)
            .setTitle("Pembayaran")
            .setView(form)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan Transaksi", (d, w) -> {
                try {
                    double disc = num(discount);
                    double cash = num(paid);

                    if (disc < 0 || disc > total) {
                        toast("Diskon tidak valid");
                        return;
                    }

                    if (cash < total - disc) {
                        toast("Uang diterima kurang");
                        return;
                    }

                    db.checkout(customerType, cart, disc, cash);
                    cart.clear();

                    toast("Transaksi berhasil disimpan");
                    showHome();

                } catch (Exception ex) {
                    toast("Transaksi gagal: " + ex.getMessage());
                }
            })
            .show();
    }

    void showReports() {
        base("Laporan Penjualan", "Laporan");

        Cursor r = db.report();
        int trx = 0;
        double omzet = 0;

        if (r.moveToFirst()) {
            trx = r.getInt(0);
            omzet = r.getDouble(1);
        }
        r.close();

        panel("Ringkasan Hari Ini",
            "Jumlah transaksi: " + trx
            + "\nOmzet penjualan: " + money(omzet));

        Cursor sales = db.getReadableDatabase().rawQuery(
            "SELECT id,created_at,customer_type,total "
            + "FROM sales ORDER BY id DESC LIMIT 50",
            null
        );

        if (sales.getCount() == 0) {
            panel("Belum ada transaksi",
                "Transaksi yang berhasil disimpan akan muncul di sini.");
        }

        while (sales.moveToNext()) {
            panel("Transaksi #" + sales.getLong(0),
                "Tanggal: " + sales.getString(1)
                + "\nJenis harga: " + sales.getString(2)
                + "\nTotal: " + money(sales.getDouble(3)));
        }

        sales.close();

        panel("Status Sinkronisasi",
            "Data menunggu sinkronisasi: " + db.pendingSync()
            + "\nMode offline aktif. Server online perlu dikonfigurasi "
            + "untuk berbagi data antarperangkat.");

        body.addView(button("Ekspor Laporan CSV",
            this::exportCsv, true));
    }

    void exportCsv() {
        try {
            StringBuilder csv = new StringBuilder();
            csv.append("ID,Tanggal,Jenis Harga,Total\n");

            Cursor c = db.getReadableDatabase().rawQuery(
                "SELECT id,created_at,customer_type,total "
                + "FROM sales ORDER BY id DESC",
                null
            );

            while (c.moveToNext()) {
                csv.append(c.getLong(0)).append(",")
                    .append("\"").append(c.getString(1)).append("\"")
                    .append(",")
                    .append(c.getString(2)).append(",")
                    .append(c.getDouble(3)).append("\n");
            }

            c.close();

            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/csv");
            share.putExtra(Intent.EXTRA_TEXT, csv.toString());

            startActivity(Intent.createChooser(
                share, "Bagikan Laporan Penjualan"
            ));

        } catch (Exception e) {
            toast("Ekspor gagal");
        }
    }

    void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
