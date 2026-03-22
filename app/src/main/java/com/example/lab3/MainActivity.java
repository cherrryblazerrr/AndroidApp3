package com.example.lab3;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerAuthors;
    private RadioGroup radioGroupYears;
    private Button buttonOk;
    private Button buttonCheck;

    private final List<Book> books = new ArrayList<>();
    private final List<String> authorsList = new ArrayList<>();
    private final String[] rangeLabels = {"до 1850", "1851-1900", "1901-1950"};
    private final int[][] ranges = {{0, 1850}, {1851, 1900}, {1901, 1950}};

    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spinnerAuthors = findViewById(R.id.spinner_author);
        radioGroupYears = findViewById(R.id.year_filter_group);
        buttonOk = findViewById(R.id.buttonOk);
        buttonCheck = findViewById(R.id.buttonCheck);

        dbHelper = new DBHelper(this);

        if (books.isEmpty()) {
            books.add(new Book("Шевченко Т.Г.", "Кобзар", 1840));
            books.add(new Book("Шевченко Т.Г.", "Гайдамаки", 1841));
            books.add(new Book("Франко І.Я.", "Захар Беркут", 1883));
            books.add(new Book("Франко І.Я.", "Борислав сміється", 1881));
            books.add(new Book("Леся Українка", "Лісова пісня", 1911));

            for (Book b : books) {
                if (!authorsList.contains(b.author)) {
                    authorsList.add(b.author);
                }
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, authorsList
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAuthors.setAdapter(adapter);

        if (radioGroupYears.getChildCount() == 0) {
            for (int i = 0; i < rangeLabels.length; i++) {
                RadioButton rb = new RadioButton(this);
                rb.setText(rangeLabels[i]);
                rb.setId(View.generateViewId());
                radioGroupYears.addView(rb);
            }
        }

        buttonOk.setOnClickListener(v -> {
            String selectedAuthor = spinnerAuthors.getSelectedItem().toString();
            int checkedId = radioGroupYears.getCheckedRadioButtonId();

            if (checkedId == -1) {
                Toast.makeText(this, "Оберіть часовий проміжок", Toast.LENGTH_SHORT).show();
                return;
            }

            int selectedIndex = -1;
            for (int i = 0; i < radioGroupYears.getChildCount(); i++) {
                if (radioGroupYears.getChildAt(i).getId() == checkedId) {
                    selectedIndex = i;
                    break;
                }
            }

            int yearFrom = ranges[selectedIndex][0];
            int yearTo = ranges[selectedIndex][1];

            StringBuilder booksToSave = new StringBuilder();
            boolean found = false;

            for (Book b : books) {
                if (b.author.equals(selectedAuthor) && b.year >= yearFrom && b.year <= yearTo) {
                    booksToSave.append(b.author).append(": ").append(b.title).append(" (").append(b.year).append("); ");
                    found = true;
                }
            }

            if (found) {
                SQLiteDatabase db = dbHelper.getWritableDatabase();
                ContentValues cv = new ContentValues();
                cv.put(DBHelper.COLUMN_DATA, booksToSave.toString());
                db.insert(DBHelper.TABLE_NAME, null, cv);

                Toast.makeText(this, "Книжки знайдено та збережено у базі даних:)", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Книг за цими критеріями не знайдено", Toast.LENGTH_SHORT).show();
            }
        });

        buttonCheck.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity2DB.class);
            startActivity(intent);
        });
    }
}