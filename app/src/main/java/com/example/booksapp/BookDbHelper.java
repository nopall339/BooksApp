package com.example.booksapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

/** Database lokal (SQLite) tempat semua buku yang ditambahkan user disimpan. */
public class BookDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "books.db";
    private static final int DB_VERSION = 2;
    private static final String TABLE = "books";
    private static final String[] COLUMNS = {
            "id", "title", "author", "publisher", "published", "pages", "description", "cover_path"
    };

    public BookDbHelper(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "title TEXT NOT NULL, "
                + "author TEXT NOT NULL, "
                + "publisher TEXT, "
                + "published TEXT, "
                + "pages INTEGER DEFAULT 0, "
                + "description TEXT, "
                + "cover_path TEXT, "
                + "created_at INTEGER NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    private ContentValues toValues(ItemData b) {
        ContentValues v = new ContentValues();
        v.put("title", b.itemtitle);
        v.put("author", b.itemAuthor);
        v.put("publisher", b.publisher);
        v.put("published", b.published);
        v.put("pages", b.pages);
        v.put("description", b.itemDesc);
        v.put("cover_path", b.itemImage);
        return v;
    }

    /** Tambah buku baru. Mengembalikan id baru, atau -1 kalau gagal. */
    public long insert(ItemData b) {
        ContentValues v = toValues(b);
        v.put("created_at", System.currentTimeMillis());
        return getWritableDatabase().insert(TABLE, null, v);
    }

    public boolean update(ItemData b) {
        return getWritableDatabase().update(TABLE, toValues(b), "id = ?",
                new String[]{String.valueOf(b.id)}) > 0;
    }

    public void delete(long id) {
        getWritableDatabase().delete(TABLE, "id = ?", new String[]{String.valueOf(id)});
    }

    public ItemData getBook(long id) {
        try (Cursor c = getReadableDatabase().query(TABLE, COLUMNS, "id = ?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            return c.moveToFirst() ? fromCursor(c) : null;
        }
    }

    public int count() {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + TABLE, null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    /** Semua buku (terbaru di atas). query kosong = semua; selain itu cari di judul/penulis/penerbit. */
    public ArrayList<ItemData> getBooks(String query) {
        ArrayList<ItemData> list = new ArrayList<>();
        String selection = null;
        String[] args = null;
        if (query != null && !query.trim().isEmpty()) {
            String like = "%" + query.trim() + "%";
            selection = "title LIKE ? OR author LIKE ? OR publisher LIKE ?";
            args = new String[]{like, like, like};
        }
        try (Cursor c = getReadableDatabase().query(TABLE, COLUMNS, selection, args,
                null, null, "created_at DESC")) {
            while (c.moveToNext()) list.add(fromCursor(c));
        }
        return list;
    }

    private static String str(Cursor c, int i) {
        return c.isNull(i) ? "" : c.getString(i);
    }

    private static ItemData fromCursor(Cursor c) {
        ItemData d = new ItemData();
        d.id = c.getLong(0);
        d.itemtitle = str(c, 1);
        d.itemAuthor = str(c, 2);
        d.publisher = str(c, 3);
        d.published = str(c, 4);
        d.pages = c.getInt(5);
        d.itemDesc = str(c, 6);
        d.itemImage = str(c, 7);
        return d;
    }
}
