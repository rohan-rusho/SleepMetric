package com.example.sleepmetric;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText editTextBedTime, editTextWakeTime, editTextSleepDuration;
    private AppCompatButton btnCalc, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textSleepMetricResult;
    private String resultText = "";

    DecimalFormat format = new DecimalFormat("#0.0");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextBedTime = findViewById(R.id.editTextBedTime);
        editTextWakeTime = findViewById(R.id.editTextWakeTime);
        editTextSleepDuration = findViewById(R.id.editTextSleepDuration);
        btnCalc = findViewById(R.id.btnCalculateSleepMetric);
        btnCopy = findViewById(R.id.btnCopySleepMetric);
        btnShare = findViewById(R.id.btnShareSleepMetric);
        btnReset = findViewById(R.id.btnResetSleepMetric);
        resultCard = findViewById(R.id.resultCardSleepMetric);
        textSleepMetricResult = findViewById(R.id.textSleepMetricResult);

        resultCard.setVisibility(View.VISIBLE);
        textSleepMetricResult.setText("Sleep efficiency score will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateSleepMetric();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });
    }

    private void calculateSleepMetric() {
        String bedStr = editTextBedTime.getText().toString().trim();
        String wakeStr = editTextWakeTime.getText().toString().trim();
        String sleptStr = editTextSleepDuration.getText().toString().trim();

        if (bedStr.isEmpty() || wakeStr.isEmpty() || sleptStr.isEmpty()) {
            Toast.makeText(this, "Enter all fields.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            // Example expected format: "23:15", "06:45", "6.5" (hours slept)
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            Date bedTime = sdf.parse(bedStr);
            Date wakeTime = sdf.parse(wakeStr);
            double sleepDuration = Double.parseDouble(sleptStr);

            if (sleepDuration <= 0) {
                Toast.makeText(this, "Sleep duration must be positive.", Toast.LENGTH_SHORT).show();
                return;
            }

            long bedMillis = bedTime.getTime();
            long wakeMillis = wakeTime.getTime();

            // Handle overnight sleep: if wake < bed, add 24 hours to wake
            if (wakeMillis <= bedMillis) {
                wakeMillis += 24 * 60 * 60 * 1000;
            }
            double inBedHours = (wakeMillis - bedMillis) / (1000.0 * 60 * 60);

            double efficiency = (sleepDuration / inBedHours) * 100.0;

            resultText = "Sleep Efficiency: " + format.format(efficiency) + "%\n\n"
                    + "Example: Bed 23:00, Wake 06:00, Slept 6.5h\n"
                    + "In bed 7h, 6.5/7 = 92.9%";
            textSleepMetricResult.setText(resultText);

            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);

        } catch (Exception e) {
            Toast.makeText(this, "Invalid input. Use HH:mm for times, e.g. 23:10.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("SleepMetric Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextBedTime.setText("");
        editTextWakeTime.setText("");
        editTextSleepDuration.setText("");
        resultText = "";
        textSleepMetricResult.setText("Sleep efficiency score will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}