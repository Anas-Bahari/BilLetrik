package my.ict602.billetrik;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;

/** Shows the month and final cost of every saved bill in a ListView. */
public class HistoryActivity extends SubPageActivity {

    private DatabaseHelper database;
    private BillAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        setUpToolbar();

        database = new DatabaseHelper(this);
        adapter = new BillAdapter(this);

        ListView listView = findViewById(R.id.listBills);
        listView.addHeaderView(
                getLayoutInflater().inflate(R.layout.header_history, listView, false), null, false);
        listView.setAdapter(adapter);
        listView.setEmptyView(findViewById(R.id.viewEmpty));
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra(DetailActivity.EXTRA_BILL_ID, id);
            startActivity(intent);
        });
        findViewById(R.id.buttonAddFirst).setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Load again each time, because a bill may have been edited or deleted.
        adapter.clear();
        adapter.addAll(database.getAll());
    }

    @Override
    protected void onDestroy() {
        database.close();
        super.onDestroy();
    }
}
