
package id.co.bijaktani;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteStatement;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "bijak_tani.db";
    private static final int DB_VERSION = 1;

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    public static class CartLine {
        public long id;
        public String name;
        public double qty;
        public double price;
        public double cost;

        public CartLine(long id, String name, double qty,
                        double price, double cost) {
            this.id = id;
            this.name = name;
            this.qty = qty;
            this.price = price;
            this.cost = cost;
        }
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE products (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "code TEXT UNIQUE," +
                "name TEXT NOT NULL," +
                "category TEXT," +
                "unit TEXT," +
                "cost REAL DEFAULT 0," +
                "store_price REAL DEFAULT 0," +
                "public_price REAL DEFAULT 0," +
                "stock REAL DEFAULT 0," +
                "min_stock REAL DEFAULT 0)");

        db.execSQL("CREATE TABLE sales (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "created_at TEXT," +
                "customer_type TEXT," +
                "subtotal REAL DEFAULT 0," +
                "discount REAL DEFAULT 0," +
                "total REAL DEFAULT 0," +
                "cash REAL DEFAULT 0," +
                "change_amount REAL DEFAULT 0)");

        db.execSQL("CREATE TABLE sale_items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "sale_id INTEGER," +
                "product_id INTEGER," +
                "product_name TEXT," +
                "qty REAL," +
                "price REAL," +
                "cost REAL," +
                "subtotal REAL)");

        db.execSQL("CREATE TABLE sync_queue (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "table_name TEXT," +
                "record_id INTEGER," +
                "created_at TEXT)");

        insertSample(db);
    }

    private void insertSample(SQLiteDatabase db) {
        addSample(db, "P001", "Pupuk NPK", "Pupuk",
                "kg", 10000, 12000, 13000, 50, 5);

        addSample(db, "P002", "Pupuk Urea", "Pupuk",
                "kg", 9000, 11000, 12000, 40, 5);

        addSample(db, "B001", "Benih Cabai", "Benih",
                "bungkus", 5000, 6500, 7000, 30, 5);

        addSample(db, "O001", "Pestisida", "Obat Pertanian",
                "botol", 15000, 18000, 20000, 20, 3);
    }

    private void addSample(SQLiteDatabase db, String code,
                           String name, String category, String unit,
                           double cost, double store, double pub,
                           double stock, double min) {

        ContentValues v = new ContentValues();
        v.put("code", code);
        v.put("name", name);
        v.put("category", category);
        v.put("unit", unit);
        v.put("cost", cost);
        v.put("store_price", store);
        v.put("public_price", pub);
        v.put("stock", stock);
        v.put("min_stock", min);

        db.insert("products", null, v);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {
        // Pertahankan data database saat upgrade.
    }

    public Cursor products() {
        return getReadableDatabase().rawQuery(
                "SELECT id,code,name,category,unit,cost," +
                "store_price,public_price,stock,min_stock " +
                "FROM products ORDER BY name ASC", null);
    }

    public Cursor lowStock() {
        return getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM products WHERE stock <= min_stock",
                null);
    }

    public int pendingSync() {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM sync_queue", null);

        int count = 0;
        if (c.moveToFirst()) {
            count = c.getInt(0);
        }
        c.close();
        return count;
    }

    public void saveProduct(long id, String code, String name,
                            String category, String unit,
                            double cost, double store, double pub,
                            double stock, double min) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues v = new ContentValues();
        v.put("code", code);
        v.put("name", name);
        v.put("category", category);
        v.put("unit", unit);
        v.put("cost", cost);
        v.put("store_price", store);
        v.put("public_price", pub);
        v.put("stock", stock);
        v.put("min_stock", min);

        long recordId;

        if (id > 0) {
            db.update("products", v, "id=?",
                    new String[]{String.valueOf(id)});
            recordId = id;
        } else {
            recordId = db.insertOrThrow("products", null, v);
        }

        ContentValues q = new ContentValues();
        q.put("table_name", "products");
        q.put("record_id", recordId);
        q.put("created_at", currentDate());

        db.insert("sync_queue", null, q);
    }

    public long checkout(String customerType,
                         ArrayList<CartLine> cart,
                         double discount, double cash) {

        if (cart == null || cart.isEmpty()) {
            throw new IllegalArgumentException("Keranjang masih kosong");
        }

        double subtotal = 0;

        for (CartLine item : cart) {
            if (item.qty <= 0 || item.price < 0) {
                throw new IllegalArgumentException("Jumlah atau harga tidak valid");
            }
            subtotal += item.qty * item.price;
        }

        if (discount < 0 || discount > subtotal) {
            throw new IllegalArgumentException("Diskon tidak valid");
        }

        double total = subtotal - discount;

        if (cash < total) {
            throw new IllegalArgumentException("Uang pembayaran kurang");
        }

        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();

        try {
            ContentValues sale = new ContentValues();
            sale.put("created_at", currentDate());
            sale.put("customer_type", customerType);
            sale.put("subtotal", subtotal);
            sale.put("discount", discount);
            sale.put("total", total);
            sale.put("cash", cash);
            sale.put("change_amount", cash - total);

            long saleId = db.insertOrThrow("sales", null, sale);

            for (CartLine item : cart) {

                SQLiteStatement stmt = db.compileStatement(
                        "UPDATE products SET stock = stock - ? " +
                        "WHERE id = ? AND stock >= ?");

                stmt.bindDouble(1, item.qty);
                stmt.bindLong(2, item.id);
                stmt.bindDouble(3, item.qty);

                int changed = stmt.executeUpdateDelete();
                stmt.close();

                if (changed == 0) {
                    throw new IllegalStateException(
                            "Stok tidak mencukupi: " + item.name);
                }

                ContentValues detail = new ContentValues();
                detail.put("sale_id", saleId);
                detail.put("product_id", item.id);
                detail.put("product_name", item.name);
                detail.put("qty", item.qty);
                detail.put("price", item.price);
                detail.put("cost", item.cost);
                detail.put("subtotal", item.qty * item.price);

                db.insertOrThrow("sale_items", null, detail);
            }

            ContentValues queue = new ContentValues();
            queue.put("table_name", "sales");
            queue.put("record_id", saleId);
            queue.put("created_at", currentDate());

            db.insert("sync_queue", null, queue);

            db.setTransactionSuccessful();
            return saleId;

        } finally {
            db.endTransaction();
        }
    }

    public Cursor sale(long saleId) {
        return getReadableDatabase().rawQuery(
                "SELECT id, created_at, customer_type, subtotal, " +
                "discount, total, cash, change_amount " +
                "FROM sales WHERE id=?",
                new String[]{String.valueOf(saleId)});
    }

    public Cursor saleItems(long saleId) {
        return getReadableDatabase().rawQuery(
                "SELECT product_name, qty, price, subtotal " +
                "FROM sale_items WHERE sale_id=? ORDER BY id ASC",
                new String[]{String.valueOf(saleId)});
    }

    public Cursor report() {
        return getReadableDatabase().rawQuery(
                "SELECT COUNT(*), COALESCE(SUM(total),0) " +
                "FROM sales " +
                "WHERE date(created_at)=date('now','localtime')",
                null);
    }

    public Cursor salesReport(String period) {
        String dateFilter;
        switch (period) {
            case "daily":
                dateFilter = "date(s.created_at)=date('now','localtime')";
                break;
            case "monthly":
                dateFilter = "strftime('%Y-%m',s.created_at)=" +
                        "strftime('%Y-%m','now','localtime')";
                break;
            case "yearly":
                dateFilter = "strftime('%Y',s.created_at)=" +
                        "strftime('%Y','now','localtime')";
                break;
            default:
                throw new IllegalArgumentException(
                        "Periode laporan tidak valid: " + period);
        }

        return getReadableDatabase().rawQuery(
                "SELECT COUNT(s.id), COALESCE(SUM(s.total),0), " +
                "COALESCE(SUM(s.total-COALESCE(costs.total_cost,0)),0) " +
                "FROM sales s " +
                "LEFT JOIN (" +
                "SELECT sale_id, SUM(cost*qty) AS total_cost " +
                "FROM sale_items GROUP BY sale_id" +
                ") costs ON costs.sale_id=s.id " +
                "WHERE " + dateFilter,
                null);
    }

    private String currentDate() {
        return new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()
        ).format(new Date());
    }
}
