package com.example.assigment1;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    private TextView textDetailMonth;
    private TextView textDetailSummary;
    private TextView textDetailUnits;
    private TextView textDetailCharges;
    private TextView textDetailRebate;
    private TextView textDetailFinalCost;

    private Button buttonEdit;
    private Button buttonDelete;

    private DataHelper dataHelper;
    private Bill currentBill;

    private int billId;

    private String[] months = {
            "Jan", "Feb", "Mar", "Apr",
            "May", "Jun", "Jul", "Aug",
            "Sep", "Oct", "Nov", "Dec"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        dataHelper = new DataHelper(this);

        // Get selected bill ID from HistoryActivity
        billId = getIntent().getIntExtra("bill_id", -1);

        connectViews();

        // Back button
        TextView buttonBack = findViewById(R.id.buttonBack);

        buttonBack.setOnClickListener(v -> finish());

        // Load selected bill
        loadBill();

        // Edit button
        buttonEdit.setOnClickListener(v -> showEditDialog());

        // Delete button
        buttonDelete.setOnClickListener(v -> confirmDelete());
    }

    // Connect XML components
    private void connectViews() {

        textDetailMonth = findViewById(R.id.textDetailMonth);
        textDetailSummary = findViewById(R.id.textDetailSummary);
        textDetailUnits = findViewById(R.id.textDetailUnits);
        textDetailCharges = findViewById(R.id.textDetailCharges);
        textDetailRebate = findViewById(R.id.textDetailRebate);
        textDetailFinalCost = findViewById(R.id.textDetailFinalCost);

        buttonEdit = findViewById(R.id.buttonEdit);
        buttonDelete = findViewById(R.id.buttonDelete);
    }

    // Retrieve bill from SQLite
    private void loadBill() {

        currentBill = dataHelper.getBillById(billId);

        if (currentBill == null) {

            Toast.makeText(this,
                    "Bill record not found.",
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }

        displayBill();
    }

    // Display bill information
    private void displayBill() {

        textDetailMonth.setText(currentBill.getMonth());

        textDetailSummary.setText(
                currentBill.getUnits() + " kWh");

        textDetailUnits.setText(
                currentBill.getUnits() + " kWh");

        textDetailCharges.setText(
                String.format(Locale.US,
                        "RM %.2f",
                        currentBill.getTotalCharges()));

        textDetailRebate.setText(
                String.format(Locale.US,
                        "%.2f%%",
                        currentBill.getRebate()));

        textDetailFinalCost.setText(
                String.format(Locale.US,
                        "RM %.2f",
                        currentBill.getFinalCost()));
    }

    // Display edit dialog
    private void showEditDialog() {

        EditText inputUnits = new EditText(this);

        inputUnits.setInputType(
                InputType.TYPE_CLASS_NUMBER);

        inputUnits.setText(
                String.valueOf(currentBill.getUnits()));

        inputUnits.setSelection(inputUnits.getText().length());

        inputUnits.setHint("Enter usage (1 - 1000 kWh)");

        new AlertDialog.Builder(this)
                .setTitle("Edit Electricity Usage")
                .setMessage("Update the electricity usage for "
                        + currentBill.getMonth() + ".")
                .setView(inputUnits)
                .setPositiveButton("Update", null)
                .setNegativeButton("Cancel", null)
                .create();

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit Electricity Usage")
                .setMessage("Enter new electricity usage:")
                .setView(inputUnits)
                .setPositiveButton("Update", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(DialogInterface.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String value = inputUnits.getText()
                                .toString().trim();

                        if (value.isEmpty()) {

                            inputUnits.setError(
                                    "Please enter electricity usage");

                            return;
                        }

                        int newUnits;

                        try {
                            newUnits = Integer.parseInt(value);
                        } catch (NumberFormatException e) {

                            inputUnits.setError(
                                    "Please enter a valid number");

                            return;
                        }

                        if (newUnits < 1 || newUnits > 1000) {

                            inputUnits.setError(
                                    "Usage must be between 1 and 1000 kWh");

                            return;
                        }

                        updateBill(newUnits);

                        dialog.dismiss();
                    });
        });

        dialog.show();
    }

    // Recalculate and update bill
    private void updateBill(int newUnits) {

        double newTotalCharges = calculateCharges(newUnits);

        double newRebate = (newUnits / 1000.0) * 5.0;

        double newFinalCost = newTotalCharges -
                (newTotalCharges * (newRebate / 100.0));

        currentBill.setUnits(newUnits);
        currentBill.setTotalCharges(newTotalCharges);
        currentBill.setRebate(newRebate);
        currentBill.setFinalCost(newFinalCost);

        boolean updated = dataHelper.updateBill(currentBill);

        if (updated) {

            displayBill();

            Toast.makeText(this,
                    "Your bill has been updated successfully!",
                    Toast.LENGTH_LONG).show();

        } else {

            Toast.makeText(this,
                    "Unable to update bill.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // Progressive electricity tariff calculation
    private double calculateCharges(int units) {

        if (units <= 200) {

            return units * 0.218;

        } else if (units <= 300) {

            return (200 * 0.218) +
                    ((units - 200) * 0.334);

        } else if (units <= 600) {

            return (200 * 0.218) +
                    (100 * 0.334) +
                    ((units - 300) * 0.516);

        } else {

            return (200 * 0.218) +
                    (100 * 0.334) +
                    (300 * 0.516) +
                    ((units - 600) * 0.546);
        }
    }

    // Confirm before deleting
    private void confirmDelete() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete the "
                        + currentBill.getMonth() + " electricity bill?")
                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean deleted =
                            dataHelper.deleteBill(billId);

                    if (deleted) {

                        Toast.makeText(this,
                                "Bill deleted successfully!",
                                Toast.LENGTH_SHORT).show();

                        finish();

                    } else {

                        Toast.makeText(this,
                                "Unable to delete bill.",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}