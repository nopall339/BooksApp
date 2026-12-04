package com.example.booksapp;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;

/** Form tambah buku baru (tanpa extra) atau edit buku (dengan EXTRA_BOOK_ID). */
public class EditorActivity extends AppCompatActivity {

    public static final String EXTRA_BOOK_ID = "book_id";

    private BookDbHelper db;
    private long bookId = 0;
    private String originalCover = "";
    private String coverPath = "";
    private boolean saved = false;

    private ImageView imgCover;
    private View btnRemoveCover;
    private TextInputLayout layoutTitle;
    private TextInputLayout layoutAuthor;
    private TextInputLayout layoutYear;
    private TextInputLayout layoutPages;
    private TextInputEditText editTitle;
    private TextInputEditText editAuthor;
    private TextInputEditText editPublisher;
    private TextInputEditText editYear;
    private TextInputEditText editPages;
    private TextInputEditText editDesc;

    private final ActivityResultLauncher<String> pickImage =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::onImagePicked);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_editor);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.editor_root), (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return windowInsets;
        });

        db = new BookDbHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        imgCover = findViewById(R.id.img_cover_edit);
        btnRemoveCover = findViewById(R.id.btn_remove_cover);
        layoutTitle = findViewById(R.id.layout_title);
        layoutAuthor = findViewById(R.id.layout_author);
        layoutYear = findViewById(R.id.layout_year);
        layoutPages = findViewById(R.id.layout_pages);
        editTitle = findViewById(R.id.edit_title);
        editAuthor = findViewById(R.id.edit_author);
        editPublisher = findViewById(R.id.edit_publisher);
        editYear = findViewById(R.id.edit_year);
        editPages = findViewById(R.id.edit_pages);
        editDesc = findViewById(R.id.edit_desc);

        bookId = getIntent().getLongExtra(EXTRA_BOOK_ID, 0);
        if (bookId != 0) {
            ItemData b = db.getBook(bookId);
            if (b == null) {
                finish();
                return;
            }
            toolbar.setTitle(R.string.edit_book);
            editTitle.setText(b.itemtitle);
            editAuthor.setText(b.itemAuthor);
            editPublisher.setText(b.publisher);
            editYear.setText(b.published);
            editPages.setText(b.pages > 0 ? String.valueOf(b.pages) : "");
            editDesc.setText(b.itemDesc);
            originalCover = b.itemImage == null ? "" : b.itemImage;
            coverPath = originalCover;
        } else {
            toolbar.setTitle(R.string.add_book);
        }
        showCover();

        findViewById(R.id.btn_pick_cover).setOnClickListener(v -> pickImage.launch("image/*"));
        imgCover.setOnClickListener(v -> pickImage.launch("image/*"));
        btnRemoveCover.setOnClickListener(v -> {
            discardPickedCover();
            coverPath = "";
            showCover();
        });
        findViewById(R.id.btn_save_book).setOnClickListener(v -> saveBook());
    }

    private void onImagePicked(Uri uri) {
        if (uri == null) return;
        String path = CoverStore.saveFromUri(this, uri);
        if (path == null) {
            Toast.makeText(this, R.string.cover_failed, Toast.LENGTH_SHORT).show();
            return;
        }
        discardPickedCover();
        coverPath = path;
        showCover();
    }

    /** Hapus cover pilihan sementara (yang belum disimpan), cover asli buku jangan disentuh. */
    private void discardPickedCover() {
        if (!coverPath.isEmpty() && !coverPath.equals(originalCover)) {
            CoverStore.delete(coverPath);
        }
    }

    private void showCover() {
        if (!coverPath.isEmpty()) {
            Glide.with(this)
                    .load(new File(coverPath))
                    .placeholder(R.drawable.bg_cover_placeholder)
                    .error(R.drawable.bg_cover_placeholder)
                    .into(imgCover);
            btnRemoveCover.setVisibility(View.VISIBLE);
        } else {
            Glide.with(this).clear(imgCover);
            imgCover.setImageResource(R.drawable.bg_cover_placeholder);
            btnRemoveCover.setVisibility(View.GONE);
        }
    }

    private static String text(TextInputEditText e) {
        return e.getText() == null ? "" : e.getText().toString().trim();
    }

    private void saveBook() {
        String title = text(editTitle);
        String author = text(editAuthor);
        String year = text(editYear);
        String pagesStr = text(editPages);

        layoutTitle.setError(null);
        layoutAuthor.setError(null);
        layoutYear.setError(null);
        layoutPages.setError(null);

        boolean ok = true;
        if (title.isEmpty()) {
            layoutTitle.setError(getString(R.string.error_required));
            ok = false;
        }
        if (author.isEmpty()) {
            layoutAuthor.setError(getString(R.string.error_required));
            ok = false;
        }
        if (!year.isEmpty() && !year.matches("\\d{4}")) {
            layoutYear.setError(getString(R.string.error_year));
            ok = false;
        }
        int pages = 0;
        if (!pagesStr.isEmpty()) {
            try {
                pages = Integer.parseInt(pagesStr);
            } catch (NumberFormatException e) {
                layoutPages.setError(getString(R.string.error_pages));
                ok = false;
            }
        }
        if (!ok) return;

        ItemData b = new ItemData();
        b.id = bookId;
        b.itemtitle = title;
        b.itemAuthor = author;
        b.publisher = text(editPublisher);
        b.published = year;
        b.pages = pages;
        b.itemDesc = text(editDesc);
        b.itemImage = coverPath;

        boolean success;
        if (bookId == 0) {
            success = db.insert(b) != -1;
        } else {
            success = db.update(b);
        }
        if (!success) {
            Toast.makeText(this, R.string.save_failed, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!originalCover.isEmpty() && !originalCover.equals(coverPath)) {
            CoverStore.delete(originalCover);
        }
        saved = true;
        Toast.makeText(this, R.string.book_saved, Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (!saved) discardPickedCover();
        if (db != null) db.close();
    }
}
