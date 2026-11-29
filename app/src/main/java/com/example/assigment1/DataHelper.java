package com.example.assigment1;


import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DataHelper extends SQLiteOpenHelper {

    // Database information
    private static final String DATABASE_NAME = "electricity_bills.db";
    private static final int DATABASE_VERSION = 1;

    // Table information
    private static final String TABLE_BILLS = "bills";

    // Constructor
    public DataHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Create database table
    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_BILLS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month TEXT UNIQUE, " +
                "units INTEGER, " +
                "rebate REAL, " +
                "totalCharges REAL, " +
                "finalCost REAL)";

        db.execSQL(createTable);
    }

    // Upgrade database
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    // Insert bill into database
    public boolean insertBill(Bill bill) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("month", bill.getMonth());
        values.put("units", bill.getUnits());
        values.put("rebate", bill.getRebate());
        values.put("totalCharges", bill.getTotalCharges());
        values.put("finalCost", bill.getFinalCost());

        long result = db.insertWithOnConflict(
                TABLE_BILLS,
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
        );

        return result != -1;
    }

    // Retrieve all bills
    public ArrayList<Bill> getAllBills() {

        ArrayList<Bill> billList = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_BILLS,
                null
        );

        if (cursor.moveToFirst()) {

            do {
                Bill bill = new Bill(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getInt(2),
                        cursor.getDouble(3),
                        cursor.getDouble(4),
                        cursor.getDouble(5)
                );

                billList.add(bill);

            } while (cursor.moveToNext());
        }

        cursor.close();

        return billList;
    }

    // Retrieve one bill using ID
    public Bill getBillById(int id) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_BILLS + " WHERE id = ?",
                new String[]{String.valueOf(id)}
        );

        Bill bill = null;

        if (cursor.moveToFirst()) {

            bill = new Bill(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getInt(2),
                    cursor.getDouble(3),
                    cursor.getDouble(4),
                    cursor.getDouble(5)
            );
        }

        cursor.close();

        return bill;
    }

    // Update existing bill
    public boolean updateBill(Bill bill) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("month", bill.getMonth());
        values.put("units", bill.getUnits());
        values.put("rebate", bill.getRebate());
        values.put("totalCharges", bill.getTotalCharges());
        values.put("finalCost", bill.getFinalCost());

        int result = db.update(
                TABLE_BILLS,
                values,
                "id = ?",
                new String[]{String.valueOf(bill.getId())}
        );

        return result > 0;
    }

    // Delete bill
    public boolean deleteBill(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                TABLE_BILLS,
                "id = ?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }
}
