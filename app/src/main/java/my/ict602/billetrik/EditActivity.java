package my.ict602.billetrik;

import android.os.Bundle;
import android.widget.Toast;

/** Changes a saved bill. The charges are calculated again before it is updated. */
public class EditActivity extends SubPageActivity {

    private DatabaseHelper database;
    private BillForm form;
    private long billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit);
        setUpToolbar();

        database = new DatabaseHelper(this);
        billId = getIntent().getLongExtra(DetailActivity.EXTRA_BILL_ID, Bill.NOT_SAVED);
        Bill bill = database.getById(billId);
        if (bill == null) {
            finish();
            return;
        }

        form = new BillForm(this, () -> { });
        // After a screen rotation, Android restores what the user typed instead.
        if (savedInstanceState == null) {
            form.fill(bill);
        }
        findViewById(R.id.buttonUpdate).setOnClickListener(v -> update());
        findViewById(R.id.buttonCancel).setOnClickListener(v -> finish());
    }

    @Override
    protected void onDestroy() {
        database.close();
        super.onDestroy();
    }

    private void update() {
        Bill bill = form.read(billId);
        if (bill == null) {
            return;
        }
        Bill sameMonth = database.getByMonth(bill.month);
        if (sameMonth != null && sameMonth.id != billId) {
            form.showMonthError(getString(R.string.error_month_taken));
            return;
        }
        database.save(bill);
        Toast.makeText(this, R.string.updated, Toast.LENGTH_SHORT).show();
        finish();
    }
}
