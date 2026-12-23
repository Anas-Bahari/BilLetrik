package my.ict602.billetrik;

import android.app.Activity;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.TextView;

import com.google.android.material.slider.Slider;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Arrays;

/**
 * The three inputs (month, units and rebate) from form_bill.xml.
 * The home page and the edit page share this class, so both check the input the same way.
 */
public class BillForm {

    private final Activity activity;
    private final String[] months;
    private final TextInputLayout monthLayout;
    private final AutoCompleteTextView monthInput;
    private final TextInputLayout unitsLayout;
    private final EditText unitsInput;
    private final Slider rebateSlider;
    private final TextView rebateValue;

    /** @param onChanged runs each time the user changes any input */
    public BillForm(Activity activity, Runnable onChanged) {
        this.activity = activity;
        months = activity.getResources().getStringArray(R.array.months);
        monthLayout = activity.findViewById(R.id.layoutMonth);
        monthInput = activity.findViewById(R.id.inputMonth);
        unitsLayout = activity.findViewById(R.id.layoutUnits);
        unitsInput = activity.findViewById(R.id.inputUnits);
        rebateSlider = activity.findViewById(R.id.sliderRebate);
        rebateValue = activity.findViewById(R.id.textRebateValue);

        monthInput.setAdapter(new MonthAdapter(activity, months));

        monthInput.addTextChangedListener(new AfterTextChanged(() -> {
            monthLayout.setError(null);
            onChanged.run();
        }));
        unitsInput.addTextChangedListener(new AfterTextChanged(() -> {
            unitsLayout.setError(null);
            onChanged.run();
        }));
        rebateSlider.setLabelFormatter(Formats::percent);
        rebateSlider.addOnChangeListener((slider, value, fromUser) -> {
            showRebate();
            onChanged.run();
        });
        showRebate();
    }

    /** Checks the inputs. Returns the calculated bill, or null after showing the errors. */
    public Bill read(long id) {
        int month = Arrays.asList(months).indexOf(monthInput.getText().toString());
        if (month < 0) {
            monthLayout.setError(activity.getString(R.string.error_month));
        }

        int units = 0;
        String text = unitsInput.getText().toString().trim();
        if (text.isEmpty()) {
            unitsLayout.setError(activity.getString(R.string.error_units_empty));
        } else {
            // The field only accepts up to 4 digits, so this cannot overflow.
            units = Integer.parseInt(text);
            if (units < BillCalculator.MIN_UNITS || units > BillCalculator.MAX_UNITS) {
                unitsLayout.setError(activity.getString(R.string.error_units_range));
                units = 0;
            }
        }

        if (month < 0 || units == 0) {
            return null;
        }
        return Bill.calculate(id, month, units, rebateSlider.getValue());
    }

    public void fill(Bill bill) {
        monthInput.setText(months[bill.month], false);
        unitsInput.setText(String.valueOf(bill.units));
        rebateSlider.setValue((float) bill.rebate);
    }

    public void clear() {
        monthInput.setText("", false);
        unitsInput.setText("");
        rebateSlider.setValue(0);
    }

    public void showMonthError(String message) {
        monthLayout.setError(message);
    }

    private void showRebate() {
        rebateValue.setText(Formats.percent(rebateSlider.getValue()));
    }

    /** A TextWatcher that only needs the "after" event. */
    private static class AfterTextChanged implements TextWatcher {
        private final Runnable action;

        AfterTextChanged(Runnable action) {
            this.action = action;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable s) {
            action.run();
        }
    }
}
