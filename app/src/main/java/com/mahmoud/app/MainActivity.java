package com.mahmoud.app;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private TextView tvDisplay;
    private RecyclerView rvHistory;
    private HistoryAdapter historyAdapter;
    private final List<String> historyList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvDisplay = findViewById(R.id.tvDisplay);
        rvHistory = findViewById(R.id.rvHistory);

        // Setup RecyclerView for calculation history
        historyAdapter = new HistoryAdapter(historyList);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        rvHistory.setAdapter(historyAdapter);

        // Register click listeners for all calculator buttons
        int[] buttonIds = new int[]{
                R.id.btnZero, R.id.btnOne, R.id.btnTwo, R.id.btnThree,
                R.id.btnFour, R.id.btnFive, R.id.btnSix, R.id.btnSeven,
                R.id.btnEight, R.id.btnNine, R.id.btnAdd, R.id.btnSubtract,
                R.id.btnMultiply, R.id.btnDivide, R.id.btnClear, R.id.btnEquals
        };
        for (int id : buttonIds) {
            MaterialButton btn = findViewById(id);
            btn.setOnClickListener(this::onButtonClicked);
        }
    }

    private void onButtonClicked(View view) {
        if (!(view instanceof MaterialButton)) return;
        MaterialButton btn = (MaterialButton) view;
        String txt = btn.getText().toString();
        switch (view.getId()) {
            case R.id.btnClear:
                tvDisplay.setText("");
                break;
            case R.id.btnEquals:
                String expression = tvDisplay.getText().toString();
                if (expression.isEmpty()) {
                    Toast.makeText(this, getString(R.string.empty_expression), Toast.LENGTH_SHORT).show();
                    return;
                }
                try {
                    double result = evaluateExpression(expression);
                    String resultStr = String.valueOf(result);
                    tvDisplay.setText(resultStr);
                    // Add to history
                    historyList.add(0, expression + " = " + resultStr);
                    historyAdapter.notifyItemInserted(0);
                    rvHistory.scrollToPosition(0);
                } catch (Exception e) {
                    Toast.makeText(this, getString(R.string.error_evaluation), Toast.LENGTH_SHORT).show();
                }
                break;
            default:
                // Append digit or operator
                tvDisplay.append(txt);
                break;
        }
    }

    /**
     * Very simple evaluator supporting +, -, *, / with two operands.
     * It does NOT handle operator precedence or parentheses – sufficient for a demo.
     */
    private double evaluateExpression(@NonNull String expr) throws IllegalArgumentException {
        expr = expr.replaceAll("\\s+", ""); // remove spaces
        char operator = 0;
        int opPos = -1;
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            if (c == '+' || c == '-' || c == '*' || c == '/') {
                operator = c;
                opPos = i;
                break;
            }
        }
        if (opPos == -1) throw new IllegalArgumentException("No operator found");
        double left = Double.parseDouble(expr.substring(0, opPos));
        double right = Double.parseDouble(expr.substring(opPos + 1));
        switch (operator) {
            case '+':
                return left + right;
            case '-':
                return left - right;
            case '*':
                return left * right;
            case '/':
                if (right == 0) throw new IllegalArgumentException("Division by zero");
                return left / right;
            default:
                throw new IllegalArgumentException("Unsupported operator");
        }
    }

    // ---------- RecyclerView Adapter for History ----------
    private static class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
        private final List<String> data;
        HistoryAdapter(List<String> data) { this.data = data; }
        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_history, parent, false);
            return new ViewHolder(view);
        }
        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            holder.tvExpression.setText(data.get(position));
        }
        @Override
        public int getItemCount() { return data.size(); }
        static class ViewHolder extends RecyclerView.ViewHolder {
            final TextView tvExpression;
            ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvExpression = itemView.findViewById(R.id.tvExpression);
            }
        }
    }
}
