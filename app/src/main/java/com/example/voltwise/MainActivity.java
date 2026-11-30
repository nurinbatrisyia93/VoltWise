
package com.example.voltwise;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText editUnits;
    SeekBar seekRebate;

    TextView textRebateLabel;
    TextView textTotal;
    TextView textFinal;

    Button buttonCalculate;
    Button buttonSave;
    Button buttonHistory;
    Button buttonAbout;

    DataHelper dbHelper;

    double totalCharges = 0;
    double finalCost = 0;

    int units = 0;
    int rebate = 0;

    boolean calculated = false;

    String selectedMonth = "";

    String[] months = {
            "January", "February", "March",
            "April", "May", "June",
            "July", "August", "September",
            "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DataHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        editUnits = findViewById(R.id.editUnits);
        seekRebate = findViewById(R.id.seekRebate);

        textRebateLabel = findViewById(R.id.textRebateLabel);
        textTotal = findViewById(R.id.textTotal);
        textFinal = findViewById(R.id.textFinal);

        buttonCalculate = findViewById(R.id.buttonCalculate);
        buttonSave = findViewById(R.id.buttonSave);
        buttonHistory = findViewById(R.id.buttonHistory);
        buttonAbout = findViewById(R.id.buttonAbout);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        seekRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {

                        rebate = progress;

                        textRebateLabel.setText("Rebate: " + progress + "%");

                        calculated = false;
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        buttonCalculate.setOnClickListener(v -> calculateBill());

        buttonSave.setOnClickListener(v -> saveBill());

        buttonHistory.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    HistoryActivity.class
            );
            startActivity(intent);
        });

        buttonAbout.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AboutActivity.class
            );
            startActivity(intent);
        });
    }

    private void calculateBill() {

        String unitInput = editUnits.getText().toString().trim();

        if (unitInput.isEmpty()) {
            editUnits.setError("Please enter electricity units");
            editUnits.requestFocus();
            Toast.makeText(this,
                    "Electricity units are required",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            units = Integer.parseInt(unitInput);
        } catch (NumberFormatException e) {
            editUnits.setError("Please enter a valid number");
            return;
        }

        if (units < 1 || units > 1000) {
            editUnits.setError("Units must be between 1 and 1000");
            editUnits.requestFocus();

            Toast.makeText(this,
                    "Please enter units between 1 and 1000",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        selectedMonth = spinnerMonth.getSelectedItem().toString();

        rebate = seekRebate.getProgress();

        totalCharges = DataHelper.calculateTotal(units);

        finalCost = DataHelper.calculateFinal(
                totalCharges,
                rebate
        );

        textTotal.setText(String.format(
                Locale.US,
                "Total Charges: RM %.2f",
                totalCharges
        ));

        textFinal.setText(String.format(
                Locale.US,
                "Final Cost: RM %.2f",
                finalCost
        ));

        calculated = true;

        Toast.makeText(this,
                "Bill calculated successfully!",
                Toast.LENGTH_SHORT).show();
    }

    private void saveBill() {

        if (!calculated) {
            Toast.makeText(this,
                    "Please calculate the bill first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        long result = dbHelper.insertBill(
                selectedMonth,
                units,
                rebate,
                totalCharges,
                finalCost
        );

        if (result != -1) {

            Toast.makeText(this,
                    "Bill saved successfully!",
                    Toast.LENGTH_SHORT).show();

            calculated = false;

        } else {

            Toast.makeText(this,
                    "Unable to save bill",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
