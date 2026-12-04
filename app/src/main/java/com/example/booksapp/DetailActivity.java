package com.example.booksapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;

public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_BOOK_ID = "book_id";

    private BookDbHelper db;
    private long bookId;
    private ItemData book;

    private ImageView cover;
    private TextView title;
    private TextView author;
    private TextView meta;
    private TextView desc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detail_root), (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return windowInsets;
        });

        db = new BookDbHelper(this);
        bookId = getIntent().getLongExtra(EXTRA_BOOK_ID, 0);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        cover = findViewById(R.id.detail_cover);
        title = findViewById(R.id.detail_title);
        author = findViewById(R.id.detail_author);
        meta = findViewById(R.id.detail_meta);
        desc = findViewById(R.id.detail_desc);

        findViewById(R.id.btn_edit).setOnClickListener(v -> {
            Intent intent = new Intent(this, EditorActivity.class);
            intent.putExtra(EditorActivity.EXTRA_BOOK_ID, bookId);
            startActivity(intent);
        });
        findViewById(R.id.btn_delete).setOnClickListener(v -> confirmDelete());
    }

    /** Dimuat ulang tiap kembali ke halaman ini, supaya hasil edit langsung terlihat. */
    @Override
    protected void onResume() {
        super.onResume();
        book = db.getBook(bookId);
        if (book == null) {
            finish();
            return;
        }
        bind();
    }

    private void bind() {
        title.setText(book.itemtitle);
        author.setText(book.itemAuthor);

        StringBuilder m = new StringBuilder(book.getMeta());
        if (book.pages > 0) {
            if (m.length() > 0) m.append(" • ");
            m.append(getString(R.string.pages_fmt, book.pages));
        }
        meta.setText(m.toString());
        meta.setVisibility(m.length() == 0 ? View.GONE : View.VISIBLE);

        desc.setText(book.itemDesc == null || book.itemDesc.isEmpty()
                ? getString(R.string.no_description) : book.itemDesc);

        if (book.itemImage != null && !book.itemImage.isEmpty()) {
            Glide.with(this)
                    .load(new File(book.itemImage))
                    .placeholder(R.drawable.bg_cover_placeholder)
                    .error(R.drawable.bg_cover_placeholder)
                    .into(cover);
        } else {
            Glide.with(this).clear(cover);
            cover.setImageResource(R.drawable.bg_cover_placeholder);
        }
    }

    private void confirmDelete() {
        if (book == null) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, book.itemtitle))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    db.delete(book.id);
                    CoverStore.delete(book.itemImage);
                    Toast.makeText(this, R.string.book_deleted, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        db.close();
    }
}
