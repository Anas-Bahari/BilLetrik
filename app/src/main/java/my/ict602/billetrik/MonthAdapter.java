package my.ict602.billetrik;

import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.Filter;

import androidx.annotation.NonNull;

/**
 * The month dropdown. A normal ArrayAdapter hides the items that do not match the text in the
 * field, so after choosing "March" only March would be offered. This one always shows all 12.
 */
public class MonthAdapter extends ArrayAdapter<String> {

    public MonthAdapter(Context context, String[] months) {
        super(context, android.R.layout.simple_list_item_1, months);
    }

    @NonNull
    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                return new FilterResults();
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                notifyDataSetChanged();
            }
        };
    }
}
