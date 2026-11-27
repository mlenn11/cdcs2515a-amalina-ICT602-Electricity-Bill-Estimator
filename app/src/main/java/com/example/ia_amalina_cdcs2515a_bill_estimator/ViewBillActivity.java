package com.example.ia_amalina_cdcs2515a_bill_estimator;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ViewBillActivity extends AppCompatActivity {

    protected Cursor cursor;
    DataHelper dbHelper;
    TextView textMonth, textUnit, textTotal, textRebate, textFinal;
    Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_bill);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DataHelper(this);

        textMonth = findViewById(R.id.textViewMonth);
        textUnit = findViewById(R.id.textViewUnit);
        textTotal = findViewById(R.id.textViewTotal);
        textRebate = findViewById(R.id.textViewRebate);
        textFinal = findViewById(R.id.textViewFinal);
        btnBack = findViewById(R.id.btnBack);

        // Retrieve data from database
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        cursor = db.rawQuery("SELECT * FROM bill WHERE id = "
                + getIntent().getIntExtra("id", -1), null);

        if (cursor.moveToFirst()) {
            textMonth.setText(cursor.getString(1));
            textUnit.setText(cursor.getString(2) + " kWh");
            textTotal.setText(String.format("RM %.2f", cursor.getDouble(3)));
            textRebate.setText(cursor.getString(4) + "%");
            textFinal.setText(String.format("RM %.2f", cursor.getDouble(5)));
        }
        cursor.close();

        // Back button action
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}