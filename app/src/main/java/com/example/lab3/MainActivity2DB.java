package com.example.lab3;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity2DB extends AppCompatActivity {

    private TextView textViewDisplay;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_activity2_db);
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.my_toolbar);

        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        textViewDisplay = findViewById(R.id.textViewDisplay);
        dbHelper = new DBHelper(this);

        loadDataFromDB();
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
    private void loadDataFromDB() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                DBHelper.TABLE_NAME,
                null, null, null, null, null,
                DBHelper.COLUMN_ID + " DESC"
        );

        if (cursor.getCount() == 0) {
            textViewDisplay.setText("Сховище порожнє.\nПоверніться назад і оберіть щось :)");
        } else {
            StringBuilder resultText = new StringBuilder("Ваші збережені записи:\n\n");

            while (cursor.moveToNext()) {
                String record = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_DATA));
                resultText.append("- ").append(record).append("\n\n");
            }

            textViewDisplay.setText(resultText.toString());
        }

        cursor.close();
        db.close();
    }
}