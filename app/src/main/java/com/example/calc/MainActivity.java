
package com.example.calc;

import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;

public class MainActivity extends Activity {

    String input = "0", op = "";
    double first = 0;
    TextView display;

    public void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(12, 16, 12, 12);
        root.setBackgroundColor(Color.rgb(245, 247, 250));

        display = new TextView(this);
        display.setText("0");
        display.setTextSize(48);
        display.setTextColor(Color.BLACK);
        display.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        display.setPadding(12, 12, 20, 12);

        root.addView(display,
            new LinearLayout.LayoutParams(
                -1, 0, 1.5f));

        String[][] keys = {
            {"AC","±","%","÷"},
            {"7","8","9","×"},
            {"4","5","6","−"},
            {"1","2","3","+"},
            {"0",".","=",""}
        };

        for (String[] line : keys) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);

            for (String k : line) {
                if (k.isEmpty()) {
                    View space = new View(this);
                    row.addView(space,
                        new LinearLayout.LayoutParams(
                            0, -1, 1));
                    continue;
                }

                Button btn = new Button(this);
                btn.setText(k);
                btn.setTextSize(24);
                btn.setTextColor(Color.rgb(45, 50, 60));
                btn.setBackgroundColor(Color.WHITE);
                btn.setElevation(8);
                btn.setAllCaps(false);
                btn.setOnClickListener(v -> press(k));

                LinearLayout.LayoutParams bp =
                    new LinearLayout.LayoutParams(
                        0, -1, 1);

                bp.setMargins(5, 5, 5, 5);
                row.addView(btn, bp);
            }

            root.addView(row,
                new LinearLayout.LayoutParams(
                    -1, 0, 1));
        }

        setContentView(root);
    }

    void press(String k) {

        if (k.equals("AC")) {
            input = "0";
            op = "";
            first = 0;

        } else if (k.matches("[0-9]")) {
            input = input.equals("0") ? k : input + k;

        } else if (k.equals(".")) {
            if (!input.contains(".")) input += ".";

        } else if (k.equals("±")) {
            input = String.valueOf(-Double.parseDouble(input));

        } else if (k.equals("%")) {
            input = String.valueOf(Double.parseDouble(input) / 100);

        } else if (k.equals("=")) {

            double n = Double.parseDouble(input);

            if (op.equals("+")) first += n;
            else if (op.equals("−")) first -= n;
            else if (op.equals("×")) first *= n;
            else if (op.equals("÷")) {
                if (n == 0) {
                    input = "0";
                    op = "";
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

            display.setText(String.valueOf(first));
            return;
        }

        display.setText(input);
    }
}
