
package com.example.calc;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import android.animation.ValueAnimator;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import java.util.ArrayList;

public class MainActivity extends Activity {

    String input = "0", op = "", expression = "";
    double first = 0;
    boolean newInput = false;

    TextView display;
    ArrayList<String> history = new ArrayList<>();

    final int BG = Color.rgb(245, 246, 251);
    final int DARK = Color.rgb(39, 42, 55);
    final int ORANGE = Color.rgb(255, 120, 20);
    final int YELLOW = Color.rgb(255, 165, 40);

    final int DEEP_ORANGE = Color.rgb(195, 65, 5);
    final int LIGHT_ORANGE = Color.rgb(255, 125, 15);

    final String[][] keys = {
        {"AC", "±", "%", "÷"},
        {"7", "8", "9", "×"},
        {"4", "5", "6", "−"},
        {"1", "2", "3", "+"},
        {"0", ".", "="}
    };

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
        upper.setClipChildren(false);
        upper.setClipToPadding(false);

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

        display = new TextView(this);
        display.setText("0");
        display.setTextSize(58);
        display.setTextColor(DARK);
        display.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        display.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        display.setMaxLines(2);
        display.setTextDirection(View.TEXT_DIRECTION_LTR);
        display.setIncludeFontPadding(true);

        upper.addView(display,
            new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout.LayoutParams upperParams =
            new LinearLayout.LayoutParams(-1, 0, 4.1f);
        upperParams.setMargins(0, 0, 0, dp(6));
        root.addView(upper, upperParams);

        KeypadView keypad = new KeypadView();

        LinearLayout.LayoutParams keypadParams =
            new LinearLayout.LayoutParams(-1, 0, 5f);

        keypadParams.setMargins(-dp(14), 0, -dp(14), -dp(12));

        root.addView(keypad, keypadParams);

        setContentView(root);
    }

    // آیکون‌های مدرن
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

