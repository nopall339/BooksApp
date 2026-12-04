package com.example.booksapp;

import java.io.Serializable;

/** Data satu buku yang diinput manual oleh user. */
public class ItemData implements Serializable {
    private static final long serialVersionUID = 1L;

    public long id = 0;
    public String itemtitle = "";
    public String itemAuthor = "";
    /** Path file cover di penyimpanan aplikasi (kosong = tanpa cover). */
    public String itemImage = "";
    public String itemDesc = "";
    public String publisher = "";
    /** Tahun terbit, mis. "2005". */
    public String published = "";
    public int pages = 0;

    /** Contoh: "Gramedia • 2005". Kosong kalau tidak ada data. */
    public String getMeta() {
        StringBuilder sb = new StringBuilder();
        if (publisher != null && !publisher.isEmpty()) sb.append(publisher);
        if (published != null && !published.isEmpty()) {
            if (sb.length() > 0) sb.append(" • ");
            sb.append(published);
        }
        return sb.toString();
    }
}
