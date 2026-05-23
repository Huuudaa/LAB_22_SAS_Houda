package com.example.lab_122_sas_houda;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    // ── Déclaration des méthodes natives ─────────────────────────────────────
    public native String helloFromJNI();
    public native int    factorial(int n);
    public native String reverseString(String s);
    public native int    sumArray(int[] values);

    // ── Chargement de la bibliothèque partagée .so ───────────────────────────
    static {
        System.loadLibrary("native-lib");
    }

    // ── Vues ─────────────────────────────────────────────────────────────────
    private TextView  tvHello, tvFact, tvReverse, tvArray;
    private EditText  etFactorial, etReverse, etArray;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Liaison des vues
        tvHello   = findViewById(R.id.tvHello);
        tvFact    = findViewById(R.id.tvFact);
        tvReverse = findViewById(R.id.tvReverse);
        tvArray   = findViewById(R.id.tvArray);

        etFactorial = findViewById(R.id.etFactorial);
        etReverse   = findViewById(R.id.etReverse);
        etArray     = findViewById(R.id.etArray);

        // ── Section 1 : helloFromJNI ─────────────────────────────────────────
        Button btnHello = findViewById(R.id.btnHello);
        btnHello.setOnClickListener(v -> {
            String result = helloFromJNI();
            tvHello.setText(result);
            tvHello.setTextColor(0xFF3FB950); // vert
        });

        // ── Section 2 : factorial — boutons de raccourci ─────────────────────
        Button btnFact10  = findViewById(R.id.btnFact10);
        Button btnFactNeg = findViewById(R.id.btnFactNeg);
        Button btnFact20  = findViewById(R.id.btnFact20);
        Button btnFactCalc = findViewById(R.id.btnFactCalc);

        btnFact10 .setOnClickListener(v -> etFactorial.setText("10"));
        btnFactNeg.setOnClickListener(v -> etFactorial.setText("-5"));
        btnFact20 .setOnClickListener(v -> etFactorial.setText("20"));

        btnFactCalc.setOnClickListener(v -> {
            String input = etFactorial.getText().toString().trim();
            if (input.isEmpty()) {
                Toast.makeText(this, "Entrer une valeur n", Toast.LENGTH_SHORT).show();
                return;
            }
            int n;
            try {
                n = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                tvFact.setText("Erreur : valeur invalide");
                tvFact.setTextColor(0xFFF85149);
                return;
            }

            int result = factorial(n);
            if (result == -1) {
                tvFact.setText("factorial(" + n + ") => Erreur : n negatif (code -1)");
                tvFact.setTextColor(0xFFF85149); // rouge
            } else if (result == -2) {
                tvFact.setText("factorial(" + n + ") => Overflow int detecte (code -2)");
                tvFact.setTextColor(0xFFD29922); // orange
            } else {
                tvFact.setText("factorial(" + n + ") = " + result);
                tvFact.setTextColor(0xFF3FB950); // vert
            }
        });

        // ── Section 3 : reverseString — boutons de raccourci ─────────────────
        Button btnRevJNI   = findViewById(R.id.btnRevJNI);
        Button btnRevEmpty = findViewById(R.id.btnRevEmpty);
        Button btnReverseCalc = findViewById(R.id.btnReverseCalc);

        btnRevJNI  .setOnClickListener(v -> etReverse.setText("JNI is powerful!"));
        btnRevEmpty.setOnClickListener(v -> etReverse.setText(""));

        btnReverseCalc.setOnClickListener(v -> {
            String input = etReverse.getText().toString();
            String result = reverseString(input);

            if (input.isEmpty()) {
                tvReverse.setText("reverseString(\"\") = \"\" (chaine vide)");
                tvReverse.setTextColor(0xFFD29922);
            } else {
                tvReverse.setText("reverseString(\"" + input + "\")\n=> \"" + result + "\"");
                tvReverse.setTextColor(0xFF3FB950);
            }
        });

        // ── Section 4 : sumArray — boutons de raccourci ───────────────────────
        Button btnArr5    = findViewById(R.id.btnArr5);
        Button btnArrEmpty = findViewById(R.id.btnArrEmpty);
        Button btnArrayCalc = findViewById(R.id.btnArrayCalc);

        btnArr5    .setOnClickListener(v -> etArray.setText("10,20,30,40,50"));
        btnArrEmpty.setOnClickListener(v -> etArray.setText(""));

        btnArrayCalc.setOnClickListener(v -> {
            String input = etArray.getText().toString().trim();

            int[] values;
            if (input.isEmpty()) {
                values = new int[]{};
            } else {
                String[] parts = input.split(",");
                values = new int[parts.length];
                try {
                    for (int i = 0; i < parts.length; i++) {
                        values[i] = Integer.parseInt(parts[i].trim());
                    }
                } catch (NumberFormatException e) {
                    tvArray.setText("Erreur : valeurs invalides (utiliser des entiers separes par virgule)");
                    tvArray.setTextColor(0xFFF85149);
                    return;
                }
            }

            int result = sumArray(values);
            if (values.length == 0) {
                tvArray.setText("sumArray( [] ) = " + result + "  (tableau vide)");
                tvArray.setTextColor(0xFFD29922);
            } else if (result == -3) {
                tvArray.setText("sumArray => Overflow detecte (code -3)");
                tvArray.setTextColor(0xFFF85149);
            } else {
                tvArray.setText("sumArray( " + input + " ) = " + result);
                tvArray.setTextColor(0xFF3FB950);
            }
        });
    }
}