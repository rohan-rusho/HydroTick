package com.monilultramaxp.hydrotick;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextWakeTime, editTextCurrentTime;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textHydroTickResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextWakeTime = findViewById(R.id.editTextWakeTime);
        editTextCurrentTime = findViewById(R.id.editTextCurrentTime);
        btnCalculate = findViewById(R.id.btnCalculateHydroTick);
        btnCopy = findViewById(R.id.btnCopyHydroTick);
        btnShare = findViewById(R.id.btnShareHydroTick);
        btnReset = findViewById(R.id.btnResetHydroTick);
        resultCard = findViewById(R.id.resultCardHydroTick);
        textHydroTickResult = findViewById(R.id.textHydroTickResult);

        resultCard.setVisibility(View.VISIBLE);
        textHydroTickResult.setText("Water reminders count due will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateHydroTick());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateHydroTick() {
        String wakeStr = editTextWakeTime.getText().toString().trim();
        String currentStr = editTextCurrentTime.getText().toString().trim();

        if (wakeStr.isEmpty() || currentStr.isEmpty()) {
            Toast.makeText(this, "Enter wake and current time.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            String[] wakeParts = wakeStr.split(":");
            String[] currParts = currentStr.split(":");
            if (wakeParts.length != 2 || currParts.length != 2)
                throw new Exception();

            int wakeHour = Integer.parseInt(wakeParts[0]);
            int wakeMin = Integer.parseInt(wakeParts[1]);
            int currHour = Integer.parseInt(currParts[0]);
            int currMin = Integer.parseInt(currParts[1]);

            if (wakeHour < 0 || wakeHour > 23 || wakeMin < 0 || wakeMin > 59 ||
                    currHour < 0 || currHour > 23 || currMin < 0 || currMin > 59) {
                resultText = "Use HH:mm 24h format.";
            } else {
                int wakeTotal = wakeHour * 60 + wakeMin;
                int currTotal = currHour * 60 + currMin;
                int minutesSinceWake = currTotal - wakeTotal;
                if (minutesSinceWake < 0) minutesSinceWake = 0;
                int reminders = (int)Math.floor(minutesSinceWake / 120.0);
                resultText = "Water Reminders Due: " + reminders;
            }

            textHydroTickResult.setText(resultText);
            btnCopy.setVisibility(resultText.startsWith("Water Reminders Due:") ? View.VISIBLE : View.GONE);
            btnShare.setVisibility(resultText.startsWith("Water Reminders Due:") ? View.VISIBLE : View.GONE);

        } catch (Exception e) {
            resultText = "Enter times as HH:mm (e.g., 07:30)";
            textHydroTickResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Water Reminders Due:")) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("HydroTick Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Water Reminders Due:")) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextWakeTime.setText("");
        editTextCurrentTime.setText("");
        resultText = "";
        textHydroTickResult.setText("Water reminders count due will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}