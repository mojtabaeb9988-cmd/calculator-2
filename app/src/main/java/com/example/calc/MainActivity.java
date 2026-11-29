
package com.example.calc;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {

    String input = "0", op = "";
    double first = 0;
    boolean newInput = false;
    TextView display;

    int purple = Color.rgb(145, 65, 245);
    int dark = Color.rgb(30, 35, 48);
    int white = Color.WHITE;

    public void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16, 24, 16, 16);
        root.setBackgroundColor(white);

        LinearLayout screen = new LinearLayout(this);
        screen.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        screen.setPadding(20, 12, 25, 12);
        screen.setBackground(makeShape(white, 35));
        screen.setElevation(9);

        display = new TextView(this);
        display.setText("0");
        display.setTextSize(52);
        display.setTextColor(dark);
        display.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        display.setTypeface(null, Typeface.BOLD);

        screen.addView(display,
            new LinearLayout.LayoutParams(-1, -1));

        LinearLayout.LayoutParams sp =
            new LinearLayout.LayoutParams(-1, 0, 1.5f);
        sp.setMargins(3, 5, 3, 22);
        root.addView(screen, sp);

        String[][] keys = {
            {"AC", "±", "%", "÷"},
            {"7", "8", "9", "×"},
            {"4", "5", "6", "−"},
            {"1", "2", "3", "+"},
            {"0", ".", "="}
        };

        for (String[] line : keys) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);

            for (String k : line) {
                Button btn = new Button(this);
                btn.setText(k);
                btn.setTextSize(24);
                btn.setTypeface(null, Typeface.BOLD);
                btn.setAllCaps(false);

                boolean special = "+−×÷=".contains(k);
                btn.setTextColor(special ? white : dark);
                btn.setBackground(makeShape(
                    special ? purple : white, 32));
                btn.setElevation(10);

                btn.setOnClickListener(v -> press(k));

                LinearLayout.LayoutParams p =
                    new LinearLayout.LayoutParams(0, -1,
                        k.equals("0") ? 2 : 1);

                p.setMargins(6, 7, 6, 7);
                row.addView(btn, p);
            }

            root.addView(row,
                new LinearLayout.LayoutParams(-1, 0, 1));
        }

        setContentView(root);
    }

    GradientDrawable makeShape(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radius);
        return shape;
    }

    void press(String k) {

        if (k.equals("AC")) {
            input = "0";
            op = "";
            first = 0;
            newInput = false;

        } else if (k.matches("[0-9]")) {
            if (newInput || input.equals("0")) {
                input = k;
                newInput = false;
            } else {
                input += k;
            }

        } else if (k.equals(".")) {
            if (newInput) {
                input = "0.";
                newInput = false;
            } else if (!input.contains(".")) {
                input += ".";
            }

        } else if (k.equals("±")) {
            input = format(-Double.parseDouble(input));

        } else if (k.equals("%")) {
            input = format(Double.parseDouble(input) / 100);

        } else if (k.equals("=")) {
            if (!op.isEmpty()) {
                double n = Double.parseDouble(input);

                if (op.equals("+")) first += n;
                else if (op.equals("−")) first -= n;
                else if (op.equals("×")) first *= n;
                else if (op.equals("÷")) {
                    if (n == 0) {
                        display.setText("Error");
                        input = "0";
                        op = "";
                        newInput = true;
                        return;
                    }
                    first /= n;
                }

                input = format(first);
                op = "";
                newInput = true;
            }

        } else {
            first = Double.parseDouble(input);
            op = k;
            newInput = true;
            display.setText(format(first));
            return;
        }

        display.setText(input);
    }

    String format(double n) {
        if (n == (long)n)
            return String.valueOf((long)n);
        return String.valueOf(n);
    }
}
