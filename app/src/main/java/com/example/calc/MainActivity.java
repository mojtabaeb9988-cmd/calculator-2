
package com.example.calc;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.ArrayList;

public class MainActivity extends Activity {

    String input = "0", op = "", expression = "";
    double first = 0;
    boolean newInput = false;

    TextView display, expressionView;
    ArrayList<String> history = new ArrayList<>();

    final int BG = Color.rgb(245, 246, 251);
    final int PURPLE = Color.rgb(139, 76, 231);
    final int DARK = Color.rgb(39, 42, 55);

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18, 16, 18, 18);
        root.setBackgroundColor(BG);
        root.setClipChildren(false);
        root.setClipToPadding(false);

        // بخش بالایی
        LinearLayout upper = new LinearLayout(this);
        upper.setOrientation(LinearLayout.VERTICAL);
        upper.setClipChildren(false);

        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);

        TextView historyButton = new TextView(this);
        historyButton.setText("↶");
        historyButton.setTextSize(32);
        historyButton.setTextColor(DARK);
        historyButton.setGravity(Gravity.CENTER);
        historyButton.setOnClickListener(v -> showHistory());

        TextView settingsButton = new TextView(this);
        settingsButton.setText("⚙");
        settingsButton.setTextSize(27);
        settingsButton.setTextColor(DARK);
        settingsButton.setGravity(Gravity.CENTER);
        settingsButton.setOnClickListener(v -> showSettings());

        toolbar.addView(historyButton,
            new LinearLayout.LayoutParams(55, 48));

        View space = new View(this);
        toolbar.addView(space,
            new LinearLayout.LayoutParams(0, 1, 1));

        toolbar.addView(settingsButton,
            new LinearLayout.LayoutParams(55, 48));

        upper.addView(toolbar);

        // عبارت محاسبه
        expressionView = new TextView(this);
        expressionView.setText("");
        expressionView.setTextSize(21);
        expressionView.setTextColor(Color.rgb(135, 137, 150));
        expressionView.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        expressionView.setSingleLine(true);
        expressionView.setTextDirection(View.TEXT_DIRECTION_LTR);
        upper.addView(expressionView,
            new LinearLayout.LayoutParams(-1, 42));

        // عدد اصلی نمایشگر
        display = new TextView(this);
        display.setText("0");
        display.setTextSize(58);
        display.setTextColor(DARK);
        display.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        display.setTypeface(Typeface.create("sans-serif-light", 0));
        display.setSingleLine(true);
        display.setTextDirection(View.TEXT_DIRECTION_LTR);

        upper.addView(display,
            new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout.LayoutParams upperParams =
            new LinearLayout.LayoutParams(-1, 0, 4.1f);
        upperParams.setMargins(0, 0, 0, 10);
        root.addView(upper, upperParams);

        // دکمه‌ها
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
                        .scaleX(0.92f)
                        .scaleY(0.92f)
                        .setDuration(75)
                        .withEndAction(() ->
                            v.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(130)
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

    // طراحی دکمه‌ها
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

            float d = Math.min(w, h) - 58;
            float cx = w / 2f;
            float cy = h / 2f;
            float radius = d / 2f;

            boolean pill = label.equals("0");

            RectF r = new RectF(
                cx - d / 2f,
                cy - d / 2f,
                cx + d / 2f,
                cy + d / 2f
            );

            if (pill) {
                r = new RectF(5, cy - d / 2f,
                    w - 5, cy + d / 2f);
            }

            // سایه بیرونی بسیار قوی
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(special ? PURPLE : Color.WHITE);
            paint.setShadowLayer(28, 9, 12,
                Color.argb(155, 45, 47, 75));

            if (pill) {
                canvas.drawRoundRect(r, radius, radius, paint);
            } else {
                canvas.drawCircle(cx, cy, radius, paint);
            }

            paint.clearShadowLayer();

            // سایه روشن بالای دکمه
            paint.setShadowLayer(17, -7, -7,
                Color.argb(245, 255, 255, 255));

            if (pill) {
                canvas.drawRoundRect(r, radius, radius, paint);
            } else {
                canvas.drawCircle(cx, cy, radius, paint);
            }

            paint.clearShadowLayer();

            // سطح گرادیانی
            LinearGradient gradient;

            if (special) {
                gradient = new LinearGradient(
                    r.left, r.top, r.right, r.bottom,
                    Color.rgb(170, 119, 250),
                    Color.rgb(108, 42, 205),
                    Shader.TileMode.CLAMP);
            } else {
                gradient = new LinearGradient(
                    r.left, r.top, r.right, r.bottom,
                    Color.WHITE,
                    Color.rgb(237, 240, 249),
                    Shader.TileMode.CLAMP);
            }

            paint.setShader(gradient);

            if (pill) {
                canvas.drawRoundRect(r, radius, radius, paint);
            } else {
                canvas.drawCircle(cx, cy, radius, paint);
            }

            paint.setShader(null);

            // سایه داخلی بسیار ملایم در پایین دکمه
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(3);
            paint.setColor(special ?
                Color.argb(45, 40, 15, 90) :
                Color.argb(65, 100, 105, 130));

            if (pill) {
                canvas.drawArc(r.left + 4, r.top + 4,
                    r.right - 4, r.bottom - 4,
                    10, 160, false, paint);
            } else {
                canvas.drawArc(cx - radius + 4,
                    cy - radius + 4,
                    cx + radius - 4,
                    cy + radius - 4,
                    20, 140, false, paint);
            }

            // لبه ظریف
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.5f);
            paint.setColor(special ?
                Color.argb(130, 255, 255, 255) :
                Color.WHITE);

            if (pill) {
                canvas.drawRoundRect(r, radius, radius, paint);
            } else {
                canvas.drawCircle(cx, cy, radius, paint);
            }

            paint.setStyle(Paint.Style.FILL);

            // اندازه نوشته متناسب با قطر دکمه
            paint.setColor(special ? Color.WHITE : DARK);
            paint.setTextAlign(Paint.Align.CENTER);

            if (label.matches("[0-9]") || label.equals(".")) {
                paint.setTextSize(d * 0.70f);
            } else if (label.length() > 2) {
                paint.setTextSize(d * 0.42f);
            } else {
                paint.setTextSize(d * 0.58f);
            }

            paint.setTypeface(Typeface.create(
                "sans-serif-medium", Typeface.NORMAL));

            Paint.FontMetrics fm = paint.getFontMetrics();
            float ty = cy - (fm.ascent + fm.descent) / 2f;

            canvas.drawText(label, cx, ty, paint);
        }
    }

    void press(String k) {

        if (k.equals("AC")) {
            input = "0";
            op = "";
            first = 0;
            expression = "";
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
                String oldExpression = expression + " " + input + " =";

                if (op.equals("+")) first += n;
                else if (op.equals("−")) first -= n;
                else if (op.equals("×")) first *= n;
                else if (op.equals("÷")) {
                    if (n == 0) {
                        display.setText("Error");
                        input = "0";
                        op = "";
                        expression = "";
                        expressionView.setText("");
                        newInput = true;
                        return;
                    }
                    first /= n;
                }

                input = format(first);
                history.add(0, oldExpression + " " + input);
                op = "";
                expression = "";
                newInput = true;
            }

        } else {
            first = Double.parseDouble(input);
            op = k;
            expression = format(first) + " " + k;
            newInput = true;
        }

        display.setText(input);
        expressionView.setText(expression);
    }

    void showHistory() {
        if (history.isEmpty()) {
            new AlertDialog.Builder(this)
                .setTitle("تاریخچه")
                .setMessage("هنوز محاسبه‌ای انجام نشده است.")
                .setPositiveButton("باشه", null)
                .show();
            return;
        }

        String[] items = history.toArray(new String[0]);

        new AlertDialog.Builder(this)
            .setTitle("تاریخچه محاسبات")
            .setItems(items, (dialog, which) -> {
                String item = history.get(which);
                String[] parts = item.split(" = ");
                if (parts.length > 1) {
                    input = parts[parts.length - 1];
                    display.setText(input);
                    expressionView.setText(parts[0] + " =");
                    op = "";
                    expression = "";
                    newInput = true;
                }
            })
            .setNegativeButton("بستن", null)
            .show();
    }

    void showSettings() {
        String[] options = {
            "پاک کردن تاریخچه محاسبات",
            "درباره ماشین حساب"
        };

        new AlertDialog.Builder(this)
            .setTitle("تنظیمات")
            .setItems(options, (dialog, which) -> {
                if (which == 0) {
                    new AlertDialog.Builder(this)
                        .setMessage("تاریخچه پاک شود؟")
                        .setPositiveButton("پاک شود", (d, w) -> {
                            history.clear();
                        })
                        .setNegativeButton("انصراف", null)
                        .show();
                } else {
                    new AlertDialog.Builder(this)
                        .setTitle("ماشین حساب")
                        .setMessage("ماشین حساب شخصی شما")
                        .setPositiveButton("باشه", null)
                        .show();
                }
            })
            .setNegativeButton("بستن", null)
            .show();
    }

    String format(double n) {
        if (n == (long)n)
            return String.valueOf((long)n);

        return String.valueOf(n);
    }
}
