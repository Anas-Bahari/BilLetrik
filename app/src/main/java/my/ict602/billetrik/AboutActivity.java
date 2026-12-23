package my.ict602.billetrik;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

/** Shows the student's details, the copyright, the website link and the full instructions. */
public class AboutActivity extends SubPageActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        setUpToolbar();
        findViewById(R.id.textWebsite).setOnClickListener(v -> openWebsite());
    }

    private void openWebsite() {
        Uri website = Uri.parse(getString(R.string.website_url));
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, website));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.error_no_browser, Toast.LENGTH_LONG).show();
        }
    }
}