            p.setAntiAlias(true);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);

            if (gear) {

                // چرخ‌دنده مدرن
                Path path = new Path();

                for (int i = 0; i < 48; i++) {
                    double a = Math.PI * 2 * i / 48;

                    int segment = i % 8;

                    float radius;

                    if (segment == 0 || segment == 1
                        || segment == 4 || segment == 5) {
                        radius = s * 1.12f;
                    } else {
                        radius = s * 0.91f;
                    }

                    float px = x + (float)Math.cos(a) * radius;
                    float py = y + (float)Math.sin(a) * radius;

                    if (i == 0) path.moveTo(px, py);
                    else path.lineTo(px, py);
                }

                path.close();

                p.setStyle(Paint.Style.FILL);
                p.setShader(new LinearGradient(
                    x - s, y - s, x + s, y + s,
                    Color.rgb(55, 59, 76),
                    DARK,
                    Shader.TileMode.CLAMP
                ));

                c.drawPath(path, p);
                p.setShader(null);

                // حلقه داخلی
                p.setColor(BG);
                c.drawCircle(x, y, s * 0.47f, p);

                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(dp(2.2f));
                p.setColor(ORANGE);
                c.drawCircle(x, y, s * 0.31f, p);

                p.setStyle(Paint.Style.FILL);
                p.setColor(ORANGE);
                c.drawCircle(x, y, s * 0.12f, p);

            } else {

                // آیکون تاریخچه مدرن
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(dp(2.1f));
                p.setColor(DARK);

                RectF arc = new RectF(
                    x - s, y - s,
                    x + s, y + s
                );

                c.drawArc(arc, 42, 290, false, p);

                // عقربه‌ها
                c.drawLine(
                    x, y,
                    x, y - s * 0.48f,
                    p
                );

                c.drawLine(
                    x, y,
                    x + s * 0.42f, y + s * 0.20f,
                    p
                );

                // نوک فلش
                p.setStyle(Paint.Style.FILL);
                Path arrow = new Path();

                arrow.moveTo(x + s * 0.75f, y - s * 0.72f);
                arrow.lineTo(x + s * 1.12f, y - s * 0.18f);
                arrow.lineTo(x + s * 0.48f, y - s * 0.22f);

                arrow.close();
                c.drawPath(arrow, p);

                p.setColor(ORANGE);
                c.drawCircle(x, y, dp(1.8f), p);
            }

            p.setShader(null);
            p.setStyle(Paint.Style.FILL);
        }
    }

    // صفحه‌کلید یکپارچه
    class KeypadView extends View {

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        String pressedKey = null;
        float pressScale = 1f;

        final float sideSpace = dp(14);
        final float bottomSpace = dp(12);

        KeypadView() {
            super(MainActivity.this);
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            setClickable(true);
        }

        boolean isOperator(String label) {
            return label.equals("+") || label.equals("−")
                || label.equals("×") || label.equals("÷");
        }

        float weight(String k) {
            if (k.equals("0")) return 1.55f;
            if (k.equals("=")) return 1.40f;
            return 1f;
        }

        float usableWidth() {
            return getWidth() - sideSpace * 2;
        }

        float usableHeight() {
            return getHeight() - bottomSpace;
        }

        RectF getShape(String label, float x, float y,
                       float cellW, float cellH) {

            float cx = x + cellW / 2f;
            float cy = y + cellH / 2f;

            float d = Math.min(cellW + dp(6), cellH) - dp(12);
            float radius = d / 2f;

            if (label.equals("=") || label.equals("0")) {
                return new RectF(
                    x, cy - radius,
                    x + cellW, cy + radius
                );
            }

            return new RectF(
                cx - radius, cy - radius,
                cx + radius, cy + radius
            );
        }

        // شش‌ضلعی گوشه‌گرد
        void drawShape(Canvas c, RectF r,
                       float cx, float cy, boolean pill) {

            if (pill) {
                c.drawRoundRect(
                    r,
                    r.height() / 2f,
                    r.height() / 2f,
                    paint
                );
                return;
            }

            float cut = r.width() * 0.27f;
            float round = dp(5);

            Path path = new Path();

            path.moveTo(r.left + cut + round, r.top);

            path.lineTo(r.right - cut - round, r.top);
            path.quadTo(
                r.right - cut, r.top,
                r.right - cut / 2f, r.top + round
            );

            path.lineTo(r.right - round, cy - round);
            path.quadTo(
                r.right, cy,
                r.right - round, cy + round
            );

            path.lineTo(r.right - cut / 2f, r.bottom - round);
            path.quadTo(
                r.right - cut, r.bottom,
                r.right - cut - round, r.bottom
            );

            path.lineTo(r.left + cut + round, r.bottom);
            path.quadTo(
                r.left + cut, r.bottom,
                r.left + cut / 2f, r.bottom - round
            );

            path.lineTo(r.left + round, cy + round);
            path.quadTo(
                r.left, cy,
                r.left + round, cy - round
            );

            path.lineTo(r.left + cut / 2f, r.top + round);
            path.quadTo(
                r.left + cut, r.top,
                r.left + cut + round, r.top
            );

            path.close();
            c.drawPath(path, paint);
        }

        void drawOne(Canvas c, String label, float x, float y,
                     float cellW, float cellH, int pass) {

            float cx = x + cellW / 2f;
            float cy = y + cellH / 2f;

            boolean equal = label.equals("=");
            boolean pill = equal || label.equals("0");

            RectF r = getShape(label, x, y, cellW, cellH);
            float radius = r.height() / 2f;

            int save = c.save();

            if (label.equals(pressedKey)) {
                c.scale(pressScale, pressScale, cx, cy);
            }

            paint.setStyle(Paint.Style.FILL);
            paint.setShader(null);

            if (pass == 0) {

                paint.setColor(equal ? ORANGE : Color.WHITE);
                paint.setShadowLayer(
                    dp(15), dp(4), dp(6),
                    Color.argb(135, 48, 50, 75)
                );

                drawShape(c, r, cx, cy, pill);
                paint.clearShadowLayer();

            } else if (pass == 1) {

                paint.setColor(equal ? ORANGE : Color.WHITE);
                paint.setShadowLayer(
                    dp(9), -dp(3), -dp(3),
                    Color.argb(210, 255, 255, 255)
                );

                drawShape(c, r, cx, cy, pill);
                paint.clearShadowLayer();

            } else if (pass == 2) {

                if (equal) {
                    paint.setShader(new LinearGradient(
                        r.left, r.top,
                        r.right, r.bottom,
                        Color.rgb(255, 115, 15),
                        Color.rgb(255, 150, 30),
                        Shader.TileMode.CLAMP
                    ));
                } else {
                    paint.setColor(Color.WHITE);
                }

                drawShape(c, r, cx, cy, pill);
                paint.setShader(null);

            } else if (pass == 3) {

                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dp(2.2f));

                paint.setShader(new LinearGradient(
                    cx, cy + radius * 0.45f,
                    cx, cy + radius,
                    Color.argb(0, 80, 80, 100),
                    Color.argb(55, 65, 65, 85),
                    Shader.TileMode.CLAMP
                ));

                drawShape(c, r, cx, cy, pill);

                paint.setShader(null);
                paint.setStyle(Paint.Style.FILL);

            } else {

                paint.setTextAlign(Paint.Align.CENTER);
                paint.setTypeface(Typeface.create(
                    "sans-serif-medium",
                    Typeface.NORMAL
                ));

                if (label.matches("[0-9]")) {

                    paint.setTextSize(r.height() * 0.70f);
                    paint.setColor(DARK);

                } else if (label.equals(".")) {

                    paint.setTextSize(r.height() * 0.90f);
                    paint.setColor(DEEP_ORANGE);

                } else if (equal) {

                    paint.setTextSize(r.height() * 0.58f);
                    paint.setColor(Color.WHITE);

                } else if (isOperator(label)) {

                    paint.setTextSize(r.height() * 0.73f);

                    paint.setShader(new LinearGradient(
                        cx - radius, cy - radius,
                        cx + radius, cy + radius,
                        DEEP_ORANGE,
                        LIGHT_ORANGE,
                        Shader.TileMode.CLAMP
                    ));

                } else {

                    paint.setTextSize(r.height() * 0.40f);
                    paint.setColor(DARK);
                }

                Paint.FontMetrics fm = paint.getFontMetrics();
                float ty = cy - (fm.ascent + fm.descent) / 2f;

                c.drawText(label, cx, ty, paint);
                paint.setShader(null);
            }

            c.restoreToCount(save);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            // ۱۰ درصد پایین صفحه خالی
            float rowH = usableHeight() * 0.90f / 5f;
            float availableW = usableWidth();

            for (int pass = 0; pass < 5; pass++) {

                for (int row = 0; row < keys.length; row++) {

                    String[] line = keys[row];
                    float totalWeight = 0;

                    for (String k : line) {
                        totalWeight += weight(k);
                    }

                    float x = sideSpace;

                    for (String k : line) {

                        float cellW =
                            availableW * weight(k) / totalWeight;

                        drawOne(
                            canvas,
                            k,
                            x - dp(3),
                            row * rowH,
                            cellW + dp(6),
                            rowH,
                            pass
                        );

                        x += cellW;
                    }
                }
            }
        }

        String findKey(float x, float y) {

            x -= sideSpace;

            if (x < 0 || x > usableWidth()
                || y < 0 || y > usableHeight() * 0.90f) {
                return null;
            }

            float rowH = usableHeight() * 0.90f / 5f;

            int row = (int)(y / rowH);

            if (row < 0 || row >= keys.length) return null;

            String[] line = keys[row];
            float totalWeight = 0;

            for (String k : line) totalWeight += weight(k);

            float current = 0;

            for (String k : line) {

                float cellW =
                    usableWidth() * weight(k) / totalWeight;

                if (x >= current && x < current + cellW) {
                    return k;
                }

                current += cellW;
            }

            return null;
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {

            float x = event.getX();
            float y = event.getY();

            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                pressedKey = findKey(x, y);
                pressScale = 0.94f;
                invalidate();
                return true;
            }

            if (event.getAction() == MotionEvent.ACTION_UP) {

                String released = findKey(x, y);

                if (pressedKey != null && pressedKey.equals(released)) {
                    press(released);
                }

                ValueAnimator animator =
                    ValueAnimator.ofFloat(pressScale, 1f);

                animator.setDuration(130);

                animator.addUpdateListener(a -> {
                    pressScale = (float)a.getAnimatedValue();
                    invalidate();
                });

                animator.addListener(
                    new android.animation.AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(
                            android.animation.Animator animation) {
                            pressedKey = null;
                            pressScale = 1f;
                            invalidate();
                        }
                    }
                );

                animator.start();
                return true;
            }

            if (event.getAction() == MotionEvent.ACTION_CANCEL) {
                pressedKey = null;
                pressScale = 1f;
                invalidate();
                return true;
            }

            return true;
        }
    }

    // نمایش عبارت و عدد
    void updateDisplay() {

        SpannableStringBuilder text = new SpannableStringBuilder();

        if (!expression.isEmpty()) {

            String exp = expression + (op.isEmpty() ? "" : " ");

            text.append(exp);

            text.setSpan(
                new AbsoluteSizeSpan(dp(20)),
                0, text.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );

            text.setSpan(
                new ForegroundColorSpan(Color.rgb(135, 137, 150)),
                0, text.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );

            text.append("\n");
        }

        int start = text.length();
        text.append(input);

        text.setSpan(
            new AbsoluteSizeSpan(dp(58)),
            start, text.length(),
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );

        text.setSpan(
            new StyleSpan(Typeface.BOLD),
            start, text.length(),
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );

        text.setSpan(
            new ForegroundColorSpan(DARK),
            start, text.length(),
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );

        display.setText(text);
    }

    // محاسبات
    double calculate(double a, double b, String operation) {

        if (operation.equals("+")) return a + b;
        if (operation.equals("−")) return a - b;
        if (operation.equals("×")) return a * b;

        if (operation.equals("÷")) {
            if (b == 0) return Double.NaN;
            return a / b;
        }

        return b;
    }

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

            if (!op.isEmpty() && !newInput) {

                double n = Double.parseDouble(input);
                String oldExpression = expression + " " + input;

                double result = calculate(first, n, op);

                if (Double.isNaN(result)
                    || Double.isInfinite(result)) {

                    input = "Error";
                    first = 0;
                    op = "";
                    expression = "";
                    newInput = true;
                    updateDisplay();
                    return;
                }

                input = format(result);

                history.add(0, oldExpression + " = " + input);

                expression = oldExpression + " =";
                first = result;
                op = "";
                newInput = true;
            }

        } else {

            if (op.isEmpty()) {

                first = Double.parseDouble(input);
                expression = format(first) + " " + k;
                op = k;
                newInput = true;

            } else if (newInput) {

                op = k;

                if (expression.length() > 0) {
                    expression =
                        expression.substring(0, expression.length() - 1) + k;
                }

            } else {

                double n = Double.parseDouble(input);

                double result = calculate(first, n, op);

                if (Double.isNaN(result)
                    || Double.isInfinite(result)) {

                    input = "Error";
                    first = 0;
                    op = "";
                    expression = "";
                    newInput = true;
                    updateDisplay();
                    return;
                }

                first = result;
                expression += " " + input + " " + k;
                input = format(first);
                op = k;
                newInput = true;
            }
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
                    expression = parts[0] + " =";
                    op = "";
                    newInput = true;
                    updateDisplay();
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
