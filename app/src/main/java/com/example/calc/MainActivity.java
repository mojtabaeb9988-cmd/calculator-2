package com.example.calc;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.*;
import android.os.Bundle;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;
import java.util.ArrayList;

public class MainActivity extends Activity {

    String input = "0", op = "", expression = "";
    double first = 0;
    boolean newInput = false;

    TextView display;
    ArrayList<String> history = new ArrayList<>();

    final int BG = Color.rgb(238, 243, 251);
    final int DARK = Color.rgb(39, 47, 64);
    final int ORANGE = Color.rgb(255, 120, 20);
    final int DEEP_ORANGE = Color.rgb(195, 65, 5);
    final int LIGHT_ORANGE = Color.rgb(255, 125, 15);
    final int BUTTON_COLOR = Color.rgb(250, 252, 255);

    final String[][] keys = {
        {"AC", "±", "%", "÷"},
        {"7", "8", "9", "×"},
        {"4", "5", "6", "−"},
        {"1", "2", "3", "+"},
        {"0", ".", "="}
    };

    int dp(float v) {
        return (int)(v * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(14), dp(10), dp(14), dp(12));
        root.setClipChildren(false);

        LinearLayout upper = new LinearLayout(this);
        upper.setOrientation(LinearLayout.VERTICAL);

        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);

        IconView historyIcon = new IconView(false);
        historyIcon.setOnClickListener(v -> showHistory());

        IconView settingsIcon = new IconView(true);
        settingsIcon.setOnClickListener(v -> showSettings());

        toolbar.addView(historyIcon,
                new LinearLayout.LayoutParams(dp(52), dp(48)));

        toolbar.addView(new Space(this),
                new LinearLayout.LayoutParams(0, 1, 1));

        toolbar.addView(settingsIcon,
                new LinearLayout.LayoutParams(dp(52), dp(48)));

        upper.addView(toolbar);

        display = new TextView(this);
        display.setText("0");
        display.setTextSize(58);
        display.setTextColor(DARK);
        display.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        display.setTypeface(Typeface.create(
                "sans-serif-medium", Typeface.NORMAL));
        display.setMaxLines(2);
        display.setTextDirection(View.TEXT_DIRECTION_LTR);
        display.setIncludeFontPadding(true);

        upper.addView(display,
                new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout.LayoutParams upperParams =
                new LinearLayout.LayoutParams(-1, 0, 3.4f);
        upperParams.bottomMargin = dp(6);
        root.addView(upper, upperParams);

        KeypadView keypad = new KeypadView();

        LinearLayout.LayoutParams keypadParams =
                new LinearLayout.LayoutParams(-1, 0, 5.7f);
        keypadParams.setMargins(
                -dp(14), 0, -dp(14), -dp(12));
        root.addView(keypad, keypadParams);

        // فضای خالی پایین صفحه حدود ۵ درصد
        root.addView(new Space(this),
                new LinearLayout.LayoutParams(-1, 0, 0.48f));

        setContentView(root);
    }

    class IconView extends View {
        boolean gear;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        IconView(boolean gear) {
            super(MainActivity.this);
            this.gear = gear;
            setClickable(true);
        }

        @Override
        protected void onDraw(Canvas c) {
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float r = dp(13);

            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp(2));
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setColor(DARK);

            if (gear) {
                Path path = new Path();

                for (int i = 0; i < 48; i++) {
                    double a = Math.PI * 2 * i / 48;
                    float rr = (i % 6 < 3) ? r : r - dp(3);
                    float x = cx + (float)Math.cos(a) * rr;
                    float y = cy + (float)Math.sin(a) * rr;

                    if (i == 0) path.moveTo(x, y);
                    else path.lineTo(x, y);
                }

                path.close();
                c.drawPath(path, p);
                c.drawCircle(cx, cy, dp(4), p);
            } else {
                c.drawArc(new RectF(
                        cx-r, cy-r, cx+r, cy+r),
                        205, 270, false, p);

                Path arrow = new Path();
                arrow.moveTo(cx-r-dp(3), cy-r+dp(1));
                arrow.lineTo(cx-r, cy-r+dp(6));
                arrow.lineTo(cx-r+dp(5), cy-r+dp(1));
                c.drawPath(arrow, p);
            }

