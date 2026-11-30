
package com.example.calc;

import android.app.*;
import android.os.Bundle;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;
import android.animation.ValueAnimator;
import java.util.ArrayList;

public class MainActivity extends Activity {

    final int BG = Color.rgb(255,251,245);
    final int BUTTON = Color.rgb(255,253,248);
    final int DARK = Color.rgb(39,47,64);
    final int ORANGE = Color.rgb(255,120,20);
    final int DEEP = Color.rgb(195,65,5);
    final int LIGHT = Color.rgb(255,125,15);

    String input = "0", expression = "", op = "";
    double first = 0;
    boolean newInput = false, finished = false;

    TextView display;
    HorizontalScrollView displayScroll;
    ArrayList<String> history = new ArrayList<>();
    FrameLayout pages;
    View calculator;
    InkPage ink;

    final String[][] keys = {
        {"AC","⌫","%","÷"},
        {"7","8","9","×"},
        {"4","5","6","−"},
        {"1","2","3","+"},
        {"0",".","="}
    };

    int dp(float v) {
        return (int)(v * getResources().getDisplayMetrics().density + .5f);
    }

    public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(8),dp(8),dp(8),0);
        root.setClipChildren(false);

        pages = new FrameLayout(this);
        calculator = makeCalculator();
        ink = new InkPage();

        pages.addView(calculator);
        pages.addView(ink);
        ink.setVisibility(View.GONE);

        root.addView(pages,
            new LinearLayout.LayoutParams(-1,0,85));

        SwitchBar bar = new SwitchBar();
        LinearLayout.LayoutParams lp =
            new LinearLayout.LayoutParams(-1,dp(76));
        lp.setMargins(dp(18),dp(4),dp(18),dp(10));
        root.addView(bar,lp);

        setContentView(root);
    }

    View makeCalculator() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);

        LinearLayout upper = new LinearLayout(this);
        upper.setOrientation(LinearLayout.VERTICAL);

        LinearLayout toolbar = new LinearLayout(this);
        IconView h = new IconView(false);
        IconView s = new IconView(true);

        h.setOnClickListener(v -> showHistory());
        s.setOnClickListener(v -> showSettings());

        toolbar.addView(h,
            new LinearLayout.LayoutParams(dp(52),dp(48)));
        toolbar.addView(new Space(this),
            new LinearLayout.LayoutParams(0,1,1));
        toolbar.addView(s,
            new LinearLayout.LayoutParams(dp(52),dp(48)));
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
        display.setTypeface(Typeface.create("sans-serif-medium",0));

        displayScroll.addView(display,
            new FrameLayout.LayoutParams(-2,-1));
        upper.addView(displayScroll,
            new LinearLayout.LayoutParams(-1,0,1));

        box.addView(upper,
            new LinearLayout.LayoutParams(-1,0,34));
        box.addView(new Keypad(),
            new LinearLayout.LayoutParams(-1,0,57));
        box.addView(new Signature(),
            new LinearLayout.LayoutParams(-1,0,5));
        box.addView(new Space(this),
            new LinearLayout.LayoutParams(-1,0,4));

        return box;
    }

    class Signature extends View {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        Signature() {
            super(MainActivity.this);
        }

        protected void onDraw(Canvas c) {
            p.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(dp(18));
            p.setShader(new LinearGradient(
                0,0,getWidth(),getHeight(),
                DEEP,Color.rgb(255,190,45),Shader.TileMode.CLAMP));

            Paint.FontMetrics f = p.getFontMetrics();
            c.drawText("MOJTABA",getWidth()/2f,
                getHeight()/2f-(f.ascent+f.descent)/2,p);
        }
    }

    class IconView extends View {
        boolean gear;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        IconView(boolean g) {
            super(MainActivity.this);
            gear = g;
            setClickable(true);
        }

        protected void onDraw(Canvas c) {
            float x = getWidth()/2f;
            float y = getHeight()/2f;
            float r = dp(13);

            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp(2));
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setColor(DARK);

            if (gear) {
                Path a = new Path();
                for (int i=0; i<48; i++) {
                    double t = Math.PI*2*i/48;
                    float rr = i%6<3 ? r : r-dp(3);
                    float xx = x+(float)Math.cos(t)*rr;
                    float yy = y+(float)Math.sin(t)*rr;
                    if (i==0) a.moveTo(xx,yy);
                    else a.lineTo(xx,yy);
                }
                a.close();
                c.drawPath(a,p);
                c.drawCircle(x,y,dp(4),p);
            } else {
                c.drawArc(new RectF(x-r,y-r,x+r,y+r),205,270,false,p);
                c.drawLine(x-r-dp(3),y-r,x-r,y-r+dp(6),p);
                c.drawLine(x-r,y-r+dp(6),x-r+dp(5),y-r,p);
            }

            p.setStyle(Paint.Style.FILL);
            p.setColor(ORANGE);
            c.drawCircle(x+r,y+r,dp(2.5f),p);
        }
    }

    class Keypad extends View {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        String down = "";

        Keypad() {
            super(MainActivity.this);
            setLayerType(LAYER_TYPE_SOFTWARE,null);
        }

        float weight(String s) {
            return s.equals("0") ? 1.55f :
                   s.equals("=") ? 1.4f : 1f;
        }

        RectF rect(int row,int col) {
            float total = 0;
            for (String s:keys[row]) total += weight(s);

            float w = (getWidth()-dp(24))*weight(keys[row][col])/total;
            float x = dp(12);

            for (int i=0; i<col; i++)
                x += (getWidth()-dp(24))*weight(keys[row][i])/total;

            float rh = (getHeight()-dp(24))/5f;
            float d = Math.max(1,Math.min(w,rh)-dp(10));
            float cy = dp(6)+row*rh+rh/2;

            if (keys[row][col].equals("0") ||
                keys[row][col].equals("="))
                return new RectF(x+dp(5),cy-d/2,x+w-dp(5),cy+d/2);

            return new RectF(x+w/2-d/2,cy-d/2,
                             x+w/2+d/2,cy+d/2);
        }

        String hit(float x,float y) {
            for (int r=0; r<5; r++)
                for (int j=0; j<keys[r].length; j++)
                    if (rect(r,j).contains(x,y))
                        return keys[r][j];
            return "";
        }

        boolean oper(String s) {
            return s.equals("+") || s.equals("−") ||
                   s.equals("×") || s.equals("÷");
        }

        protected void onDraw(Canvas c) {
            RectF board = new RectF(dp(5),dp(2),
                getWidth()-dp(5),getHeight()-dp(2));

            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.rgb(247,240,228));
            p.setShadowLayer(dp(8),0,dp(3),
                Color.argb(65,105,90,75));
            c.drawRoundRect(board,dp(24),dp(24),p);

            p.clearShadowLayer();
            p.setShader(new LinearGradient(
                0,0,getWidth(),getHeight(),
                Color.rgb(255,252,245),
                Color.rgb(239,230,215),
                Shader.TileMode.CLAMP));
            c.drawRoundRect(board,dp(24),dp(24),p);
            p.setShader(null);

            for (int pass=0; pass<5; pass++) {
                for (int r=0; r<5; r++) {
                    for (int j=0; j<keys[r].length; j++) {
                        String s = keys[r][j];
                        RectF a = rect(r,j);

                        p.reset();
                        p.setAntiAlias(true);
                        p.setStyle(Paint.Style.FILL);

                        if (pass==0) {
                            p.setColor(BUTTON);
                            p.setShadowLayer(dp(12),dp(3),dp(5),
                                Color.argb(135,100,110,135));
                        } else if (pass==1) {
                            p.setColor(BUTTON);
                            p.setShadowLayer(dp(7),-dp(2),-dp(2),
                                Color.WHITE);
                        } else if (pass==2) {
                            if (s.equals("="))
                                p.setShader(new LinearGradient(
                                    a.left,a.top,a.right,a.bottom,
                                    Color.rgb(255,115,15),
                                    Color.rgb(255,150,30),
                                    Shader.TileMode.CLAMP));
                            else p.setColor(BUTTON);
                        } else if (pass==3) {
                            p.setStyle(Paint.Style.STROKE);
                            p.setStrokeWidth(dp(1));
                            p.setColor(Color.rgb(231,220,205));
                        } else {
                            p.setTextAlign(Paint.Align.CENTER);
                            p.setTypeface(Typeface.create(
                                "sans-serif-medium",0));

                            float size = a.height()*.40f;
                            if (s.matches("[0-9]"))
                                size = a.height()*.70f;
                            if (s.equals("."))
                                size = a.height()*.90f;
                            if (s.equals("="))
                                size = a.height()*.58f;
                            if (oper(s))
                                size = a.height()*.73f;

                            p.setTextSize(size);

                            if (s.equals("="))
                                p.setColor(Color.WHITE);
                            else if (oper(s))
                                p.setShader(new LinearGradient(
                                    a.left,a.top,a.right,a.bottom,
                                    DEEP,LIGHT,Shader.TileMode.CLAMP));
                            else p.setColor(DARK);

                            Paint.FontMetrics f = p.getFontMetrics();
                            c.drawText(s,a.centerX(),
                                a.centerY()-(f.ascent+f.descent)/2,p);
                            continue;
                        }

                        c.drawRoundRect(a,a.height()/2,a.height()/2,p);
                    }
                }
            }
        }

        public boolean onTouchEvent(MotionEvent e) {
            int action = e.getActionMasked();

            if (action==MotionEvent.ACTION_DOWN) {
                down = hit(e.getX(),e.getY());
                return true;
            }

            if (action==MotionEvent.ACTION_UP) {
                String s = hit(e.getX(),e.getY());
                if (!s.isEmpty() && s.equals(down)) press(s);
                down = "";
            }

            if (action==MotionEvent.ACTION_CANCEL) down = "";
            return true;
        }
    }

    void update() {
        display.setText(expression+input);
        display.setTextSize((expression+input).length()>24 ? 30 : 42);
        displayScroll.post(() ->
            displayScroll.fullScroll(View.FOCUS_RIGHT));
    }

    double calc(double a,double b,String o) {
        if (o.equals("+")) return a+b;
        if (o.equals("−")) return a-b;
        if (o.equals("×")) return a*b;
        if (o.equals("÷")) return b==0 ? Double.NaN : a/b;
        return b;
    }

    String fmt(double n) {
        if (Double.isNaN(n) || Double.isInfinite(n)) return "خطا";
        if (n==(long)n) return Long.toString((long)n);
        return Double.toString(n);
    }

    void press(String k) {
        try {
            if (k.equals("AC")) {
                input="0"; expression=""; op="";
                first=0; newInput=false; finished=false;
            } else if (k.equals("⌫")) {
                if (finished || input.equals("خطا")) {
                    input="0"; expression=""; op="";
                    first=0; newInput=false; finished=false;
                } else if (newInput) {
                    newInput=false;
                    if (!op.isEmpty() && expression.length()>=3) {
                        expression=expression.substring(
                            0,expression.length()-3);
                        op="";
                    }
                } else {
                    input=input.length()>1
                        ? input.substring(0,input.length()-1) : "0";
                }
            } else if (k.matches("[0-9]") || k.equals(".")) {
                if (finished || input.equals("خطا")) {
                    expression=""; op="";
                    newInput=true; finished=false;
                }

                if (newInput || input.equals("0")) {
                    input=k.equals(".") ? "0." : k;
                    newInput=false;
                } else if (!k.equals(".") || !input.contains(".")) {
                    input+=k;
                }
            } else if (k.equals("%")) {
                input=fmt(Double.parseDouble(input)/100);
            } else if (k.equals("=")) {
                if (!op.isEmpty() && !newInput) {
                    String full=expression+input;
                    input=fmt(calc(first,Double.parseDouble(input),op));
                    history.add(full+" = "+input);
                    expression=full+" = ";
                    op=""; newInput=true; finished=true;
                }
            } else {
                if (finished) {
                    expression=""; op="";
                    finished=false; newInput=false;
                }

                if (newInput && !op.isEmpty()) {
                    expression=expression.substring(
                        0,expression.length()-3)+" "+k+" ";
                } else {
                    double n=Double.parseDouble(input);
                    first=op.isEmpty() ? n : calc(first,n,op);

                    if (Double.isNaN(first) || Double.isInfinite(first)) {
                        input="خطا"; expression=""; op="";
                        newInput=false; update(); return;
                    }

                    expression+=input+" "+k+" ";
                }

                op=k; newInput=true;
            }
        } catch (Exception ignored) {}

        update();
    }

    void dialog(AlertDialog d) {
        d.show();
        Window w=d.getWindow();
        if (w==null) return;

        GradientDrawable bg=new GradientDrawable();
        bg.setColor(BUTTON);
        bg.setCornerRadius(dp(24));
        w.setBackgroundDrawable(new InsetDrawable(bg,dp(12)));

        View v=w.getDecorView();
        v.setElevation(dp(12));
        v.setAlpha(0);
        v.animate().alpha(1).setDuration(220).start();
    }

    void showHistory() {
        String[] a=history.toArray(new String[0]);
        dialog(new AlertDialog.Builder(this)
            .setTitle("تاریخچه")
            .setItems(a,(d,i) -> {
                input=a[i].substring(a[i].lastIndexOf(" = ")+3);
                expression=""; op="";
                newInput=true; finished=true; update();
            })
            .setNegativeButton("بستن",null)
            .create());
    }

    void showSettings() {
        dialog(new AlertDialog.Builder(this)
            .setTitle("تنظیمات")
            .setItems(new String[]{"پاک کردن تاریخچه","درباره برنامه"},
                (d,i) -> {
                    if (i==0) history.clear();
                    else dialog(new AlertDialog.Builder(this)
                        .setTitle("ماشین حساب")
                        .setMessage("نسخه ۱")
                        .setPositiveButton("بستن",null)
                        .create());
                })
            .setNegativeButton("بستن",null)
            .create());
    }

    class SwitchBar extends View {
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        float pos=0;
        ValueAnimator anim;

        SwitchBar() {
            super(MainActivity.this);
            setClickable(true);
            setLayerType(LAYER_TYPE_SOFTWARE,null);
        }

        void choose(boolean ai) {
            if (anim!=null) anim.cancel();

            anim=ValueAnimator.ofFloat(pos,ai ? 1 : 0);
            anim.setDuration(220);
            anim.setInterpolator(new DecelerateInterpolator());
            anim.addUpdateListener(a -> {
                pos=(float)a.getAnimatedValue();
                invalidate();
            });
            anim.start();

            calculator.setVisibility(ai ? GONE : VISIBLE);
            ink.setVisibility(ai ? VISIBLE : GONE);
        }

        protected void onDraw(Canvas c) {
            float w=getWidth(), h=getHeight(), half=w/2;

            p.setColor(Color.rgb(239,230,215));
            c.drawRoundRect(new RectF(0,0,w,h),h/2,h/2,p);

            p.setShadowLayer(dp(5),0,dp(2),
                Color.argb(75,120,85,60));
            p.setColor(Color.rgb(255,225,190));
            c.drawRoundRect(new RectF(
                pos*half+dp(4),dp(4),
                (pos+1)*half-dp(4),h-dp(4)),h/2,h/2,p);

            p.clearShadowLayer();
            p.setColor(DARK);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(dp(15));
            p.setStrokeWidth(dp(1.6f));
            p.setStyle(Paint.Style.STROKE);

            float x=half/2, y=h*.32f;
            c.drawRoundRect(new RectF(
                x-dp(9),y-dp(9),x+dp(9),y+dp(9)),
                dp(3),dp(3),p);
            c.drawLine(x-dp(6),y-dp(4),x+dp(6),y-dp(4),p);
            c.drawLine(x-dp(4),y,x-dp(4),y+dp(6),p);
            c.drawLine(x+dp(4),y,x+dp(4),y+dp(6),p);

            p.setStyle(Paint.Style.FILL);
            p.setTextSize(dp(13));
            c.drawText("AI",half*1.5f,y+dp(5),p);

            p.setTextSize(dp(14));
            c.drawText("Calculator",x,h*.79f,p);
            c.drawText("AI",half*1.5f,h*.79f,p);
        }

        public boolean onTouchEvent(MotionEvent e) {
            int action=e.getActionMasked();

            if (action==MotionEvent.ACTION_DOWN && anim!=null)
                anim.cancel();

            if (action==MotionEvent.ACTION_DOWN ||
                action==MotionEvent.ACTION_MOVE) {
                pos=Math.max(0,Math.min(1,
                    e.getX()/getWidth()*2-.5f));
                invalidate();
            }

            if (action==MotionEvent.ACTION_UP)
                choose(e.getX()>getWidth()/2f);

            if (action==MotionEvent.ACTION_CANCEL)
                choose(pos>.5f);

            return true;
        }
    }

    class InkPage extends View {
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        ArrayList<Path> paths=new ArrayList<>();
        Path current;

        InkPage() {
            super(MainActivity.this);
            setBackgroundColor(Color.WHITE);
        }

        protected void onDraw(Canvas c) {
            c.drawColor(Color.WHITE);

            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp(1));
            p.setColor(Color.rgb(210,220,235));

            for (int y=dp(35); y<getHeight(); y+=dp(35))
                c.drawLine(0,y,getWidth(),y,p);

            p.setColor(DARK);
            p.setStrokeWidth(dp(2.5f));
            p.setStrokeCap(Paint.Cap.ROUND);

            for (Path a:paths) c.drawPath(a,p);
            if (current!=null) c.drawPath(current,p);
        }

        public boolean onTouchEvent(MotionEvent e) {
            int action=e.getActionMasked();

            if (action==MotionEvent.ACTION_DOWN) {
                current=new Path();
                current.moveTo(e.getX(),e.getY());
                return true;
            }

            if (action==MotionEvent.ACTION_MOVE && current!=null)
                current.lineTo(e.getX(),e.getY());

            if (action==MotionEvent.ACTION_UP && current!=null) {
                current.lineTo(e.getX(),e.getY());
                paths.add(current);
                current=null;
            }

            if (action==MotionEvent.ACTION_CANCEL)
                current=null;

            invalidate();
            return true;
        }
    }
}
