package com.example.assigment1;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private ListView listViewBills;

    private DataHelper dataHelper;

    private ArrayList<Bill> billList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Enable Edge-to-Edge
        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_history);

        // Apply system bar insets
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.historyMain), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        // Connect database
        dataHelper = new DataHelper(this);

        // Connect ListView
        listViewBills = findViewById(R.id.listViewBills);

        // Display saved bills
        displayBills();

        // Set up bottom navigation
        setupNavigation();
    }

    // Retrieve and display saved bills
    private void displayBills() {

        billList = dataHelper.getAllBills();

        ArrayAdapter<Bill> adapter = new ArrayAdapter<Bill>(
                this,
                R.layout.row_bill,
                R.id.textBillMonth,
                billList
        ) {

            @Override
            public View getView(int position, View convertView,
                                ViewGroup parent) {

                View row = convertView;

                if (row == null) {

                    LayoutInflater inflater = getLayoutInflater();

                    row = inflater.inflate(
                            R.layout.row_bill,
                            parent,
                            false
                    );
                }

                // Get current bill
                Bill bill = getItem(position);

                // Connect row TextViews
                TextView textBillMonth =
                        row.findViewById(R.id.textBillMonth);

                TextView textBillCost =
                        row.findViewById(R.id.textBillCost);

                // Display month
                textBillMonth.setText(bill.getMonth());

                // Display final cost
                textBillCost.setText(
                        String.format(
                                Locale.US,
                                "RM %.2f",
                                bill.getFinalCost()
                        )
                );

                return row;
            }
        };

        // Attach adapter to ListView
        listViewBills.setAdapter(adapter);

        // Handle empty history
        if (billList.isEmpty()) {

            Toast.makeText(
                    this,
                    "No saved electricity bills yet.",
                    Toast.LENGTH_SHORT
            ).show();
        }

        // Handle bill selection
        listViewBills.setOnItemClickListener((parent, view, position, id) -> {

            Bill selectedBill = billList.get(position);

            Intent intent = new Intent(
                    HistoryActivity.this,
                    DetailActivity.class
            );

            intent.putExtra("bill_id", selectedBill.getId());

            startActivity(intent);
        });
    }

    // Bottom navigation
    private void setupNavigation() {

        TextView navCalculator =
                findViewById(R.id.navCalculator);

        TextView navHistory =
                findViewById(R.id.navHistory);

        TextView navAbout =
                findViewById(R.id.navAbout);

        // Enlarge navigation icons
        enlargeNavigationIcon(navCalculator);

        enlargeNavigationIcon(navHistory);

        enlargeNavigationIcon(navAbout);

        navCalculator.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HistoryActivity.this,
                    MainActivity.class
            );

            startActivity(intent);

            finish();
        });

        navHistory.setOnClickListener(v -> {

            Toast.makeText(
                    this,
                    "You are already on History.",
                    Toast.LENGTH_SHORT
            ).show();
        });

        navAbout.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HistoryActivity.this,
                    AboutActivity.class
            );

            startActivity(intent);

            finish();
        });
    }

    // Enlarge navigation icons
    private void enlargeNavigationIcon(TextView navigation) {

        String text = navigation.getText().toString();

        android.text.SpannableString spannable =
                new android.text.SpannableString(text);

        int newlinePosition = text.indexOf("\n");

        if (newlinePosition != -1) {

            spannable.setSpan(
                    new android.text.style.RelativeSizeSpan(1.8f),
                    0,
                    newlinePosition,
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );
        }

        navigation.setText(spannable);
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Refresh history whenever the page opens again
        displayBills();
    }
}