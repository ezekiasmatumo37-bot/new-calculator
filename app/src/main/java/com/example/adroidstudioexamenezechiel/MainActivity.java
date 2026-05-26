package com.example.adroidstudioexamenezechiel;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private TextView tvDisplay;
    private double firstValue = Double.NaN;
    private String currentOperator;
    private boolean isNewOp = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Gestion des marges système (barre d'état, navigation)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvDisplay = findViewById(R.id.tvDisplay);

        // Initialisation des boutons numériques
        int[] numericButtons = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnDot
        };

        View.OnClickListener listener = v -> {
            Button b = (Button) v;
            if (isNewOp) {
                tvDisplay.setText("");
                isNewOp = false;
            }
            tvDisplay.append(b.getText().toString());
        };

        for (int id : numericButtons) {
            findViewById(id).setOnClickListener(listener);
        }

        // Boutons d'opérations
        findViewById(R.id.btnPlus).setOnClickListener(v -> setOperator("+"));
        findViewById(R.id.btnMinus).setOnClickListener(v -> setOperator("-"));
        findViewById(R.id.btnMultiply).setOnClickListener(v -> setOperator("×"));
        findViewById(R.id.btnDivide).setOnClickListener(v -> setOperator("÷"));

        // Bouton Égal
        findViewById(R.id.btnEqual).setOnClickListener(v -> calculate());

        // Bouton AC (Réinitialiser)
        findViewById(R.id.btnAC).setOnClickListener(v -> {
            firstValue = Double.NaN;
            tvDisplay.setText("0");
            isNewOp = true;
        });

        // Bouton +/-
        findViewById(R.id.btnPlusMinus).setOnClickListener(v -> {
            String val = tvDisplay.getText().toString();
            if (!val.equals("0") && !val.isEmpty()) {
                if (val.startsWith("-")) tvDisplay.setText(val.substring(1));
                else tvDisplay.setText(getString(R.string.negative_sign) + val);
            }
        });

        // Bouton %
        findViewById(R.id.btnPercent).setOnClickListener(v -> {
            double val = Double.parseDouble(tvDisplay.getText().toString());
            tvDisplay.setText(String.valueOf(val / 100));
            isNewOp = true;
        });
    }

    private void setOperator(String op) {
        if (!Double.isNaN(firstValue)) {
            calculate();
        }
        try {
            firstValue = Double.parseDouble(tvDisplay.getText().toString());
            currentOperator = op;
            isNewOp = true;
        } catch (NumberFormatException e) {
            tvDisplay.setText(getString(R.string.error));
        }
    }

    private void calculate() {
        if (!Double.isNaN(firstValue)) {
            try {
                double secondValue = Double.parseDouble(tvDisplay.getText().toString());
                double result = 0;

                switch (currentOperator) {
                    case "+": result = firstValue + secondValue; break;
                    case "-": result = firstValue - secondValue; break;
                    case "×": result = firstValue * secondValue; break;
                    case "÷":
                        if (secondValue != 0) result = firstValue / secondValue;
                        else { tvDisplay.setText(getString(R.string.error)); return; }
                        break;
                }

                // Formatage du résultat
                if (result == (long) result)
                    tvDisplay.setText(String.valueOf((long) result));
                else
                    tvDisplay.setText(String.valueOf(result));

                firstValue = Double.NaN;
                isNewOp = true;
            } catch (NumberFormatException e) {
                tvDisplay.setText(getString(R.string.error));
            }
        }
    }
}
