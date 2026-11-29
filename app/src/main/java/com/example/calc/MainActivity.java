package com.example.calc;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import java.util.ArrayList;

public class MainActivity extends Activity {

    int BG = Color.rgb(238, 243, 251);
    int DARK = Color.rgb(39, 47, 64);

    String input = "0";
    String op = "";
    String expression = "";
    double first = 0;
    boolean newInput = true;

    TextView display;
    ArrayList<String> history = new ArrayList<>();

    String[][] keys = {
        {"AC", "±", "%", "÷"},
        {"7", "8", "9", "×"},
        {"4", "5", "6", "−"},
        {"1", "2", "3", "+"},
        {"0", ".", "="}
    };

    int dp(float v) {
        return (int) (v * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(14), dp(10), dp(14), 0);

        LinearLayout upper = new LinearLayout(this);
        upper.setOrientation(LinearLayout.VERTICAL);

        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);

        TextView historyBtn = new TextView(this);
        historyBtn.setText("↶");
        historyBtn.setTextSize(32);
        historyBtn.setTextColor(DARK);
        historyBtn.setGravity(Gravity.CENTER);
        historyBtn.setOnClickListener(v -> showHistory());

        TextView settingsBtn = new TextView(this);
        settingsBtn.setText("⚙");
        settingsBtn.setTextSize(28);
        settingsBtn.setTextColor(DARK);
        settingsBtn.setGravity(Gravity.CENTER);
        settingsBtn.setOnClickListener(v -> showSettings());

        TextView title = new TextView(this);
        title.setText("Calculator");
        title.setTextDirection(View.TEXT_DIRECTION_LTR);
        title.setTextColor(DARK);
        title.setTextSize(17);
        title.setGravity(Gravity.CENTER);

        toolbar.addView(historyBtn,
                new LinearLayout.LayoutParams(0, dp(50), 1));
        toolbar.addView(title,
                new LinearLayout.LayoutParams(0, dp(50), 3));
        toolbar.addView(settingsBtn,
                new LinearLayout.LayoutParams(0, dp(50), 1));

        display = new TextView(this);
        display.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        display.setTextDirection(View.TEXT_DIRECTION_LTR);
        display.setPadding(dp(8), 0, dp(8), 0);
        display.setTextColor(DARK);
        display.setMaxLines(2);

        upper.addView(toolbar);
        upper.addView(display,
                new LinearLayout.LayoutParams(-1, 0, 1));

        root.addView(upper,
                new LinearLayout.LayoutParams(-1, 0, 2.5f));

        root.addView(new KeypadView(),
                new LinearLayout.LayoutParams(-1, 0, 5.7f));

        View bottomSpace = new View(this);
        root.addView(bottomSpace,
                new LinearLayout.LayoutParams(-1, 0, 0.9f));

