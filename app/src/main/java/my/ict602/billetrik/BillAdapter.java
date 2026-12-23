package my.ict602.billetrik;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/** Fills each row of the ListView with a month and its final cost. */
public class BillAdapter extends ArrayAdapter<Bill> {

    private final String[] months;

    public BillAdapter(Context context) {
        super(context, R.layout.item_bill);
        months = context.getResources().getStringArray(R.array.months);
    }

    /** Gives the ListView the database id, so a tapped row knows which bill it is. */
    @Override
    public long getItemId(int position) {
        return getItem(position).id;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View row = convertView;
        if (row == null) {
            row = LayoutInflater.from(getContext()).inflate(R.layout.item_bill, parent, false);
        }
        Bill bill = getItem(position);
        ((TextView) row.findViewById(R.id.textMonth)).setText(months[bill.month]);
        ((TextView) row.findViewById(R.id.textFinalCost)).setText(Formats.money(bill.finalCost));
        return row;
    }
}
