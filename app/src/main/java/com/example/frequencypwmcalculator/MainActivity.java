
package com.example.frequencypwmcalculator;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends Activity {

    EditText frequencyInput, dutyInput;
    Spinner unitSpinner;
    TextView periodOutput, onOutput, offOutput;
    WaveformView waveform;

    final int DARK = Color.rgb(20, 24, 32);
    final int FIELD = Color.rgb(38, 50, 68);
    final int BLUE = Color.rgb(110, 210, 255);

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().getDecorView().setBackgroundColor(DARK);

        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 28, 24, 24);
        scroll.addView(root);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("Frequency & PWM Calculator");
        title.setTextColor(Color.WHITE);
        title.setTextSize(24);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Automatic frequency and PWM calculations");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(14);
        subtitle.setPadding(0, 6, 0, 22);
        root.addView(subtitle);

        addLabel(root, "Frequency");

        LinearLayout freqRow = new LinearLayout(this);
        freqRow.setOrientation(LinearLayout.HORIZONTAL);

        frequencyInput = new EditText(this);
        frequencyInput.setSingleLine(true);
        frequencyInput.setInputType(
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_FLAG_DECIMAL);
        frequencyInput.setHint("Enter frequency");
        frequencyInput.setTextColor(Color.WHITE);
        frequencyInput.setHintTextColor(Color.GRAY);
        frequencyInput.setBackgroundColor(FIELD);

        freqRow.addView(frequencyInput,
            new LinearLayout.LayoutParams(0, dp(52), 1));

        unitSpinner = new Spinner(this);

        String[] units = {"Hz", "kHz", "MHz", "GHz"};

        ArrayAdapter<String> adapter =
            new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                units) {

                @Override
                public View getView(
                    int position,
                    View convertView,
                    ViewGroup parent) {

                    TextView text = (TextView)
                        super.getView(position, convertView, parent);

                    text.setTextColor(Color.WHITE);
                    text.setTextSize(17);
                    text.setGravity(Gravity.CENTER);
                    text.setBackgroundColor(FIELD);

                    return text;
                }

                @Override
                public View getDropDownView(
                    int position,
                    View convertView,
                    ViewGroup parent) {

                    TextView text = (TextView)
                        super.getDropDownView(
                            position, convertView, parent);

                    text.setTextColor(Color.WHITE);
                    text.setTextSize(17);
                    text.setPadding(16, 16, 16, 16);
                    text.setBackgroundColor(FIELD);

                    return text;
                }
            };

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item);

        unitSpinner.setAdapter(adapter);
        unitSpinner.setBackgroundColor(FIELD);

        freqRow.addView(unitSpinner,
            new LinearLayout.LayoutParams(dp(110), dp(52)));

        root.addView(freqRow);

        addLabel(root, "Duty cycle (%)");

        dutyInput = new EditText(this);
        dutyInput.setSingleLine(true);
        dutyInput.setInputType(
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_FLAG_DECIMAL);
        dutyInput.setHint("For example: 25");
        dutyInput.setText("50");
        dutyInput.setTextColor(Color.WHITE);
        dutyInput.setHintTextColor(Color.GRAY);
        dutyInput.setBackgroundColor(FIELD);
        root.addView(dutyInput);

        periodOutput = addOutput(root, "Period");
        onOutput = addOutput(root, "ON-time");
        offOutput = addOutput(root, "OFF-time");

        addLabel(root, "PWM Waveform");

        waveform = new WaveformView(this);

        LinearLayout.LayoutParams graphParams =
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(190));

        graphParams.setMargins(0, 12, 0, 20);
        root.addView(waveform, graphParams);

        TextView graphInfo = new TextView(this);
        graphInfo.setText("HIGH = ON     LOW = OFF");
        graphInfo.setTextColor(Color.LTGRAY);
        graphInfo.setTextSize(13);
        graphInfo.setGravity(Gravity.CENTER);
        root.addView(graphInfo);

        TextWatcher watcher = new TextWatcher() {

            @Override
            public void beforeTextChanged(
                CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(
                CharSequence s, int start, int before, int count) {
                calculate();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        frequencyInput.addTextChangedListener(watcher);
        dutyInput.addTextChangedListener(watcher);

        unitSpinner.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {

                @Override
                public void onItemSelected(
                    android.widget.AdapterView<?> parent,
                    View view, int position, long id) {

                    if (view instanceof TextView) {
                        ((TextView) view).setTextColor(Color.WHITE);
                        ((TextView) view).setBackgroundColor(FIELD);
                    }

                    calculate();
                }

                @Override
                public void onNothingSelected(
                    android.widget.AdapterView<?> parent) {}
            });

        unitSpinner.setSelection(1);
        frequencyInput.setText("20");
        calculate();
    }

    int dp(int value) {
        return (int) (value *
            getResources().getDisplayMetrics().density + 0.5f);
    }

    void addLabel(LinearLayout root, String text) {
        TextView label = new TextView(this);
        label.setText(text);
        label.setTextColor(Color.LTGRAY);
        label.setTextSize(15);
        label.setPadding(0, 14, 0, 4);
        root.addView(label);
    }

    TextView addOutput(LinearLayout root, String label) {
        TextView view = new TextView(this);
        view.setText(label + ": —");
        view.setTextColor(BLUE);
        view.setTextSize(19);
        view.setTypeface(null, Typeface.BOLD);
        view.setPadding(0, 12, 0, 8);
        root.addView(view);
        return view;
    }

    void calculate() {
        try {
            String frequencyText =
                frequencyInput.getText().toString()
                    .trim().replace(',', '.');

            String dutyText =
                dutyInput.getText().toString()
                    .trim().replace(',', '.');

            if (frequencyText.isEmpty() || dutyText.isEmpty()) {
                clearResults();
                return;
            }

            double frequency =
                Double.parseDouble(frequencyText);

            double duty =
                Double.parseDouble(dutyText);

            if (!Double.isFinite(frequency) ||
                !Double.isFinite(duty) ||
                frequency <= 0 || duty < 0 || duty > 100) {
                clearResults();
                return;
            }

            String unit =
                unitSpinner.getSelectedItem().toString();

            double multiplier;

            switch (unit) {
                case "kHz":
                    multiplier = 1_000.0;
                    break;

                case "MHz":
                    multiplier = 1_000_000.0;
                    break;

                case "GHz":
                    multiplier = 1_000_000_000.0;
                    break;

                default:
                    multiplier = 1.0;
                    break;
            }

            double frequencyHz = frequency * multiplier;

            if (!Double.isFinite(frequencyHz) ||
                frequencyHz <= 0) {
                clearResults();
                return;
            }

            double period = 1.0 / frequencyHz;
            double onTime = period * duty / 100.0;
            double offTime = period - onTime;

            periodOutput.setText(
                "Period: " + formatTime(period));

            onOutput.setText(
                "ON-time: " + formatTime(onTime));

            offOutput.setText(
                "OFF-time: " + formatTime(offTime));

            waveform.setDuty(duty);

        } catch (Exception e) {
            clearResults();
        }
    }

    void clearResults() {
        periodOutput.setText("Period: —");
        onOutput.setText("ON-time: —");
        offOutput.setText("OFF-time: —");
        waveform.setDuty(50);
    }

    String formatTime(double seconds) {

        double value;
        String unit;

        if (seconds >= 1) {
            value = seconds;
            unit = "s";
        } else if (seconds >= 1e-3) {
            value = seconds * 1e3;
            unit = "ms";
        } else if (seconds >= 1e-6) {
            value = seconds * 1e6;
            unit = "µs";
        } else {
            value = seconds * 1e9;
            unit = "ns";
        }

        return String.format(Locale.US, "%.6f", value)
            .replaceAll("0+$", "")
            .replaceAll("\\.$", "") + " " + unit;
    }

    class WaveformView extends View {

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        double duty = 50;

        WaveformView(Activity context) {
            super(context);
        }

        void setDuty(double value) {
            duty = value;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            float w = getWidth();
            float h = getHeight();

            float left = dp(35);
            float right = w - dp(12);
            float top = dp(15);
            float bottom = h - dp(28);

            float high = top + (bottom - top) * 0.20f;
            float low = bottom - (bottom - top) * 0.15f;

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.rgb(29, 36, 48));

            canvas.drawRoundRect(
                0, 0, w, h, dp(12), dp(12), paint);

            paint.setStrokeWidth(dp(1));
            paint.setColor(Color.rgb(65, 75, 90));

            for (int i = 0; i <= 4; i++) {
                float y = top + (bottom - top) * i / 4f;
                canvas.drawLine(left, y, right, y, paint);
            }

            for (int i = 0; i <= 4; i++) {
                float x = left + (right - left) * i / 4f;
                canvas.drawLine(x, top, x, bottom, paint);
            }

            paint.setColor(Color.LTGRAY);
            paint.setTextSize(dp(11));

            canvas.drawText(
                "HIGH", dp(2), high + dp(4), paint);

            canvas.drawText(
                "LOW", dp(5), low + dp(4), paint);

            float width = right - left;
            float periodWidth = width / 2f;
            float highWidth =
                periodWidth * (float) duty / 100f;

            Path path = new Path();
            path.moveTo(left, low);

            for (int i = 0; i < 2; i++) {

                float start = left + i * periodWidth;
                float highEnd = start + highWidth;
                float end = start + periodWidth;

                path.lineTo(start, high);
                path.lineTo(highEnd, high);
                path.lineTo(highEnd, low);
                path.lineTo(end, low);
            }

            paint.setColor(Color.rgb(65, 210, 255));
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(3));
            paint.setStrokeJoin(Paint.Join.ROUND);

            canvas.drawPath(path, paint);

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.LTGRAY);
            paint.setTextSize(dp(11));

            canvas.drawText(
                "0", left - dp(3), h - dp(8), paint);

            canvas.drawText(
                "2 periods", right - dp(65), h - dp(8), paint);
        }
    }
}
