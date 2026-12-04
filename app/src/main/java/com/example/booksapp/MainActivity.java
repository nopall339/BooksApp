package com.example.booksapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements itemAdapter.Listener {

    private TextInputEditText editSearch;
    private RecyclerView recyclerView;
    private TextView textCount;
    private TextView textEmpty;

    private final ArrayList<ItemData> values = new ArrayList<>();
    private itemAdapter adapter;
    private BookDbHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return windowInsets;
        });

        db = new BookDbHelper(this);

        editSearch = findViewById(R.id.edit_query);
        recyclerView = findViewById(R.id.recycler_view);
        textCount = findViewById(R.id.text_count);
        textEmpty = findViewById(R.id.text_empty);
        ExtendedFloatingActionButton fabAdd = findViewById(R.id.fab_add);

        adapter = new itemAdapter(this, values, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Cari langsung saat mengetik
        editSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) { loadBooks(); }
        });

        fabAdd.setOnClickListener(v -> startActivity(new Intent(this, EditorActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBooks();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        db.close();
    }

    private void loadBooks() {
        String q = editSearch.getText() == null ? "" : editSearch.getText().toString().trim();
        values.clear();
        values.addAll(db.getBooks(q));
        adapter.notifyDataSetChanged();

        int total = db.count();
        textCount.setText(getString(R.string.book_count, total));

        if (values.isEmpty()) {
            textEmpty.setText(q.isEmpty() ? R.string.no_books : R.string.no_results);
            textEmpty.setVisibility(View.VISIBLE);
        } else {
            textEmpty.setVisibility(View.GONE);
        }
    }

    @Override
    public void onBookClick(ItemData book) {
        Intent intent = new Intent(this, DetailActivity.class);
        intent.putExtra(DetailActivity.EXTRA_BOOK_ID, book.id);
        startActivity(intent);
    }
}
