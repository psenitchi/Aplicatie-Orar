package md.unischedule;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.view.MenuItem;
public class BaseActivity extends Activity {
    protected DatabaseHelper db;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        db = new DatabaseHelper(this);
        if (getActionBar() != null) getActionBar().setDisplayHomeAsUpEnabled(!(this instanceof MainActivity));
    }
    protected void go(Class<?> screen) {
        startActivity(new Intent(this, screen));
    }
    @Override public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    @Override protected void onDestroy() {
        db.close();
        super.onDestroy();
    }
}
