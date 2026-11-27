package com.example.ia_amalina_cdcs2515a_bill_estimator;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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

public class UpdateBillActivity extends AppCompatActivity {

    protected Cursor cursor;
    DataHelper dbHelper;
    Spinner spinnerMonth;
    EditText editUnit;
    SeekBar seekRebate;
    TextView tvRebate, tvTotal, tvFinal;
    Button btnUpdate, btnBack;
    int billId;

    // values from the last calculation
    int unit;
    int rebate;
    double total;
    double finalCost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_update_bill);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), new OnApplyWindowInsetsListener() {
            @Override
            public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            }
        });

        dbHelper = new DataHelper(this);
        billId = getIntent().getIntExtra("id", -1);

        spinnerMonth = (Spinner) findViewById(R.id.spinnerMonth);
        editUnit = (EditText) findViewById(R.id.editUnit);
        seekRebate = (SeekBar) findViewById(R.id.seekRebate);
        tvRebate = (TextView) findViewById(R.id.tvRebate);
        tvTotal = (TextView) findViewById(R.id.tvTotal);
        tvFinal = (TextView) findViewById(R.id.tvFinal);
        btnUpdate = (Button) findViewById(R.id.btnUpdate);
        btnBack = (Button) findViewById(R.id.btnBack);

        // Month list (black text for the selected month)
        final String[] months = new String[]{"January", "February", "March", "April", "May", "June",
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

        // Retrieve data from database based on the selected record
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        cursor = db.rawQuery("SELECT * FROM bill WHERE id = " + billId, null);

        if (cursor.moveToFirst()) {
            for (int i = 0; i < months.length; i++) {
                if (months[i].equals(cursor.getString(1))) {
                    spinnerMonth.setSelection(i);
                }
            }
            editUnit.setText(cursor.getString(2));
            seekRebate.setProgress(cursor.getInt(4));
            tvRebate.setText("Rebate: " + cursor.getInt(4) + "%");
        }
        cursor.close();

        // show the total charges and final cost of the saved record
        calculateBill(false);

        // Slider: show the rebate and calculate automatically while sliding
        seekRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvRebate.setText("Rebate: " + progress + "%");
                calculateBill(false);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        // Units: calculate automatically while typing
        editUnit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateBill(false);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // Update Button Logic
        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // true = show an error message if the units are not valid
                if (calculateBill(true)) {
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    db.execSQL("UPDATE bill SET "
                            + "month='" + spinnerMonth.getSelectedItem().toString() + "', "
                            + "unit='" + unit + "', "
                            + "total='" + total + "', "
                            + "rebate='" + rebate + "', "
                            + "final_cost='" + finalCost + "' "
                            + "WHERE id='" + billId + "'");

                    Toast.makeText(getApplicationContext(), "Data Successfully Updated",
                            Toast.LENGTH_SHORT).show();
                    DataBillActivity.ma.RefreshList();
                    finish();
                }
            }
        });

        // Back Button Logic
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    // Calculate and show the total charges and final cost on the same page.
    // showError = true shows a red message on the units field when the input is not valid.
    // Returns true if the input is valid.
    private boolean calculateBill(boolean showError) {
        String text = editUnit.getText().toString().trim();

        if (text.isEmpty()) {
            if (showError) {
                editUnit.setError("Please enter the electricity units used");
            }
            tvTotal.setText("Total charges: RM 0.00");
            tvFinal.setText("Final cost after rebate: RM 0.00");
            return false;
        }

        try {
            unit = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            if (showError) {
                editUnit.setError("Please enter a valid number");
            }
            return false;
        }

        if (unit < 1 || unit > 1000) {
            if (showError) {
                editUnit.setError("Units must be between 1 and 1000 kWh");
            }
            tvTotal.setText("Total charges: RM 0.00");
            tvFinal.setText("Final cost after rebate: RM 0.00");
            return false;
        }

        rebate = seekRebate.getProgress();

        // round to 2 decimal places (sen)
        total = Math.round(BillCalculator.totalCharge(unit) * 100.0) / 100.0;
        finalCost = Math.round(BillCalculator.finalCost(total, rebate) * 100.0) / 100.0;

        tvTotal.setText(String.format("Total charges: RM %.2f", total));
        tvFinal.setText(String.format("Final cost after rebate: RM %.2f", finalCost));
        return true;
    }
}