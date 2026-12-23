package my.ict602.billetrik;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

/** Home page: enter the inputs, see the result on the same page, then save it. */
public class MainActivity extends AppCompatActivity {

    private static final String STATE_SHOWING_RESULT = "showing_result";

    private DatabaseHelper database;
    private BillForm form;
    private ScrollView scrollView;
    private View resultCard;
    /** The bill shown in the result card, or null when no result is showing. */
    private Bill result;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setLogo(R.drawable.ic_logo);

        database = new DatabaseHelper(this);
        scrollView = findViewById(R.id.scrollView);
        resultCard = findViewById(R.id.cardResult);
        form = new BillForm(this, this::hideResult);

        findViewById(R.id.buttonCalculate).setOnClickListener(v -> calculate());
        findViewById(R.id.buttonReset).setOnClickListener(v -> form.clear());
        findViewById(R.id.buttonSave).setOnClickListener(v -> save());
        findViewById(R.id.buttonHistory).setOnClickListener(v -> openHistory());
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_SHOWING_RESULT, result != null);
    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        // The inputs are back after a screen rotation, so show their result again.
        if (savedInstanceState.getBoolean(STATE_SHOWING_RESULT)) {
            calculate();
        }
    }

    @Override
    protected void onDestroy() {
        database.close();
        super.onDestroy();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.menuHistory) {
            openHistory();
            return true;
        }
        if (item.getItemId() == R.id.menuAbout) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void calculate() {
        hideKeyboard();
        Bill bill = form.read(Bill.NOT_SAVED);
        if (bill == null) {
            hideResult();
            return;
        }
        result = bill;
        showResult(bill);
    }

    private void showResult(Bill bill) {
        ((TextView) findViewById(R.id.textBreakdown)).setText(breakdown(bill.units));
        ((TextView) findViewById(R.id.textTotal)).setText(Formats.money(bill.totalCharges));
        ((TextView) findViewById(R.id.textRebateLabel))
                .setText(getString(R.string.rebate_with_percent, Formats.percent(bill.rebate)));
        ((TextView) findViewById(R.id.textRebateAmount)).setText(
                getString(R.string.minus_amount,
                        Formats.money(bill.totalCharges - bill.finalCost)));
        ((TextView) findViewById(R.id.textFinal)).setText(Formats.money(bill.finalCost));
        resultCard.setVisibility(View.VISIBLE);
        scrollView.post(() -> scrollView.smoothScrollTo(0, resultCard.getTop()));
    }

    /** Builds one line for each block used, such as "200 kWh × RM 0.218 = RM 43.60". */
    private String breakdown(int units) {
        int[] used = BillCalculator.splitIntoBlocks(units);
        StringBuilder lines = new StringBuilder();
        for (int i = 0; i < used.length; i++) {
            if (used[i] == 0) {
                break;
            }
            if (i > 0) {
                lines.append('\n');
            }
            double rate = BillCalculator.BLOCK_RATES[i];
            lines.append(getString(R.string.breakdown_line,
                    used[i], String.valueOf(rate), Formats.money(used[i] * rate)));
        }
        return lines.toString();
    }

    private void hideResult() {
        result = null;
        resultCard.setVisibility(View.GONE);
    }

    private void save() {
        Bill existing = database.getByMonth(result.month);
        if (existing == null) {
            store(result);
            return;
        }
        // Each month has one bill, so ask before replacing the old one.
        Bill replacement = Bill.calculate(
                existing.id, result.month, result.units, result.rebate);
        String month = getResources().getStringArray(R.array.months)[result.month];
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.replace_title, month))
                .setMessage(getString(R.string.replace_message, month,
                        Formats.money(existing.finalCost), Formats.money(result.finalCost)))
                .setPositiveButton(R.string.replace, (dialog, which) -> store(replacement))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void store(Bill bill) {
        database.save(bill);
        form.clear();
        Snackbar.make(scrollView, R.string.saved, Snackbar.LENGTH_LONG)
                .setAction(R.string.view, v -> openHistory())
                .show();
    }

    private void openHistory() {
        startActivity(new Intent(this, HistoryActivity.class));
    }

    private void hideKeyboard() {
        InputMethodManager manager =
                (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        manager.hideSoftInputFromWindow(scrollView.getWindowToken(), 0);
    }
}