            p.setStyle(Paint.Style.FILL);
            p.setColor(ORANGE);
            c.drawCircle(cx+r, cy+r, dp(2.5f), p);
        }
    }

    class KeypadView extends View {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        String pressedKey = null;
        float pressScale = 1f;

        int sideSpace = dp(26);
        int bottomSpace = dp(18);

        KeypadView() {
            super(MainActivity.this);
            setLayerType(LAYER_TYPE_SOFTWARE, null);
            setClickable(true);
        }

        boolean isOperator(String s) {
            return s.equals("+") || s.equals("−")
                    || s.equals("×") || s.equals("÷");
        }

        float weight(String s) {
            if (s.equals("0")) return 1.55f;
            if (s.equals("=")) return 1.40f;
            return 1f;
        }

        float usableWidth() {
            return getWidth() - sideSpace * 2f;
        }

        float usableHeight() {
            return getHeight() - bottomSpace;
        }

        RectF getShape(String s, float x, float y,
                       float w, float h) {
            float cx = x + w / 2f;
            float cy = y + h / 2f;

            // اندازه بزرگ‌تر با فاصله مشخص بین دکمه‌ها
            float d = Math.max(1f, Math.min(w, h) - dp(14));

            if (s.equals("0") || s.equals("=")) {
                return new RectF(
                        x + dp(7), cy - d/2,
                        x + w - dp(7), cy + d/2);
            }

            return new RectF(
                    cx-d/2, cy-d/2,
                    cx+d/2, cy+d/2);
        }

        void drawShape(Canvas c, RectF r, Paint paint) {
            float radius = r.height() / 2f;
            c.drawRoundRect(r, radius, radius, paint);
        }

        void drawOne(Canvas c, String s, float x, float y,
                     float w, float h, int pass) {

            RectF r = getShape(s, x, y, w, h);
            boolean equal = s.equals("=");
            boolean pressed = s.equals(pressedKey);

            int save = c.save();

            if (pressed) {
                c.scale(pressScale, pressScale,
                        r.centerX(), r.centerY());
            }

            p.reset();
            p.setAntiAlias(true);
            p.setStyle(Paint.Style.FILL);

            if (pass == 0) {
                p.setColor(equal ? ORANGE : BUTTON_COLOR);
                p.setShadowLayer(dp(15), dp(4), dp(6),
                        Color.argb(135, 100, 110, 135));
                drawShape(c, r, p);

            } else if (pass == 1) {
                p.setColor(BUTTON_COLOR);
                p.setShadowLayer(dp(9), -dp(3), -dp(3),
                        Color.argb(210, 255, 255, 255));
                drawShape(c, r, p);

            } else if (pass == 2) {
                if (equal) {
                    p.setShader(new LinearGradient(
                            r.left, r.top, r.right, r.bottom,
                            Color.rgb(255, 115, 15),
                            Color.rgb(255, 150, 30),
                            Shader.TileMode.CLAMP));
                } else {
                    p.setColor(BUTTON_COLOR);
                }

                drawShape(c, r, p);

            } else if (pass == 3) {
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(dp(1.3f));
                p.setShader(new LinearGradient(
                        r.left, r.top, r.right, r.bottom,
                        Color.WHITE,
                        Color.rgb(218, 225, 237),
                        Shader.TileMode.CLAMP));
                drawShape(c, r, p);

            } else {
                float size = r.height() * 0.40f;

                if (s.matches("[0-9]")) {
                    size = r.height() * 0.70f;
                } else if (s.equals(".")) {
                    size = r.height() * 0.90f;
                } else if (equal) {
                    size = r.height() * 0.58f;
                } else if (isOperator(s)) {
                    size = r.height() * 0.73f;
                }

                p.setTextSize(size);
                p.setTextAlign(Paint.Align.CENTER);
                p.setTypeface(Typeface.create(
                        "sans-serif-medium", Typeface.NORMAL));

                if (equal) {
                    p.setColor(Color.WHITE);
                } else if (isOperator(s)) {
                    p.setShader(new LinearGradient(
                            r.left, r.top, r.right, r.bottom,
                            DEEP_ORANGE, LIGHT_ORANGE,
                            Shader.TileMode.CLAMP));
                } else {
                    p.setColor(DARK);
                }

                Paint.FontMetrics fm = p.getFontMetrics();
                float baseline = r.centerY()
                        - (fm.ascent + fm.descent) / 2f;

                c.drawText(s, r.centerX(), baseline, p);
            }

            c.restoreToCount(save);
        }

        @Override
        protected void onDraw(Canvas c) {
            float rowH = usableHeight() / 5f;
            float width = usableWidth();

            for (int pass = 0; pass < 5; pass++) {
                for (int row = 0; row < keys.length; row++) {
                    float total = 0;

                    for (String s : keys[row]) {
                        total += weight(s);
                    }

                    float x = sideSpace;

                    for (String s : keys[row]) {
                        float w = width * weight(s) / total;

                        drawOne(c, s, x, row * rowH,
                                w, rowH, pass);
                        x += w;
                    }
                }
            }
        }

        String findKey(float x, float y) {
            x -= sideSpace;

            if (x < 0 || x >= usableWidth()
                    || y < 0 || y >= usableHeight()) {
                return null;
            }

            int row = (int)(y / (usableHeight() / 5f));
            float total = 0;

            for (String s : keys[row]) {
                total += weight(s);
            }

            float pos = 0;

            for (String s : keys[row]) {
                pos += usableWidth() * weight(s) / total;
                if (x < pos) return s;
            }

            return null;
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    pressedKey = findKey(e.getX(), e.getY());
                    pressScale = 0.94f;
                    invalidate();
                    return true;

                case MotionEvent.ACTION_UP:
                    String key = findKey(e.getX(), e.getY());

                    if (key != null && key.equals(pressedKey)) {
                        press(key);
                    }

                    ValueAnimator a =
                            ValueAnimator.ofFloat(pressScale, 1f);
                    a.setDuration(130);
                    a.addUpdateListener(v -> {
                        pressScale = (float)v.getAnimatedValue();
                        invalidate();
                    });
                    a.start();

                    pressedKey = null;
                    invalidate();
                    return true;

                case MotionEvent.ACTION_CANCEL:
                    pressedKey = null;
                    pressScale = 1f;
                    invalidate();
                    return true;
            }

            return true;
        }
    }

    void updateDisplay() {
        android.text.SpannableStringBuilder b =
                new android.text.SpannableStringBuilder();

        if (!expression.isEmpty()) {
            int start = b.length();
            b.append(expression).append("\n");

            b.setSpan(
                    new android.text.style.RelativeSizeSpan(0.35f),
                    start, b.length(),
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

            b.setSpan(
                    new android.text.style.ForegroundColorSpan(
                            Color.rgb(115, 125, 145)),
                    start, b.length(),
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        b.append(input);
        display.setText(b);

        // ظاهر شدن نرم و محو عددها
        display.animate().cancel();
        display.setAlpha(0f);
        display.setTranslationY(dp(10));

        display.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(220)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    double calculate(double a, double b, String operator) {
        switch (operator) {
            case "+": return a + b;
            case "−": return a - b;
            case "×": return a * b;
            case "÷": return b == 0 ? Double.NaN : a / b;
            default: return b;
        }
    }

    String format(double n) {
        if (Double.isNaN(n) || Double.isInfinite(n)) {
            return "خطا";
        }

        if (n == (long)n) {
            return String.valueOf((long)n);
        }

        return String.valueOf(n);
    }

    void press(String s) {
        if (s.equals("AC")) {
            input = "0";
            op = "";
            expression = "";
            first = 0;
            newInput = false;

        } else if (s.matches("[0-9]")) {
            if (newInput || input.equals("0")
                    || input.equals("خطا")) {
                input = s;
                newInput = false;
            } else if (input.length() < 15) {
                input += s;
            }

        } else if (s.equals(".")) {
            if (newInput || input.equals("خطا")) {
                input = "0.";
                newInput = false;
            } else if (!input.contains(".")) {
                input += ".";
            }

        } else if (s.equals("±")) {
            if (!input.equals("0") && !input.equals("خطا")) {
                input = input.startsWith("-")
                        ? input.substring(1) : "-" + input;
            }

        } else if (s.equals("%")) {
            try {
                input = format(Double.parseDouble(input) / 100);
            } catch (Exception ignored) {}

        } else if (s.equals("=")) {
            if (!op.isEmpty() && !input.equals("خطا")) {
                try {
                    double second = Double.parseDouble(input);
                    String full = expression + input;

                    input = format(calculate(first, second, op));
                    history.add(full + " = " + input);

                    expression = "";
                    op = "";
                    newInput = true;
                } catch (Exception ignored) {}
            }

        } else if (s.equals("+") || s.equals("−")
                || s.equals("×") || s.equals("÷")) {
            try {
                double current = Double.parseDouble(input);

                if (!op.isEmpty() && !newInput) {
                    first = calculate(first, current, op);
                    input = format(first);
                } else if (op.isEmpty()) {
                    first = current;
                }

                if (!Double.isNaN(first)) {
                    op = s;
                    expression = format(first) + " " + s + " ";
                    newInput = true;
                } else {
                    input = "خطا";
                    op = "";
                    expression = "";
                    newInput = true;
                }
            } catch (Exception ignored) {}
        }

        updateDisplay();
    }

    void animateDialog(AlertDialog dialog) {
        dialog.show();

        Window window = dialog.getWindow();
        if (window == null) return;

        View decor = window.getDecorView();
        decor.setAlpha(0f);
        decor.setScaleX(0.94f);
        decor.setScaleY(0.94f);

        decor.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(220)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    void showHistory() {
        String[] items = history.toArray(new String[0]);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("تاریخچه")
                .setItems(items, (d, which) -> {
                    String item = items[which];
                    int index = item.lastIndexOf(" = ");

                    if (index >= 0) {
                        expression = "";
                        op = "";
                        input = item.substring(index + 3);
                        newInput = true;
                        updateDisplay();
                    }
                })
                .setNegativeButton("بستن", null)
                .create();

        animateDialog(dialog);
    }

    void showSettings() {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("تنظیمات")
                .setItems(new String[]{
                        "پاک کردن تاریخچه", "درباره برنامه"
                }, (d, which) -> {
                    if (which == 0) {
                        AlertDialog confirm =
                                new AlertDialog.Builder(this)
                                .setTitle("پاک کردن تاریخچه؟")
                                .setPositiveButton("پاک کردن",
                                        (x, w) -> history.clear())
                                .setNegativeButton("انصراف", null)
                                .create();

                        animateDialog(confirm);
                    } else {
                        AlertDialog about =
                                new AlertDialog.Builder(this)
                                .setTitle("ماشین حساب")
                                .setMessage("نسخه ۱")
                                .setPositiveButton("بستن", null)
                                .create();

                        animateDialog(about);
                    }
                })
                .setNegativeButton("بستن", null)
                .create();

        animateDialog(dialog);
    }
}
