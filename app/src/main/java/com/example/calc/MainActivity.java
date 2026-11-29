
package com.example.calc;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {

    String input = "0", op = "";
    double first = 0;
    boolean newInput = false;
    TextView display;

    final int BG = Color.rgb(242, 244, 249);
    final int PURPLE = Color.rgb(145, 75, 235);
    final int DARK = Color.rgb(40, 42, 53);

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16, 22, 16, 18);
        root.setBackgroundColor(BG);
        root.setClipChildren(false);
        root.setClipToPadding(false);

        display = new TextView(this);
        display.setText("0");
        display.setTextSize(54);
        display.setTextColor(DARK);
        display.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        display.setPadding(12, 10, 18, 10);
        display.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));

        root.addView(display,
            new LinearLayout.LayoutParams(-1, 0, 1.6f));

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
            row.setGravity(Gravity.CENTER);
            row.setClipChildren(false);
            row.setClipToPadding(false);

            for (String k : line) {
                boolean special = "+−×÷=".contains(k);

                KeyView key = new KeyView(k, special);

                key.setOnClickListener(v -> {
                    v.animate()
                        .scaleX(0.91f)
                        .scaleY(0.91f)
                        .setDuration(70)
                        .withEndAction(() ->
                            v.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(100)
                                .start())
                        .start();

                    press(k);
                });

                LinearLayout.LayoutParams p =
                    new LinearLayout.LayoutParams(
                        0, -1, k.equals("0") ? 2 : 1);

                p.setMargins(4, 5, 4, 5);
                row.addView(key, p);
            }

            root.addView(row,
                new LinearLayout.LayoutParams(-1, 0, 1));
        }

        setContentView(root);
    }

    class KeyView extends View {

        String label;
        boolean special;
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        KeyView(String text, boolean colored) {
            super(MainActivity.this);
            label = text;
            special = colored;
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            float w = getWidth();
            float h = getHeight();

            float d = Math.min(w, h) - 13;
            float cx = w / 2f;
            float cy = h / 2f;

            float left = cx - d / 2f;
            float right = cx + d / 2f;
            float top = cy - d / 2f;
            float bottom = cy + d / 2f;

            float radius = label.equals("0") ? d / 2f : d / 2f;

            RectF shape = new RectF(left, top, right, bottom);

            if (label.equals("0")) {
                shape.left = 5;
                shape.right = w - 5;
            }

            int base = special ? PURPLE : Color.rgb(250, 251, 255);

            // سایه تیره در پایین و راست
            paint.setColor(base);
            paint.setStyle(Paint.Style.FILL);
            paint.setShadowLayer(11, 5, 6,
                Color.argb(65, 65, 70, 90));
            canvas.drawRoundRect(shape, radius, radius, paint);

            // سایه روشن در بالا و چپ
            paint.clearShadowLayer();
            paint.setShadowLayer(9, -4, -4,
                Color.argb(210, 255, 255, 255));
            canvas.drawRoundRect(shape, radius, radius, paint);

            paint.clearShadowLayer();

            // سطح اصلی دکمه
            paint.setColor(base);
            canvas.drawRoundRect(shape, radius, radius, paint);

            // نوشته
            paint.setColor(special ? Color.WHITE : DARK);
            paint.setTextSize(label.length() > 2 ? 19 : 25);
            paint.setTypeface(Typeface.create(
                "sans-serif-medium", Typeface.NORMAL));
            paint.setTextAlign(Paint.Align.CENTER);

            Paint.FontMetrics fm = paint.getFontMetrics();
            float textY = cy - (fm.ascent + fm.descent) / 2f;

            canvas.drawText(label, cx, textY, paint);
        }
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
