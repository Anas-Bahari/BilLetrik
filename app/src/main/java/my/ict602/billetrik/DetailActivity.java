package my.ict602.billetrik;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** Shows all the information of one bill, with buttons to edit or delete it. */
public class DetailActivity extends SubPageActivity {

    public static final String EXTRA_BILL_ID = "bill_id";

    private DatabaseHelper database;
    private long billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        setUpToolbar();

        database = new DatabaseHelper(this);
        billId = getIntent().getLongExtra(EXTRA_BILL_ID, Bill.NOT_SAVED);

        findViewById(R.id.buttonEdit).setOnClickListener(v -> {
            Intent intent = new Intent(this, EditActivity.class);
            intent.putExtra(EXTRA_BILL_ID, billId);
            startActivity(intent);
        });
        findViewById(R.id.buttonDelete).setOnClickListener(v -> confirmDelete());
    }

    @Override
    protected void onResume() {
        super.onResume();
        Bill bill = database.getById(billId);
        if (bill == null) {
            finish();
            return;
        }
        setText(R.id.textMonth, getResources().getStringArray(R.array.months)[bill.month]);
        setText(R.id.textUnits, getString(R.string.units_value, bill.units));
        setText(R.id.textTotal, Formats.money(bill.totalCharges));
        setText(R.id.textRebate, Formats.percent(bill.rebate));
        setText(R.id.textFinal, Formats.money(bill.finalCost));
    }

    @Override
    protected void onDestroy() {
        database.close();
        super.onDestroy();
    }

    private void setText(int viewId, String text) {
        ((TextView) findViewById(viewId)).setText(text);
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_title)
                .setMessage(R.string.delete_message)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    database.delete(billId);
                    Toast.makeText(this, R.string.deleted, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
