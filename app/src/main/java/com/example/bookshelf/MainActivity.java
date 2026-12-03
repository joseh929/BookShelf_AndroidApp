package com.example.bookshelf;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText etBookId, etTitle, etAuthor, etYear, etSearchTitle;
    private CheckBox cbAvailable;
    private Button btnAdd, btnDisplay, btnUpdate, btnDelete, btnSearch, btnCount;
    private TextView tvTotalCount, tvHeader;
    private LinearLayout layoutBookList;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);

        initViews();
        animateHeader();
        setupClickListeners();
        updateTotalCount();
        displayBooks(dbHelper.getAllBooks());
    }

    private void initViews() {
        tvHeader = findViewById(R.id.tvHeader);
        etBookId = findViewById(R.id.etBookId);
        etTitle = findViewById(R.id.etTitle);
        etAuthor = findViewById(R.id.etAuthor);
        etYear = findViewById(R.id.etYear);
        etSearchTitle = findViewById(R.id.etSearchTitle);
        cbAvailable = findViewById(R.id.cbAvailable);

        btnAdd = findViewById(R.id.btnAdd);
        btnDisplay = findViewById(R.id.btnDisplay);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnSearch = findViewById(R.id.btnSearch);
        btnCount = findViewById(R.id.btnCount);

        tvTotalCount = findViewById(R.id.tvTotalCount);
        layoutBookList = findViewById(R.id.layoutBookList);
    }

    private void animateHeader() {
        if (tvHeader != null) {
            tvHeader.setAlpha(0f);
            tvHeader.setTranslationY(-30f);
            tvHeader.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(600)
                    .start();
        }
    }

    private void setupClickListeners() {
        btnAdd.setOnClickListener(v -> animateButtonClick(v, this::addBook));
        btnDisplay.setOnClickListener(v -> animateButtonClick(v, () -> {
            List<BookShelf> books = dbHelper.getAllBooks();
            displayBooks(books);
            updateTotalCount();
            Toast.makeText(MainActivity.this, "Displayed " + books.size() + " book(s)", Toast.LENGTH_SHORT).show();
        }));
        btnUpdate.setOnClickListener(v -> animateButtonClick(v, this::updateBook));
        btnDelete.setOnClickListener(v -> animateButtonClick(v, this::deleteBook));
        btnSearch.setOnClickListener(v -> animateButtonClick(v, this::searchBooks));
        btnCount.setOnClickListener(v -> animateButtonClick(v, this::updateTotalCount));
    }

    private void animateButtonClick(View button, Runnable action) {
        button.animate()
                .scaleX(0.92f)
                .scaleY(0.92f)
                .setDuration(80)
                .withEndAction(() -> button.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(80)
                        .withEndAction(action)
                        .start())
                .start();
    }

    private void addBook() {
        String title = etTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String yearStr = etYear.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Title is required");
            etTitle.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(author)) {
            etAuthor.setError("Author is required");
            etAuthor.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(yearStr)) {
            etYear.setError("Publication year is required");
            etYear.requestFocus();
            return;
        }

        int year;
        try {
            year = Integer.parseInt(yearStr);
        } catch (NumberFormatException e) {
            etYear.setError("Please enter a valid year number");
            etYear.requestFocus();
            return;
        }

        if (year < 1000 || year > 2026) {
            etYear.setError("Publication year must be between 1000 and 2026");
            etYear.requestFocus();
            return;
        }

        boolean available = cbAvailable.isChecked();

        long result = dbHelper.insertBook(title, author, year, available);
        if (result != -1) {
            Toast.makeText(this, "Book added successfully! ID: " + result, Toast.LENGTH_SHORT).show();
            clearInputFields();
            updateTotalCount();
            displayBooks(dbHelper.getAllBooks());
        } else {
            Toast.makeText(this, "Failed to add book.", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateBook() {
        String idStr = etBookId.getText().toString().trim();
        String title = etTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String yearStr = etYear.getText().toString().trim();

        if (TextUtils.isEmpty(idStr)) {
            etBookId.setError("Book ID is required for update");
            etBookId.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Title is required");
            etTitle.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(author)) {
            etAuthor.setError("Author is required");
            etAuthor.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(yearStr)) {
            etYear.setError("Publication year is required");
            etYear.requestFocus();
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            etBookId.setError("Please enter a valid ID number");
            etBookId.requestFocus();
            return;
        }

        int year;
        try {
            year = Integer.parseInt(yearStr);
        } catch (NumberFormatException e) {
            etYear.setError("Please enter a valid year number");
            etYear.requestFocus();
            return;
        }

        if (year < 1000 || year > 2026) {
            etYear.setError("Publication year must be between 1000 and 2026");
            etYear.requestFocus();
            return;
        }

        boolean available = cbAvailable.isChecked();

        int rowsUpdated = dbHelper.updateBook(id, title, author, year, available);
        if (rowsUpdated > 0) {
            Toast.makeText(this, "Book updated successfully!", Toast.LENGTH_SHORT).show();
            clearInputFields();
            updateTotalCount();
            displayBooks(dbHelper.getAllBooks());
        } else {
            Toast.makeText(this, "No book found with ID: " + id, Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteBook() {
        String idStr = etBookId.getText().toString().trim();

        if (TextUtils.isEmpty(idStr)) {
            etBookId.setError("Book ID is required for delete");
            etBookId.requestFocus();
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            etBookId.setError("Please enter a valid ID number");
            etBookId.requestFocus();
            return;
        }

        confirmAndDeleteBook(id);
    }

    private void confirmAndDeleteBook(int id) {
        new AlertDialog.Builder(this)
                .setTitle("Confirm Deletion")
                .setMessage("Are you sure you want to delete book with ID " + id + "?")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("Delete", (dialog, which) -> {
                    int rowsDeleted = dbHelper.deleteBook(id);
                    if (rowsDeleted > 0) {
                        Toast.makeText(MainActivity.this, "Book deleted successfully!", Toast.LENGTH_SHORT).show();
                        clearInputFields();
                        updateTotalCount();
                        displayBooks(dbHelper.getAllBooks());
                    } else {
                        Toast.makeText(MainActivity.this, "No book found with ID: " + id, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void searchBooks() {
        String searchQuery = etSearchTitle.getText().toString().trim();

        if (TextUtils.isEmpty(searchQuery)) {
            etSearchTitle.setError("Please enter a title keyword to search");
            etSearchTitle.requestFocus();
            return;
        }

        List<BookShelf> matchingBooks = dbHelper.searchBooksByTitle(searchQuery);
        displayBooks(matchingBooks);
        Toast.makeText(this, "Found " + matchingBooks.size() + " matching book(s)", Toast.LENGTH_SHORT).show();
    }

    private void updateTotalCount() {
        int count = dbHelper.getTotalBookCount();
        tvTotalCount.setText("Total Books: " + count);
    }

    private void displayBooks(List<BookShelf> books) {
        layoutBookList.removeAllViews();

        if (books.isEmpty()) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText("No books to display.");
            tvEmpty.setTextColor(ContextCompat.getColor(this, R.color.green_text_dark));
            tvEmpty.setPadding(16, 16, 16, 16);
            layoutBookList.addView(tvEmpty);
            return;
        }

        for (int i = 0; i < books.size(); i++) {
            BookShelf book = books.get(i);
            TextView tvItem = new TextView(this);
            // Format: id | title | author | year_published | available
            tvItem.setText(book.toString());
            tvItem.setPadding(28, 24, 28, 24);
            tvItem.setTextSize(15);
            tvItem.setTextColor(ContextCompat.getColor(this, R.color.green_text_dark));
            tvItem.setBackgroundResource(R.drawable.bg_book_card);
            tvItem.setClickable(true);
            tvItem.setFocusable(true);

            // Populate fields when item is clicked with a pop animation
            tvItem.setOnClickListener(v -> {
                v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(70)
                        .withEndAction(() -> v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(70).start())
                        .start();
                etBookId.setText(String.valueOf(book.getId()));
                etTitle.setText(book.getTitle());
                etAuthor.setText(book.getAuthor());
                etYear.setText(String.valueOf(book.getYear_published()));
                cbAvailable.setChecked(book.isAvailable());
                Toast.makeText(MainActivity.this, "Loaded Book ID: " + book.getId(), Toast.LENGTH_SHORT).show();
            });

            // Long click to trigger delete confirmation dialog
            tvItem.setOnLongClickListener(v -> {
                confirmAndDeleteBook(book.getId());
                return true;
            });

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, 14);
            tvItem.setLayoutParams(params);

            // Item fall-down animation with slight stagger delay
            Animation anim = AnimationUtils.loadAnimation(this, R.anim.item_animation_fall_down);
            anim.setStartOffset(i * 60L);
            tvItem.startAnimation(anim);

            layoutBookList.addView(tvItem);
        }
    }

    private void clearInputFields() {
        etBookId.setText("");
        etTitle.setText("");
        etAuthor.setText("");
        etYear.setText("");
        cbAvailable.setChecked(true);
        etSearchTitle.setText("");
    }
}
