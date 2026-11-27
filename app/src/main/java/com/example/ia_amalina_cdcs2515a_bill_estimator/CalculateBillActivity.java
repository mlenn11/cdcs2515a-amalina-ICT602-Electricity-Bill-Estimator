package com.example.ia_amalina_cdcs2515a_bill_estimator;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class CalculateBillActivity extends AppCompatActivity {

    // 1. Declaration
    DataHelper dbHelper;
    Spinner spinnerMonth;
    EditText editUnit;
    SeekBar seekRebate;
    TextView tvRebate, tvTotal, tvFinal;
    Button btnCalculate, btnSave, btnViewRecords, btnBack;

    int unit;
    int rebate;
    double total;
    double finalCost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_calculate_bill);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), new OnApplyWindowInsetsListener() {
            @Override
            public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            }
        });

        // 2. Assign View objects
        dbHelper = new DataHelper(this);

        spinnerMonth = (Spinner) findViewById(R.id.spinnerMonth);
        editUnit = (EditText) findViewById(R.id.editUnit);
        seekRebate = (SeekBar) findViewById(R.id.seekRebate);
        tvRebate = (TextView) findViewById(R.id.tvRebate);
        tvTotal = (TextView) findViewById(R.id.tvTotal);
        tvFinal = (TextView) findViewById(R.id.tvFinal);
        btnCalculate = (Button) findViewById(R.id.btnCalculate);
        btnSave = (Button) findViewById(R.id.btnSave);
        btnViewRecords = (Button) findViewById(R.id.btnViewRecords);
        btnBack = (Button) findViewById(R.id.btnBack);

        // Month selection
        String[] months = new String[]{"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, months) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setTextColor(Color.BLACK);
                return tv;
            }
        };
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);

        // Slider to show rebate percents
        seekRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvRebate.setText("Rebate: " + progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        // Calculate button
        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateBill();
            }
        });

        // Save button
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (calculateBill()) {
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    db.execSQL("INSERT INTO bill(month, unit, total, rebate, final_cost) VALUES('"
                            + spinnerMonth.getSelectedItem().toString() + "','"
                            + unit + "','"
                            + total + "','"
                            + rebate + "','"
                            + finalCost + "')");

                    Toast.makeText(getApplicationContext(), "Data Successfully Saved",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        // View Records button
        btnViewRecords.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CalculateBillActivity.this, DataBillActivity.class);
                startActivity(intent);
            }
        });

        // Back button
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    // calculateBill function with error handling
    private boolean calculateBill() {
        String text = editUnit.getText().toString().trim();

        if (text.isEmpty()) {
            editUnit.setError("Please enter the electricity units used");
            return false;
        }

        try {
            unit = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            editUnit.setError("Please enter a valid number");
            return false;
        }

        if (unit < 1 || unit > 1000) {
            editUnit.setError("Units must be between 1 and 1000 kWh");
            return false;
        }

        rebate = seekRebate.getProgress();

        // round to 2 decimal places
        total = Math.round(BillCalculator.totalCharge(unit) * 100.0) / 100.0;
        finalCost = Math.round(BillCalculator.finalCost(total, rebate) * 100.0) / 100.0;

        tvTotal.setText(String.format("Total charges: RM %.2f", total));
        tvFinal.setText(String.format("Final cost after rebate: RM %.2f", finalCost));
        return true;
    }
}