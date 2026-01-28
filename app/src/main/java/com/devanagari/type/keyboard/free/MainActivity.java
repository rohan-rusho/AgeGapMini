package com.devanagari.type.keyboard.free;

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
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private EditText editTextBirthA, editTextBirthB;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textAgeGapResult;
    private String resultText = "";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextBirthA = findViewById(R.id.editTextBirthA);
        editTextBirthB = findViewById(R.id.editTextBirthB);
        btnCalculate = findViewById(R.id.btnCalculateAgeGap);
        btnCopy = findViewById(R.id.btnCopyAgeGap);
        btnShare = findViewById(R.id.btnShareAgeGap);
        btnReset = findViewById(R.id.btnResetAgeGap);
        resultCard = findViewById(R.id.resultCardAgeGapMini);
        textAgeGapResult = findViewById(R.id.textAgeGapResult);

        resultCard.setVisibility(View.VISIBLE);
        textAgeGapResult.setText("The age difference will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateAgeGap();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateAgeGap() {
        String birthAStr = editTextBirthA.getText().toString().trim();
        String birthBStr = editTextBirthB.getText().toString().trim();

        if (birthAStr.isEmpty() || birthBStr.isEmpty()) {
            Toast.makeText(this, "Enter both birthdates.", Toast.LENGTH_SHORT).show();
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        try {
            Date dateA = sdf.parse(birthAStr);
            Date dateB = sdf.parse(birthBStr);

            if (dateA == null || dateB == null) throw new ParseException("", 0);

            long diffMillis = Math.abs(dateA.getTime() - dateB.getTime());
            long diffYears = diffMillis / (long)(365.25 * 24 * 60 * 60 * 1000);
            long daysRemainder = TimeUnit.MILLISECONDS.toDays(diffMillis) - diffYears * 365;
            resultText = "Age difference: " + diffYears + " years, " + daysRemainder + " days";
            textAgeGapResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (ParseException e) {
            Toast.makeText(this, "Date format must be yyyy-MM-dd (e.g. 1990-04-26)", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("AgeGapMini Result", resultText);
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
        editTextBirthA.setText("");
        editTextBirthB.setText("");
        resultText = "";
        textAgeGapResult.setText("The age difference will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}