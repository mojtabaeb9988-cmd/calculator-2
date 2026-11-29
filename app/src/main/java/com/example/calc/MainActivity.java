package com.example.calc;

import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import android.graphics.Color;
import android.view.Gravity;

public class MainActivity extends Activity {
    String input = "0", op = "";
    double first = 0;
    TextView display;

    public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 32, 24, 24);
        root.setBackgroundColor(Color.rgb(245, 247, 250));

        display = new TextView(this);
        display.setText("0");
        display.setTextSize(42);
        display.setTextColor(Color.BLACK);
        display.setGravity(Gravity.END);
        root.addView(display);

        String[] keys = {
            "AC","±","%","÷",
            "7","8","9","×",
            "4","5","6","−",
            "1","2","3","+",
            "0",".","="
        };

        for (int r = 0; r < 5; r++) {
            LinearLayout row = new LinearLayout(this);
            for (int c = 0; c < 4 && r*4+c < keys.length; c++) {
                String k = keys[r*4+c];
                Button btn = new Button(this);
                btn.setText(k);
                btn.setTextSize(24);
                btn.setElevation(12);
                btn.setBackgroundColor(Color.WHITE);
                btn.setOnClickListener(v -> press(k));
                row.addView(btn, new LinearLayout.LayoutParams(
                    0, 160, 1));
            }
            root.addView(row);
        }
        setContentView(root);
    }

    void press(String k) {
        if (k.equals("AC")) {
            input = "0"; op = ""; first = 0;
        } else if (k.matches("[0-9]")) {
            input = input.equals("0") ? k : input + k;
        } else if (k.equals(".")) {
            if (!input.contains(".")) input += ".";
        } else if (k.equals("±")) {
            input = String.valueOf(-Double.parseDouble(input));
        } else if (k.equals("%")) {
            input = String.valueOf(Double.parseDouble(input)/100);
        } else if (k.equals("=")) {
            double n = Double.parseDouble(input);
            if (op.equals("+")) first += n;
            else if (op.equals("−")) first -= n;
            else if (op.equals("×")) first *= n;
            else if (op.equals("÷")) {
                if (n == 0) {
                    input = "0"; op = "";
                    display.setText("Error");
                    return;
                }
                first /= n;
            }
            input = String.valueOf(first);
            op = "";
        } else {
            first = Double.parseDouble(input);
            op = k;
            input = "0";
        }
        display.setText(input);
    }
}
