package com.test.mini;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.text.InputType;

public class MainActivity extends Activity {

    private EditText etNumber1, etNumber2;
    private TextView tvResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Root layout
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int padding = dpToPx(16);
        root.setPadding(padding, padding, padding, padding);

        // First number input
        etNumber1 = new EditText(this);
        etNumber1.setHint("Number 1");
        etNumber1.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        root.addView(etNumber1, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        // Second number input
        etNumber2 = new EditText(this);
        etNumber2.setHint("Number 2");
        etNumber2.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        root.addView(etNumber2, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        // Buttons row
        LinearLayout buttonRow = new LinearLayout(this);
        buttonRow.setOrientation(LinearLayout.HORIZONTAL);
        buttonRow.setWeightSum(4);
        root.addView(buttonRow, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        // Operation buttons
        addOperationButton(buttonRow, "+");
        addOperationButton(buttonRow, "-");
        addOperationButton(buttonRow, "*");
        addOperationButton(buttonRow, "/");

        // Result display
        tvResult = new TextView(this);
        tvResult.setTextSize(18);
        tvResult.setPadding(0, dpToPx(16), 0, 0);
        root.addView(tvResult, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        setContentView(root);
    }

    private void addOperationButton(LinearLayout parent, final String op) {
        Button btn = new Button(this);
        btn.setText(op);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1);
        btn.setLayoutParams(lp);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculate(op);
            }
        });
        parent.addView(btn);
    }

    private void calculate(String op) {
        String s1 = etNumber1.getText().toString();
        String s2 = etNumber2.getText().toString();

        if (s1.isEmpty() || s2.isEmpty()) {
            tvResult.setText("Please enter both numbers");
            return;
        }

        try {
            double n1 = Double.parseDouble(s1);
            double n2 = Double.parseDouble(s2);
            double result;

            switch (op) {
                case "+":
                    result = n1 + n2;
                    break;
                case "-":
                    result = n1 - n2;
                    break;
                case "*":
                    result = n1 * n2;
                    break;
                case "/":
                    if (n2 == 0) {
                        tvResult.setText("Cannot divide by zero");
                        return;
                    }
                    result = n1 / n2;
                    break;
                default:
                    result = 0;
            }

            tvResult.setText("Result: " + result);
        } catch (NumberFormatException e) {
            tvResult.setText("Invalid number");
        }
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}
