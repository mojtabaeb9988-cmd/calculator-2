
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
    final int DARK = Color.rgb(39, 42, 55);
    final int ORANGE = Color.rgb(255, 120, 20);
    final int YELLOW = Color.rgb(255, 165, 40);

    int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14), dp(10), dp(14), dp(12));
        root.setBackgroundColor(BG);
        root.setClipChildren(false);
        root.setClipToPadding(false);

        LinearLayout upper = new LinearLayout(this);
        upper.setOrientation(LinearLayout.VERTICAL);

        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);

        IconView historyButton = new IconView(false);
        historyButton.setOnClickListener(v -> showHistory());

        IconView settingsButton = new IconView(true);
        settingsButton.setOnClickListener(v -> showSettings());

        toolbar.addView(historyButton,
            new LinearLayout.LayoutParams(dp(52), dp(48)));

        View spacer = new View(this);
        toolbar.addView(spacer,
            new LinearLayout.LayoutParams(0, 1, 1));

        toolbar.addView(settingsButton,
            new LinearLayout.LayoutParams(dp(52), dp(48)));

        upper.addView(toolbar);

        expressionView = new TextView(this);
        expressionView.setText("");
        expressionView.setTextSize(21);
        expressionView.setTextColor(Color.rgb(135, 137, 150));
        expressionView.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        expressionView.setSingleLine(true);
        expressionView.setTextDirection(View.TEXT_DIRECTION_LTR);

        upper.addView(expressionView,
            new LinearLayout.LayoutParams(-1, dp(42)));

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
        upperParams.setMargins(0, 0, 0, dp(6));
        root.addView(upper, upperParams);

        // مساوی در سمت راست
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
                KeyView key = new KeyView(k);

                key.setOnClickListener(v -> {
                    v.animate()
                        .scaleX(0.94f)
                        .scaleY(0.94f)
                        .setDuration(70)
                        .withEndAction(() ->
                            v.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(130)
                                .start())
                        .start();

                    press(k);
                });

                float weight = 1f;
                if (k.equals("0")) weight = 1.35f;
                if (k.equals("=")) weight = 1.65f;

                LinearLayout.LayoutParams p =
                    new LinearLayout.LayoutParams(0, -1, weight);

                // هم‌پوشانی دکمه‌ها برای حذف خط و فاصله
                p.setMargins(dp(-3), dp(4), dp(-3), dp(4));

                row.addView(key, p);
            }

            root.addView(row,
                new LinearLayout.LayoutParams(-1, 0, 1));
        }

        setContentView(root);
    }

    // آیکون تاریخچه و تنظیمات
    class IconView extends View {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        boolean gear;

        IconView(boolean isGear) {
            super(MainActivity.this);
            gear = isGear;
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);

            float x = getWidth() / 2f;
            float y = getHeight() / 2f;
            float s = dp(14);

            p.setColor(DARK);
            p.setStrokeWidth(dp(2.2f));
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
            p.setStyle(Paint.Style.STROKE);

            if (gear) {
                Path path = new Path();

                for (int i = 0; i < 24; i++) {
                    double a = Math.PI * 2 * i / 24;
                    float radius = (i % 3 == 0 || i % 3 == 1)
                        ? s : s * 0.76f;

                    float px = x + (float)Math.cos(a) * radius;
                    float py = y + (float)Math.sin(a) * radius;

                    if (i == 0) path.moveTo(px, py);
                    else path.lineTo(px, py);
                }

                path.close();
                c.drawPath(path, p);

                p.setStyle(Paint.Style.FILL);
                c.drawCircle(x, y, s * 0.32f, p);

            } else {
                RectF arc = new RectF(
                    x - s, y - s, x + s, y + s);

                c.drawArc(arc, 35, 285, false, p);

                Path arrow = new Path();
                arrow.moveTo(x + s * 0.78f, y - s * 0.65f);
                arrow.lineTo(x + s * 1.05f, y - s * 0.05f);
                arrow.lineTo(x + s * 0.40f, y - s * 0.12f);
                c.drawPath(arrow, p);
            }

            p.setStyle(Paint.Style.FILL);
        }
    }

    // طراحی دکمه‌ها
    class KeyView extends View {

        String label;
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        KeyView(String text) {
            super(MainActivity.this);
            label = text;
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }

        boolean isOperator() {
            return label.equals("+") || label.equals("−")
                || label.equals("×") || label.equals("÷");
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            float w = getWidth();
            float h = getHeight();
            float cx = w / 2f;
            float cy = h / 2f;

            boolean equal = label.equals("=");
            boolean pill = equal || label.equals("0");

            // اندازه بزرگ‌تر دکمه‌ها
            float d = Math.min(w, h) - dp(12);
            float radius = d / 2f;

            RectF r;

            if (pill) {
                r = new RectF(
                    dp(3), cy - radius,
                    w - dp(3), cy + radius);
            } else {
                r = new RectF(
                    cx - radius, cy - radius,
                    cx + radius, cy + radius);
            }

            // سایه بیرونی
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(equal ? ORANGE : Color.WHITE);

            paint.setShadowLayer(
                dp(15), dp(4), dp(6),
                Color.argb(135, 48, 50, 75));

            if (pill) {
                canvas.drawRoundRect(r, radius, radius, paint);
            } else {
                canvas.drawCircle(cx, cy, radius, paint);
            }

            paint.clearShadowLayer();

            // سایه روشن بالا
            paint.setShadowLayer(
                dp(9), -dp(3), -dp(3),
                Color.argb(210, 255, 255, 255));

            if (pill) {
                canvas.drawRoundRect(r, radius, radius, paint);
            } else {
                canvas.drawCircle(cx, cy, radius, paint);
            }

            paint.clearShadowLayer();

            // گرادیانت نارنجی غالب
            if (equal) {
                paint.setShader(new LinearGradient(
                    r.left, r.top, r.right, r.bottom,
                    Color.rgb(255, 115, 15),
                    Color.rgb(255, 150, 30),
                    Shader.TileMode.CLAMP));
            } else {
                paint.setShader(null);
                paint.setColor(Color.WHITE);
            }

            if (pill) {
                canvas.drawRoundRect(r, radius, radius, paint);
            } else {
                canvas.drawCircle(cx, cy, radius, paint);
            }

            paint.setShader(null);

            // عمق داخلی
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2.2f));

            paint.setShader(new LinearGradient(
                cx, cy + radius * 0.45f,
                cx, cy + radius,
                Color.argb(0, 80, 80, 100),
                Color.argb(55, 65, 65, 85),
                Shader.TileMode.CLAMP));

            if (pill) {
                canvas.drawRoundRect(r, radius, radius, paint);
            } else {
                canvas.drawCircle(cx, cy, radius, paint);
            }

            paint.setShader(null);
            paint.setStyle(Paint.Style.FILL);

            // نوشته‌ها
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTypeface(Typeface.create(
                "sans-serif-medium", Typeface.NORMAL));

            if (label.matches("[0-9]") || label.equals(".")) {
                paint.setTextSize(d * 0.70f);
                paint.setColor(DARK);

            } else if (equal) {
                paint.setTextSize(d * 0.58f);
                paint.setColor(Color.WHITE);

            } else if (isOperator()) {
                paint.setTextSize(d * 0.58f);
                paint.setShader(new LinearGradient(
                    cx - radius, cy - radius,
                    cx + radius, cy + radius,
                    ORANGE, YELLOW,
                    Shader.TileMode.CLAMP));

            } else {
                paint.setTextSize(d * 0.40f);
                paint.setColor(DARK);
            }

            Paint.FontMetrics fm = paint.getFontMetrics();
            float ty = cy - (fm.ascent + fm.descent) / 2f;

            canvas.drawText(label, cx, ty, paint);
            paint.setShader(null);
        }
    }

    // نمایش عبارت و جواب
    void updateDisplay() {
        display.setText(input);

        if (!op.isEmpty()) {
            expressionView.setText(expression + " " + input);
        } else {
            expressionView.setText(expression);
        }
    }

    // محاسبات
    void press(String k) {

        if (k.equals("AC")) {
            input = "0";
            op = "";
            first = 0;
            expression = "";
            newInput = false;

        } else if (k.matches("[0-9]")) {

            if (newInput) {
                input = k;
                newInput = false;

                if (op.isEmpty()) {
                    expression = "";
                }
            } else if (input.equals("0")) {
                input = k;
            } else {
                input += k;
            }

        } else if (k.equals(".")) {

            if (newInput) {
                input = "0.";
                newInput = false;

                if (op.isEmpty()) {
                    expression = "";
                }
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
                String oldExpression = expression + " " + input;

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
                history.add(0, oldExpression + " = " + input);

                // عبارت به بالا منتقل می‌شود
                expression = oldExpression + " =";
                op = "";
                newInput = true;
            }

        } else {

            first = Double.parseDouble(input);
            op = k;
            expression = format(first) + " " + k;
            newInput = true;
        }

        updateDisplay();
    }

    // تاریخچه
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
                    expression = parts[0] + " =";
                    expressionView.setText(expression);
                    op = "";
                    newInput = true;
                }
            })
            .setNegativeButton("بستن", null)
            .show();
    }

    // تنظیمات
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
