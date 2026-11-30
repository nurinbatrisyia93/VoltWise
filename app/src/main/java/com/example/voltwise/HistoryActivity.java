
package com.example.voltwise;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    ListView listViewBills;
    Button buttonBack;

    DataHelper dbHelper;

    ArrayList<String> billList;
    ArrayList<Integer> billIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listViewBills = findViewById(R.id.listViewBills);
        buttonBack = findViewById(R.id.buttonBack);

        dbHelper = new DataHelper(this);

        billList = new ArrayList<>();
        billIds = new ArrayList<>();

        buttonBack.setOnClickListener(v -> finish());

        listViewBills.setOnItemClickListener(
                (parent, view, position, id) -> {

                    // Prevent clicking the empty-history message
                    if (position < 0 || position >= billIds.size()) {
                        return;
                    }

                    int selectedId = billIds.get(position);

                    Intent intent = new Intent(
                            HistoryActivity.this,
                            DetailActivity.class
                    );

                    intent.putExtra("bill_id", selectedId);

                    startActivity(intent);
                }
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {

        billList.clear();
        billIds.clear();

        Cursor cursor = dbHelper.getAllBills();

        if (cursor != null) {

            try {
                while (cursor.moveToNext()) {

                    int id = cursor.getInt(
                            cursor.getColumnIndexOrThrow(DataHelper.COL_ID)
                    );

                    String month = cursor.getString(
                            cursor.getColumnIndexOrThrow(DataHelper.COL_MONTH)
                    );

                    double finalCost = cursor.getDouble(
                            cursor.getColumnIndexOrThrow(DataHelper.COL_FINAL)
                    );

                    billIds.add(id);

                    // Display month and final cost only
                    billList.add(String.format(
                            Locale.US,
                            "%s                 RM %.2f",
                            month,
                            finalCost
                    ));
                }

            } finally {
                cursor.close();
            }
        }

        if (billList.isEmpty()) {
            billList.add(
                    "No saved bills yet. Calculate and save a bill first."
            );
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                billList
        );

        listViewBills.setAdapter(adapter);
    }
}
