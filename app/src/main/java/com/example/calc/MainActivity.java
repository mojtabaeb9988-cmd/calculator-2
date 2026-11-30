package com.example.calc;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {

    final int BG = Color.rgb(250, 247, 240);
    final int DARK = Color.rgb(40, 36, 32);
    final int ORANGE = Color.rgb(230, 126, 32);

    String input = "0";
    String result = "";
    String history = "";
    LinearLayout root, calculator, ai;
    TextView expression, answer;
    boolean erase = false;

    int dp(int n) {
        return (int)(n * getResources().getDisplayMetrics().density + 0.5f);
    }

    GradientDrawable rounded(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radius));
        return g;
    }

    LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(12), dp(8), dp(12), dp(8));
        setContentView(root);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = label("ماشین حساب", 21);
        header.addView(title, lp(0, dp(52)));
        ((LinearLayout.LayoutParams)title.getLayoutParams()).weight = 1;

        TextView settings = label("⚙", 27);
        settings.setOnClickListener(v ->
            new AlertDialog.Builder(this)
                .setTitle("تنظیمات")
                .setMessage("ماشین حساب")
                .setPositiveButton("باشه", null).show()
        );
        header.addView(settings, lp(dp(60), dp(52)));
        root.addView(header);

        calculator = new LinearLayout(this);
        calculator.setOrientation(LinearLayout.VERTICAL);
        root.addView(calculator, new LinearLayout.LayoutParams(-1, 0, 1));

        expression = label("0", 28);
        expression.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        expression.setSingleLine(true);
        expression.setHorizontallyScrolling(true);
        calculator.addView(expression, lp(-1, dp(65)));

        answer = label("", 20);
        answer.setGravity(Gravity.RIGHT);
        calculator.addView(answer, lp(-1, dp(42)));

        String[][] keys = {
            {"C", "⌫", "(", "÷"},
            {"7", "8", "9", "×"},
            {"4", "5", "6", "−"},
            {"1", "2", "3", "+"},
            {"0", ".", "%", "="}
        };

        LinearLayout keypad = new LinearLayout(this);
        keypad.setOrientation(LinearLayout.VERTICAL);
        calculator.addView(keypad, new LinearLayout.LayoutParams(-1, 0, 1));

        for (String[] row : keys) {
            LinearLayout r = new LinearLayout(this);
            keypad.addView(r, new LinearLayout.LayoutParams(-1, 0, 1));
            for (String key : row) {
                TextView v = label(key, 27);
                v.setGravity(Gravity.CENTER);
                boolean op = "+−×÷=".contains(key);
                v.setTextColor(op ? Color.WHITE : DARK);
                v.setBackground(rounded(op ? ORANGE : Color.rgb(240,235,225), 28));
                v.setElevation(dp(4));
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, 0, 1);
                p.height = -1;
                p.gravity = Gravity.CENTER;
                p.setMargins(dp(5), dp(5), dp(5), dp(5));
                r.addView(v, p);
                v.setOnClickListener(x -> press(key));
            }
        }

        ai = new InkPage();
        ai.setVisibility(View.GONE);
        root.addView(ai, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout tabs = new LinearLayout(this);
        tabs.setGravity(Gravity.CENTER);
        TextView c = label("Calculator", 18);
        TextView a = label("AI", 18);
        c.setGravity(Gravity.CENTER);
        a.setGravity(Gravity.CENTER);
        c.setBackground(rounded(ORANGE, 24));
        c.setTextColor(Color.WHITE);
        a.setBackground(rounded(Color.rgb(240,235,225), 24));
        tabs.addView(c, lp(dp(145), dp(48)));
        tabs.addView(a, lp(dp(145), dp(48)));
        c.setOnClickListener(v -> {
            calculator.setVisibility(View.VISIBLE);
            ai.setVisibility(View.GONE);
            c.setBackground(rounded(ORANGE, 24));
            a.setBackground(rounded(Color.rgb(240,235,225), 24));
            c.setTextColor(Color.WHITE);
            a.setTextColor(DARK);
        });
        a.setOnClickListener(v -> {
            calculator.setVisibility(View.GONE);
            ai.setVisibility(View.VISIBLE);
            a.setBackground(rounded(ORANGE, 24));
            c.setBackground(rounded(Color.rgb(240,235,225), 24));
            a.setTextColor(Color.WHITE);
            c.setTextColor(DARK);
        });
        root.addView(tabs, lp(-1, dp(60)));
    }

    TextView label(String s, int size) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(DARK);
        t.setGravity(Gravity.CENTER_VERTICAL);
        return t;
    }

    void press(String s) {
        if (s.equals("C")) {
            input = "0";
            result = "";
        } else if (s.equals("⌫")) {
            input = input.length() > 1 ?
                input.substring(0, input.length()-1) : "0";
        } else if (s.equals("=")) {
            try {
                result = calculate(input);
                history = input + " = " + result;
                answer.setText(result);
            } catch (Exception e) {
                answer.setText("عبارت نامعتبر");
            }
        } else {
            if (input.equals("0") && s.matches("[0-9]")) input = s;
            else input += s;
            result = "";
        }
        expression.setText(input);
        if (!s.equals("=")) answer.setText(result);
    }

    String calculate(String s) {
        s = s.replace("×","*").replace("÷","/").replace("−","-");
        double total = 0, term = 0;
        char op = '+';
        int start = 0;
        for (int i=0; i<=s.length(); i++) {
            if (i==s.length() || "+-*/".indexOf(s.charAt(i))>=0) {
                if (i==start) throw new RuntimeException();
                double n = Double.parseDouble(s.substring(start,i));
                if (op=='+') { total+=term; term=n; }
                else if (op=='-') { total+=term; term=-n; }
                else if (op=='*') term*=n;
                else {
                    if (n==0) throw new RuntimeException();
                    term/=n;
                }
                if (i<s.length()) op=s.charAt(i);
                start=i+1;
            }
        }
        double v=total+term;
        if (v==(long)v) return String.valueOf((long)v);
        return String.format(Locale.US,"%.8f",v)
            .replaceAll("0+$","").replaceAll("\\.$","");
    }

    class InkPage extends LinearLayout {
        ArrayList<Path> paths = new ArrayList<>();
        ArrayList<Boolean> erased = new ArrayList<>();
        Path current;
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        View paper;

        InkPage() {
            super(MainActivity.this);
            setOrientation(VERTICAL);

            paper = new View(MainActivity.this) {
                @Override
                protected void onDraw(Canvas c) {
                    c.drawColor(Color.rgb(255,252,245));
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(dp(1));
                    paint.setColor(Color.rgb(224,216,204));
                    for (int y=dp(32); y<getHeight(); y+=dp(32))
                        c.drawLine(0,y,getWidth(),y,paint);

                    int save = c.saveLayer(0,0,getWidth(),getHeight(),null);
                    for (int i=0;i<paths.size();i++) {
                        paint.setStrokeWidth(dp(erased.get(i)?24:3));
                        paint.setColor(DARK);
                        paint.setXfermode(erased.get(i) ?
                            new PorterDuffXfermode(PorterDuff.Mode.CLEAR) : null);
                        c.drawPath(paths.get(i),paint);
                    }
                    paint.setXfermode(null);
                    c.restoreToCount(save);
                }

                @Override
                public boolean onTouchEvent(MotionEvent e) {
                    if (e.getAction()==MotionEvent.ACTION_DOWN) {
                        current = new Path();
                        current.moveTo(e.getX(),e.getY());
                        paths.add(current);
                        erased.add(erase);
                    } else if (e.getAction()==MotionEvent.ACTION_MOVE && current!=null) {
                        current.lineTo(e.getX(),e.getY());
                    }
                    invalidate();
                    return true;
                }
            };
            addView(paper, new LayoutParams(-1,0,1));

            LinearLayout tools = new LinearLayout(MainActivity.this);
            tools.setGravity(Gravity.CENTER);
            ToolIcon eraser = new ToolIcon(true);
            ToolIcon pencil = new ToolIcon(false);
            eraser.setOnClickListener(v -> {
                erase=true;
                eraser.invalidate();
                pencil.invalidate();
            });
            pencil.setOnClickListener(v -> {
                erase=false;
                eraser.invalidate();
                pencil.invalidate();
            });
            tools.addView(eraser,new LayoutParams(dp(100),dp(64)));
            tools.addView(pencil,new LayoutParams(dp(100),dp(64)));
            addView(tools,new LayoutParams(-1,dp(72)));
        }

        class ToolIcon extends View {
            boolean isEraser;
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

            ToolIcon(boolean e) {
                super(MainActivity.this);
                isEraser=e;
            }

            @Override
            protected void onDraw(Canvas c) {
                boolean selected = erase==isEraser;
                p.setColor(selected ? Color.rgb(255,225,190)
                                    : Color.rgb(245,238,226));
                c.drawRoundRect(new RectF(5,5,getWidth()-5,getHeight()-5),
                    dp(18),dp(18),p);

                float cx=getWidth()/2f, cy=getHeight()/2f;
                c.save();
                c.rotate(-35,cx,cy);

                if (isEraser) {
                    p.setColor(Color.rgb(100,105,110));
                    c.drawRoundRect(new RectF(cx-dp(19),cy-dp(10),
                        cx+dp(19),cy+dp(10)),dp(5),dp(5),p);
                    p.setColor(Color.rgb(205,207,210));
                    c.drawRoundRect(new RectF(cx-dp(19),cy-dp(10),
                        cx+dp(19),cy),dp(4),dp(4),p);
                } else {
                    p.setColor(Color.rgb(115,120,125));
                    c.drawRect(cx-dp(6),cy-dp(18),cx+dp(6),cy+dp(13),p);
                    Path tip=new Path();
                    tip.moveTo(cx-dp(6),cy+dp(13));
                    tip.lineTo(cx,cy+dp(23));
                    tip.lineTo(cx+dp(6),cy+dp(13));
                    tip.close();
                    p.setColor(Color.rgb(220,185,135));
                    c.drawPath(tip,p);
                    p.setColor(DARK);
                    c.drawCircle(cx,cy+dp(21),dp(2),p);
                }
                c.restore();
            }
        }
    }
}
