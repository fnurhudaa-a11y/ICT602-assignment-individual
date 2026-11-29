package com.example.assigment1;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // Month buttons
    private Button[] monthButtons;

    private String[] months = {
            "Jan", "Feb", "Mar", "Apr",
            "May", "Jun", "Jul", "Aug",
            "Sep", "Oct", "Nov", "Dec"
    };

    private int selectedMonth;
    private int currentMonth;

    // Input
    private EditText editTextUnits;

    // Output
    private TextView textRebate;
    private TextView textTotalCharges;
    private TextView textFinalCost;

    private LinearLayout layoutEstimate;

    // Calculation results
    private int units;
    private double rebatePercentage;
    private double totalCharges;
    private double finalCost;

    private boolean hasCalculated = false;

    // Database
    private DataHelper dataHelper;

    // Theme colours
    private final int BROWN = 0xFF5B4037;
    private final int LIGHT_BROWN = 0xFFF0EBE8;
    private final int GREY = 0xFFD6D0CC;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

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

        // Connect XML components
        connectViews();

        // Set up month selection
        setupMonths();

        // Set up quick buttons
        setupQuickButtons();

        // Set up calculator buttons
        setupCalculatorButtons();

        // Set up tariff information
        setupTariffButton();

        // Set up bottom navigation
        setupNavigation();
    }

    // Connect XML components
    private void connectViews() {

        editTextUnits = findViewById(R.id.editTextUnits);

        textRebate = findViewById(R.id.textRebate);

        textTotalCharges = findViewById(R.id.textTotalCharges);

        textFinalCost = findViewById(R.id.textFinalCost);

        layoutEstimate = findViewById(R.id.layoutEstimate);

        monthButtons = new Button[]{
                findViewById(R.id.monthJan),
                findViewById(R.id.monthFeb),
                findViewById(R.id.monthMar),
                findViewById(R.id.monthApr),
                findViewById(R.id.monthMay),
                findViewById(R.id.monthJun),
                findViewById(R.id.monthJul),
                findViewById(R.id.monthAug),
                findViewById(R.id.monthSep),
                findViewById(R.id.monthOct),
                findViewById(R.id.monthNov),
                findViewById(R.id.monthDec)
        };
    }

    // Month selection
    private void setupMonths() {

        Calendar calendar = Calendar.getInstance();

        currentMonth = calendar.get(Calendar.MONTH);

        // Automatically select current month
        selectedMonth = currentMonth;

        for (int i = 0; i < monthButtons.length; i++) {

            final int monthIndex = i;

            Button button = monthButtons[i];

            if (i > currentMonth) {

                // Disable future months
                button.setEnabled(false);

                button.setBackgroundTintList(
                        ColorStateList.valueOf(GREY));

                button.setTextColor(0xFF999999);

            } else {

                // Allow current and previous months
                button.setEnabled(true);

                button.setOnClickListener(v -> {

                    selectedMonth = monthIndex;

                    updateMonthAppearance();

                    clearEstimate();
                });
            }
        }

        updateMonthAppearance();
    }

    // Update month button colours
    private void updateMonthAppearance() {

        for (int i = 0; i < monthButtons.length; i++) {

            if (i > currentMonth) {
                continue;
            }

            if (i == selectedMonth) {

                // Selected month
                monthButtons[i].setBackgroundTintList(
                        ColorStateList.valueOf(BROWN));

                monthButtons[i].setTextColor(0xFFFFFFFF);

            } else {

                // Unselected month
                monthButtons[i].setBackgroundTintList(
                        ColorStateList.valueOf(LIGHT_BROWN));

                monthButtons[i].setTextColor(BROWN);
            }
        }
    }

    // Quick unit selection buttons
    private void setupQuickButtons() {

        Button button100 = findViewById(R.id.button100);

        Button button250 = findViewById(R.id.button250);

        Button button500 = findViewById(R.id.button500);

        Button button750 = findViewById(R.id.button750);

        button100.setOnClickListener(v ->
                editTextUnits.setText("100"));

        button250.setOnClickListener(v ->
                editTextUnits.setText("250"));

        button500.setOnClickListener(v ->
                editTextUnits.setText("500"));

        button750.setOnClickListener(v ->
                editTextUnits.setText("750"));
    }

    // Calculator buttons
    private void setupCalculatorButtons() {

        Button buttonCalculate = findViewById(R.id.buttonCalculate);

        Button buttonSave = findViewById(R.id.buttonSave);

        Button buttonClear = findViewById(R.id.buttonClear);

        buttonCalculate.setOnClickListener(v ->
                calculateBill());

        buttonSave.setOnClickListener(v ->
                saveBill());

        buttonClear.setOnClickListener(v ->
                clearAll());
    }

    // Calculate electricity bill
    private void calculateBill() {

        String input = editTextUnits.getText().toString().trim();

        // Check empty input
        if (input.isEmpty()) {

            editTextUnits.setError(
                    "Please enter electricity usage");

            return;
        }

        try {

            units = Integer.parseInt(input);

        } catch (NumberFormatException e) {

            editTextUnits.setError("Please enter a valid number");

            return;
        }

        // Check units range
        if (units < 1 || units > 1000) {

            editTextUnits.setError(
                    "Please enter between 1 and 1000 kWh");

            return;
        }

        editTextUnits.setError(null);

        // Calculate progressive tariff charges
        if (units <= 200) {

            totalCharges = units * 0.218;

        } else if (units <= 300) {

            totalCharges =
                    (200 * 0.218) +
                            ((units - 200) * 0.334);

        } else if (units <= 600) {

            totalCharges =
                    (200 * 0.218) +
                            (100 * 0.334) +
                            ((units - 300) * 0.516);

        } else {

            totalCharges =
                    (200 * 0.218) +
                            (100 * 0.334) +
                            (300 * 0.516) +
                            ((units - 600) * 0.546);
        }

        // Calculate automatic rebate
        rebatePercentage = (units / 1000.0) * 5.0;

        // Calculate final cost after rebate
        finalCost = totalCharges -
                (totalCharges * (rebatePercentage / 100.0));

        // Display rebate percentage
        textRebate.setText(
                String.format(Locale.US,
                        "%.2f%%", rebatePercentage));

        // Display total charges
        textTotalCharges.setText(
                "RM " + String.format(Locale.US,
                        "%.2f", totalCharges));

        // Display final cost
        textFinalCost.setText(
                "RM " + String.format(Locale.US,
                        "%.2f", finalCost));

        // Show estimate card
        layoutEstimate.setVisibility(View.VISIBLE);

        hasCalculated = true;
    }

    // Save bill into SQLite database
    private void saveBill() {

        if (!hasCalculated) {

            Toast.makeText(this,
                    "Please calculate your bill first.",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        Bill bill = new Bill(
                0,
                months[selectedMonth],
                units,
                rebatePercentage,
                totalCharges,
                finalCost
        );

        boolean saved = dataHelper.insertBill(bill);

        if (saved) {

            Toast.makeText(this,
                    "Your electricity bill has been saved successfully!",
                    Toast.LENGTH_LONG).show();

        } else {

            Toast.makeText(this,
                    "Unable to save your bill. Please try again.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // Clear all calculator information
    private void clearAll() {

        editTextUnits.setText("");

        clearEstimate();

        selectedMonth = currentMonth;

        updateMonthAppearance();
    }

    // Clear calculation results
    private void clearEstimate() {

        textRebate.setText("0%");

        textTotalCharges.setText("RM 0.00");

        textFinalCost.setText("RM 0.00");

        layoutEstimate.setVisibility(View.GONE);

        hasCalculated = false;
    }

    // Tariff information dialog
    private void setupTariffButton() {

        ImageButton buttonTariff =
                findViewById(R.id.buttonTariff);

        buttonTariff.setOnClickListener(v -> {

            String tariffInformation =
                    "ELECTRICITY TARIFF RATES\n\n" +
                            "First 200 kWh: RM 0.218 per kWh\n" +
                            "Next 100 kWh: RM 0.334 per kWh\n" +
                            "Next 300 kWh: RM 0.516 per kWh\n" +
                            "Next 300 kWh: RM 0.546 per kWh\n\n" +
                            "Maximum usage: 1000 kWh";

            new AlertDialog.Builder(this)
                    .setTitle("Tariff Information")
                    .setMessage(tariffInformation)
                    .setPositiveButton("Close", null)
                    .show();
        });
    }

    // Enlarge navigation icons only
    private void enlargeNavigationIcon(TextView navigation) {

        String text = navigation.getText().toString();

        SpannableString spannable =
                new SpannableString(text);

        int newlinePosition = text.indexOf("\n");

        if (newlinePosition != -1) {

            spannable.setSpan(
                    new RelativeSizeSpan(1.8f),
                    0,
                    newlinePosition,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );
        }

        navigation.setText(spannable);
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

            Toast.makeText(this,
                    "You are already on Calculator.",
                    Toast.LENGTH_SHORT).show();
        });

        navHistory.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    HistoryActivity.class
            );

            startActivity(intent);
        });

        navAbout.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    AboutActivity.class
            );

            startActivity(intent);
        });
    }
}