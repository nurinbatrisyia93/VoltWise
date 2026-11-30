
package com.example.voltwise;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DataHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "voltwise.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_NAME = "electricity_bills";

    public static final String COL_ID = "id";
    public static final String COL_MONTH = "month";
    public static final String COL_UNITS = "units";
    public static final String COL_REBATE = "rebate";
    public static final String COL_TOTAL = "total_charges";
    public static final String COL_FINAL = "final_cost";

    public DataHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String sql = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MONTH + " TEXT NOT NULL, " +
                COL_UNITS + " INTEGER NOT NULL, " +
                COL_REBATE + " REAL NOT NULL, " +
                COL_TOTAL + " REAL NOT NULL, " +
                COL_FINAL + " REAL NOT NULL)";

        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // Calculate electricity charges using progressive blocks
    public static double calculateTotal(int units) {

        double total = 0;

        if (units <= 200) {
            total = units * 0.218;
        }
        else if (units <= 300) {
            total = (200 * 0.218) +
                    ((units - 200) * 0.334);
        }
        else if (units <= 600) {
            total = (200 * 0.218) +
                    (100 * 0.334) +
                    ((units - 300) * 0.516);
        }
        else {
            total = (200 * 0.218) +
                    (100 * 0.334) +
                    (300 * 0.516) +
                    ((units - 600) * 0.546);
        }

        return total;
    }

    // Calculate final cost after rebate
    public static double calculateFinal(double total, double rebate) {
        return total - (total * rebate / 100.0);
    }

    // Insert electricity bill
    public long insertBill(String month, int units,
                           double rebate, double total, double finalCost) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_REBATE, rebate);
        values.put(COL_TOTAL, total);
        values.put(COL_FINAL, finalCost);

        return db.insert(TABLE_NAME, null, values);
    }

    // Retrieve all saved bills
    public Cursor getAllBills() {

        SQLiteDatabase db = getReadableDatabase();

        return db.query(
                TABLE_NAME,
                null,
                null,
                null,
                null,
                null,
                COL_ID + " DESC"
        );
    }

    // Retrieve one bill using ID
    public Cursor getBillById(int id) {

        SQLiteDatabase db = getReadableDatabase();

        return db.query(
                TABLE_NAME,
                null,
                COL_ID + "=?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );
    }

    // Update saved bill
    public int updateBill(int id, String month, int units,
                          double rebate, double total, double finalCost) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_REBATE, rebate);
        values.put(COL_TOTAL, total);
        values.put(COL_FINAL, finalCost);

        return db.update(
                TABLE_NAME,
                values,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );
    }

    // Delete saved bill
    public int deleteBill(int id) {

        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                TABLE_NAME,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );
    }
}
