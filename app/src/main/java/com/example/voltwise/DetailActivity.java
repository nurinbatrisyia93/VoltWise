
package com.example.voltwise;

import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    Spinner spinnerDetailMonth;
    EditText editDetailUnits;
    SeekBar seekDetailRebate;

    TextView textDetailRebate;
    TextView textDetailTotal;
    TextView textDetailFinal;

    Button buttonUpdate;
    Button buttonDelete;
    Button buttonDetailBack;

    DataHelper dbHelper;

    int billId;
    int rebate;

    String[] months = {
            "January", "February", "March",
            "April", "May", "June",
            "July", "August", "September",
            "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        dbHelper = new DataHelper(this);

        spinnerDetailMonth = findViewById(R.id.spinnerDetailMonth);
        editDetailUnits = findViewById(R.id.editDetailUnits);
        seekDetailRebate = findViewById(R.id.seekDetailRebate);

        textDetailRebate = findViewById(R.id.textDetailRebate);
        textDetailTotal = findViewById(R.id.textDetailTotal);
        textDetailFinal = findViewById(R.id.textDetailFinal);

        buttonUpdate = findViewById(R.id.buttonUpdate);
        buttonDelete = findViewById(R.id.buttonDelete);
        buttonDetailBack = findViewById(R.id.buttonDetailBack);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerDetailMonth.setAdapter(adapter);

        billId = getIntent().getIntExtra("bill_id", -1);

        if (billId == -1) {
            Toast.makeText(this, "Bill not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadBillDetails();

        seekDetailRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {

                        rebate = progress;
                        textDetailRebate.setText("Rebate: " + progress + "%");

                        updateCalculationDisplay();
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        editDetailUnits.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                updateCalculationDisplay();
            }
        });

        buttonUpdate.setOnClickListener(v -> updateBill());

        buttonDelete.setOnClickListener(v -> confirmDelete());

        buttonDetailBack.setOnClickListener(v -> finish());
    }

    private void loadBillDetails() {

        Cursor cursor = dbHelper.getBillById(billId);

        if (cursor != null) {

            if (cursor.moveToFirst()) {

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow(DataHelper.COL_MONTH)
                );

                int units = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DataHelper.COL_UNITS)
                );

                rebate = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DataHelper.COL_REBATE)
                );

                editDetailUnits.setText(String.valueOf(units));

                int monthPosition = 0;

                for (int i = 0; i < months.length; i++) {
                    if (months[i].equals(month)) {
                        monthPosition = i;
                        break;
                    }
                }

                spinnerDetailMonth.setSelection(monthPosition);

                seekDetailRebate.setProgress(rebate);

                updateCalculationDisplay();

            } else {

                Toast.makeText(this,
                        "Bill record not found",
                        Toast.LENGTH_SHORT).show();

                finish();
            }

            cursor.close();
        }
    }

    private boolean updateCalculationDisplay() {

        String input = editDetailUnits.getText().toString().trim();

        if (input.isEmpty()) {
            return false;
        }

        try {

            int units = Integer.parseInt(input);

            if (units < 1 || units > 1000) {
                return false;
            }

            double total = DataHelper.calculateTotal(units);

            double finalCost = DataHelper.calculateFinal(
                    total,
                    seekDetailRebate.getProgress()
            );

            textDetailTotal.setText(String.format(
                    Locale.US,
                    "Total Charges: RM %.2f",
                    total
            ));

            textDetailFinal.setText(String.format(
                    Locale.US,
                    "Final Cost: RM %.2f",
                    finalCost
            ));

            return true;

        } catch (NumberFormatException e) {
            return false;
        }
    }

    private void updateBill() {

        String input = editDetailUnits.getText().toString().trim();

        if (input.isEmpty()) {
            editDetailUnits.setError("Please enter electricity units");
            return;
        }

        int units;

        try {
            units = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            editDetailUnits.setError("Invalid number");
            return;
        }

        if (units < 1 || units > 1000) {
            editDetailUnits.setError("Units must be between 1 and 1000");
            return;
        }

        String month = spinnerDetailMonth.getSelectedItem().toString();

        rebate = seekDetailRebate.getProgress();

        double total = DataHelper.calculateTotal(units);

        double finalCost = DataHelper.calculateFinal(total, rebate);

        int result = dbHelper.updateBill(
                billId,
                month,
                units,
                rebate,
                total,
                finalCost
        );

        if (result > 0) {

            Toast.makeText(this,
                    "Bill updated successfully!",
                    Toast.LENGTH_SHORT).show();

            finish();

        } else {

            Toast.makeText(this,
                    "Unable to update bill",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete this electricity bill?")
                .setPositiveButton("Yes", (dialog, which) -> {

                    int result = dbHelper.deleteBill(billId);

                    if (result > 0) {

                        Toast.makeText(this,
                                "Bill deleted successfully!",
                                Toast.LENGTH_SHORT).show();

                        finish();

                    } else {

                        Toast.makeText(this,
                                "Unable to delete bill",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }
}
