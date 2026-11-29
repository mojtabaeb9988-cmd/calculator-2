package com.example.calc;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.Bundle;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;
import java.util.ArrayList;

public class MainActivity extends Activity {

    final int BG = Color.rgb(255, 251, 245);
    final int BUTTON = Color.rgb(255, 253, 248);
    final int DARK = Color.rgb(39, 47, 64);
    final int ORANGE = Color.rgb(255, 120, 20);
    final int DEEP = Color.rgb(195, 65, 5);
    final int LIGHT = Color.rgb(255, 125, 15);

    String input = "0";
    String expression = "";
    String op = "";
    double first = 0;
    boolean newInput = false;
    boolean finished = false;

    TextView display;
    HorizontalScrollView displayScroll;
    ArrayList<String> history = new ArrayList<>();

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
        root.setPadding(dp(8), dp(8), dp(8), 0);
        root.setClipChildren(false);

        LinearLayout upper = new LinearLayout(this);
        upper.setOrientation(LinearLayout.VERTICAL);

        LinearLayout toolbar = new LinearLayout(this);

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

        displayScroll = new HorizontalScrollView(this);
        displayScroll.setHorizontalScrollBarEnabled(false);
        displayScroll.setFillViewport(true);
        displayScroll.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);

        display = new TextView(this);
        display.setText("0");
        display.setTextColor(DARK);
        display.setTextSize(42);
        display.setSingleLine(true);
        display.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        display.setTextDirection(View.TEXT_DIRECTION_LTR);
        display.setTypeface(Typeface.create(
                "sans-serif-medium", Typeface.NORMAL));

        displayScroll.addView(display,
                new HorizontalScrollView.LayoutParams(
                        -2, -1));

        upper.addView(displayScroll,
                new LinearLayout.LayoutParams(-1, 0, 1));

        root.addView(upper,
                new LinearLayout.LayoutParams(-1, 0, 3.4f));

        root.addView(new KeypadView(),
                new LinearLayout.LayoutParams(-1, 0, 5.7f));

        root.addView(new SignatureView(),
                new LinearLayout.LayoutParams(-1, 0, 0.48f));

        setContentView(root);
    }

    class SignatureView extends View {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        SignatureView() {
            super(MainActivity.this);
        }

        @Override
        protected void onDraw(Canvas c) {
            p.setTypeface(Typeface.create(
                    "sans-serif-medium", Typeface.BOLD));
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(Math.min(dp(22), getHeight() * 0.65f));
            p.setShader(new LinearGradient(
                    getWidth() * 0.25f, 0,
                    getWidth() * 0.75f, getHeight(),
                    new int[]{
                            DEEP,
                            Color.rgb(255, 115, 15),
                            Color.rgb(255, 190, 45)
                    }, null, Shader.TileMode.CLAMP));

            Paint.FontMetrics fm = p.getFontMetrics();
            float y = getHeight() / 2f
                    - (fm.ascent + fm.descent) / 2f;

            c.drawText("MOJTABA", getWidth() / 2f, y, p);
        }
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
            float x = getWidth() / 2f;
            float y = getHeight() / 2f;
            float r = dp(13);

            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp(2));
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setColor(DARK);

            if (gear) {
                Path path = new Path();
                for (int i = 0; i < 48; i++) {
                    double a = Math.PI * 2 * i / 48;
                    float rr = i % 6 < 3 ? r : r - dp(3);
                    float px = x + (float)Math.cos(a) * rr;
                    float py = y + (float)Math.sin(a) * rr;
                    if (i == 0) path.moveTo(px, py);
                    else path.lineTo(px, py);
                }
                path.close();
                c.drawPath(path, p);
                c.drawCircle(x, y, dp(4), p);
            } else {
                c.drawArc(new RectF(x-r, y-r, x+r, y+r),
                        205, 270, false, p);
                Path path = new Path();
                path.moveTo(x-r-dp(3), y-r+dp(1));
                path.lineTo(x-r, y-r+dp(6));
                path.lineTo(x-r+dp(5), y-r+dp(1));
                c.drawPath(path, p);
            }

            p.setStyle(Paint.Style.FILL);
            p.setColor(ORANGE);
            c.drawCircle(x+r, y+r, dp(2.5f), p);
        }
    }

    class KeypadView extends View {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        String pressed = "";
        float scale = 1f;

        KeypadView() {
            super(MainActivity.this);
            setLayerType(LAYER_TYPE_SOFTWARE, null);
            setClickable(true);
        }

        boolean operator(String s) {
            return s.equals("+") || s.equals("−")
                    || s.equals("×") || s.equals("÷");
        }

        float weight(String s) {
            if (s.equals("0")) return 1.55f;
            if (s.equals("=")) return 1.40f;
            return 1f;
        }

        float rowHeight() {
            return Math.max(1f, (getHeight() - dp(24)) / 5f);
        }

        float usableWidth() {
            return Math.max(1f, getWidth() - dp(24));
        }

        RectF shape(String s, float x, float y, float w, float h) {
            float d = Math.max(1f, Math.min(w, h) - dp(10));
            float cx = x + w / 2f;
            float cy = y + h / 2f;

            if (s.equals("0") || s.equals("=")) {
                return new RectF(x + dp(5), cy-d/2,
                        x+w-dp(5), cy+d/2);
            }

            return new RectF(cx-d/2, cy-d/2, cx+d/2, cy+d/2);
        }

        void drawBoard(Canvas c) {
            RectF board = new RectF(
                    dp(5), dp(2), getWidth()-dp(5), getHeight()-dp(2));

            p.reset();
            p.setAntiAlias(true);
            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.rgb(247, 240, 228));
            p.setShadowLayer(dp(8), 0, dp(3),
                    Color.argb(65, 105, 90, 75));
            c.drawRoundRect(board, dp(24), dp(24), p);

            p.clearShadowLayer();
            p.setShader(new LinearGradient(
                    board.left, board.top, board.right, board.bottom,
                    Color.rgb(255, 252, 245),
                    Color.rgb(239, 230, 215),
                    Shader.TileMode.CLAMP));
            c.drawRoundRect(board, dp(24), dp(24), p);

            p.setShader(null);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp(1));
            p.setColor(Color.rgb(230, 219, 202));
            c.drawRoundRect(board, dp(24), dp(24), p);
        }

        void drawButton(Canvas c, String s, RectF r, int pass) {
            int save = c.save();

            if (s.equals(pressed)) {
                c.scale(scale, scale, r.centerX(), r.centerY());
            }

            p.reset();
            p.setAntiAlias(true);
            p.setStyle(Paint.Style.FILL);
            float radius = r.height() / 2f;

            if (pass == 0) {
                p.setColor(s.equals("=") ? ORANGE : BUTTON);
                p.setShadowLayer(dp(12), dp(3), dp(5),
                        Color.argb(135, 100, 110, 135));
            } else if (pass == 1) {
                p.setColor(BUTTON);
                p.setShadowLayer(dp(7), -dp(2), -dp(2),
                        Color.argb(210, 255, 255, 255));
            } else if (pass == 2) {
                if (s.equals("=")) {
                    p.setShader(new LinearGradient(
                            r.left, r.top, r.right, r.bottom,
                            Color.rgb(255, 115, 15),
                            Color.rgb(255, 150, 30),
                            Shader.TileMode.CLAMP));
                } else {
                    p.setColor(BUTTON);
                }
            } else if (pass == 3) {
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(dp(1));
                p.setColor(Color.rgb(231, 220, 205));
            } else {
                float size = r.height() * 0.40f;
                if (s.matches("[0-9]")) size = r.height() * 0.70f;
                else if (s.equals(".")) size = r.height() * 0.90f;
                else if (s.equals("=")) size = r.height() * 0.58f;
                else if (operator(s)) size = r.height() * 0.73f;

                p.setTextSize(size);
                p.setTextAlign(Paint.Align.CENTER);
                p.setTypeface(Typeface.create(
                        "sans-serif-medium", Typeface.NORMAL));

                if (s.equals("=")) {
                    p.setColor(Color.WHITE);
                } else if (operator(s)) {
                    p.setShader(new LinearGradient(
                            r.left, r.top, r.right, r.bottom,
                            DEEP, LIGHT, Shader.TileMode.CLAMP));
                } else {
                    p.setColor(DARK);
                }

                Paint.FontMetrics fm = p.getFontMetrics();
                float baseline = r.centerY()
                        - (fm.ascent + fm.descent) / 2f;
                c.drawText(s, r.centerX(), baseline, p);
                c.restoreToCount(save);
                return;
            }

            c.drawRoundRect(r, radius, radius, p);
            c.restoreToCount(save);
        }

        @Override
        protected void onDraw(Canvas c) {
            drawBoard(c);
            float rh = rowHeight();
            float width = usableWidth();

            for (int pass = 0; pass < 5; pass++) {
                for (int row = 0; row < keys.length; row++) {
                    float total = 0;
                    for (String s : keys[row]) total += weight(s);

                    float x = dp(12);
                    for (String s : keys[row]) {
                        float w = width * weight(s) / total;
                        RectF r = shape(s, x,
                                dp(6) + row * rh, w, rh);
                        drawButton(c, s, r, pass);
                        x += w;
                    }
                }
            }
        }

        String findKey(float x, float y) {
            for (int row = 0; row < keys.length; row++) {
                float total = 0;
                for (String s : keys[row]) total += weight(s);

                float pos = dp(12);
                for (String s : keys[row]) {
                    float w = usableWidth() * weight(s) / total;
                    RectF r = shape(s, pos,
                            dp(6) + row * rowHeight(), w, rowHeight());
                    if (r.contains(x, y)) return s;
                    pos += w;
                }
            }
            return "";
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    pressed = findKey(e.getX(), e.getY());
                    scale = 0.94f;
                    invalidate();
                    return true;

                case MotionEvent.ACTION_UP:
                    String key = findKey(e.getX(), e.getY());
                    if (!key.isEmpty() && key.equals(pressed)) press(key);
                    pressed = "";
                    scale = 1f;
                    invalidate();
                    return true;

                case MotionEvent.ACTION_CANCEL:
                    pressed = "";
                    scale = 1f;
                    invalidate();
                    return true;
            }
            return true;
        }
    }

    String format(double n) {
        if (Double.isNaN(n) || Double.isInfinite(n)) return "خطا";
        if (n == (long)n) return String.valueOf((long)n);
        return String.valueOf(n);
    }

    double calculate(double a, double b, String s) {
        switch (s) {
            case "+": return a + b;
            case "−": return a - b;
            case "×": return a * b;
            case "÷": return b == 0 ? Double.NaN : a / b;
            default: return b;
        }
    }

    void updateDisplay() {
        String shown = expression + input;
        display.setText(shown);
        display.setTextSize(shown.length() > 24 ? 30 : 42);

        display.animate().cancel();
        display.setAlpha(0f);
        display.setTranslationY(dp(6));
        display.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(180)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        displayScroll.post(() ->
                displayScroll.fullScroll(View.FOCUS_RIGHT));
    }

    void press(String s) {
        if (s.equals("AC")) {
            input = "0";
            expression = "";
            op = "";
            first = 0;
            newInput = false;
            finished = false;

        } else if (s.matches("[0-9]")) {
            if (finished || input.equals("خطا")) {
                expression = "";
                op = "";
                finished = false;
                newInput = true;
            }
            if (newInput || input.equals("0")) {
                input = s;
                newInput = false;
            } else {
                input += s;
            }

        } else if (s.equals(".")) {
            if (finished || input.equals("خطا")) {
                expression = "";
                op = "";
                finished = false;
                newInput = true;
            }
            if (newInput) {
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
            if (!op.isEmpty() && !newInput && !input.equals("خطا")) {
                try {
                    String full = expression + input;
                    double result = calculate(
                            first, Double.parseDouble(input), op);
                    String answer = format(result);

                    history.add(full + " = " + answer);
                    expression = full + " = ";
                    input = answer;
                    op = "";
                    newInput = true;
                    finished = true;
                } catch (Exception ignored) {}
            }

        } else if (s.equals("+") || s.equals("−")
                || s.equals("×") || s.equals("÷")) {
            try {
                if (finished) {
                    expression = "";
                    op = "";
                    finished = false;
                    newInput = false;
                }

                if (newInput && !op.isEmpty()) {
                    expression = expression.substring(
                            0, expression.length() - 3) + " " + s + " ";
                    op = s;
                } else {
                    double current = Double.parseDouble(input);
                    if (op.isEmpty()) first = current;
                    else first = calculate(first, current, op);

                    if (Double.isNaN(first) || Double.isInfinite(first)) {
                        input = "خطا";
                        expression = "";
                        op = "";
                    } else {
                        expression += input + " " + s + " ";
                        op = s;
                        newInput = true;
                    }
                }
            } catch (Exception ignored) {}
        }

        updateDisplay();
    }

    void showDialog(AlertDialog d) {
        d.show();
        Window w = d.getWindow();
        if (w == null) return;

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(BUTTON);
        bg.setCornerRadius(dp(24));
        bg.setStroke(dp(1), Color.rgb(231, 220, 205));
        w.setBackgroundDrawable(new InsetDrawable(bg, dp(12)));

        View v = w.getDecorView();
        v.setElevation(dp(12));
        v.setAlpha(0f);
        v.setScaleX(0.94f);
        v.setScaleY(0.94f);
        v.animate().alpha(1f).scaleX(1f).scaleY(1f)
                .setDuration(220)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    void showHistory() {
        String[] items = history.toArray(new String[0]);

        AlertDialog d = new AlertDialog.Builder(this)
                .setTitle("تاریخچه")
                .setItems(items, (dialog, which) -> {
                    String item = items[which];
                    int i = item.lastIndexOf(" = ");
                    if (i >= 0) {
                        input = item.substring(i + 3);
                        expression = "";
                        op = "";
                        newInput = true;
                        finished = true;
                        updateDisplay();
                    }
                })
                .setNegativeButton("بستن", null)
                .create();

        showDialog(d);
    }

    void showSettings() {
        AlertDialog d = new AlertDialog.Builder(this)
                .setTitle("تنظیمات")
                .setItems(new String[]{
                        "پاک کردن تاریخچه", "درباره برنامه"
                }, (dialog, which) -> {
                    AlertDialog next;

                    if (which == 0) {
                        next = new AlertDialog.Builder(this)
                                .setTitle("پاک کردن تاریخچه؟")
                                .setPositiveButton("پاک کردن",
                                        (a, b) -> history.clear())
                                .setNegativeButton("انصراف", null)
                                .create();
                    } else {
                        next = new AlertDialog.Builder(this)
                                .setTitle("ماشین حساب")
                                .setMessage("نسخه ۱")
                                .setPositiveButton("بستن", null)
                                .create();
                    }

                    showDialog(next);
                })
                .setNegativeButton("بستن", null)
                .create();

        showDialog(d);
    }
}
