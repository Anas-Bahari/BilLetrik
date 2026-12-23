package my.ict602.billetrik;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/** Stores the bills in a local SQLite database, with one bill for each month. */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "bills.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE = "bills";
    private static final String COL_ID = "id";
    private static final String COL_MONTH = "month";
    private static final String COL_UNITS = "units";
    private static final String COL_REBATE = "rebate";
    private static final String COL_TOTAL = "total_charges";
    private static final String COL_FINAL = "final_cost";

    public DatabaseHelper(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MONTH + " INTEGER NOT NULL UNIQUE, "
                + COL_UNITS + " INTEGER NOT NULL, "
                + COL_REBATE + " REAL NOT NULL, "
                + COL_TOTAL + " REAL NOT NULL, "
                + COL_FINAL + " REAL NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 is the only version, so there is nothing to upgrade yet.
    }

    /** Adds a new bill, or updates the existing row when the bill already has an id. */
    public void save(Bill bill) {
        ContentValues values = new ContentValues();
        values.put(COL_MONTH, bill.month);
        values.put(COL_UNITS, bill.units);
        values.put(COL_REBATE, bill.rebate);
        values.put(COL_TOTAL, bill.totalCharges);
        values.put(COL_FINAL, bill.finalCost);

        SQLiteDatabase db = getWritableDatabase();
        if (bill.id == Bill.NOT_SAVED) {
            db.insertOrThrow(TABLE, null, values);
        } else {
            db.update(TABLE, values, COL_ID + " = ?", new String[]{String.valueOf(bill.id)});
        }
    }

    public void delete(long id) {
        getWritableDatabase().delete(TABLE, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    /** Returns every bill, from January to December. */
    public List<Bill> getAll() {
        return query(null, null);
    }

    /** Returns the bill with this id, or null when there is none. */
    public Bill getById(long id) {
        return first(query(COL_ID + " = ?", String.valueOf(id)));
    }

    /** Returns the bill saved for this month, or null when there is none. */
    public Bill getByMonth(int month) {
        return first(query(COL_MONTH + " = ?", String.valueOf(month)));
    }

    private static Bill first(List<Bill> bills) {
        return bills.isEmpty() ? null : bills.get(0);
    }

    private List<Bill> query(String where, String value) {
        String[] args = value == null ? null : new String[]{value};
        List<Bill> bills = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(
                TABLE, null, where, args, null, null, COL_MONTH)) {
            while (c.moveToNext()) {
                bills.add(new Bill(
                        c.getLong(c.getColumnIndexOrThrow(COL_ID)),
                        c.getInt(c.getColumnIndexOrThrow(COL_MONTH)),
                        c.getInt(c.getColumnIndexOrThrow(COL_UNITS)),
                        c.getDouble(c.getColumnIndexOrThrow(COL_REBATE)),
                        c.getDouble(c.getColumnIndexOrThrow(COL_TOTAL)),
                        c.getDouble(c.getColumnIndexOrThrow(COL_FINAL))));
            }
        }
        return bills;
    }
}
