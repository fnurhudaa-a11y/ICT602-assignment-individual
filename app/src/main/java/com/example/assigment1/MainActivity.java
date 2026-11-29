package com.example.assigment1;

import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.DecimalFormat;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // ScrollView
    private ScrollView scrollViewCalculator;

    // Month buttons
    private Button[] monthButtons;
    private String[] monthNames = {
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
    };

    private int selectedMonth;
    private int currentMonth;

    // Input
    private EditText editTextUnits;

    // Quick selection buttons
    private Button button100, button250, button500, button750;

    // Rebate and result
    private TextView textRebate;
    private LinearLayout layoutEstimate;
    private TextView textTotalCharges, textFinalCost;

    // Main buttons
    private Button buttonCalculate, buttonSave, buttonClear;
    private ImageButton buttonTariff;

    // Navigation
    private TextView navCalculator, navHistory, navAbout;

    // Database
    private DataHelper dataHelper;

    // Calculation values
    private int units;
    private double rebatePercentage;
    private double totalCharges;
    private double finalCost;

    private boolean hasCalculated = false;

    private final DecimalFormat moneyFormat =
            new DecimalFormat("0.00");


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Enable Edge-to-Edge display
        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_main);

        // Handle Android system bars, following AboutActivity
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        connectViews();

        // Make Calculator navigation icons the same size
        // as the About page
        enlargeNavigationIcon(navCalculator);
        enlargeNavigationIcon(navHistory);
        enlargeNavigationIcon(navAbout);

        dataHelper = new DataHelper(this);

        setupMonthSelection();
        setupQuickButtons();
        setupMainButtons();
        setupNavigation();
    }


    // Connect XML components
    private void connectViews() {

        scrollViewCalculator = findViewById(R.id.scrollViewCalculator);

        editTextUnits = findViewById(R.id.editTextUnits);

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

        button100 = findViewById(R.id.button100);
        button250 = findViewById(R.id.button250);
        button500 = findViewById(R.id.button500);
        button750 = findViewById(R.id.button750);

        textRebate = findViewById(R.id.textRebate);

        layoutEstimate = findViewById(R.id.layoutEstimate);
        textTotalCharges = findViewById(R.id.textTotalCharges);
        textFinalCost = findViewById(R.id.textFinalCost);

        buttonCalculate = findViewById(R.id.buttonCalculate);
        buttonSave = findViewById(R.id.buttonSave);
        buttonClear = findViewById(R.id.buttonClear);

        buttonTariff = findViewById(R.id.buttonTariff);

        navCalculator = findViewById(R.id.navCalculator);
        navHistory = findViewById(R.id.navHistory);
        navAbout = findViewById(R.id.navAbout);
    }


    // Enlarge navigation icons
    // This is the same method used by AboutActivity
    private void enlargeNavigationIcon(TextView navigation) {

        String text = navigation.getText().toString();

        SpannableString spannable = new SpannableString(text);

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


    // Set up month selection
    private void setupMonthSelection() {

        Calendar calendar = Calendar.getInstance();

        currentMonth = calendar.get(Calendar.MONTH);
        selectedMonth = currentMonth;

        updateMonthButtons();

        for (int i = 0; i < monthButtons.length; i++) {

            final int monthIndex = i;

            monthButtons[i].setOnClickListener(v -> {

                if (monthIndex <= currentMonth) {

                    selectedMonth = monthIndex;

                    updateMonthButtons();

                    clearCalculation();
                }
            });
        }
    }


    // Update month button colours and availability
    private void updateMonthButtons() {

        for (int i = 0; i < monthButtons.length; i++) {

            Button button = monthButtons[i];

            if (i > currentMonth) {

                // Future months are disabled
                button.setEnabled(false);
                button.setAlpha(0.35f);
                button.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(
                                0xFFE0DAD6
                        )
                );
                button.setTextColor(0xFFB6AAA3);

            } else {

                button.setEnabled(true);
                button.setAlpha(1f);

                if (i == selectedMonth) {

                    // Selected month
                    button.setBackgroundTintList(
                            android.content.res.ColorStateList.valueOf(
                                    0xFF5B4037
                            )
                    );

                    button.setTextColor(0xFFFFFFFF);

                } else {

                    // Available previous months
                    button.setBackgroundTintList(
                            android.content.res.ColorStateList.valueOf(
                                    0xFFF0EBE8
                            )
                    );

                    button.setTextColor(0xFF5B4037);
                }
            }
        }
    }


    // Quick unit selection
    private void setupQuickButtons() {

        button100.setOnClickListener(v -> setUnits("100"));

        button250.setOnClickListener(v -> setUnits("250"));

        button500.setOnClickListener(v -> setUnits("500"));

        button750.setOnClickListener(v -> setUnits("750"));
    }


    private void setUnits(String value) {

        editTextUnits.setText(value);

        editTextUnits.setSelection(value.length());

        clearCalculation();
    }


    // Calculate, save, clear and tariff buttons
    private void setupMainButtons() {

        buttonCalculate.setOnClickListener(v -> calculateBill());

        buttonSave.setOnClickListener(v -> saveBill());

        buttonClear.setOnClickListener(v -> clearAll());

        buttonTariff.setOnClickListener(v -> showTariffInformation());
    }


    // Electricity bill calculation
    private void calculateBill() {

        String input = editTextUnits.getText().toString().trim();

        // Check empty input
        if (input.isEmpty()) {

            editTextUnits.setError("Please enter electricity usage.");
            editTextUnits.requestFocus();

            Toast.makeText(
                    this,
                    "Please enter your electricity usage.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        try {

            units = Integer.parseInt(input);

        } catch (NumberFormatException e) {

            editTextUnits.setError("Please enter a valid number.");

            return;
        }

        // Validate usage
        if (units < 1 || units > 1000) {

            editTextUnits.setError(
                    "Usage must be between 1 and 1000 kWh."
            );

            Toast.makeText(
                    this,
                    "Please enter usage between 1 and 1000 kWh.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        editTextUnits.setError(null);

        // Calculate progressive electricity charges
        totalCharges = calculateTotalCharges(units);

        // Automatic rebate based on usage
        rebatePercentage = (units / 1000.0) * 5.0;

        // Calculate final cost after rebate
        finalCost = totalCharges -
                (totalCharges * (rebatePercentage / 100.0));

        // Display rebate
        textRebate.setText(
                String.format(Locale.US, "%.3f%%", rebatePercentage)
        );

        // Display total charges
        textTotalCharges.setText(
                "RM " + moneyFormat.format(totalCharges)
        );

        // Display final cost
        textFinalCost.setText(
                "RM " + moneyFormat.format(finalCost)
        );

        // Show result card
        layoutEstimate.setVisibility(View.VISIBLE);

        hasCalculated = true;

        // Automatically scroll to result and highlight it
        scrollToResult();
    }


    // Progressive tariff calculation
    private double calculateTotalCharges(int units) {

        double charges = 0;

        if (units <= 200) {

            charges = units * 0.218;

        } else if (units <= 300) {

            charges =
                    (200 * 0.218) +
                            ((units - 200) * 0.334);

        } else if (units <= 600) {

            charges =
                    (200 * 0.218) +
                            (100 * 0.334) +
                            ((units - 300) * 0.516);

        } else {

            charges =
                    (200 * 0.218) +
                            (100 * 0.334) +
                            (300 * 0.516) +
                            ((units - 600) * 0.546);
        }

        return charges;
    }


    // Automatically scroll to the estimate card
    private void scrollToResult() {

        scrollViewCalculator.post(() -> {

            Rect rect = new Rect();

            layoutEstimate.getDrawingRect(rect);

            scrollViewCalculator.offsetDescendantRectToMyCoords(
                    layoutEstimate,
                    rect
            );

            scrollViewCalculator.smoothScrollTo(
                    0,
                    Math.max(0, rect.top - 30)
            );

            // Brief highlight animation
            layoutEstimate.animate()
                    .alpha(0.65f)
                    .setDuration(180)
                    .withEndAction(() ->
                            layoutEstimate.animate()
                                    .alpha(1f)
                                    .setDuration(250)
                                    .start()
                    )
                    .start();
        });
    }


    // Save bill to SQLite database
    private void saveBill() {

        if (!hasCalculated) {

            Toast.makeText(
                    this,
                    "Please calculate your bill first.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        Bill bill = new Bill(
                0,
                monthNames[selectedMonth],
                units,
                rebatePercentage,
                totalCharges,
                finalCost
        );

        boolean inserted = dataHelper.insertBill(bill);

        if (inserted) {

            Toast.makeText(
                    this,
                    monthNames[selectedMonth] +
                            " bill saved successfully!",
                    Toast.LENGTH_SHORT
            ).show();

        } else {

            Toast.makeText(
                    this,
                    "Unable to save bill. Please try again.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }


    // Clear input and calculation
    private void clearAll() {

        editTextUnits.setText("");

        selectedMonth = currentMonth;

        updateMonthButtons();

        clearCalculation();

        editTextUnits.clearFocus();

        Toast.makeText(
                this,
                "Calculator cleared.",
                Toast.LENGTH_SHORT
        ).show();
    }


    // Clear only calculation results
    private void clearCalculation() {

        textRebate.setText("0%");

        textTotalCharges.setText("RM 0.00");

        textFinalCost.setText("RM 0.00");

        layoutEstimate.setVisibility(View.GONE);

        hasCalculated = false;
    }


    // Display electricity tariff information
    private void showTariffInformation() {

        String message =
                "Electricity Tariff Rates\n\n" +
                        "First 200 kWh: 21.8 sen/kWh\n" +
                        "Next 100 kWh: 33.4 sen/kWh\n" +
                        "Next 300 kWh: 51.6 sen/kWh\n" +
                        "Next 300 kWh: 54.6 sen/kWh\n\n" +
                        "Usage range: 1 - 1000 kWh\n\n" +
                        "The electricity charges are calculated " +
                        "using progressive tariff rates.";

        new AlertDialog.Builder(this)
                .setTitle("Tariff Information")
                .setMessage(message)
                .setPositiveButton(
                        "OK",
                        (dialog, which) -> dialog.dismiss()
                )
                .show();
    }


    // Bottom navigation
    private void setupNavigation() {

        navCalculator.setOnClickListener(v -> {
            // Already on Calculator page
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


    @Override
    protected void onDestroy() {

        if (dataHelper != null) {
            dataHelper.close();
        }

        super.onDestroy();
    }
}