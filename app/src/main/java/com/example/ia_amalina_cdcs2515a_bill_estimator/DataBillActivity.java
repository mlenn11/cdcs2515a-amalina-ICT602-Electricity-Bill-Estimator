package com.example.ia_amalina_cdcs2515a_bill_estimator;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class DataBillActivity extends AppCompatActivity {

    String[] register;      // text shown in the list (month + final cost)
    int[] billIds;          // database id of each row in the list
    ListView ListView01;
    TextView tvEmpty;
    Button btnBack;
    //access Database
    protected Cursor cursor;
    //use polymorphism to access DataHelper
    DataHelper dbcenter;
    //to access this class from UpdateBillActivity
    public static DataBillActivity ma;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_data_bill);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ma = this;
        dbcenter = new DataHelper(this);

        tvEmpty = findViewById(R.id.tvEmpty);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        RefreshList();
    }

    public void RefreshList() {
        SQLiteDatabase db = dbcenter.getReadableDatabase();
        cursor = db.rawQuery("SELECT * FROM bill ORDER BY id", null);
        register = new String[cursor.getCount()];
        billIds = new int[cursor.getCount()];
        for (int cc = 0; cc < cursor.getCount(); cc++) {
            cursor.moveToPosition(cc);
            billIds[cc] = cursor.getInt(0);
            // show Month and Final cost only
            register[cc] = cursor.getString(1) + "  -  RM "
                    + String.format("%.2f", cursor.getDouble(5));
        }
        cursor.close();

        // show a notice if there is no data
        if (register.length == 0) {
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            tvEmpty.setVisibility(View.GONE);
        }

        ListView01 = (ListView) findViewById(R.id.listView1);

        // the adapter also sets the row text colour and size
        ListView01.setAdapter(new ArrayAdapter<String>(this,
                android.R.layout.simple_list_item_1, register) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setTextColor(Color.BLACK);
                tv.setTextSize(18);
                return tv;
            }
        });
        ListView01.setSelected(true);

        ListView01.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> arg0, View arg1, int arg2, long arg3) {
                final String selection = register[arg2];
                final int selectedId = billIds[arg2];
                final CharSequence[] dialogitem = {"View Record", "Update Record", "Delete Record"};
                AlertDialog.Builder builder = new AlertDialog.Builder(DataBillActivity.this);
                builder.setTitle("Selection");
                builder.setItems(dialogitem, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int item) {
                        switch (item) {
                            case 0:
                                Intent i = new Intent(getApplicationContext(), ViewBillActivity.class);
                                i.putExtra("id", selectedId);
                                startActivity(i);
                                break;
                            case 1:
                                Intent in = new Intent(getApplicationContext(), UpdateBillActivity.class);
                                in.putExtra("id", selectedId);
                                startActivity(in);
                                break;
                            case 2:
                                // ask for confirmation before deleting
                                new AlertDialog.Builder(DataBillActivity.this)
                                        .setTitle("Delete Record")
                                        .setMessage("Delete " + selection + " ?")
                                        .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                                            public void onClick(DialogInterface d, int which) {
                                                SQLiteDatabase db = dbcenter.getWritableDatabase();
                                                db.execSQL("delete from bill where id = " + selectedId);
                                                Toast.makeText(getApplicationContext(),
                                                        "Data Successfully Removed",
                                                        Toast.LENGTH_SHORT).show();
                                                RefreshList();
                                            }
                                        })
                                        .setNegativeButton("Cancel", null)
                                        .show();
                                break;
                        }
                    }
                });
                builder.create().show();
            }
        });

        ((ArrayAdapter) ListView01.getAdapter()).notifyDataSetInvalidated();
    }
}