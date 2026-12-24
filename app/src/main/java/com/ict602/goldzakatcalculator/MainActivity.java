package com.ict602.goldzakatcalculator;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.card.MaterialCardView;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // Replace this with your real GitHub repository URL before submitting
    private static final String APP_URL = "https://github.com/moon-73/GoldZakatCalculator.git";

    private EditText etWeight, etGoldValue;
    private RadioGroup rgGoldType;
    private RadioButton rbKeep;
    private MaterialCardView cardResult;
    private TextView tvTotalGoldValue, tvZakatPayable, tvTotalZakat, tvNotice;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Set up the custom Toolbar as the ActionBar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Link UI elements from XML to Java
        etWeight = findViewById(R.id.etWeight);
        etGoldValue = findViewById(R.id.etGoldValue);
        rgGoldType = findViewById(R.id.rgGoldType);
        rbKeep = findViewById(R.id.rbKeep);
        Button btnCalculate = findViewById(R.id.btnCalculate);
        Button btnReset = findViewById(R.id.btnReset);

        cardResult = findViewById(R.id.cardResult);
        tvTotalGoldValue = findViewById(R.id.tvTotalGoldValue);
        tvZakatPayable = findViewById(R.id.tvZakatPayable);
        tvTotalZakat = findViewById(R.id.tvTotalZakat);
        tvNotice = findViewById(R.id.tvNotice);

        btnCalculate.setOnClickListener(v -> calculateZakat());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateZakat() {
        String weightStr = etWeight.getText().toString().trim();
        String valueStr = etGoldValue.getText().toString().trim();

        // 1. Validate empty inputs (Good Design Practice)
        if (TextUtils.isEmpty(weightStr)) {
            etWeight.setError("Please enter the gold weight in grams");
            etWeight.requestFocus();
            Toast.makeText(this, "Gold weight cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(valueStr)) {
            etGoldValue.setError("Please enter the current gold value per gram");
            etGoldValue.requestFocus();
            Toast.makeText(this, "Gold value cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedTypeId = rgGoldType.getCheckedRadioButtonId();
        if (selectedTypeId == -1) {
            Toast.makeText(this, "Please select Keep or Wear", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. Parse numbers safely and check for valid positive values
        double weight;
        double goldValue;
        try {
            weight = Double.parseDouble(weightStr);
            goldValue = Double.parseDouble(valueStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numeric values", Toast.LENGTH_SHORT).show();
            return;
        }

        if (weight <= 0) {
            etWeight.setError("Weight must be greater than 0");
            etWeight.requestFocus();
            return;
        }

        if (goldValue <= 0) {
            etGoldValue.setError("Gold value must be greater than 0");
            etGoldValue.requestFocus();
            return;
        }

        // 3. Determine uruf (X): Keep = 85g, Wear = 200g
        double uruf = (selectedTypeId == R.id.rbKeep) ? 85.0 : 200.0;

        // 4. Perform Zakat Calculations
        double totalGoldValue = weight * goldValue;
        double excessWeight = weight - uruf;
        double zakatPayable = (excessWeight > 0) ? (excessWeight * goldValue) : 0.0;
        double totalZakat = zakatPayable * 0.025;

        // 5. Display Outputs formatted to 2 decimal places
        tvTotalGoldValue.setText(String.format(Locale.getDefault(), "RM %,.2f", totalGoldValue));
        tvZakatPayable.setText(String.format(Locale.getDefault(), "RM %,.2f", zakatPayable));
        tvTotalZakat.setText(String.format(Locale.getDefault(), "RM %,.2f", totalZakat));

        // 6. Display helpful notice based on uruf
        if (excessWeight <= 0) {
            tvNotice.setText(String.format(Locale.getDefault(),
                    "Notice: Your gold weight (%.2fg) does not exceed the uruf threshold (%.0fg). No zakat is payable.",
                    weight, uruf));
        } else {
            tvNotice.setText(String.format(Locale.getDefault(),
                    "Notice: Your gold exceeds the uruf threshold (%.0fg) by %.2fg. Zakat is calculated at 2.5%% of the payable value.",
                    uruf, excessWeight));
        }

        cardResult.setVisibility(View.VISIBLE);
    }

    private void resetFields() {
        etWeight.setText("");
        etGoldValue.setText("");
        etWeight.setError(null);
        etGoldValue.setError(null);
        rbKeep.setChecked(true);
        cardResult.setVisibility(View.GONE);
        Toast.makeText(this, "Fields cleared", Toast.LENGTH_SHORT).show();
    }

    // Load the ActionBar menu (Share + About)
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    // Handle clicks on Share and About buttons in the ActionBar
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_share) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Gold Zakat Calculator App");
            shareIntent.putExtra(Intent.EXTRA_TEXT,
                    "Check out my Gold Zakat Calculator Android app on GitHub: " + APP_URL);
            startActivity(Intent.createChooser(shareIntent, "Share App URL via"));
            return true;
        } else if (id == R.id.action_about) {
            Intent aboutIntent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(aboutIntent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}