        setContentView(root);
        updateDisplay();
    }

    class KeypadView extends View {

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        String pressed = "";

        KeypadView() {
            super(MainActivity.this);
            setLayerType(LAYER_TYPE_SOFTWARE, null);
        }

        float weight(String s) {
            if (s.equals("0")) return 1.55f;
            if (s.equals("=")) return 1.4f;
            return 1f;
        }

        RectF shape(String s, float x, float y,
                    float w, float h) {

            float d = Math.min(w - dp(10), h - dp(16));
            d = Math.max(dp(12), d);

            float cx = x + w / 2f;
            float cy = y + h / 2f;

            if (s.equals("0") || s.equals("=")) {
                return new RectF(
                        x + dp(5), cy - d / 2,
                        x + w - dp(5), cy + d / 2);
            }

            return new RectF(
                    cx - d / 2, cy - d / 2,
                    cx + d / 2, cy + d / 2);
        }

        boolean isOperator(String s) {
            return s.equals("÷") || s.equals("×")
                    || s.equals("−") || s.equals("+")
                    || s.equals("=");
        }

        void drawKey(Canvas c, String s,
                     float x, float y, float w, float h,
                     int pass) {

            RectF r = shape(s, x, y, w, h);
            float radius = r.height() / 2f;
            boolean operator = isOperator(s);

            p.reset();
            p.setAntiAlias(true);

            if (pass == 0) {
                p.setColor(Color.argb(135, 65, 80, 110));
                p.setMaskFilter(new BlurMaskFilter(
                        dp(12), BlurMaskFilter.Blur.NORMAL));

                RectF shadow = new RectF(r);
                shadow.offset(dp(3), dp(5));
                c.drawRoundRect(shadow, radius, radius, p);
                return;
            }

            if (pass == 1) {
                p.setColor(Color.argb(170, 255, 255, 255));
                p.setMaskFilter(new BlurMaskFilter(
                        dp(7), BlurMaskFilter.Blur.NORMAL));

                RectF highlight = new RectF(r);
                highlight.offset(-dp(2), -dp(3));
                c.drawRoundRect(highlight, radius, radius, p);
                return;
            }

            if (pass == 2) {
                int top = operator
                        ? Color.rgb(255, 161, 48)
                        : Color.rgb(253, 254, 255);

                int bottom = operator
                        ? Color.rgb(225, 91, 12)
                        : Color.rgb(211, 222, 238);

                p.setShader(new LinearGradient(
                        0, r.top, 0, r.bottom,
                        top, bottom,
                        Shader.TileMode.CLAMP));

                c.drawRoundRect(r, radius, radius, p);
                return;
            }

            if (pass == 3) {
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(dp(1));
                p.setColor(operator
                        ? Color.rgb(255, 185, 91)
                        : Color.rgb(248, 251, 255));

                c.drawRoundRect(r, radius, radius, p);
                return;
            }

            p.setTextAlign(Paint.Align.CENTER);
            p.setTypeface(Typeface.create(
                    "sans-serif", Typeface.BOLD));
            p.setTextSize(dp(s.equals("AC") ? 22 : 29));
            p.setColor(operator ? Color.WHITE : DARK);

            Paint.FontMetrics fm = p.getFontMetrics();
            float baseline = r.centerY()
                    - (fm.ascent + fm.descent) / 2f;

            c.drawText(s, r.centerX(), baseline, p);
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);

            float rowH = getHeight() / 5f;
            float width = getWidth();

            for (int pass = 0; pass < 5; pass++) {
                for (int row = 0; row < keys.length; row++) {
                    float total = 0;

                    for (String s : keys[row])
                        total += weight(s);

                    float x = 0;

                    for (String s : keys[row]) {
                        float w = width * weight(s) / total;
                        drawKey(c, s, x, row * rowH,
                                w, rowH, pass);
                        x += w;
                    }
                }
            }
        }

        String findKey(float x, float y) {
            float rowH = getHeight() / 5f;

            if (x < 0 || x >= getWidth()
                    || y < 0 || y >= getHeight())
                return "";

            int row = (int) (y / rowH);
            if (row >= keys.length) return "";

            float total = 0;
            for (String s : keys[row])
                total += weight(s);

            float left = 0;

            for (String s : keys[row]) {
                float w = getWidth() * weight(s) / total;
                RectF r = shape(s, left, row * rowH, w, rowH);

                if (r.contains(x, y)) return s;
                left += w;
            }

            return "";
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    pressed = findKey(e.getX(), e.getY());
                    return !pressed.isEmpty();

                case MotionEvent.ACTION_UP:
                    String s = findKey(e.getX(), e.getY());
                    if (!pressed.isEmpty() && pressed.equals(s))
                        press(s);
                    pressed = "";
                    return true;

                case MotionEvent.ACTION_CANCEL:
                    pressed = "";
                    return true;
            }
            return true;
        }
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
        if (Double.isNaN(n) || Double.isInfinite(n))
            return "Error";

        if (n == (long) n)
            return String.valueOf((long) n);

        return String.valueOf(n);
    }

    void press(String s) {
        if (s.equals("AC") || input.equals("Error")) {
            input = "0";
            op = "";
            expression = "";
            first = 0;
            newInput = true;

        } else if (s.matches("[0-9]")) {
            if (newInput || input.equals("0")) {
                input = s;
                newInput = false;
            } else if (input.length() < 15) {
                input += s;
            }

        } else if (s.equals(".")) {
            if (newInput) {
                input = "0.";
                newInput = false;
            } else if (!input.contains(".")) {
                input += ".";
            }

        } else if (s.equals("±")) {
            if (input.startsWith("-"))
                input = input.substring(1);
            else if (!input.equals("0"))
                input = "-" + input;

        } else if (s.equals("%")) {
            input = format(Double.parseDouble(input) / 100);

        } else if (s.equals("=")) {
            if (!op.isEmpty() && !newInput) {
                String old = expression + input;
                input = format(calculate(
                        first, Double.parseDouble(input), op));

                history.add(old + " = " + input);
                expression = "";
                op = "";
                newInput = true;
            }

        } else {
            if (op.isEmpty()) {
                first = Double.parseDouble(input);
            } else if (!newInput) {
                first = calculate(
                        first, Double.parseDouble(input), op);
                input = format(first);
            }

            if (!input.equals("Error")) {
                op = s;
                expression = format(first) + " " + op + " ";
                newInput = true;
            }
        }

        updateDisplay();
    }

    void updateDisplay() {
        SpannableStringBuilder sb = new SpannableStringBuilder();

        if (!expression.isEmpty()) {
            int start = sb.length();
            sb.append(expression).append("\n");

            sb.setSpan(new AbsoluteSizeSpan(20, true),
                    start, sb.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

            sb.setSpan(new ForegroundColorSpan(
                    Color.rgb(105, 117, 137)),
                    start, sb.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        int start = sb.length();
        sb.append(input);

        sb.setSpan(new AbsoluteSizeSpan(58, true),
                start, sb.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        sb.setSpan(new StyleSpan(Typeface.BOLD),
                start, sb.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        display.setText(sb);
        display.animate().cancel();
        display.setAlpha(0.7f);
        display.setTranslationY(dp(4));

        display.animate()
                .alpha(1f)
                .translationY(0)
                .setDuration(150)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    void showHistory() {
        String content = history.isEmpty()
                ? "No history"
                : android.text.TextUtils.join("\n\n", history);

        new AlertDialog.Builder(this)
                .setTitle("History")
                .setMessage(content)
                .setPositiveButton("Close", null)
                .show();
    }

    void showSettings() {
        new AlertDialog.Builder(this)
                .setTitle("Settings")
                .setItems(new String[]{
                        "Clear history", "About"
                }, (dialog, which) -> {
                    if (which == 0) {
                        history.clear();
                    } else {
                        new AlertDialog.Builder(this)
                                .setTitle("Calculator")
                                .setMessage("Version 1.0")
                                .setPositiveButton("OK", null)
                                .show();
                    }
                })
                .show();
    }
}
