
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

    final int BG = Color.rgb(245, 246, 251);
    final int PURPLE = Color.rgb(139, 76, 231);
    final int DARK = Color.rgb(39, 42, 55);

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18, 24, 18, 18);
        root.setBackgroundColor(BG);
        root.setClipChildren(false);
        root.setClipToPadding(false);

        LinearLayout screen = new LinearLayout(this);
        screen.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        screen.setPadding(18, 12, 18, 12);

        display = new TextView(this);
        display.setText("0");
        display.setTextSize(58);
        display.setTextColor(DARK);
        display.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        display.setTypeface(Typeface.create("sans-serif-light", 0));
        display.setSingleLine(true);
        display.setTextDirection(View.TEXT_DIRECTION_LTR);

        screen.addView(display,
            new LinearLayout.LayoutParams(-1, -1));

        // فضای نمایشگر بیشتر؛ دکمه‌ها حدود ۵۵ درصد ارتفاع
        LinearLayout.LayoutParams screenParams =
            new LinearLayout.LayoutParams(-1, 0, 4.1f);
        screenParams.setMargins(0, 0, 0, 15);
        root.addView(screen, screenParams);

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

            float d = Math.min(w, h) - 44;
            float cx = w / 2f;
            float cy = h / 2f;

            boolean pill = label.equals("0");

            RectF r;

            if (pill) {
                r = new RectF(5, cy - d / 2f,
                        w - 5, cy + d / 2f);
            } else {
                r = new RectF(cx - d / 2f, cy - d / 2f,
                        cx + d / 2f, cy + d / 2f);
            }

            float radius = d / 2f;
            int base = special ? PURPLE :
                    Color.rgb(250, 251, 255);

            // سایه تیره‌تر و عمیق‌تر
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(base);
            paint.setShadowLayer(18, 7, 9,
                    Color.argb(105, 65, 68, 100));
            canvas.drawRoundRect(r, radius, radius, paint);

            // برجستگی روشن در بالا و چپ
            paint.clearShadowLayer();
            paint.setShadowLayer(14, -6, -6,
                    Color.argb(245, 255, 255, 255));
            canvas.drawRoundRect(r, radius, radius, paint);

            paint.clearShadowLayer();

            // گرادیان دکمه‌ها
            LinearGradient gradient;

            if (special) {
                gradient = new LinearGradient(
                    r.left, r.top, r.right, r.bottom,
                    Color.rgb(164, 111, 247),
                    Color.rgb(119, 52, 211),
                    Shader.TileMode.CLAMP);
            } else {
                gradient = new LinearGradient(
                    r.left, r.top, r.right, r.bottom,
                    Color.WHITE,
                    Color.rgb(239, 242, 250),
                    Shader.TileMode.CLAMP);
            }

            paint.setShader(gradient);
            canvas.drawRoundRect(r, radius, radius, paint);
            paint.setShader(null);

            // لبه ظریف
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.5f);
            paint.setColor(special ?
                    Color.argb(120, 255, 255, 255) :
                    Color.rgb(255, 255, 255));
            canvas.drawRoundRect(r, radius, radius, paint);
            paint.setStyle(Paint.Style.FILL);

            // نوشته بزرگ‌تر
            paint.setColor(special ? Color.WHITE : DARK);
            paint.setTextAlign(Paint.Align.CENTER);

            if (label.matches("[0-9]") || label.equals(".")) {
                paint.setTextSize(34);
            } else if (label.length() > 2) {
                paint.setTextSize(21);
            } else {
                paint.setTextSize(32);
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
