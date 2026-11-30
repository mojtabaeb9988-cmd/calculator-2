package com.example.calc;

import android.app.*;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.*;
import android.graphics.drawable.*;
import android.content.Context;
import android.content.res.ColorStateList;
import android.view.*;
import android.view.animation.*;
import android.widget.*;
import android.animation.*;
import java.util.ArrayList;
import java.util.Locale;

import com.google.mlkit.common.MlKitException;
import com.google.mlkit.common.model.DownloadConditions;
import com.google.mlkit.common.model.RemoteModelManager;
import com.google.mlkit.vision.digitalink.recognition.*;

public class MainActivity extends Activity {

    final int BG = Color.rgb(255,251,245);
    final int BUTTON = Color.rgb(255,253,248);
    final int DARK = Color.rgb(39,47,64);
    final int ORANGE = Color.rgb(255,120,20);
    final int DEEP = Color.rgb(195,65,5);
    final int LIGHT = Color.rgb(255,125,15);

    String input = "0", expression = "", op = "";
    double first = 0;
    boolean newInput = false, finished = false, ai = false;

    TextView display;
    HorizontalScrollView scroll;

    ArrayList<String> history = new ArrayList<>();

    FrameLayout pages;
    View calculator;
    InkPage ink;
    SwitchBar bar;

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

        pages = new FrameLayout(this);

        calculator = makeCalculator();
        ink = new InkPage();

        pages.addView(calculator);
        pages.addView(ink);

        ink.setVisibility(View.GONE);

        root.addView(
            pages,
            new LinearLayout.LayoutParams(-1,0,1)
        );

        bar = new SwitchBar();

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

        toolbar.addView(h,new LinearLayout.LayoutParams(dp(52),dp(48)));

        toolbar.addView(
            new Space(this),
            new LinearLayout.LayoutParams(0,1,1)
        );

        toolbar.addView(s,new LinearLayout.LayoutParams(dp(52),dp(48)));

        upper.addView(toolbar);

        scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setFillViewport(true);
        scroll.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);

        display = new TextView(this);
        display.setText("0");
        display.setTextColor(DARK);
        display.setTextSize(42);
        display.setSingleLine(true);
        display.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        display.setTextDirection(View.TEXT_DIRECTION_LTR);
        display.setTypeface(Typeface.create("sans-serif-medium",0));

        scroll.addView(
            display,
            new FrameLayout.LayoutParams(-2,-1)
        );

        upper.addView(
            scroll,
            new LinearLayout.LayoutParams(-1,0,1)
        );

        box.addView(upper,new LinearLayout.LayoutParams(-1,0,34));
        box.addView(new Keypad(),new LinearLayout.LayoutParams(-1,0,57));
        box.addView(new Signature(),new LinearLayout.LayoutParams(-1,0,5));
        box.addView(new Space(this),new LinearLayout.LayoutParams(-1,0,4));

        return box;
    }

    class Signature extends View {

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        Signature() {
            super(MainActivity.this);
        }

        protected void onDraw(Canvas c) {

            p.setTypeface(Typeface.create("sans-serif-medium",1));
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(dp(18));

            p.setShader(new LinearGradient(
                0,0,getWidth(),getHeight(),
                DEEP,Color.rgb(255,190,45),
                Shader.TileMode.CLAMP
            ));

            Paint.FontMetrics f = p.getFontMetrics();

            c.drawText(
                "MOJTABA",
                getWidth()/2f,
                getHeight()/2f-(f.ascent+f.descent)/2,
                p
            );
        }
    }

    class IconView extends View {

        boolean gear;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        IconView(boolean g) {
            super(MainActivity.this);
            gear = g;
        }

        protected void onDraw(Canvas c) {

            float x = getWidth()/2f;
            float y = getHeight()/2f;
            float r = dp(13);

            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp(2));
            p.setColor(DARK);

            if(gear) {

                Path a = new Path();

                for(int i=0;i<48;i++) {

                    double t = Math.PI*2*i/48;

                    float rr = i%6<3?r:r-dp(3);

                    float xx = x+(float)Math.cos(t)*rr;
                    float yy = y+(float)Math.sin(t)*rr;

                    if(i==0) a.moveTo(xx,yy);
                    else a.lineTo(xx,yy);
                }

                a.close();

                c.drawPath(a,p);
                c.drawCircle(x,y,dp(4),p);

            } else {

                c.drawArc(
                    new RectF(x-r,y-r,x+r,y+r),
                    205,270,false,p
                );

                c.drawLine(
                    x-r-dp(3),y-r,
                    x-r,y-r+dp(6),p
                );
            }

            p.setStyle(Paint.Style.FILL);
            p.setColor(ORANGE);

            c.drawCircle(x+r,y+r,dp(2.5f),p);
        }
    }

    String[][] keys = {
        {"AC","⌫","%","÷"},
        {"7","8","9","×"},
        {"4","5","6","−"},
        {"1","2","3","+"},
        {"0",".","="}
    };

    class Keypad extends View {

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        String down = "";

        Keypad() {
            super(MainActivity.this);
            setLayerType(LAYER_TYPE_SOFTWARE,null);
        }

        float weight(String s) {
            return s.equals("0")?1.55f:
                s.equals("=")?1.4f:1;
        }

        RectF rect(int r,int j) {

            float total = 0;

            for(String s:keys[r]) {
                total += weight(s);
            }

            float x = dp(12);

            for(int i=0;i<j;i++) {
                x += (getWidth()-dp(24))*
                    weight(keys[r][i])/total;
            }

            float w = (getWidth()-dp(24))*
                weight(keys[r][j])/total;

            float rh = (getHeight()-dp(24))/5f;

            float d = Math.max(
                1,
                Math.min(w,rh)-dp(10)
            );

            float cy = dp(6)+r*rh+rh/2;

            if(keys[r][j].equals("0") ||
               keys[r][j].equals("=")) {

                return new RectF(
                    x+dp(5),cy-d/2,
                    x+w-dp(5),cy+d/2
                );
            }

            return new RectF(
                x+w/2-d/2,cy-d/2,
                x+w/2+d/2,cy+d/2
            );
        }

        String hit(float x,float y) {

            for(int r=0;r<5;r++) {
                for(int j=0;j<keys[r].length;j++) {

                    if(rect(r,j).contains(x,y)) {
                        return keys[r][j];
                    }
                }
            }

            return "";
        }

        boolean oper(String s) {
            return "+−×÷".contains(s);
        }

        protected void onDraw(Canvas c) {

            RectF board = new RectF(
                dp(5),dp(2),
                getWidth()-dp(5),
                getHeight()-dp(2)
            );

            p.setColor(Color.rgb(247,240,228));
            p.setShadowLayer(
                dp(8),0,dp(3),
                Color.argb(65,105,90,75)
            );

            c.drawRoundRect(board,dp(24),dp(24),p);

            p.clearShadowLayer();

            p.setShader(new LinearGradient(
                0,0,0,getHeight(),
                Color.rgb(255,252,245),
                Color.rgb(239,230,215),
                Shader.TileMode.CLAMP
            ));

            c.drawRoundRect(board,dp(24),dp(24),p);

            for(int pass=0;pass<5;pass++) {

                for(int r=0;r<5;r++) {

                    for(int j=0;j<keys[r].length;j++) {

                        String s = keys[r][j];
                        RectF a = rect(r,j);

                        p.reset();
                        p.setAntiAlias(true);
                        p.setStyle(Paint.Style.FILL);

                        if(pass==0) {

                            p.setColor(BUTTON);

                            p.setShadowLayer(
                                dp(12),dp(3),dp(5),
                                Color.argb(135,100,110,135)
                            );

                        } else if(pass==1) {

                            p.setColor(BUTTON);

                            p.setShadowLayer(
                                dp(7),-dp(2),-dp(2),
                                Color.WHITE
                            );

                        } else if(pass==2) {

                            if(s.equals("=")) {

                                p.setShader(new LinearGradient(
                                    a.left,a.top,a.right,a.bottom,
                                    ORANGE,LIGHT,
                                    Shader.TileMode.CLAMP
                                ));

                            } else {
                                p.setColor(BUTTON);
                            }

                        } else if(pass==3) {

                            p.setStyle(Paint.Style.STROKE);
                            p.setStrokeWidth(dp(1));
                            p.setColor(Color.rgb(231,220,205));

                        } else {

                            p.setTextAlign(Paint.Align.CENTER);

                            p.setTypeface(Typeface.create(
                                "sans-serif-medium",0
                            ));

                            float size = a.height()*.40f;

                            if(s.matches("[0-9]")) {
                                size = a.height()*.70f;
                            }

                            if(s.equals(".")) {
                                size = a.height()*.90f;
                            }

                            if(s.equals("=")) {
                                size = a.height()*.58f;
                            }

                            if(oper(s)) {
                                size = a.height()*.73f;
                            }

                            p.setTextSize(size);

                            if(s.equals("=")) {
                                p.setColor(Color.WHITE);

                            } else if(oper(s)) {

                                p.setShader(new LinearGradient(
                                    a.left,a.top,a.right,a.bottom,
                                    DEEP,LIGHT,
                                    Shader.TileMode.CLAMP
                                ));

                            } else {
                                p.setColor(DARK);
                            }

                            Paint.FontMetrics f = p.getFontMetrics();

                            c.drawText(
                                s,
                                a.centerX(),
                                a.centerY()-(f.ascent+f.descent)/2,
                                p
                            );

                            continue;
                        }

                        c.drawRoundRect(
                            a,a.height()/2,a.height()/2,p
                        );
                    }
                }
            }
        }

        public boolean onTouchEvent(MotionEvent e) {

            if(e.getActionMasked()==0) {
                down = hit(e.getX(),e.getY());
                return true;
            }

            if(e.getActionMasked()==1) {

                String s = hit(e.getX(),e.getY());

                if(!s.isEmpty() && s.equals(down)) {
                    press(s);
                }

                down = "";
            }

            if(e.getActionMasked()==3) {
                down = "";
            }

            return true;
        }
    }

    void update() {

        display.setText(expression+input);

        display.setTextSize(
            (expression+input).length()>24?30:42
        );

        scroll.post(()->scroll.fullScroll(View.FOCUS_RIGHT));
    }

    double calc(double a,double b,String o) {

        if(o.equals("+")) return a+b;
        if(o.equals("−")) return a-b;
        if(o.equals("×")) return a*b;
        if(o.equals("÷")) return b==0?Double.NaN:a/b;

        return b;
    }

    String fmt(double n) {

        if(Double.isNaN(n)||Double.isInfinite(n)) {
            return "خطا";
        }

        if(n==(long)n) {
            return Long.toString((long)n);
        }

        return Double.toString(n);
    }

    void press(String k) {

        try {

            if(k.equals("AC")) {

                input = "0";
                expression = "";
                op = "";
                first = 0;
                newInput = false;
                finished = false;

            } else if(k.equals("⌫")) {

                if(finished || input.equals("خطا")) {

                    input = "0";
                    expression = "";
                    op = "";
                    first = 0;
                    newInput = false;
                    finished = false;

                } else if(newInput) {

                    newInput = false;

                    if(!op.isEmpty()&&expression.length()>=3) {

                        expression = expression.substring(
                            0,expression.length()-3
                        );

                        op = "";
                    }

                } else {

                    input = input.length()>1?
                        input.substring(0,input.length()-1):"0";
                }

            } else if(k.matches("[0-9]")||k.equals(".")) {

                if(finished||input.equals("خطا")) {

                    expression = "";
                    op = "";
                    newInput = true;
                    finished = false;
                }

                if(newInput||input.equals("0")) {

                    input = k.equals(".")?"0.":k;
                    newInput = false;

                } else if(!k.equals(".")||!input.contains(".")) {

                    input += k;
                }

            } else if(k.equals("%")) {

                input = fmt(Double.parseDouble(input)/100);

            } else if(k.equals("=")) {

                if(!op.isEmpty()&&!newInput) {

                    String full = expression+input;

                    input = fmt(
                        calc(first,Double.parseDouble(input),op)
                    );

                    history.add(full+" = "+input);

                    expression = full+" = ";
                    op = "";
                    newInput = true;
                    finished = true;
                }

            } else {

                if(finished) {

                    expression = "";
                    op = "";
                    finished = false;
                    newInput = false;
                }

                if(newInput&&!op.isEmpty()) {

                    expression = expression.substring(
                        0,expression.length()-3
                    )+" "+k+" ";

                } else {

                    double n = Double.parseDouble(input);

                    first = op.isEmpty()?n:calc(first,n,op);

                    if(Double.isNaN(first)||Double.isInfinite(first)) {

                        input = "خطا";
                        expression = "";
                        op = "";
                        newInput = false;

                        update();
                        return;
                    }

                    expression += input+" "+k+" ";
                }

                op = k;
                newInput = true;
            }

        } catch(Exception ignored) {}

        update();
    }

    void styleDialog(AlertDialog d) {

        GradientDrawable bg = new GradientDrawable();

        bg.setColor(BG);
        bg.setCornerRadius(dp(24));

        if(d.getWindow()!=null) {
            d.getWindow().setBackgroundDrawable(bg);
        }

        if(d.getButton(AlertDialog.BUTTON_NEGATIVE)!=null) {
            d.getButton(AlertDialog.BUTTON_NEGATIVE)
                .setTextColor(DEEP);
        }

        if(d.getButton(AlertDialog.BUTTON_POSITIVE)!=null) {
            d.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(DEEP);
        }

        ListView list = d.getListView();

        if(list!=null) {

            list.setBackgroundColor(BUTTON);

            list.setDivider(new ColorDrawable(
                Color.rgb(239,230,215)
            ));

            list.setDividerHeight(dp(1));

            for(int i=0;i<list.getChildCount();i++) {

                View v = list.getChildAt(i);

                if(v instanceof TextView) {
                    ((TextView)v).setTextColor(DARK);
                }
            }
        }
    }

    void showHistory() {

        String[] a = history.toArray(new String[0]);

        AlertDialog d = new AlertDialog.Builder(this)
            .setTitle("تاریخچه")
            .setItems(a,(dialog,i)->{

                input = a[i].substring(
                    a[i].lastIndexOf(" = ")+3
                );

                expression = "";
                op = "";
                newInput = true;
                finished = true;

                update();
            })
            .setNegativeButton("بستن",null)
            .create();

        d.setOnShowListener(x->styleDialog(d));
        d.show();
    }

    void showSettings() {

        AlertDialog d = new AlertDialog.Builder(this)
            .setTitle("تنظیمات")
            .setItems(
                new String[]{
                    "پاک کردن تاریخچه",
                    "درباره برنامه"
                },
                (dialog,i)->{

                    if(i==0) {

                        history.clear();

                    } else {

                        AlertDialog a = new AlertDialog.Builder(this)
                            .setTitle("ماشین حساب")
                            .setMessage("نسخه ۱")
                            .setPositiveButton("بستن",null)
                            .create();

                        a.setOnShowListener(x->styleDialog(a));
                        a.show();
                    }
                }
            )
            .setNegativeButton("بستن",null)
            .create();

        d.setOnShowListener(x->styleDialog(d));
        d.show();
    }

    void switchPage(boolean next) {

        if(ai==next) return;

        ai = next;

        View from = next?calculator:ink;
        View to = next?ink:calculator;

        float sign = next?1f:-1f;

        to.setVisibility(View.VISIBLE);

        to.setPivotX(next?0:pages.getWidth());
        to.setPivotY(pages.getHeight()/2f);
        to.setRotationY(-sign*90);

        from.animate().cancel();
        to.animate().cancel();

        from.setPivotX(next?pages.getWidth():0);
        from.setPivotY(pages.getHeight()/2f);

        from.animate()
            .rotationY(sign*90)
            .setDuration(220)
            .setInterpolator(new AccelerateInterpolator())
            .withEndAction(()->{

                from.setVisibility(View.GONE);

                to.animate()
                    .rotationY(0)
                    .setDuration(240)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();

            }).start();

        bar.animateTo(next);
    }

    class SwitchBar extends View {

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        float pos = 0;
        ValueAnimator anim;

        SwitchBar() {
            super(MainActivity.this);
        }

        void animateTo(boolean next) {

            if(anim!=null) anim.cancel();

            anim = ValueAnimator.ofFloat(pos,next?1:0);
            anim.setDuration(220);

            anim.addUpdateListener(a->{

                pos = (float)a.getAnimatedValue();
                invalidate();
            });

            anim.start();
        }

        protected void onDraw(Canvas c) {

            float w = getWidth();
            float h = getHeight();
            float half = w/2;

            p.setColor(Color.rgb(239,230,215));

            c.drawRoundRect(
                new RectF(0,0,w,h),
                h/2,h/2,p
            );

            p.setColor(Color.rgb(255,225,190));

            c.drawRoundRect(
                new RectF(
                    pos*half+dp(4),
                    dp(4),
                    (pos+1)*half-dp(4),
                    h-dp(4)
                ),
                h/2,h/2,p
            );

            p.setColor(DARK);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(dp(14));

            c.drawText("Calculator",half/2,h*.79f,p);
            c.drawText("AI",half*1.5f,h*.79f,p);

            p.setTextSize(dp(19));

            c.drawText("▦",half/2,h*.40f,p);
            c.drawText("✦",half*1.5f,h*.40f,p);
        }

        public boolean onTouchEvent(MotionEvent e) {

            if(e.getActionMasked()==1) {
                switchPage(e.getX()>getWidth()/2f);
            }

            return true;
        }
    }

    class MathParser {

        String s;
        int pos = 0;

        MathParser(String value) {

            s = value.replace("×","*")
                .replace("÷","/")
                .replace("−","-")
                .replace(" ","");
        }

        double parse() {

            double v = expression();

            if(pos<s.length()) {
                throw new RuntimeException();
            }

            return v;
        }

        double expression() {

            double v = term();

            while(pos<s.length()) {

                char c = s.charAt(pos);

                if(c!='+'&&c!='-') break;

                pos++;

                double b = term();

                v = c=='+'?v+b:v-b;
            }

            return v;
        }

        double term() {

            double v = factor();

            while(pos<s.length()) {

                char c = s.charAt(pos);

                if(c!='*'&&c!='/') break;

                pos++;

                double b = factor();

                if(c=='/'&&b==0) {
                    throw new ArithmeticException();
                }

                v = c=='*'?v*b:v/b;
            }

            return v;
        }

        double factor() {

            if(pos<s.length()&&s.charAt(pos)=='+') {
                pos++;
                return factor();
            }

            if(pos<s.length()&&s.charAt(pos)=='-') {
                pos++;
                return -factor();
            }

            if(pos<s.length()&&s.charAt(pos)=='(') {

                pos++;

                double v = expression();

                if(pos>=s.length()||s.charAt(pos)!=')') {
                    throw new RuntimeException();
                }

                pos++;

                return v;
            }

            int start = pos;
            boolean dot = false;

            while(pos<s.length()) {

                char c = s.charAt(pos);

                if(c>='0'&&c<='9') {
                    pos++;
                    continue;
                }

                if(c=='.'&&!dot) {
                    dot = true;
                    pos++;
                    continue;
                }

                break;
            }

            if(start==pos) {
                throw new RuntimeException();
            }

            return Double.parseDouble(
                s.substring(start,pos)
            );
        }
    }

    // =====================================================
    // صفحه دست‌نویس
    // =====================================================

    class InkPage extends LinearLayout {

        private final int PAPER = Color.rgb(255,253,248);
        private final int INK = Color.rgb(39,47,64);
        private final int ORANGE = Color.rgb(255,120,20);
        private final int GREEN = Color.rgb(35,160,100);

        private FrameLayout frame;
        private PaperView paper;

        private TextView statusText;
        private TextView percentText;
        private ProgressBar progressBar;
        private Button retryButton;
        private LinearLayout loadingPanel;

        private DigitalInkRecognizer recognizer;
        private DigitalInkRecognitionModel model;

        private boolean modelReady = false;
        private boolean loadingFailed = false;
        private boolean eraserMode = false;
        private boolean recognizing = false;

        private Handler handler = new Handler();

        private Runnable recognizeRunnable;

        private ArrayList<Path> paths = new ArrayList<>();
        private ArrayList<Boolean> erased = new ArrayList<>();

        private ArrayList<Path> removedPaths = new ArrayList<>();
        private ArrayList<ArrayList<Ink.Point>> removedPoints =
            new ArrayList<>();

        private ArrayList<NotebookEntry> entries = new ArrayList<>();
        private ArrayList<NotebookEntry> redoEntries = new ArrayList<>();

        private Path currentPath;

        private float lastX,lastY;
        private int simulatedProgress = 0;
        private int recognitionGeneration = 0;

        private Paint inkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private Paint answerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private Runnable progressRunnable = new Runnable() {
            @Override
            public void run() {

                if(modelReady||loadingFailed) return;

                if(simulatedProgress<90) {

                    int next = simulatedProgress;

                    if(next<30) next+=4;
                    else if(next<65) next+=2;
                    else next+=1;

                    simulatedProgress = Math.min(90,next);

                    progressBar.setProgress(simulatedProgress);
                    percentText.setText(simulatedProgress+"%");

                    if(simulatedProgress<30) {

                        statusText.setText(
                            "در حال بررسی موتور تشخیص دست‌خط..."
                        );

                    } else if(simulatedProgress<70) {

                        statusText.setText(
                            "در حال آماده‌سازی مدل هوش مصنوعی..."
                        );

                    } else {

                        statusText.setText(
                            "در حال دریافت و تکمیل مدل..."
                        );
                    }
                }

                handler.postDelayed(this,450);
            }
        };

        class NotebookEntry {

            ArrayList<Path> handwriting = new ArrayList<>();

            String expression = "";
            String answer = "";

            float x;
            float y;
            float answerX;

            int phase = 0;
            float progress = 0f;

            Runnable waitRunnable;
            ValueAnimator animator;

            boolean saved = false;
        }

        public InkPage() {

            super(MainActivity.this);

            setOrientation(VERTICAL);
            setBackgroundColor(PAPER);

            frame = new FrameLayout(MainActivity.this);

            paper = new PaperView();

            frame.addView(
                paper,
                new FrameLayout.LayoutParams(-1,-1)
            );

            loadingPanel = new LinearLayout(MainActivity.this);
            loadingPanel.setOrientation(VERTICAL);
            loadingPanel.setGravity(Gravity.CENTER);

            loadingPanel.setPadding(
                dp(28),dp(24),dp(28),dp(24)
            );

            loadingPanel.setBackgroundColor(
                Color.argb(245,255,253,248)
            );

            GradientDrawable panelBg = new GradientDrawable();

            panelBg.setColor(Color.rgb(255,253,248));
            panelBg.setCornerRadius(dp(22));
            panelBg.setStroke(dp(1),Color.rgb(235,225,210));

            loadingPanel.setBackground(panelBg);

            TextView loadingTitle = new TextView(MainActivity.this);

            loadingTitle.setText("آماده‌سازی هوش مصنوعی");
            loadingTitle.setTextColor(INK);
            loadingTitle.setTextSize(19);
            loadingTitle.setGravity(Gravity.CENTER);
            loadingTitle.setTypeface(
                Typeface.DEFAULT,
                Typeface.BOLD
            );

            statusText = new TextView(MainActivity.this);
            statusText.setText("در حال بررسی موتور تشخیص دست‌خط...");
            statusText.setTextColor(Color.rgb(115,115,115));
            statusText.setTextSize(13);
            statusText.setGravity(Gravity.CENTER);
            statusText.setPadding(0,dp(12),0,dp(16));

            progressBar = new ProgressBar(
                MainActivity.this,
                null,
                android.R.attr.progressBarStyleHorizontal
            );

            progressBar.setMax(100);
            progressBar.setProgress(0);

            if(android.os.Build.VERSION.SDK_INT>=21) {

                progressBar.setProgressTintList(
                    ColorStateList.valueOf(ORANGE)
                );

                progressBar.setProgressBackgroundTintList(
                    ColorStateList.valueOf(Color.rgb(235,230,220))
                );
            }

            percentText = new TextView(MainActivity.this);
            percentText.setText("0%");
            percentText.setTextColor(ORANGE);
            percentText.setTextSize(15);
            percentText.setGravity(Gravity.CENTER);
            percentText.setPadding(0,dp(10),0,dp(8));

            retryButton = new Button(MainActivity.this);
            retryButton.setText("تلاش دوباره");
            retryButton.setTextColor(Color.WHITE);
            retryButton.setBackgroundTintList(
                ColorStateList.valueOf(ORANGE)
            );
            retryButton.setVisibility(GONE);

            retryButton.setOnClickListener(v -> {

                loadingFailed = false;
                retryButton.setVisibility(GONE);

                initializeRecognition();
            });

            loadingPanel.addView(
                loadingTitle,
                new LinearLayout.LayoutParams(-1,-2)
            );

            loadingPanel.addView(
                statusText,
                new LinearLayout.LayoutParams(-1,-2)
            );

            loadingPanel.addView(
                progressBar,
                new LinearLayout.LayoutParams(-1,dp(7))
            );

            loadingPanel.addView(
                percentText,
                new LinearLayout.LayoutParams(-1,-2)
            );

            loadingPanel.addView(
                retryButton,
                new LinearLayout.LayoutParams(-1,dp(48))
            );

            FrameLayout.LayoutParams panelParams =
                new FrameLayout.LayoutParams(
                    -1,-2,Gravity.CENTER
                );

            panelParams.setMargins(dp(28),0,dp(28),0);

            frame.addView(loadingPanel,panelParams);

            addView(
                frame,
                new LinearLayout.LayoutParams(-1,0,1)
            );

            inkPaint.setColor(INK);
            inkPaint.setStyle(Paint.Style.STROKE);
            inkPaint.setStrokeWidth(dp(3));
            inkPaint.setStrokeCap(Paint.Cap.ROUND);
            inkPaint.setStrokeJoin(Paint.Join.ROUND);

            answerPaint.setColor(ORANGE);
            answerPaint.setTextSize(sp(22));
            answerPaint.setTypeface(Typeface.DEFAULT_BOLD);

            textPaint.setColor(INK);
            textPaint.setTextSize(sp(22));

            linePaint.setColor(Color.rgb(238,232,222));
            linePaint.setStrokeWidth(dp(1));

            initializeRecognition();
        }

        private int dp(float value) {

            return (int)(
                value*getResources().getDisplayMetrics().density+.5f
            );
        }

        private float sp(float value) {

            return value*getResources()
                .getDisplayMetrics().scaledDensity;
        }

        private void updateProgress(int value,String message) {

            simulatedProgress = Math.max(0,Math.min(90,value));

            progressBar.setProgress(simulatedProgress);
            percentText.setText(simulatedProgress+"%");
            statusText.setText(message);
        }

        private void startFakeProgress() {

            handler.removeCallbacks(progressRunnable);

            simulatedProgress = 0;
            progressRunnable.run();
        }

        private void initializeRecognition() {

            modelReady = false;
            loadingFailed = false;

            loadingPanel.setVisibility(VISIBLE);
            loadingPanel.setAlpha(1f);

            retryButton.setVisibility(GONE);

            paper.invalidate();

            updateProgress(
                0,
                "در حال بررسی موتور تشخیص دست‌خط..."
            );

            startFakeProgress();

            new Thread(() -> {

                try {

                    DigitalInkRecognitionModelIdentifier identifier =
                        DigitalInkRecognitionModelIdentifier
                            .fromLanguageTag("en-US");

                    if(identifier==null) {
                        throw new Exception(
                            "مدل زبان انگلیسی در دسترس نیست."
                        );
                    }

                    model = DigitalInkRecognitionModel
                        .builder(identifier)
                        .build();

                    RemoteModelManager manager =
                        RemoteModelManager.getInstance();

                    manager.download(
                        model,
                        new DownloadConditions.Builder().build()
                    )
                    .addOnSuccessListener(unused -> {
                        createRecognizer();
                    })
                    .addOnFailureListener(error -> {
                        showLoadingError(error);
                    });

                } catch(Exception error) {

                    showLoadingError(error);
                }

            }).start();
        }

        private void createRecognizer() {

            handler.post(() -> {

                statusText.setText(
                    "مدل دریافت شد؛ در حال آماده‌سازی..."
                );

                simulatedProgress = 95;
                progressBar.setProgress(95);
                percentText.setText("95%");
            });

            try {

                DigitalInkRecognizerOptions options =
                    DigitalInkRecognizerOptions
                        .builder(model)
                        .build();

                recognizer = DigitalInkRecognition.getClient(options);

                handler.post(() -> {

                    handler.removeCallbacks(progressRunnable);

                    modelReady = true;
                    loadingFailed = false;

                    progressBar.setProgress(100);
                    percentText.setText("100%");
                    statusText.setText("آماده نوشتن ✍️");

                    paper.invalidate();

                    handler.postDelayed(() -> {

                        loadingPanel.animate()
                            .alpha(0f)
                            .setDuration(350)
                            .withEndAction(() -> {
                                loadingPanel.setVisibility(GONE);
                            })
                            .start();

                    },850);
                });

            } catch(Exception error) {

                showLoadingError(error);
            }
        }

        private void showLoadingError(Exception error) {

            handler.post(() -> {

                handler.removeCallbacks(progressRunnable);

                loadingFailed = true;
                modelReady = false;

                statusText.setText(
                    "دریافت مدل ناموفق بود. اینترنت را بررسی کنید."
                );

                percentText.setText("خطا");
                retryButton.setVisibility(VISIBLE);
            });
        }

        public void setEraserMode(boolean enabled) {
            eraserMode = enabled;
        }

        private void scheduleRecognition() {

            if(!modelReady) return;
            if(paths.isEmpty()) return;

            if(recognizeRunnable!=null) {
                handler.removeCallbacks(recognizeRunnable);
            }

            final int generation = ++recognitionGeneration;

            recognizeRunnable = () -> {

                if(generation!=recognitionGeneration) return;

                recognizeHandwriting();
            };

            handler.postDelayed(recognizeRunnable,650);
        }

        private void recognizeHandwriting() {

            if(!modelReady||recognizer==null) return;
            if(paths.isEmpty()||recognizing) return;

            recognizing = true;

            final int generation = recognitionGeneration;

            final ArrayList<Path> recognizedPaths =
                new ArrayList<>(paths);

            Ink inkData = paper.buildRecognitionInk();

            if(inkData.getStrokes().isEmpty()) {

                recognizing = false;
                return;
            }

            recognizer.recognize(inkData)

                .addOnSuccessListener(result -> {

                    recognizing = false;

                    if(generation!=recognitionGeneration) {

                        scheduleRecognition();
                        return;
                    }

                    String recognizedText = "";

                    if(result!=null &&
                       result.getCandidates()!=null &&
                       !result.getCandidates().isEmpty()) {

                        recognizedText =
                            result.getCandidates().get(0).getText();
                    }

                    recognizedText = cleanExpression(recognizedText);

                    if(!recognizedText.trim().isEmpty()) {

                        calculateHandwriting(
                            recognizedText,
                            recognizedPaths
                        );
                    }
                })

                .addOnFailureListener(error -> {

                    recognizing = false;

                    if(generation!=recognitionGeneration) {
                        scheduleRecognition();
                    }
                });
        }

        private String cleanExpression(String value) {

            if(value==null) return "";

            return value
                .replace("×","*")
                .replace("÷","/")
                .replace("−","-")
                .replace(" ","")
                .replace("=","");
        }

        private void calculateHandwriting(
            String expression,
            ArrayList<Path> recognizedPaths
        ) {

            String answer;

            try {

                double result = evaluateInkExpression(expression);

                if(Double.isNaN(result)||Double.isInfinite(result)) {
                    return;
                }

                if(result==Math.floor(result)) {

                    answer = String.valueOf((long)result);

                } else {

                    answer = String.format(
                        Locale.US,
                        "%.8f",
                        result
                    )
                    .replaceAll("0+$","")
                    .replaceAll("\\.$","");
                }

            } catch(Exception error) {

                return;
            }

            NotebookEntry entry = new NotebookEntry();

            entry.expression = expression;
            entry.answer = answer;

            entry.handwriting.addAll(recognizedPaths);

            RectF bounds = paper.getHandwritingBounds();

            entry.x = bounds.left;

            entry.y = Math.max(
                dp(35),
                bounds.bottom+dp(8)
            );

            entry.answerX = bounds.right+dp(14);

            entries.add(entry);
            redoEntries.clear();

            // جواب بلافاصله کنار دست‌نوشته نمایش داده می‌شود.
            paper.invalidate();

            // مسیرهای این عبارت به ورودی بعدی منتقل نمی‌شوند.
            paths.clear();
            erased.clear();
            paper.strokePoints.clear();

            entry.waitRunnable = () -> {

                if(entry.phase==0) {
                    startEntryTransformation(entry);
                }
            };

            handler.postDelayed(entry.waitRunnable,5000);
        }

        private void startEntryTransformation(NotebookEntry entry) {

            if(entry.phase!=0) return;

            if(entry.waitRunnable!=null) {
                handler.removeCallbacks(entry.waitRunnable);
            }

            entry.phase = 1;
            entry.progress = 0f;

            entry.animator = ValueAnimator.ofFloat(0f,1f);
            entry.animator.setDuration(420);

            entry.animator.setInterpolator(
                new DecelerateInterpolator()
            );

            entry.animator.addUpdateListener(animation -> {

                entry.progress = (float)animation.getAnimatedValue();

                paper.invalidate();
            });

            entry.animator.addListener(
                new AnimatorListenerAdapter() {

                    @Override
                    public void onAnimationEnd(Animator animation) {

                        if(entry.phase!=1) return;

                        entry.phase = 2;
                        moveEntryToRow(entry);
                    }
                }
            );

            entry.animator.start();
        }

        private void moveEntryToRow(NotebookEntry entry) {

            float targetY = getNextFreeRowY(entry);

            float startY = entry.y;
            float distance = targetY-startY;

            ValueAnimator animator = ValueAnimator.ofFloat(0f,1f);

            animator.setDuration(650);

            animator.setInterpolator(
                new DecelerateInterpolator()
            );

            animator.addUpdateListener(animation -> {

                float p = (float)animation.getAnimatedValue();

                entry.y = startY+distance*p;
                entry.progress = p;

                paper.invalidate();
            });

            animator.addListener(
                new AnimatorListenerAdapter() {

                    @Override
                    public void onAnimationEnd(Animator animation) {

                        entry.phase = 3;
                        entry.saved = true;

                        paper.invalidate();
                    }
                }
            );

            entry.animator = animator;
            animator.start();
        }

        private float getNextFreeRowY(NotebookEntry current) {

            int index = entries.indexOf(current);

            if(index<0) index = entries.size();

            return dp(55)+index*dp(42);
        }

        private double evaluateInkExpression(String expression) {
            return new InkMathParser(expression).parse();
        }

        class InkMathParser {

            private String s;
            private int pos = -1;
            private int ch;

            InkMathParser(String value) {
                s = value;
            }

            void nextChar() {

                ch = (++pos<s.length())
                    ?s.charAt(pos):-1;
            }

            boolean eat(int character) {

                while(ch==' ') nextChar();

                if(ch==character) {

                    nextChar();
                    return true;
                }

                return false;
            }

            double parse() {

                nextChar();

                double value = parseExpression();

                if(pos<s.length()) {
                    throw new RuntimeException("Invalid expression");
                }

                return value;
            }

            double parseExpression() {

                double value = parseTerm();

                while(true) {

                    if(eat('+')) {
                        value += parseTerm();

                    } else if(eat('-')) {
                        value -= parseTerm();

                    } else {
                        return value;
                    }
                }
            }

            double parseTerm() {

                double value = parseFactor();

                while(true) {

                    if(eat('*')) {
                        value *= parseFactor();

                    } else if(eat('/')) {
                        value /= parseFactor();

                    } else if(eat('%')) {
                        value %= parseFactor();

                    } else {
                        return value;
                    }
                }
            }

            double parseFactor() {

                if(eat('+')) return parseFactor();
                if(eat('-')) return -parseFactor();

                double value;

                int start = pos;

                if(eat('(')) {

                    value = parseExpression();

                    if(!eat(')')) {
                        throw new RuntimeException("Missing )");
                    }

                } else if(
                    (ch>='0'&&ch<='9')||ch=='.'
                ) {

                    while(
                        (ch>='0'&&ch<='9')||ch=='.'
                    ) {
                        nextChar();
                    }

                    value = Double.parseDouble(
                        s.substring(start,pos)
                    );

                } else {

                    throw new RuntimeException("Invalid number");
                }

                return value;
            }
        }

        // =================================================
        // صفحه رسم و دست‌نویس
        // =================================================

        class PaperView extends View {

            private ArrayList<ArrayList<Ink.Point>> strokePoints =
                new ArrayList<>();

            private float downX;
            private float downY;

            private boolean moved = false;

            private Paint rowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private Paint entryPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private Paint answerEntryPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

            public PaperView(Context context) {
                super(context);
                initializePaper();
            }

            public PaperView() {
                super(MainActivity.this);
                initializePaper();
            }

            private void initializePaper() {

                setBackgroundColor(PAPER);

                rowPaint.setColor(Color.rgb(239,233,224));
                rowPaint.setStrokeWidth(dp(1));

                entryPaint.setColor(INK);
                entryPaint.setTextSize(sp(21));
                entryPaint.setTypeface(Typeface.DEFAULT);

                answerEntryPaint.setColor(ORANGE);
                answerEntryPaint.setTextSize(sp(21));
                answerEntryPaint.setTypeface(Typeface.DEFAULT_BOLD);

                setLayerType(View.LAYER_TYPE_SOFTWARE,null);
            }

            @Override
            protected void onDraw(Canvas canvas) {

                super.onDraw(canvas);

                float lineSpace = dp(42);

                for(
                    float y=dp(25);
                    y<getHeight();
                    y+=lineSpace
                ) {

                    canvas.drawLine(
                        dp(12),
                        y,
                        getWidth()-dp(12),
                        y,
                        rowPaint
                    );
                }

                drawNotebookEntries(canvas);
                drawCurrentHandwriting(canvas);
            }

            private void drawNotebookEntries(Canvas canvas) {

                for(NotebookEntry entry:entries) {

                    if(entry.phase==0) {

                        drawEntryHandwriting(
                            canvas,entry,1f
                        );

                        drawAnswer(
                            canvas,
                            entry.answer,
                            entry.answerX,
                            entry.y,
                            1f
                        );

                    } else if(entry.phase==1) {

                        float p = entry.progress;

                        drawEntryHandwriting(
                            canvas,entry,1f-p
                        );

                        drawTypedExpression(
                            canvas,entry,p
                        );

                    } else {

                        drawTypedExpression(
                            canvas,entry,1f
                        );
                    }
                }
            }

            private void drawEntryHandwriting(
                Canvas canvas,
                NotebookEntry entry,
                float alpha
            ) {

                if(alpha<=0f) return;

                Paint p = new Paint(inkPaint);
                p.setAlpha((int)(255*alpha));

                for(Path path:entry.handwriting) {
                    canvas.drawPath(path,p);
                }
            }

            private void drawAnswer(
                Canvas canvas,
                String answer,
                float x,
                float y,
                float alpha
            ) {

                Paint p = new Paint(answerPaint);
                p.setAlpha((int)(255*alpha));

                canvas.drawText(
                    "= "+answer,
                    x,
                    y,
                    p
                );
            }

            private void drawTypedExpression(
                Canvas canvas,
                NotebookEntry entry,
                float alpha
            ) {

                Paint p = new Paint(entryPaint);
                p.setAlpha((int)(255*alpha));

                Paint a = new Paint(answerEntryPaint);
                a.setAlpha((int)(255*alpha));

                canvas.drawText(
                    entry.expression,
                    entry.x,
                    entry.y,
                    p
                );

                float expressionWidth =
                    p.measureText(entry.expression);

                canvas.drawText(
                    "= "+entry.answer,
                    entry.x+expressionWidth+dp(12),
                    entry.y,
                    a
                );
            }

            private void drawCurrentHandwriting(Canvas canvas) {

                for(int i=0;i<paths.size();i++) {

                    if(i<erased.size()&&erased.get(i)) {
                        continue;
                    }

                    canvas.drawPath(paths.get(i),inkPaint);
                }

                if(currentPath!=null) {
                    canvas.drawPath(currentPath,inkPaint);
                }
            }

            public Ink buildRecognitionInk() {

                Ink.Builder inkBuilder = Ink.builder();

                for(int i=0;i<strokePoints.size();i++) {

                    if(i<erased.size()&&erased.get(i)) {
                        continue;
                    }

                    ArrayList<Ink.Point> points = strokePoints.get(i);

                    if(points.size()<2) continue;

                    Ink.Stroke.Builder strokeBuilder =
                        Ink.Stroke.builder();

                    for(Ink.Point point:points) {
                        strokeBuilder.addPoint(point);
                    }

                    inkBuilder.addStroke(strokeBuilder.build());
                }

                return inkBuilder.build();
            }

            public RectF getHandwritingBounds() {

                RectF bounds = new RectF(
                    dp(20),
                    dp(45),
                    dp(120),
                    dp(65)
                );

                boolean found = false;

                for(int i=0;i<paths.size();i++) {

                    if(i<erased.size()&&erased.get(i)) {
                        continue;
                    }

                    RectF r = new RectF();

                    paths.get(i).computeBounds(r,true);

                    if(!found) {

                        bounds.set(r);
                        found = true;

                    } else {

                        bounds.union(r);
                    }
                }

                if(currentPath!=null) {

                    RectF r = new RectF();

                    currentPath.computeBounds(r,true);

                    if(!found) {

                        bounds.set(r);
                        found = true;

                    } else {

                        bounds.union(r);
                    }
                }

                return bounds;
            }

            @Override
            public boolean onTouchEvent(MotionEvent event) {

                float x = event.getX();
                float y = event.getY();

                switch(event.getAction()) {

                    case MotionEvent.ACTION_DOWN:

                        if(!modelReady) {
                            return true;
                        }

                        if(!eraserMode) {

                            for(NotebookEntry entry:entries) {

                                if(entry.phase==0) {
                                    startEntryTransformation(entry);
                                }
                            }
                        }

                        downX = x;
                        downY = y;

                        lastX = x;
                        lastY = y;

                        moved = false;

                        if(eraserMode) {

                            eraseAt(x,y);

                        } else {

                            currentPath = new Path();
                            currentPath.moveTo(x,y);

                            ArrayList<Ink.Point> newPoints =
                                new ArrayList<>();

                            newPoints.add(
                                Ink.Point.create(
                                    x,
                                    y,
                                    System.currentTimeMillis()
                                )
                            );

                            strokePoints.add(newPoints);
                        }

                        invalidate();
                        return true;

                    case MotionEvent.ACTION_MOVE:

                        if(!modelReady) return true;

                        if(eraserMode) {

                            for(
                                int i=0;
                                i<event.getHistorySize();
                                i++
                            ) {

                                eraseAt(
                                    event.getHistoricalX(i),
                                    event.getHistoricalY(i)
                                );
                            }

                            eraseAt(x,y);

                        } else if(currentPath!=null) {

                            float dx = Math.abs(x-downX);
                            float dy = Math.abs(y-downY);

                            if(dx>dp(2)||dy>dp(2)) {
                                moved = true;
                            }

                            currentPath.quadTo(
                                lastX,
                                lastY,
                                (x+lastX)/2f,
                                (y+lastY)/2f
                            );

                            if(!strokePoints.isEmpty()) {

                                strokePoints.get(
                                    strokePoints.size()-1
                                ).add(
                                    Ink.Point.create(
                                        x,
                                        y,
                                        System.currentTimeMillis()
                                    )
                                );
                            }

                            lastX = x;
                            lastY = y;
                        }

                        invalidate();
                        return true;

                    case MotionEvent.ACTION_UP:

                        if(!eraserMode&&currentPath!=null) {

                            currentPath.lineTo(x,y);

                            paths.add(currentPath);
                            erased.add(false);

                            if(!strokePoints.isEmpty()) {

                                strokePoints.get(
                                    strokePoints.size()-1
                                ).add(
                                    Ink.Point.create(
                                        x,
                                        y,
                                        System.currentTimeMillis()
                                    )
                                );
                            }

                            currentPath = null;

                            lastX = 0;
                            lastY = 0;

                            if(moved) {
                                scheduleRecognition();
                            }
                        }

                        invalidate();
                        return true;

                    case MotionEvent.ACTION_CANCEL:

                        currentPath = null;

                        if(!strokePoints.isEmpty()&&
                           strokePoints.size()>paths.size()) {

                            strokePoints.remove(
                                strokePoints.size()-1
                            );
                        }

                        lastX = 0;
                        lastY = 0;

                        invalidate();
                        return true;
                }

                return true;
            }

            private void eraseAt(float x,float y) {

                float radius = dp(22);

                for(int i=0;i<paths.size();i++) {

                    if(erased.get(i)) continue;

                    RectF bounds = new RectF();

                    paths.get(i).computeBounds(bounds,true);

                    bounds.inset(-radius,-radius);

                    if(bounds.contains(x,y)) {
                        erased.set(i,true);
                    }
                }

                invalidate();
            }

            public void clearPaper() {

                paths.clear();
                erased.clear();
                strokePoints.clear();

                currentPath = null;

                invalidate();
            }
        }

        // =================================================
        // پاک کردن و Undo / Redo
        // =================================================

        public void undo() {

            if(!paths.isEmpty()) {

                int index = paths.size()-1;

                removedPaths.add(paths.remove(index));

                if(index<strokePoints.size()) {

                    removedPoints.add(
                        strokePoints.remove(index)
                    );
                }

                if(index<erased.size()) {
                    erased.remove(index);
                }

                paper.invalidate();
                return;
            }

            if(!entries.isEmpty()) {

                NotebookEntry entry =
                    entries.get(entries.size()-1);

                if(entry.animator!=null) {
                    entry.animator.cancel();
                }

                if(entry.waitRunnable!=null) {
                    handler.removeCallbacks(entry.waitRunnable);
                }

                entries.remove(entry);
                redoEntries.add(entry);

                paper.invalidate();
            }
        }

        public void redo() {

            if(!removedPaths.isEmpty()) {

                Path path = removedPaths.remove(
                    removedPaths.size()-1
                );

                paths.add(path);
                erased.add(false);

                if(!removedPoints.isEmpty()) {

                    strokePoints.add(
                        removedPoints.remove(
                            removedPoints.size()-1
                        )
                    );
                }

                paper.invalidate();
                return;
            }

            if(!redoEntries.isEmpty()) {

                NotebookEntry entry =
                    redoEntries.remove(
                        redoEntries.size()-1
                    );

                entries.add(entry);

                paper.invalidate();
            }
        }

        public void clearAll() {

            for(NotebookEntry entry:entries) {

                if(entry.animator!=null) {
                    entry.animator.cancel();
                }

                if(entry.waitRunnable!=null) {
                    handler.removeCallbacks(entry.waitRunnable);
                }
            }

            entries.clear();
            redoEntries.clear();

            removedPaths.clear();
            removedPoints.clear();

            paper.clearPaper();

            recognitionGeneration++;

            if(recognizeRunnable!=null) {
                handler.removeCallbacks(recognizeRunnable);
            }

            recognizing = false;
        }

        public void close() {

            handler.removeCallbacksAndMessages(null);

            if(recognizer!=null) {

                recognizer.close();
                recognizer = null;
            }

            for(NotebookEntry entry:entries) {

                if(entry.animator!=null) {
                    entry.animator.cancel();
                }
            }
        }
    }

    // =====================================================
    // پایان فعالیت
    // =====================================================

    @Override
    protected void onDestroy() {

        if(ink!=null) {
            ink.close();
        }

        super.onDestroy();
    }
}
