
package com.example.calc;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import android.animation.ValueAnimator;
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

        KeypadView keypad = new KeypadView();

        root.addView(keypad,
            new LinearLayout.LayoutParams(-1, 0, 5f));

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

    // کل صفحه‌کلید روی یک بوم مشترک
    class KeypadView extends View {

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        String pressedKey = null;
        float pressScale = 1f;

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
            if (k.equals("0")) return 1.35f;
            if (k.equals("=")) return 1.65f;
            return 1f;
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

        void drawShape(Canvas c, String label, RectF r,
                       float cx, float cy, boolean circle) {

            if (circle) {
                c.drawCircle(cx, cy, r.width() / 2f, paint);
            } else {
                c.drawRoundRect(r, r.height() / 2f,
                    r.height() / 2f, paint);
            }
        }

        void drawOne(Canvas c, String label, float x, float y,
                     float cellW, float cellH, int pass) {

            float cx = x + cellW / 2f;
            float cy = y + cellH / 2f;

            boolean equal = label.equals("=");
            boolean pill = equal || label.equals("0");

            RectF r = getShape(label, x, y, cellW, cellH);
            float radius = r.height() / 2f;

            boolean selected = label.equals(pressedKey);

            int save = c.save();

            if (selected) {
                c.scale(pressScale, pressScale, cx, cy);
            }

            paint.setStyle(Paint.Style.FILL);
            paint.setShader(null);

            if (pass == 0) {
                paint.setColor(equal ? ORANGE : Color.WHITE);
                paint.setShadowLayer(
                    dp(15), dp(4), dp(6),
                    Color.argb(135, 48, 50, 75));
                drawShape(c, label, r, cx, cy, !pill);
                paint.clearShadowLayer();

            } else if (pass == 1) {
                paint.setColor(equal ? ORANGE : Color.WHITE);
                paint.setShadowLayer(
                    dp(9), -dp(3), -dp(3),
                    Color.argb(210, 255, 255, 255));
                drawShape(c, label, r, cx, cy, !pill);
                paint.clearShadowLayer();

            } else if (pass == 2) {

                if (equal) {
                    paint.setShader(new LinearGradient(
                        r.left, r.top, r.right, r.bottom,
                        Color.rgb(255, 115, 15),
                        Color.rgb(255, 150, 30),
                        Shader.TileMode.CLAMP));
                } else {
                    paint.setColor(Color.WHITE);
                }

                drawShape(c, label, r, cx, cy, !pill);
                paint.setShader(null);

            } else if (pass == 3) {

                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dp(2.2f));

                paint.setShader(new LinearGradient(
                    cx, cy + radius * 0.45f,
                    cx, cy + radius,
                    Color.argb(0, 80, 80, 100),
                    Color.argb(55, 65, 65, 85),
                    Shader.TileMode.CLAMP));

                drawShape(c, label, r, cx, cy, !pill);

                paint.setShader(null);
                paint.setStyle(Paint.Style.FILL);

            } else {

                paint.setTextAlign(Paint.Align.CENTER);
                paint.setTypeface(Typeface.create(
                    "sans-serif-medium", Typeface.NORMAL));

                if (label.matches("[0-9]") || label.equals(".")) {
                    paint.setTextSize(r.height() * 0.70f);
                    paint.setColor(DARK);

                } else if (equal) {
                    paint.setTextSize(r.height() * 0.58f);
                    paint.setColor(Color.WHITE);

                } else if (isOperator(label)) {
                    paint.setTextSize(r.height() * 0.58f);
                    paint.setShader(new LinearGradient(
                        cx - radius, cy - radius,
                        cx + radius, cy + radius,
                        ORANGE, YELLOW,
                        Shader.TileMode.CLAMP));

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

            float rowH = getHeight() / 5f;

            // ابتدا تمام سایه‌ها رسم می‌شوند
            for (int pass = 0; pass < 5; pass++) {

                for (int row = 0; row < keys.length; row++) {

                    String[] line = keys[row];
                    float totalWeight = 0;

                    for (String k : line) {
                        totalWeight += weight(k);
                    }

                    float x = 0;

                    for (String k : line) {
                        float cellW =
                            getWidth() * weight(k) / totalWeight;

                        drawOne(canvas, k, x - dp(3),
                            row * rowH, cellW + dp(6),
                            rowH, pass);

                        x += cellW;
                    }
                }
            }
        }

        String findKey(float x, float y) {
            int row = (int)(y / (getHeight() / 5f));

            if (row < 0 || row >= keys.length) return null;

            String[] line = keys[row];
            float totalWeight = 0;

            for (String k : line) totalWeight += weight(k);

            float current = 0;

            for (String k : line) {
                float cellW = getWidth() * weight(k) / totalWeight;

                if (x >= current && x < current + cellW) {
                    return k;
                }

                current += cellW;
            }

            return null;
        }

        @Override
        public boolean onTouchEvent(android.view.MotionEvent event) {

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

                final String oldKey = pressedKey;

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
                    });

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
