package com.example.frequencypwmcalculator;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.*;

import java.util.Locale;

public class MainActivity extends Activity {
    EditText frequencyInput, dutyInput;
    Spinner unitSpinner;
    TextView periodOutput, onOutput, offOutput;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().getDecorView().setBackgroundColor(Color.rgb(20, 24, 32));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 28, 24, 24);
        root.setGravity(Gravity.TOP);
        setContentView(root);

        TextView title = new TextView(this);
        title.setText("Frequency & PWM Calculator");
        title.setTextColor(Color.WHITE);
        title.setTextSize(24);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Calculate period, ON-time and OFF-time");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(14);
        subtitle.setPadding(0, 6, 0, 22);
        root.addView(subtitle);

        addLabel(root, "Frequency");
        LinearLayout freqRow = new LinearLayout(this);
        freqRow.setOrientation(LinearLayout.HORIZONTAL);
        frequencyInput = new EditText(this);
        frequencyInput.setSingleLine(true);
        frequencyInput.setInputType(8194);
        frequencyInput.setHint("Enter frequency");
        frequencyInput.setTextColor(Color.WHITE);
        frequencyInput.setHintTextColor(Color.GRAY);
        freqRow.addView(frequencyInput, new LinearLayout.LayoutParams(0, -2, 1));

        unitSpinner = new Spinner(this);
        String[] units = {"Hz", "kHz", "MHz", "GHz"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_dropdown_item, units);
        unitSpinner.setAdapter(adapter);
        freqRow.addView(unitSpinner, new LinearLayout.LayoutParams(110, -2));
        root.addView(freqRow);

        addLabel(root, "Duty cycle (%)");
        dutyInput = new EditText(this);
        dutyInput.setSingleLine(true);
        dutyInput.setInputType(8194);
        dutyInput.setHint("For example: 25");
        dutyInput.setText("50");
        dutyInput.setTextColor(Color.WHITE);
        dutyInput.setHintTextColor(Color.GRAY);
        root.addView(dutyInput);

        Button calculate = new Button(this);
        calculate.setText("CALCULATE");
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2);
        bp.setMargins(0, 18, 0, 18);
        root.addView(calculate, bp);

        periodOutput = addOutput(root, "Period");
        onOutput = addOutput(root, "ON-time");
        offOutput = addOutput(root, "OFF-time");

        calculate.setOnClickListener(v -> calculate());
        frequencyInput.setText("20");
        unitSpinner.setSelection(1);
        calculate();
    }

    void addLabel(LinearLayout root, String text) {
        TextView label = new TextView(this);
        label.setText(text);
        label.setTextColor(Color.LTGRAY);
        label.setTextSize(15);
        label.setPadding(0, 12, 0, 4);
        root.addView(label);
    }

    TextView addOutput(LinearLayout root, String label) {
        TextView view = new TextView(this);
        view.setText(label + ": —");
        view.setTextColor(Color.rgb(110, 210, 255));
        view.setTextSize(19);
        view.setTypeface(null, Typeface.BOLD);
        view.setPadding(0, 14, 0, 8);
        root.addView(view);
        return view;
    }

    void calculate() {
        try {
            double f = Double.parseDouble(frequencyInput.getText().toString().trim());
            double duty = Double.parseDouble(dutyInput.getText().toString().trim());
            if (f <= 0 || duty < 0 || duty > 100) throw new Exception();

            String unit = unitSpinner.getSelectedItem().toString();
            double multiplier = unit.equals("Hz") ? 1 :
                unit.equals("kHz") ? 1e3 : unit.equals("MHz") ? 1e6 : 1e9;
            double periodSeconds = 1.0 / (f * multiplier);
            double onSeconds = periodSeconds * duty / 100.0;
            double offSeconds = periodSeconds - onSeconds;

            periodOutput.setText("Period: " + formatTime(periodSeconds));
            onOutput.setText("ON-time: " + formatTime(onSeconds));
            offOutput.setText("OFF-time: " + formatTime(offSeconds));
        } catch (Exception e) {
            Toast.makeText(this, "Enter a frequency above 0 and duty cycle from 0 to 100.", Toast.LENGTH_LONG).show();
        }
    }

    String formatTime(double seconds) {
        if (seconds >= 1) return String.format(Locale.US, "%.6f s", seconds);
        if (seconds >= 1e-3) return String.format(Locale.US, "%.6f ms", seconds * 1e3);
        if (seconds >= 1e-6) return String.format(Locale.US, "%.6f µs", seconds * 1e6);
        return String.format(Locale.US, "%.6f ns", seconds * 1e9);
    }
}
