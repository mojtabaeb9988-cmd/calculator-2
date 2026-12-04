package com.example.calc;
import android.app.*;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Build;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.view.WindowManager;
import android.util.Rational;
import android.util.Base64;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.view.animation.*;
import android.widget.*;
import android.animation.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.math.BigDecimal;
import com.google.mlkit.common.MlKitException;
import com.google.mlkit.common.model.DownloadConditions;
import com.google.mlkit.common.model.RemoteModelManager;
import com.google.mlkit.vision.digitalink.recognition.*;
public class MainActivity extends Activity {
    int BG=Color.rgb(255,251,245);
    int BUTTON=Color.rgb(255,253,248);
    int DARK=Color.rgb(39,47,64);
    int ORANGE=Color.rgb(255,120,20);
    int DEEP=Color.rgb(195,65,5);
    int LIGHT=Color.rgb(255,125,15);
    boolean darkMode=false;
    boolean engineeringMode=false;
    Keypad keypadView;
    TextView engineeringToggle;
    void loadTheme(){
        darkMode=getSharedPreferences("calculator_settings",MODE_PRIVATE)
            .getBoolean("dark_mode",false);
        if(darkMode){
            BG=Color.rgb(20,23,30);
            BUTTON=Color.rgb(34,39,49);
            DARK=Color.rgb(238,241,247);
            ORANGE=Color.rgb(255,145,55);
            DEEP=Color.rgb(255,155,75);
            LIGHT=Color.rgb(255,180,95);
        }else{
            BG=Color.rgb(255,251,245);
            BUTTON=Color.rgb(255,253,248);
            DARK=Color.rgb(39,47,64);
            ORANGE=Color.rgb(255,120,20);
            DEEP=Color.rgb(195,65,5);
            LIGHT=Color.rgb(255,125,15);
        }
    }
    String input="0",expression="",op="";
    double first=0;
    boolean newInput=false;
    boolean finished=false;
    boolean ai=false;
    TextView display;
    ScrollView scroll;
    ArrayList<String> history=new ArrayList<>();
    FrameLayout pages;
    LinearLayout mainRoot;
    View calculator;
    InkPage ink;
    SwitchBar bar;
    LinearLayout.LayoutParams originalPagesLp;
    LinearLayout.LayoutParams originalBarLp;
    LinearLayout floatingContent;
    WindowManager windowManager;
    View floatingView;
    WindowManager.LayoutParams floatingParams;
    boolean floatingShown=false;
    boolean waitingOverlayPermission=false;
    boolean restoreRequested=false;
    boolean pendingThemeRecreate=false;
    int dp(float v){
        return (int)(v*getResources().getDisplayMetrics().density+.5f);
    }
    public void onCreate(Bundle b){
        super.onCreate(b);
        loadTheme();
        ai=getSharedPreferences("calculator_settings",MODE_PRIVATE).getBoolean("last_ai_page",false);
        applySystemBarTheme();
        LinearLayout root=new LinearLayout(this);
        mainRoot=root;
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(8),dp(8),dp(8),0);
        pages=new FrameLayout(this);
        calculator=makeCalculator();
        ink=new InkPage();
        pages.addView(calculator);
        pages.addView(ink);
        ink.setVisibility(ai?View.VISIBLE:View.GONE);
        calculator.setVisibility(ai?View.GONE:View.VISIBLE);
        originalPagesLp=new LinearLayout.LayoutParams(-1,0,1);
        root.addView(pages,originalPagesLp);
        bar=new SwitchBar();
        bar.pos=ai?1f:0f;
        originalBarLp=new LinearLayout.LayoutParams(-1,dp(76));
        originalBarLp.setMargins(dp(18),dp(4),dp(18),dp(10));
        root.addView(bar,originalBarLp);
        if(b==null){
            showPremiumIntro(root);
        }else{
            setContentView(root);
            applySystemBarTheme();
        }
    }
    void applySystemBarTheme(){
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        if(Build.VERSION.SDK_INT>=23){
            View decor=getWindow().getDecorView();
            int flags=decor.getSystemUiVisibility();
            if(darkMode) flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            else flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if(Build.VERSION.SDK_INT>=26){
                if(darkMode) flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                else flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            decor.setSystemUiVisibility(flags);
        }
    }
    LinearLayout makeBrandWord(String word,boolean orangeFirst){
        LinearLayout line=new LinearLayout(this);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER);
        Typeface face=Typeface.create("sans-serif-black",Typeface.NORMAL);
        for(int i=0;i<word.length();i++){
            TextView letter=new TextView(this);
            letter.setText(String.valueOf(word.charAt(i)));
            letter.setTextColor(orangeFirst && i==0 ? Color.rgb(255,145,0) : Color.rgb(12,16,20));
            letter.setTextSize(43);
            letter.setTypeface(face);
            letter.setIncludeFontPadding(false);
            letter.setGravity(Gravity.CENTER);
            line.addView(letter,new LinearLayout.LayoutParams(-2,-2));
            letter.setCameraDistance(dp(1200));
            final long delay=i*55L;
            letter.setRotationY(-85f);
            letter.setAlpha(0f);
            letter.postDelayed(()->letter.animate().alpha(1f).rotationY(0f)
                .setDuration(620).setInterpolator(new DecelerateInterpolator(1.6f)).start(),delay+120);
        }
        return line;
    }
    void showPremiumIntro(View appRoot){
        getWindow().setStatusBarColor(Color.WHITE);
        getWindow().setNavigationBarColor(Color.WHITE);
        if(Build.VERSION.SDK_INT>=23){
            View decor=getWindow().getDecorView();
            int flags=decor.getSystemUiVisibility() | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if(Build.VERSION.SDK_INT>=26)flags|=View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            decor.setSystemUiVisibility(flags);
        }
        FrameLayout splash=new FrameLayout(this);
        splash.setBackgroundColor(Color.WHITE);
        LinearLayout logo=new LinearLayout(this);
        logo.setOrientation(LinearLayout.VERTICAL);
        logo.setGravity(Gravity.CENTER);
        logo.addView(makeBrandWord("Premium",false));
        LinearLayout second=makeBrandWord("Calculator",true);
        LinearLayout.LayoutParams secondLp=new LinearLayout.LayoutParams(-2,-2);
        secondLp.topMargin=-dp(3);
        logo.addView(second,secondLp);
        FrameLayout.LayoutParams logoLp=new FrameLayout.LayoutParams(-2,-2,Gravity.CENTER);
        splash.addView(logo,logoLp);
        logo.setScaleX(.94f);
        logo.setScaleY(.94f);
        logo.animate().scaleX(1f).scaleY(1f).setStartDelay(100)
            .setDuration(850).setInterpolator(new DecelerateInterpolator()).start();
        setContentView(splash);
        new Handler(Looper.getMainLooper()).postDelayed(()->{
            setContentView(appRoot);
            applySystemBarTheme();
            animateAppEntrance();
        },3000);
    }
    void animateAppEntrance(){
        if(pages!=null){
            for(int i=0;i<pages.getChildCount();i++){
                View child=pages.getChildAt(i);
                if(child.getVisibility()!=View.VISIBLE)continue;
                child.setAlpha(0f);
                child.setScaleX(.72f);
                child.setScaleY(.72f);
                child.setTranslationY(dp(18));
                child.animate().alpha(1f).scaleX(1f).scaleY(1f)
                    .translationY(0f).setStartDelay(i*90L).setDuration(680)
                    .setInterpolator(new DecelerateInterpolator(1.7f)).start();
            }
        }
        if(bar!=null){
            bar.setAlpha(0f);
            bar.setScaleX(.72f);
            bar.setScaleY(.72f);
            bar.setTranslationY(dp(22));
            bar.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f)
                .setStartDelay(140).setDuration(700)
                .setInterpolator(new DecelerateInterpolator(1.7f)).start();
        }
    }
    View makeCalculator(){
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        LinearLayout upper=new LinearLayout(this);
        upper.setOrientation(LinearLayout.VERTICAL);
        LinearLayout toolbar=new LinearLayout(this);
        IconView h=new IconView(false);
        IconView s=new IconView(true);
        h.setOnClickListener(v->showHistory());
        s.setOnClickListener(v->showSettings());
        toolbar.addView(h,new LinearLayout.LayoutParams(dp(52),dp(48)));
        toolbar.addView(
            new Space(this),
            new LinearLayout.LayoutParams(0,1,1)
        );
        MinimizeView minimize=new MinimizeView();
        minimize.setOnClickListener(v->minimizeCalculator());
        minimize.setContentDescription("کوچک کردن ماشین حساب");
        toolbar.addView(minimize,
            new LinearLayout.LayoutParams(dp(52),dp(48)));
        toolbar.addView(
            new Space(this),
            new LinearLayout.LayoutParams(0,1,1)
        );
        toolbar.addView(s,new LinearLayout.LayoutParams(dp(52),dp(48)));
        upper.addView(toolbar);
        scroll=new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setFillViewport(true);
        scroll.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        display=new TextView(this);
        display.setText("0");
        display.setTextColor(DARK);
        display.setTextSize(42);
        display.setSingleLine(false);
        display.setMaxLines(30);
        display.setHorizontallyScrolling(false);
        display.setGravity(Gravity.RIGHT|Gravity.BOTTOM);
        display.setTextDirection(View.TEXT_DIRECTION_LTR);
        display.setTypeface(Typeface.create("sans-serif-medium",0));
        display.setPadding(dp(5),dp(8),dp(8),dp(12));
        scroll.addView(
            display,
            new ScrollView.LayoutParams(-1,-2)
        );
        upper.addView(
            scroll,
            new LinearLayout.LayoutParams(-1,0,1)
        );
        box.addView(upper,new LinearLayout.LayoutParams(-1,0,34));
        LinearLayout modeRow=new LinearLayout(this);
        modeRow.setOrientation(LinearLayout.HORIZONTAL);
        modeRow.setGravity(Gravity.CENTER_VERTICAL);
        modeRow.setPadding(dp(18),0,0,0);
        engineeringToggle=new TextView(this);
        engineeringToggle.setText("ƒx");
        engineeringToggle.setTextColor(DEEP);
        engineeringToggle.setTextSize(17);
        engineeringToggle.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
        engineeringToggle.setGravity(Gravity.CENTER);
        engineeringToggle.setBackgroundColor(Color.TRANSPARENT);
        engineeringToggle.setContentDescription("تبدیل به حالت Scientific");
        engineeringToggle.setOnClickListener(v->toggleEngineeringMode());
        modeRow.addView(engineeringToggle,
            new LinearLayout.LayoutParams(dp(30),dp(28)));
        TextView modeLabel=new TextView(this);
        modeLabel.setText("Scientific");
        modeLabel.setTextColor(DEEP);
        modeLabel.setTextSize(11);
        modeLabel.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
        modeLabel.setGravity(Gravity.CENTER_VERTICAL);
        modeLabel.setPadding(dp(3),0,0,0);
        modeRow.addView(modeLabel,
            new LinearLayout.LayoutParams(-2,dp(28)));
        box.addView(modeRow,new LinearLayout.LayoutParams(-1,dp(30)));
        keypadView=new Keypad();
        Keypad keypad=keypadView;
        keypad.setTranslationY(dp(6));
        box.addView(keypad,new LinearLayout.LayoutParams(-1,0,57));
        Signature signature=new Signature();
        signature.setTranslationY(dp(6));
        box.addView(signature,new LinearLayout.LayoutParams(-1,0,5));
        box.addView(new Space(this),new LinearLayout.LayoutParams(-1,0,4));
        return box;
    }
    void toggleEngineeringMode(){
        if(keypadView==null)return;
        if(keypadView.getAnimation()!=null)
            keypadView.clearAnimation();
        keypadView.animate().cancel();
        keypadView.setCameraDistance(dp(4200));
        keypadView.animate()
            .rotationY(86f)
            .alpha(.35f)
            .setDuration(175)
            .setInterpolator(new AccelerateInterpolator())
            .withEndAction(()->{
                engineeringMode=!engineeringMode;
                keys=engineeringMode?engineeringKeys:standardKeys;
                engineeringToggle.setText(engineeringMode?"ƒ":"ƒx");
                engineeringToggle.setContentDescription(
                    engineeringMode?"بازگشت به حالت Standard":"تبدیل به حالت Scientific"
                );
                View parent= (View) engineeringToggle.getParent();
                if(parent instanceof LinearLayout){
                    LinearLayout row=(LinearLayout)parent;
                    if(row.getChildCount()>1 && row.getChildAt(1) instanceof TextView){
                        ((TextView)row.getChildAt(1)).setText(
                            engineeringMode?"Standard":"Scientific"
                        );
                    }
                }
                keypadView.invalidate();
                keypadView.setRotationY(-86f);
                keypadView.setAlpha(.35f);
                keypadView.animate()
                    .rotationY(0f)
                    .alpha(1f)
                    .setDuration(245)
                    .setInterpolator(new DecelerateInterpolator(1.5f))
                    .start();
            })
            .start();
    }
    void minimizeCalculator(){
        if(Build.VERSION.SDK_INT>=23 && !Settings.canDrawOverlays(this)){
            waitingOverlayPermission=true;
            Intent i=new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:"+getPackageName()));
            startActivity(i);
            return;
        }
        showFloatingCalculator();
    }
    @Override
    public void onBackPressed(){
        if(floatingShown){
            restoreFullScreen();
            return;
        }
        super.onBackPressed();
    }
    @Override
    public boolean dispatchKeyEvent(KeyEvent event){
        if(floatingShown && event.getKeyCode()==KeyEvent.KEYCODE_BACK){
            if(event.getAction()==KeyEvent.ACTION_UP)
                restoreFullScreen();
            return true;
        }
        return super.dispatchKeyEvent(event);
    }
    @Override
    protected void onNewIntent(Intent intent){
        super.onNewIntent(intent);
        setIntent(intent);
        if(floatingShown)
            restoreRequested=true;
    }
    @Override
    protected void onResume(){
        super.onResume();
        if(restoreRequested){
            restoreRequested=false;
            closeFloatingCalculator();
            if(pendingThemeRecreate){
                pendingThemeRecreate=false;
                recreate();
                return;
            }
        }
        if(waitingOverlayPermission){
            waitingOverlayPermission=false;
            if(Build.VERSION.SDK_INT<23 || Settings.canDrawOverlays(this))
                showFloatingCalculator();
        }
    }
    void showFloatingCalculator(){
        if(floatingShown || pages==null || bar==null || mainRoot==null)return;
        if(Build.VERSION.SDK_INT>=23 && !Settings.canDrawOverlays(this))return;
        windowManager=(WindowManager)getSystemService(WINDOW_SERVICE);
        if(windowManager==null)return;
        ViewGroup pagesParent=(ViewGroup)pages.getParent();
        ViewGroup barParent=(ViewGroup)bar.getParent();
        if(pagesParent!=null)pagesParent.removeView(pages);
        if(barParent!=null)barParent.removeView(bar);
        LinearLayout shell=new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);
        shell.setBackground(makeRound(BG,dp(20)));
        shell.setClipToOutline(true);
        shell.setElevation(dp(14));
        shell.setPadding(dp(5),dp(5),dp(5),dp(3));
        LinearLayout head=new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(dp(8),0,dp(8),0);
        head.setBackground(makeRound(darkMode?Color.rgb(43,49,61):Color.rgb(242,231,214),dp(16)));
        TextView caption=new TextView(this);
        caption.setText("ماشین حساب");
        caption.setTextColor(DARK);
        caption.setTextSize(14);
        caption.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        caption.setGravity(Gravity.CENTER);
        head.addView(caption,new LinearLayout.LayoutParams(0,dp(42),1));
        RestoreWindowIcon restore=new RestoreWindowIcon();
        restore.setContentDescription("بازگشت به حالت تمام صفحه");
        LinearLayout.LayoutParams restoreLp=new LinearLayout.LayoutParams(dp(38),dp(42));
        restoreLp.setMargins(0,0,dp(10),0);
        head.addView(restore,restoreLp);
        TextView close=new TextView(this);
        close.setText("×");
        close.setTextSize(27);
        close.setTextColor(DEEP);
        close.setGravity(Gravity.CENTER);
        close.setContentDescription("بستن کامل ماشین حساب شناور");
        head.addView(close,new LinearLayout.LayoutParams(dp(38),dp(42)));
        shell.addView(head,new LinearLayout.LayoutParams(-1,dp(42)));
        floatingContent=new LinearLayout(this);
        floatingContent.setOrientation(LinearLayout.VERTICAL);
        floatingContent.addView(pages,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout.LayoutParams floatingBarLp=new LinearLayout.LayoutParams(-1,dp(58));
        floatingBarLp.setMargins(dp(8),dp(1),dp(40),dp(4));
        floatingContent.addView(bar,floatingBarLp);
        shell.addView(floatingContent,new LinearLayout.LayoutParams(-1,0,1));
        restore.setOnClickListener(v->restoreFullScreen());
        close.setOnClickListener(v->closeFloatingAndExit());
        caption.setOnTouchListener(new View.OnTouchListener(){
            float sx,sy; int ox,oy;
            public boolean onTouch(View v,MotionEvent e){
                if(e.getAction()==MotionEvent.ACTION_DOWN){
                    sx=e.getRawX(); sy=e.getRawY();
                    ox=floatingParams.x; oy=floatingParams.y;
                    return true;
                }
                if(e.getAction()==MotionEvent.ACTION_MOVE){
                    floatingParams.x=ox+(int)(e.getRawX()-sx);
                    floatingParams.y=oy+(int)(e.getRawY()-sy);
                    try{windowManager.updateViewLayout(floatingView,floatingParams);}catch(Exception ignored){}
                    return true;
                }
                return e.getAction()==MotionEvent.ACTION_UP;
            }
        });
        int type=Build.VERSION.SDK_INT>=26?
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:
            WindowManager.LayoutParams.TYPE_PHONE;
        int screenW=getResources().getDisplayMetrics().widthPixels;
        int screenH=getResources().getDisplayMetrics().heightPixels;
        int width=Math.max(dp(250),(int)(screenW*.74f));
        int height=Math.max(dp(420),(int)(screenH*.54f));
        height=Math.min(height,screenH-dp(70));
        floatingParams=new WindowManager.LayoutParams(width,height,type,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN |
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL |
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);
        floatingParams.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;
        floatingParams.x=0;
        floatingParams.y=Math.max(dp(35),(screenH-height)/2);
        FrameLayout floatingFrame=new FrameLayout(this){
            @Override
            public boolean dispatchKeyEvent(KeyEvent event){
                if(floatingShown && event.getKeyCode()==KeyEvent.KEYCODE_BACK){
                    if(event.getAction()==KeyEvent.ACTION_UP)
                        restoreFullScreen();
                    return true;
                }
                return super.dispatchKeyEvent(event);
            }
        };
        floatingFrame.setFocusableInTouchMode(true);
        floatingFrame.setBackgroundColor(Color.TRANSPARENT);
        floatingFrame.addView(shell,new FrameLayout.LayoutParams(-1,-1));
        ResizeHandle resizeHandle=new ResizeHandle();
        FrameLayout.LayoutParams resizeLp=new FrameLayout.LayoutParams(dp(38),dp(38),Gravity.RIGHT|Gravity.BOTTOM);
        floatingFrame.addView(resizeHandle,resizeLp);
        resizeHandle.setOnTouchListener(new View.OnTouchListener(){
            float startX,startY;
            int startW,startH;
            public boolean onTouch(View v,MotionEvent e){
                if(e.getAction()==MotionEvent.ACTION_DOWN){
                    startX=e.getRawX(); startY=e.getRawY();
                    startW=floatingParams.width; startH=floatingParams.height;
                    return true;
                }
                if(e.getAction()==MotionEvent.ACTION_MOVE){
                    int maxW=getResources().getDisplayMetrics().widthPixels-dp(20);
                    int maxH=getResources().getDisplayMetrics().heightPixels-dp(70);
                    floatingParams.width=Math.max(dp(230),Math.min(maxW,
                        startW+(int)(e.getRawX()-startX)));
                    floatingParams.height=Math.max(dp(350),Math.min(maxH,
                        startH+(int)(e.getRawY()-startY)));
                    try{
                        windowManager.updateViewLayout(floatingView,floatingParams);
                        floatingView.requestLayout();
                    }catch(Exception ignored){}
                    return true;
                }
                return e.getAction()==MotionEvent.ACTION_UP || e.getAction()==MotionEvent.ACTION_CANCEL;
            }
        });
        floatingView=floatingFrame;
        floatingFrame.requestFocus();
        try{
            windowManager.addView(floatingView,floatingParams);
            floatingShown=true;
            new Handler(Looper.getMainLooper()).postDelayed(()->{
                if(floatingShown && !restoreRequested)
                    moveTaskToBack(true);
            },250);
        }catch(Exception ex){
            restoreViewsToMainRoot();
            floatingView=null;
            floatingContent=null;
        }
    }
    void restoreViewsToMainRoot(){
        if(pages!=null && pages.getParent() instanceof ViewGroup)
            ((ViewGroup)pages.getParent()).removeView(pages);
        if(bar!=null && bar.getParent() instanceof ViewGroup)
            ((ViewGroup)bar.getParent()).removeView(bar);
        if(mainRoot!=null){
            if(pages!=null && pages.getParent()==null)
                mainRoot.addView(pages,originalPagesLp!=null?new LinearLayout.LayoutParams(originalPagesLp):new LinearLayout.LayoutParams(-1,0,1));
            if(bar!=null && bar.getParent()==null)
                mainRoot.addView(bar,originalBarLp!=null?new LinearLayout.LayoutParams(originalBarLp):new LinearLayout.LayoutParams(-1,dp(76)));
        }
        if(floatingContent!=null && floatingContent.getParent() instanceof ViewGroup)
            ((ViewGroup)floatingContent.getParent()).removeView(floatingContent);
        floatingContent=null;
    }
    void closeFloatingCalculator(){
        if(floatingShown && windowManager!=null && floatingView!=null){
            try{windowManager.removeViewImmediate(floatingView);}catch(Exception ignored){}
        }
        floatingShown=false;
        floatingView=null;
        restoreViewsToMainRoot();
    }
    void closeFloatingAndExit(){
        if(!floatingShown)return;
        closeFloatingCalculator();
        if(Build.VERSION.SDK_INT>=21)finishAndRemoveTask();
        else finish();
    }
    void restoreFullScreen(){
        if(!floatingShown)return;
        restoreRequested=true;
        try{
            Intent intent=new Intent(getApplicationContext(),MainActivity.class);
            intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TOP |
                Intent.FLAG_ACTIVITY_SINGLE_TOP |
                Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            );
            startActivity(intent);
        }catch(Exception ex){
            restoreRequested=false;
        }
    }
    GradientDrawable makeRound(int color,int radius){
        GradientDrawable d=new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }
    class MinimizeView extends View{
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        MinimizeView(){
            super(MainActivity.this);
        }
        protected void onDraw(Canvas c){
            float x=getWidth()/2f;
            float y=getHeight()/2f;
            float w=dp(19),h=dp(15);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp(1.8f));
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
            p.setColor(DARK);
            c.drawRoundRect(
                new RectF(x-w/2,y-h/2,x+w/2,y+h/2),
                dp(3),dp(3),p
            );
            c.drawLine(x+dp(1),y-dp(1),x+dp(7),y-dp(7),p);
            c.drawLine(x+dp(3),y-dp(7),x+dp(7),y-dp(7),p);
            c.drawLine(x+dp(7),y-dp(7),x+dp(7),y-dp(3),p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(ORANGE);
            c.drawCircle(x+dp(10),y+dp(9),dp(2),p);
        }
    }
    class Signature extends View{
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        Signature(){
            super(MainActivity.this);
        }
        protected void onDraw(Canvas c){
            p.setTypeface(Typeface.create("sans-serif-medium",1));
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(dp(18));
            p.setShader(new LinearGradient(
                0,0,getWidth(),getHeight(),
                DEEP,Color.rgb(255,190,45),
                Shader.TileMode.CLAMP
            ));
            Paint.FontMetrics f=p.getFontMetrics();
            c.drawText(
                "MOJTABA",
                getWidth()/2f,
                getHeight()/2f-(f.ascent+f.descent)/2,
                p
            );
        }
    }
    class IconView extends View{
        boolean gear;
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        IconView(boolean g){
            super(MainActivity.this);
            gear=g;
        }
        protected void onDraw(Canvas c){
            float x=getWidth()/2f;
            float y=getHeight()/2f;
            float r=dp(13);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp(2));
            p.setColor(DARK);
            if(gear){
                Path a=new Path();
                for(int i=0;i<48;i++){
                    double t=Math.PI*2*i/48;
                    float rr=i%6<3?r:r-dp(3);
                    float xx=x+(float)Math.cos(t)*rr;
                    float yy=y+(float)Math.sin(t)*rr;
                    if(i==0)a.moveTo(xx,yy);
                    else a.lineTo(xx,yy);
                }
                a.close();
                c.drawPath(a,p);
                c.drawCircle(x,y,dp(4),p);
            }else{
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
    String[][] standardKeys={
        {"AC","⌫","%","÷"},
        {"7","8","9","×"},
        {"4","5","6","−"},
        {"1","2","3","+"},
        {"0",".","="}
    };
    String[][] engineeringKeys={
        {"sin","cos","tan","√"},
        {"ln","log","x²","π"},
        {"AC","⌫","%","÷"},
        {"7","8","9","×"},
        {"4","5","6","−"},
        {"1","2","3","+"},
        {"0",".","="}
    };
    String[][] keys=standardKeys;
    class Keypad extends View{
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint glowPaint=new Paint(Paint.ANTI_ALIAS_FLAG);
        java.util.HashMap<String,Bitmap> photoGlassCache=new java.util.HashMap<>();
        Bitmap photoGlassAtlasCache;
        Paint photoGlassPaint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG|Paint.DITHER_FLAG);
        String down="";
        float touchX=0f, touchY=0f;
        String activeKey="";
        boolean touching=false;
        Keypad(){
            super(MainActivity.this);
            setLayerType(LAYER_TYPE_SOFTWARE,null);
        }
        void beginTouchGlow(String key,float x,float y){
            down=key;
            activeKey=key;
            touchX=x;
            touchY=y;
            touching=true;
            invalidate();
        }
        void moveTouchGlow(float x,float y){
            if(!touching)
                return;
            touchX=x;
            touchY=y;
            activeKey=down;
            invalidate();
        }
        void endTouchGlow(){
            touching=false;
            down="";
            activeKey="";
            invalidate();
        }
        String nearestKey(float x,float y){
            String exact=hit(x,y);
            if(!exact.isEmpty())
                return exact;
            float best=Float.MAX_VALUE;
            String nearest="";
            for(int r=0;r<keys.length;r++){
                for(int j=0;j<keys[r].length;j++){
                    RectF a=rect(r,j);
                    float cx=Math.max(a.left,Math.min(x,a.right));
                    float cy=Math.max(a.top,Math.min(y,a.bottom));
                    float dx=x-cx;
                    float dy=y-cy;
                    float distance=dx*dx+dy*dy;
                    if(distance<best){
                        best=distance;
                        nearest=keys[r][j];
                    }
                }
            }
            if(x<dp(5)||x>getWidth()-dp(5)||
               y<dp(2)||y>getHeight()-dp(2))
                return "";
            return nearest;
        }
        void drawTouchGlow(Canvas c,RectF keyRect,String key){
            if(!touching||down.isEmpty()||!down.equals(key))return;
            boolean equals=key.equals("=");
            int center=equals?Color.argb(112,255,255,255):Color.argb(118,255,145,65);
            int middle=equals?Color.argb(58,255,255,255):Color.argb(58,255,160,85);
            int edge=Color.argb(0,255,145,65);
            float radius=Math.max(keyRect.width(),keyRect.height())*1.08f;
            float gx=Math.max(keyRect.left,Math.min(touchX,keyRect.right));
            float gy=Math.max(keyRect.top,Math.min(touchY,keyRect.bottom));
            c.save();
            Path clip=new Path();
            clip.addRoundRect(keyRect,keyRect.height()/2f,keyRect.height()/2f,Path.Direction.CW);
            c.clipPath(clip);
            glowPaint.reset();
            glowPaint.setAntiAlias(true);
            glowPaint.setDither(true);
            glowPaint.setShader(new RadialGradient(gx,gy,radius,
                new int[]{center,middle,edge},new float[]{0f,.52f,1f},Shader.TileMode.CLAMP));
            c.drawCircle(gx,gy,radius,glowPaint);
            glowPaint.setShader(null);
            c.restore();
        }
        void drawFingerGlow(Canvas c,RectF board){
            if(!touching||down.isEmpty())
                return;
            boolean equals=down.equals("=");
            int center=equals
                ? Color.argb(72,255,255,255)
                : Color.argb(72,255,132,45);
            int mid=equals
                ? Color.argb(29,255,255,255)
                : Color.argb(29,255,155,75);
            int edge=Color.argb(0,255,135,45);
            c.save();
            Path clip=new Path();
            clip.addRoundRect(board,dp(24),dp(24),Path.Direction.CW);
            c.clipPath(clip);
            glowPaint.reset();
            glowPaint.setAntiAlias(true);
            glowPaint.setDither(true);
            glowPaint.setShader(new RadialGradient(
                touchX,touchY,dp(106),
                new int[]{center,mid,edge},
                new float[]{0f,.48f,1f},Shader.TileMode.CLAMP));
            c.drawCircle(touchX,touchY,dp(106),glowPaint);
            glowPaint.setShader(null);
            c.restore();
        }
        float weight(String s){
            return s.equals("0")?1.55f:
                s.equals("=")?1.4f:1;
        }
        RectF rect(int r,int j){
            float total=0;
            for(String s:keys[r])
                total+=weight(s);
            float x=dp(12);
            for(int i=0;i<j;i++)
                x+=(getWidth()-dp(24))*weight(keys[r][i])/total;
            float w=(getWidth()-dp(24))*weight(keys[r][j])/total;
            float rh=(getHeight()-dp(24))/(float)keys.length;
            float d=Math.max(1,Math.min(w,rh)-dp(10));
            float cy=dp(6)+r*rh+rh/2;
            if(keys[r][j].equals("0")||keys[r][j].equals("="))
                return new RectF(
                    x+dp(5),cy-d/2,
                    x+w-dp(5),cy+d/2
                );
            return new RectF(
                x+w/2-d/2,cy-d/2,
                x+w/2+d/2,cy+d/2
            );
        }
        String hit(float x,float y){
            for(int r=0;r<keys.length;r++)
                for(int j=0;j<keys[r].length;j++)
                    if(rect(r,j).contains(x,y))
                        return keys[r][j];
            return "";
        }
        boolean oper(String s){
            return "+−×÷".contains(s);
        }
        Bitmap photoGlassAtlas(){
            if(photoGlassAtlasCache!=null && !photoGlassAtlasCache.isRecycled())return photoGlassAtlasCache;
            try(java.io.InputStream input=getAssets().open("photo_glass_atlas.webp")){
                photoGlassAtlasCache=BitmapFactory.decodeStream(input);
                return photoGlassAtlasCache;
            }catch(Exception ignored){
                return null;
            }
        }
        Bitmap photoGlassBitmap(String key){
            Bitmap cached=photoGlassCache.get(key);
            if(cached!=null && !cached.isRecycled())return cached;
            Bitmap atlas=photoGlassAtlas();
            if(atlas==null)return null;
            int index;
            switch(key){
                case "AC": index=0; break;
                case "⌫": index=1; break;
                case "%": index=2; break;
                case "÷": index=3; break;
                case "7": index=4; break;
                case "8": index=5; break;
                case "9": index=6; break;
                case "×": index=7; break;
                case "4": index=8; break;
                case "5": index=9; break;
                case "6": index=10; break;
                case "−": index=11; break;
                case "1": index=12; break;
                case "2": index=13; break;
                case "3": index=14; break;
                case "+": index=15; break;
                case "0": index=16; break;
                case ".": index=17; break;
                case "=": index=18; break;
                default: return null;
            }
            int[] widths={100,100,100,100,100,100,100,100,100,100,100,100,100,100,100,100,174,74,156};
            int[] heights={100,100,100,100,100,100,100,100,100,100,100,100,100,100,100,100,88,78,90};
            int col=index%4, row=index/4;
            int width=widths[index], height=heights[index];
            int left=col*174+(174-width)/2;
            int top=row*100+(100-height)/2;
            try{
                Bitmap crop=Bitmap.createBitmap(atlas,left,top,width,height);
                photoGlassCache.put(key,crop);
                return crop;
            }catch(Exception ignored){
                return null;
            }
        }
        boolean usePhotoGlass(){
            return true;
        }
        void drawPhotoGlassKey(Canvas c,RectF a,String key){
            Bitmap image=photoGlassBitmap(key);
            if(image!=null && !image.isRecycled()){
                photoGlassPaint.reset();
                photoGlassPaint.setAntiAlias(true);
                photoGlassPaint.setFilterBitmap(true);
                photoGlassPaint.setDither(true);
                c.drawBitmap(image,null,a,photoGlassPaint);
                return;
            }
            // Scientific-only keys are not present in the reference atlas.
            // Keep them functional and legible with the existing glass renderer.
            drawKeyGlass(c,a,key);
            drawPhotoGlassLabel(c,a,key);
        }
        void drawPhotoGlassLabel(Canvas c,RectF a,String s){
            p.reset();
            p.setAntiAlias(true);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTypeface(Typeface.create("sans-serif-medium",0));
            float size=a.height()*.40f;
            if(s.matches("[0-9]"))size=a.height()*.70f;
            if(s.equals("."))size=a.height()*.90f;
            if(s.equals("="))size=a.height()*.58f;
            if(s.equals("sin")||s.equals("cos")||s.equals("tan")||
               s.equals("ln")||s.equals("log")||s.equals("x²")||
               s.equals("π")||s.equals("√"))size=a.height()*.34f;
            if(oper(s))size=a.height()*.73f;
            p.setTextSize(size);
            if(s.equals("=")){
                p.setColor(Color.WHITE);
                p.setShadowLayer(dp(1.2f),0,dp(1),Color.argb(90,130,45,0));
            }else if(oper(s)){
                p.setShader(new LinearGradient(a.left,a.top,a.right,a.bottom,
                    DEEP,LIGHT,Shader.TileMode.CLAMP));
            }else{
                p.setColor(DARK);
            }
            Paint.FontMetrics f=p.getFontMetrics();
            c.drawText(s,a.centerX(),a.centerY()-(f.ascent+f.descent)/2,p);
            p.setShader(null);
            p.clearShadowLayer();
        }
        void drawKeyGlass(Canvas c,RectF a,String key){
            final float w=a.width(), h=a.height();
            final float radius=h*.5f;
            final boolean orange=key.equals("=");
            final float d=getResources().getDisplayMetrics().density;
            Path shape=new Path();
            shape.addRoundRect(a,radius,radius,Path.Direction.CW);
            p.reset();
            p.setAntiAlias(true);
            p.setColor(Color.WHITE);
            p.setShadowLayer(dp(8),dp(1),dp(4),Color.argb(76,74,78,105));
            c.drawRoundRect(new RectF(a.left+dp(1),a.top+dp(1),a.right-dp(1),a.bottom-dp(1)),radius,radius,p);
            p.clearShadowLayer();
            c.save();
            c.clipPath(shape);
            if(!orange){
                p.setStyle(Paint.Style.FILL);
                p.setShader(new LinearGradient(a.left,a.top,a.left,a.bottom,
                    new int[]{
                        Color.argb(248,255,255,255),
                        Color.argb(220,250,250,255),
                        Color.argb(184,239,240,249),
                        Color.argb(142,218,221,235)
                    },new float[]{0f,.34f,.72f,1f},Shader.TileMode.CLAMP));
                c.drawRoundRect(a,radius,radius,p);
            }else{
                p.setShader(new LinearGradient(a.left,a.top,a.left,a.bottom,
                    new int[]{
                        Color.argb(48,255,255,255),
                        Color.argb(12,255,255,255),
                        Color.argb(0,255,255,255),
                        Color.argb(36,120,35,0)
                    },new float[]{0f,.34f,.72f,1f},Shader.TileMode.CLAMP));
                c.drawRoundRect(a,radius,radius,p);
            }
            p.setShader(new RadialGradient(a.left+w*.48f,a.top+h*.30f,Math.max(w,h)*.76f,
                new int[]{Color.argb(0,35,42,65),Color.argb(0,35,42,65),
                    orange?Color.argb(0,75,20,0):Color.argb(24,83,91,125),
                    orange?Color.argb(74,110,35,0):Color.argb(74,94,101,137)},
                new float[]{0f,.52f,.79f,1f},Shader.TileMode.CLAMP));
            c.drawRoundRect(a,radius,radius,p);
            Path broad=new Path();
            broad.moveTo(a.left+dp(8),a.top+h*.25f);
            broad.cubicTo(a.left+w*.12f,a.top-dp(5),a.right-w*.12f,a.top-dp(5),a.right-dp(8),a.top+h*.25f);
            broad.cubicTo(a.right-w*.25f,a.top+h*.40f,a.left+w*.25f,a.top+h*.40f,a.left+dp(8),a.top+h*.25f);
            broad.close();
            p.setShader(new LinearGradient(a.left,a.top,a.left,a.top+h*.43f,
                new int[]{
                    Color.argb(orange?235:248,255,255,255),
                    Color.argb(orange?164:205,255,255,255),
                    Color.argb(orange?54:78,255,255,255),
                    Color.argb(0,255,255,255)
                },new float[]{0f,.30f,.72f,1f},Shader.TileMode.CLAMP));
            c.drawPath(broad,p);
            p.setShader(new RadialGradient(a.left+w*.22f,a.top+h*.16f,Math.max(dp(12),w*.27f),
                new int[]{Color.argb(orange?190:210,255,255,255),
                    Color.argb(orange?88:112,255,255,255),Color.argb(0,255,255,255)},
                new float[]{0f,.42f,1f},Shader.TileMode.CLAMP));
            c.drawOval(new RectF(a.left+dp(3),a.top+dp(2),a.left+w*.58f,a.top+h*.48f),p);
            Path glint=new Path();
            glint.moveTo(a.left+dp(13),a.top+h*.20f);
            glint.cubicTo(a.left+dp(8),a.top+h*.02f,a.left+w*.28f,a.top+dp(3),a.left+w*.48f,a.top+dp(4));
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
            p.setStrokeWidth(dp(2.1f));
            p.setShader(new LinearGradient(a.left,a.top,a.left+w*.55f,a.top+h*.12f,
                new int[]{Color.argb(190,255,255,255),Color.argb(248,255,255,255),Color.argb(40,255,255,255)},
                null,Shader.TileMode.CLAMP));
            c.drawPath(glint,p);
            p.setShader(null);
            p.setStrokeWidth(dp(1.25f));
            p.setColor(Color.argb(225,255,255,255));
            c.drawRoundRect(new RectF(a.left+dp(1.1f),a.top+dp(1.1f),a.right-dp(1.1f),a.bottom-dp(1.1f)),
                radius-dp(1.1f),radius-dp(1.1f),p);
            p.setStrokeWidth(dp(.8f));
            p.setColor(orange?Color.argb(62,120,40,0):Color.argb(48,111,119,153));
            c.drawRoundRect(new RectF(a.left+dp(3.0f),a.top+dp(3.0f),a.right-dp(3.0f),a.bottom-dp(3.0f)),
                Math.max(0,radius-dp(3)),Math.max(0,radius-dp(3)),p);
            Path lower=new Path();
            lower.moveTo(a.left+dp(15),a.bottom-dp(7));
            lower.cubicTo(a.left+w*.30f,a.bottom+dp(1),a.right-w*.30f,a.bottom+dp(1),a.right-dp(15),a.bottom-dp(7));
            p.setStrokeWidth(dp(1.3f));
            p.setShader(new LinearGradient(a.left,a.bottom,a.right,a.bottom,
                new int[]{Color.argb(0,255,255,255),Color.argb(150,255,255,255),Color.argb(0,255,255,255)},
                null,Shader.TileMode.CLAMP));
            c.drawPath(lower,p);
            c.restore();
            p.setShader(null);
            p.clearShadowLayer();
            p.setStyle(Paint.Style.FILL);
        }
        protected void onDraw(Canvas c){
            RectF board=new RectF(
                dp(5),dp(2),
                getWidth()-dp(5),
                getHeight()-dp(2)
            );
            p.reset();
            p.setAntiAlias(true);
            p.setDither(true);
            p.setColor(Color.rgb(247,247,253));
            p.setShadowLayer(dp(13),0,dp(5),Color.argb(52,91,91,128));
            c.drawRoundRect(board,dp(27),dp(27),p);
            p.clearShadowLayer();
            p.setShader(new LinearGradient(0,board.top,0,board.bottom,
                new int[]{Color.rgb(255,255,255),Color.rgb(247,247,253),Color.rgb(235,235,246)},
                new float[]{0f,.52f,1f},Shader.TileMode.CLAMP));
            c.drawRoundRect(board,dp(27),dp(27),p);
            p.setShader(null);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp(2.0f));
            p.setColor(Color.argb(238,255,255,255));
            c.drawRoundRect(new RectF(board.left+dp(1.5f),board.top+dp(1.5f),board.right-dp(1.5f),board.bottom-dp(1.5f)),
                dp(25.5f),dp(25.5f),p);
            p.setStrokeWidth(dp(1.0f));
            p.setColor(Color.argb(66,147,150,190));
            c.drawRoundRect(new RectF(board.left+dp(3.5f),board.top+dp(3.5f),board.right-dp(3.5f),board.bottom-dp(3.5f)),
                dp(23.5f),dp(23.5f),p);
            p.setStyle(Paint.Style.FILL);
            drawFingerGlow(c,board);
            for(int pass=0;pass<6;pass++){
                for(int r=0;r<keys.length;r++){
                    for(int j=0;j<keys[r].length;j++){
                        String s=keys[r][j];
                        RectF a=rect(r,j);
                        if(usePhotoGlass()){
                            if(pass==4)drawPhotoGlassKey(c,a,s);
                            else if(pass==5)drawTouchGlow(c,a,s);
                            continue;
                        }
                        p.reset();
                        p.setAntiAlias(true);
                        p.setStyle(Paint.Style.FILL);
                        if(pass==0){
                            p.setColor(BUTTON);
                            p.setShadowLayer(
                                dp(9),dp(1),dp(4),
                                Color.argb(88,91,91,128)
                            );
                        }else if(pass==1){
                            p.setColor(BUTTON);
                            p.setShadowLayer(
                                dp(5),-dp(1),-dp(1),Color.argb(170,255,255,255)
                            );
                        }else if(pass==2){
                            if(s.equals("="))
                                p.setShader(new LinearGradient(
                                    a.left,a.top,a.left,a.bottom,
                                    new int[]{Color.rgb(255,151,28),Color.rgb(255,105,0),Color.rgb(238,75,0)},
                                    new float[]{0f,.48f,1f},
                                    Shader.TileMode.CLAMP
                                ));
                            else
                                p.setColor(BUTTON);
                        }else if(pass==3){
                            p.setStyle(Paint.Style.STROKE);
                            p.setStrokeWidth(dp(1));
                            p.setColor(Color.argb(92,150,153,184));
                        }else if(pass==4){
                            drawKeyGlass(c,a,s);
                            continue;
                        }else{
                            drawTouchGlow(c,a,s);
                            p.setShader(null);
                            p.clearShadowLayer();
                            p.setTextAlign(Paint.Align.CENTER);
                            p.setTypeface(
                                Typeface.create("sans-serif-medium",0)
                            );
                            float size=a.height()*.40f;
                            if(s.matches("[0-9]"))
                                size=a.height()*.70f;
                            if(s.equals("."))
                                size=a.height()*.90f;
                            if(s.equals("="))
                                size=a.height()*.58f;
                            if(s.equals("sin")||s.equals("cos")||s.equals("tan")||
                               s.equals("ln")||s.equals("log")||s.equals("x²")||
                               s.equals("π")||s.equals("√"))
                                size=a.height()*.34f;
                            if(oper(s))
                                size=a.height()*.73f;
                            p.setTextSize(size);
                            if(s.equals("=")){
                                p.setColor(Color.WHITE);
                                p.setShadowLayer(dp(1.2f),0,dp(1),Color.argb(90,130,45,0));
                            }else if(oper(s))
                                p.setShader(new LinearGradient(
                                    a.left,a.top,a.right,a.bottom,
                                    DEEP,LIGHT,
                                    Shader.TileMode.CLAMP
                                ));
                            else
                                p.setColor(DARK);
                            Paint.FontMetrics f=p.getFontMetrics();
                            c.drawText(
                                s,a.centerX(),
                                a.centerY()-(f.ascent+f.descent)/2,
                                p
                            );
                            p.clearShadowLayer();
                            continue;
                        }
                        c.drawRoundRect(
                            a,a.height()/2,a.height()/2,p
                        );
                    }
                }
            }
        }
        public boolean onTouchEvent(MotionEvent e){
            int action=e.getActionMasked();
            float x=e.getX();
            float y=e.getY();
            if(action==MotionEvent.ACTION_DOWN){
                String key=hit(x,y);
                if(!key.isEmpty())
                    beginTouchGlow(key,x,y);
                return true;
            }
            if(action==MotionEvent.ACTION_MOVE){
                if(touching)
                    moveTouchGlow(x,y);
                return true;
            }
            if(action==MotionEvent.ACTION_UP){
                if(touching&&!down.isEmpty())
                    press(down);
                endTouchGlow();
                return true;
            }
            if(action==MotionEvent.ACTION_CANCEL){
                endTouchGlow();
                return true;
            }
            return true;
        }
    }
    void update(){
        String text=expression+input;
        if(text.isEmpty())
            text="0";
        display.setText(text);
        display.setTextSize(text.length()>24?30:42);
        scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));
    }
    double calc(double a,double b,String o){
        if(o.equals("+"))return a+b;
        if(o.equals("−"))return a-b;
        if(o.equals("×"))return a*b;
        if(o.equals("÷"))return b==0?Double.NaN:a/b;
        return b;
    }
    String fmt(double n){
        if(Double.isNaN(n)||Double.isInfinite(n))
            return "خطا";
        return BigDecimal.valueOf(n)
            .stripTrailingZeros()
            .toPlainString();
    }
    void press(String k){
        try{
            if(k.equals("AC")){
                input="0";
                expression="";
                op="";
                first=0;
                newInput=false;
                finished=false;
            }else if(k.equals("π")){
                input=fmt(Math.PI);
                expression="π = ";
                op="";
                first=0;
                newInput=true;
                finished=true;
            }else if(k.equals("sin")||k.equals("cos")||k.equals("tan")||
                     k.equals("√")||k.equals("ln")||k.equals("log")||
                     k.equals("x²")){
                if(input.equals("خطا"))return;
                double value=Double.parseDouble(input);
                double result=value;
                if(k.equals("sin")) result=Math.sin(Math.toRadians(value));
                else if(k.equals("cos")) result=Math.cos(Math.toRadians(value));
                else if(k.equals("tan")) result=Math.tan(Math.toRadians(value));
                else if(k.equals("√")) result=value<0?Double.NaN:Math.sqrt(value);
                else if(k.equals("ln")) result=value<=0?Double.NaN:Math.log(value);
                else if(k.equals("log")) result=value<=0?Double.NaN:Math.log10(value);
                else if(k.equals("x²")) result=value*value;
                if(Double.isNaN(result)||Double.isInfinite(result)){
                    input="خطا";
                    expression="";
                    op="";
                    first=0;
                    newInput=false;
                    finished=true;
                }else{
                    expression=k+"("+input+") = ";
                    input=fmt(result);
                    op="";
                    first=0;
                    newInput=true;
                    finished=true;
                }
            }else if(k.equals("⌫")){
                if(finished||input.equals("خطا")){
                    input="0";
                    expression="";
                    op="";
                    first=0;
                    newInput=false;
                    finished=false;
                }else if(newInput){
                    input=fmt(first);
                    expression="";
                    op="";
                    newInput=false;
                }else{
                    if(input.length()>1)
                        input=input.substring(0,input.length()-1);
                    else
                        input="0";
                }
            }else if(k.matches("[0-9]")||k.equals(".")){
                if(finished||input.equals("خطا")){
                    expression="";
                    op="";
                    input="0";
                    newInput=false;
                    finished=false;
                }
                if(newInput){
                    input=k.equals(".")?"0.":k;
                    newInput=false;
                }else if(input.equals("0")){
                    input=k.equals(".")?"0.":k;
                }else if(k.equals(".")&&!input.contains(".")){
                    input+=".";
                }else if(!k.equals(".")){
                    input+=k;
                }
            }else if(k.equals("%")){
                if(!input.isEmpty()&&!newInput){
                    input=fmt(Double.parseDouble(input)/100);
                }
            }else if(k.equals("=")){
                if(!op.isEmpty()&&!newInput&&!input.isEmpty()){
                    String full=expression+input;
                    input=fmt(
                        calc(first,Double.parseDouble(input),op)
                    );
                    history.add(full+" = "+input);
                    expression=full+" = ";
                    op="";
                    newInput=true;
                    finished=true;
                }
            }else{
                if(finished){
                    expression="";
                    op="";
                    finished=false;
                    newInput=false;
                }
                if(newInput&&!op.isEmpty()){
                    if(expression.length()>=3)
                        expression=expression.substring(
                            0,expression.length()-3
                        );
                    expression+=k+" ";
                }else{
                    if(input.isEmpty())
                        return;
                    double n=Double.parseDouble(input);
                    first=op.isEmpty()?n:calc(first,n,op);
                    if(Double.isNaN(first)||Double.isInfinite(first)){
                        input="خطا";
                        expression="";
                        op="";
                        newInput=false;
                        update();
                        return;
                    }
                    expression+=input+" "+k+" ";
                }
                op=k;
                input="";
                newInput=true;
            }
        }catch(Exception ignored){}
        update();
    }
    void styleDialog(AlertDialog d){
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(BG);
        bg.setCornerRadius(dp(24));
        if(d.getWindow()!=null)d.getWindow().setBackgroundDrawable(bg);
        TextView title=d.findViewById(getResources().getIdentifier(
            "alertTitle","id","android"));
        if(title!=null)title.setTextColor(DARK);
        if(d.getButton(AlertDialog.BUTTON_NEGATIVE)!=null)
            d.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(DEEP);
        if(d.getButton(AlertDialog.BUTTON_POSITIVE)!=null)
            d.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(DEEP);
        ListView list=d.getListView();
        if(list!=null){
            list.setBackgroundColor(BUTTON);
            list.setDivider(new ColorDrawable(darkMode?
                Color.rgb(58,64,76):Color.rgb(239,230,215)));
            list.setDividerHeight(dp(1));
            for(int i=0;i<list.getChildCount();i++){
                View v=list.getChildAt(i);
                if(v instanceof TextView)((TextView)v).setTextColor(DARK);
            }
        }
    }
    void showHistory(){
        String[] a=history.toArray(new String[0]);
        AlertDialog d=new AlertDialog.Builder(this)
            .setTitle("تاریخچه")
            .setItems(a,(dialog,i)->{
                input=a[i].substring(
                    a[i].lastIndexOf(" = ")+3
                );
                expression="";
                op="";
                newInput=true;
                finished=true;
                update();
            })
            .setNegativeButton("بستن",null)
            .create();
        d.setOnShowListener(x->styleDialog(d));
        d.show();
    }
    void showSettings(){
        String[] items={
            darkMode?"حالت شب: روشن ✓":"حالت شب: خاموش",
            "پاک کردن تاریخچه",
            "درباره برنامه"
        };
        android.widget.ArrayAdapter<String> adapter=
            new android.widget.ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,items){
                @Override
                public View getView(int position,View convertView,android.view.ViewGroup parent){
                    TextView tv=(TextView)super.getView(position,convertView,parent);
                    tv.setTextColor(DARK);
                    tv.setTextSize(16);
                    tv.setPadding(dp(20),dp(12),dp(20),dp(12));
                    tv.setBackgroundColor(BUTTON);
                    return tv;
                }
            };
        AlertDialog d=new AlertDialog.Builder(this)
            .setTitle("تنظیمات")
            .setAdapter(adapter,(dialog,i)->{
                if(i==0){
                    getSharedPreferences("calculator_settings",MODE_PRIVATE)
                        .edit().putBoolean("dark_mode",!darkMode).apply();
                    if(floatingShown){
                        pendingThemeRecreate=true;
                        restoreFullScreen();
                    }else{
                        recreate();
                    }
                }else if(i==1){
                    history.clear();
                    Toast.makeText(this,"تاریخچه پاک شد",Toast.LENGTH_SHORT).show();
                }else{
                    AlertDialog a=new AlertDialog.Builder(this)
                        .setTitle("ماشین حساب")
                        .setMessage("نسخه ۱")
                        .setPositiveButton("بستن",null)
                        .create();
                    a.setOnShowListener(x->styleDialog(a));
                    a.show();
                }
            })
            .setNegativeButton("بستن",null)
            .create();
        d.setOnShowListener(x->styleDialog(d));
        if(floatingShown && Build.VERSION.SDK_INT>=26 && d.getWindow()!=null){
            d.getWindow().setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY);
        }
        d.show();
    }
    void switchPage(boolean next){
        if(ai==next)return;
        ai=next;
        getSharedPreferences("calculator_settings",MODE_PRIVATE).edit().putBoolean("last_ai_page",ai).apply();
        View from=next?calculator:ink;
        View to=next?ink:calculator;
        float sign=next?1f:-1f;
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
    class RestoreWindowIcon extends View{
        Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        RestoreWindowIcon(){super(MainActivity.this);}
        @Override protected void onDraw(Canvas canvas){
            super.onDraw(canvas);
            float cx=getWidth()/2f, cy=getHeight()/2f;
            float rw=dp(17), rh=dp(16);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1.8f));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(DARK);
            canvas.drawRoundRect(new RectF(cx-rw/2+dp(3),cy-rh/2-dp(3),
                cx+rw/2+dp(3),cy+rh/2-dp(3)),dp(2),dp(2),paint);
            canvas.drawRoundRect(new RectF(cx-rw/2-dp(3),cy-rh/2+dp(3),
                cx+rw/2-dp(3),cy+rh/2+dp(3)),dp(2),dp(2),paint);
            paint.setStyle(Paint.Style.FILL);
        }
    }
    class ResizeHandle extends View{
        Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        ResizeHandle(){super(MainActivity.this);setBackgroundColor(Color.TRANSPARENT);}
        @Override protected void onDraw(Canvas canvas){
            super.onDraw(canvas);
            paint.setColor(darkMode?Color.rgb(220,225,235):Color.rgb(105,95,82));
            paint.setStrokeWidth(dp(2));
            paint.setStrokeCap(Paint.Cap.ROUND);
            float right=getWidth()-dp(9), bottom=getHeight()-dp(9);
            for(int i=0;i<3;i++){
                float off=dp(i*5);
                canvas.drawLine(right-off,bottom,right,bottom-off,paint);
            }
        }
    }
    class SwitchBar extends View{
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint glowPaint=new Paint(Paint.ANTI_ALIAS_FLAG);
        float pos=0;
        float touchX=0,touchY=0;
        int downSegment=-1;
        boolean touching=false;
        ValueAnimator anim;
        SwitchBar(){
            super(MainActivity.this);
            setLayerType(LAYER_TYPE_SOFTWARE,null);
        }
        void animateTo(boolean next){
            if(anim!=null)
                anim.cancel();
            anim=ValueAnimator.ofFloat(pos,next?1:0);
            anim.setDuration(220);
            anim.addUpdateListener(a->{
                pos=(float)a.getAnimatedValue();
                invalidate();
            });
            anim.start();
        }
        protected void onDraw(Canvas c){
            float w=getWidth();
            float h=getHeight();
            float half=w/2f;
            p.setShader(null);
            p.clearShadowLayer();
            p.setStyle(Paint.Style.FILL);
            p.setColor(darkMode?Color.rgb(8,8,10):Color.rgb(239,230,215));
            c.drawRoundRect(new RectF(0,0,w,h),h/2,h/2,p);
            if(touching){
                c.save();
                Path clip=new Path();
                clip.addRoundRect(new RectF(0,0,w,h),h/2,h/2,Path.Direction.CW);
                c.clipPath(clip);
                glowPaint.reset();
                glowPaint.setAntiAlias(true);
                glowPaint.setDither(true);
                glowPaint.setShader(new RadialGradient(
                    touchX,touchY,dp(88),
                    new int[]{Color.argb(68,255,135,55),
                        Color.argb(30,255,155,85),Color.argb(0,255,145,65)},
                    new float[]{0f,.5f,1f},Shader.TileMode.CLAMP));
                c.drawCircle(touchX,touchY,dp(88),glowPaint);
                glowPaint.setShader(null);
                c.restore();
            }
            p.setColor(darkMode?Color.rgb(66,49,38):Color.rgb(255,225,190));
            c.drawRoundRect(
                new RectF(pos*half+dp(4),dp(4),
                    (pos+1)*half-dp(4),h-dp(4)),
                h/2,h/2,p);
            p.setShader(null);
            p.clearShadowLayer();
            p.setStyle(Paint.Style.FILL);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(dp(14));
            p.setColor(pos<.5f ? (darkMode?Color.WHITE:DARK) : (darkMode?Color.rgb(145,153,166):Color.rgb(125,120,112)));
            c.drawText("Calculator",half/2,h*.79f,p);
            p.setColor(pos>=.5f ? (darkMode?Color.WHITE:DARK) : (darkMode?Color.rgb(145,153,166):Color.rgb(125,120,112)));
            c.drawText("AI",half*1.5f,h*.79f,p);
            p.setTextSize(dp(19));
            p.setColor(pos<.5f ? (darkMode?Color.WHITE:DARK) : (darkMode?Color.rgb(145,153,166):Color.rgb(125,120,112)));
            c.drawText("▦",half/2,h*.40f,p);
            p.setColor(pos>=.5f ? (darkMode?Color.WHITE:DARK) : (darkMode?Color.rgb(145,153,166):Color.rgb(125,120,112)));
            c.drawText("✦",half*1.5f,h*.40f,p);
        }
        public boolean onTouchEvent(MotionEvent e){
            int action=e.getActionMasked();
            float x=e.getX(),y=e.getY();
            if(action==MotionEvent.ACTION_DOWN){
                downSegment=x>getWidth()/2f?1:0;
                touching=true;
                touchX=x;
                touchY=y;
                invalidate();
                return true;
            }
            if(action==MotionEvent.ACTION_MOVE){
                if(touching){
                    touchX=x;
                    touchY=y;
                    invalidate();
                }
                return true;
            }
            if(action==MotionEvent.ACTION_UP){
                if(touching&&downSegment>=0)
                    switchPage(downSegment==1);
                touching=false;
                downSegment=-1;
                invalidate();
                return true;
            }
            if(action==MotionEvent.ACTION_CANCEL){
                touching=false;
                downSegment=-1;
                invalidate();
                return true;
            }
            return true;
        }
    }
    class MathParser{
        String s;
        int pos=0;
        MathParser(String value){
            s=value
                .replace("×","*")
                .replace("÷","/")
                .replace("−","-")
                .replace(" ","");
        }
        double parse(){
            double v=expression();
            if(pos<s.length())
                throw new RuntimeException();
            return v;
        }
        double expression(){
            double v=term();
            while(pos<s.length()){
                char c=s.charAt(pos);
                if(c!='+'&&c!='-')
                    break;
                pos++;
                double b=term();
                v=c=='+'?v+b:v-b;
            }
            return v;
        }
        double term(){
            double v=factor();
            while(pos<s.length()){
                char c=s.charAt(pos);
                if(c!='*'&&c!='/')
                    break;
                pos++;
                double b=factor();
                if(c=='/'&&b==0)
                    throw new ArithmeticException();
                v=c=='*'?v*b:v/b;
            }
            return v;
        }
        double factor(){
            if(pos<s.length()&&s.charAt(pos)=='+'){
                pos++;
                return factor();
            }
            if(pos<s.length()&&s.charAt(pos)=='-'){
                pos++;
                return -factor();
            }
            if(pos<s.length()&&s.charAt(pos)=='('){
                pos++;
                double v=expression();
                if(pos>=s.length()||s.charAt(pos)!=')')
                    throw new RuntimeException();
                pos++;
                return v;
            }
            int start=pos;
            boolean dot=false;
            while(pos<s.length()){
                char c=s.charAt(pos);
                if(c>='0'&&c<='9'){
                    pos++;
                    continue;
                }
                if(c=='.'&&!dot){
                    dot=true;
                    pos++;
                    continue;
                }
                break;
            }
            if(start==pos)
                throw new RuntimeException();
            return Double.parseDouble(s.substring(start,pos));
        }
    }
    class InkPage extends LinearLayout{
        ArrayList<Path> strokes=new ArrayList<>();
        ArrayList<Boolean> erasers=new ArrayList<>();
        ArrayList<Ink.Stroke> inkStrokes=new ArrayList<>();
        ArrayList<Ink.Stroke> redoInk=new ArrayList<>();
        ArrayList<Path> redoStrokes=new ArrayList<>();
        ArrayList<Boolean> redoErasers=new ArrayList<>();
        ArrayList<Integer> actions=new ArrayList<>();
        ArrayList<ArrayList<Path>> savedPaths=new ArrayList<>();
        ArrayList<ArrayList<Boolean>> savedErasers=new ArrayList<>();
        ArrayList<ArrayList<Ink.Stroke>> savedInk=new ArrayList<>();
        ArrayList<String> savedExpressions=new ArrayList<>();
        ArrayList<String> savedAnswers=new ArrayList<>();
        ArrayList<String> redoSavedExpressions=new ArrayList<>();
        ArrayList<String> redoSavedAnswers=new ArrayList<>();
        Path current;
        Ink.Stroke.Builder currentInk;
        ArrayList<Ink.Point> currentPoints;
        boolean erase=false;
        boolean modelReady=false;
        boolean recognizing=false;
        boolean pageFullShown=false;
        boolean liveResultVisible=false;
        String liveExpression="";
        String liveAnswer="";
        int recognitionGeneration=0;
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        View paper;
        DigitalInkRecognitionModel model;
        DigitalInkRecognizer recognizer;
        Handler handler=new Handler(Looper.getMainLooper());
        Runnable recognizeRunnable;
        Runnable writeRunnable;
        boolean animating=false;
        float animationProgress=0;
        float animationStartY=dp(100);
        String animationExpression="";
        String animationAnswer="";
        ValueAnimator transferAnimator;
        InkPage(){
            super(MainActivity.this);
            setOrientation(VERTICAL);
            setBackgroundColor(BG);
            initializeRecognition();
            TextView title=new TextView(MainActivity.this);
            title.setText("✦  AI");
            title.setTextColor(DARK);
            title.setTextSize(23);
            title.setGravity(Gravity.CENTER);
            addView(title,new LayoutParams(-1,dp(58)));
            paper=new View(MainActivity.this){
                protected void onDraw(Canvas c){
                    c.drawColor(BG);
                    p.setStyle(Paint.Style.STROKE);
                    p.setStrokeWidth(dp(1));
                    p.setColor(Color.rgb(210,220,235));
                    for(int y=dp(35);y<getHeight();y+=dp(35))
                        c.drawLine(0,y,getWidth(),y,p);
                    int layer=c.saveLayer(
                        0,0,getWidth(),getHeight(),null
                    );
                    c.save();
                    if(animating){
                        float move=animationProgress*
                            Math.max(0,animationStartY-dp(28));
                        c.translate(0,-move);
                        p.setAlpha(
                            (int)(255*(1-animationProgress))
                        );
                    }else{
                        p.setAlpha(255);
                    }
                    for(int i=0;i<strokes.size();i++){
                        p.setStrokeCap(Paint.Cap.ROUND);
                        p.setStrokeWidth(
                            dp(erasers.get(i)?24:2.5f)
                        );
                        p.setColor(DARK);
                        p.setXfermode(
                            erasers.get(i)?
                            new PorterDuffXfermode(PorterDuff.Mode.CLEAR):
                            null
                        );
                        c.drawPath(strokes.get(i),p);
                    }
                    if(current!=null){
                        p.setStrokeCap(Paint.Cap.ROUND);
                        p.setStrokeWidth(dp(erase?24:2.5f));
                        p.setXfermode(
                            erase?
                            new PorterDuffXfermode(PorterDuff.Mode.CLEAR):
                            null
                        );
                        c.drawPath(current,p);
                    }
                    p.setXfermode(null);
                    p.setAlpha(255);
                    c.restore();
                    c.restoreToCount(layer);
                    if(animating){
                        drawTransferResult(c);
                    }else{
                        drawLiveResult(c);
                    }
                    drawSavedRows(c);
                }
                void drawLiveResult(Canvas c){
                    if(!liveResultVisible||strokes.isEmpty())
                        return;
                    RectF bounds=new RectF();
                    boolean found=false;
                    for(int i=0;i<strokes.size();i++){
                        if(erasers.get(i))
                            continue;
                        RectF r=new RectF();
                        strokes.get(i).computeBounds(r,true);
                        if(!found){
                            bounds.set(r);
                            found=true;
                        }else{
                            bounds.union(r);
                        }
                    }
                    if(!found)
                        return;
                    p.setXfermode(null);
                    p.setAlpha(255);
                    p.setStyle(Paint.Style.FILL);
                    p.setTypeface(
                        Typeface.create("sans-serif-medium",1)
                    );
                    p.setTextAlign(Paint.Align.LEFT);
                    p.setTextSize(dp(22));
                    p.setColor(ORANGE);
                    String result="= "+liveAnswer;
                    float x=bounds.right+dp(12);
                    float y=bounds.centerY();
                    float textWidth=p.measureText(result);
                    if(x+textWidth>getWidth()-dp(8)){
                        x=Math.max(dp(10),bounds.left);
                        y=bounds.bottom+dp(25);
                    }
                    if(y>getHeight()-dp(8))
                        y=Math.max(dp(25),bounds.centerY());
                    Paint.FontMetrics fm=p.getFontMetrics();
                    y-=(fm.ascent+fm.descent)/2;
                    c.drawText(result,x,y,p);
                }
                void drawTransferResult(Canvas c){
                    if(!animating)
                        return;
                    p.setXfermode(null);
                    p.setAlpha(255);
                    p.setStyle(Paint.Style.FILL);
                    p.setTypeface(
                        Typeface.create("sans-serif-medium",1)
                    );
                    p.setTextAlign(Paint.Align.LEFT);
                    p.setTextSize(dp(22));
                    float progress=animationProgress;
                    float startY=animationStartY;
                    float endY=dp(28);
                    float y=startY+(endY-startY)*progress;
                    float x=dp(10);
                    String answer=" = "+animationAnswer;
                    float total=p.measureText(animationExpression)+
                        p.measureText(answer);
                    float available=getWidth()-dp(20);
                    float scale=1f;
                    if(total>available)
                        scale=available/total;
                    c.save();
                    c.translate(x,y);
                    c.scale(scale,1f);
                    p.setColor(DARK);
                    c.drawText(animationExpression,0,0,p);
                    float answerX=p.measureText(animationExpression);
                    p.setColor(ORANGE);
                    c.drawText(answer,answerX,0,p);
                    c.restore();
                }
                void drawSavedRows(Canvas c){
                    if(savedExpressions.isEmpty())
                        return;
                    p.setXfermode(null);
                    p.setAlpha(255);
                    p.setStyle(Paint.Style.FILL);
                    p.setTypeface(
                        Typeface.create("sans-serif-medium",1)
                    );
                    p.setTextAlign(Paint.Align.LEFT);
                    float available=getWidth()-dp(20);
                    float textSize=dp(23);
                    for(int i=0;i<savedExpressions.size();i++){
                        String expression=savedExpressions.get(i);
                        String answer="= "+savedAnswers.get(i);
                        float baseline=dp(28)+i*dp(35);
                        p.setTextSize(textSize);
                        float total=p.measureText(expression)+
                            dp(8)+p.measureText(answer);
                        float scale=1f;
                        if(total>available)
                            scale=available/total;
                        c.save();
                        c.translate(dp(10),0);
                        c.scale(scale,1f);
                        p.setColor(DARK);
                        c.drawText(expression,0,baseline,p);
                        float x=p.measureText(expression)+dp(8);
                        p.setColor(ORANGE);
                        c.drawText(answer,x,baseline,p);
                        c.restore();
                    }
                }
                public boolean onTouchEvent(MotionEvent e){
                    int a=e.getActionMasked();
                    if(a==MotionEvent.ACTION_DOWN){
                        if(animating)
                            finishTransferAnimation();
                        if(liveResultVisible)
                            saveLiveResultImmediately();
                        recognitionGeneration++;
                        if(recognizeRunnable!=null)
                            handler.removeCallbacks(recognizeRunnable);
                        recognizing=false;
                        current=new Path();
                        current.moveTo(e.getX(),e.getY());
                        currentPoints=new ArrayList<>();
                        currentInk=Ink.Stroke.builder();
                        addInkPoint(e);
                    }
                    else if(a==MotionEvent.ACTION_MOVE&&current!=null){
                        for(int i=0;i<e.getHistorySize();i++){
                            float x=e.getHistoricalX(i);
                            float y=e.getHistoricalY(i);
                            current.lineTo(x,y);
                            addInkPoint(
                                x,y,e.getHistoricalEventTime(i)
                            );
                        }
                        current.lineTo(e.getX(),e.getY());
                        addInkPoint(e);
                    }
                    else if(a==MotionEvent.ACTION_UP&&current!=null){
                        current.lineTo(e.getX(),e.getY());
                        addInkPoint(e);
                        strokes.add(current);
                        erasers.add(erase);
                        if(!erase&&currentInk!=null){
                            inkStrokes.add(currentInk.build());
                        }else{
                            inkStrokes.add(null);
                        }
                        actions.add(0);
                        savedPaths.add(null);
                        savedErasers.add(null);
                        savedInk.add(null);
                        redoStrokes.clear();
                        redoErasers.clear();
                        redoInk.clear();
                        current=null;
                        currentInk=null;
                        if(!erase)
                            scheduleRecognition();
                    }
                    else if(a==MotionEvent.ACTION_CANCEL){
                        current=null;
                        currentInk=null;
                    }
                    invalidate();
                    return true;
                }
                void addInkPoint(MotionEvent e){
                    addInkPoint(
                        e.getX(),e.getY(),e.getEventTime()
                    );
                }
                void addInkPoint(float x,float y,long time){
                    if(currentInk!=null)
                        currentInk.addPoint(
                            Ink.Point.create(x,y,time)
                        );
                }
            };
            addView(paper,new LayoutParams(-1,0,1));
            LinearLayout tools=new LinearLayout(MainActivity.this);
            tools.setGravity(Gravity.CENTER);
            tools.setBackgroundColor(BG);
            ToolIcon eraser=new ToolIcon(true);
            ToolIcon pencil=new ToolIcon(false);
            eraser.setOnClickListener(v->{
                if(animating)
                    finishTransferAnimation();
                if(liveResultVisible)
                    saveLiveResultImmediately();
                if(!strokes.isEmpty()){
                    actions.add(1);
                    savedPaths.add(new ArrayList<>(strokes));
                    savedErasers.add(new ArrayList<>(erasers));
                    savedInk.add(new ArrayList<>(inkStrokes));
                    strokes.clear();
                    erasers.clear();
                    inkStrokes.clear();
                    redoStrokes.clear();
                    redoErasers.clear();
                    redoInk.clear();
                    recognitionGeneration++;
                    recognizing=false;
                    if(recognizeRunnable!=null)
                        handler.removeCallbacks(recognizeRunnable);
                    paper.invalidate();
                }
            });
            pencil.setOnClickListener(v->{
                erase=false;
                eraser.invalidate();
                pencil.invalidate();
            });
            tools.addView(eraser,new LayoutParams(dp(76),dp(64)));
            tools.addView(pencil,new LayoutParams(dp(76),dp(64)));
            TextView back=toolButton("↶");
            TextView forward=toolButton("↷");
            back.setOnClickListener(v->undo());
            forward.setOnClickListener(v->redo());
            tools.addView(back,new LayoutParams(dp(64),dp(56)));
            tools.addView(forward,new LayoutParams(dp(64),dp(56)));
            addView(tools,new LayoutParams(-1,dp(72)));
        }
        int getMaximumRows(){
            if(paper.getHeight()<=0)
                return 0;
            return Math.max(
                0,
                (paper.getHeight()-dp(30))/dp(35)+1
            );
        }
        void showPageFull(){
            if(pageFullShown)
                return;
            pageFullShown=true;
            Toast.makeText(
                MainActivity.this,
                "صفحه پر شده",
                Toast.LENGTH_LONG
            ).show();
        }
        void clearRedoCalculations(){
            redoSavedExpressions.clear();
            redoSavedAnswers.clear();
        }
        void addSavedCalculation(String expression,String answer){
            if(savedExpressions.size()>=getMaximumRows()){
                showPageFull();
                return;
            }
            savedExpressions.add(expression);
            savedAnswers.add(answer);
            clearRedoCalculations();
            paper.invalidate();
        }
        void saveLiveResultImmediately(){
            if(!liveResultVisible)
                return;
            if(writeRunnable!=null)
                handler.removeCallbacks(writeRunnable);
            liveResultVisible=false;
            addSavedCalculation(liveExpression,liveAnswer);
            liveExpression="";
            liveAnswer="";
            clearHandwriting();
            paper.invalidate();
        }
        void startTransferAnimation(){
            if(!liveResultVisible)
                return;
            if(savedExpressions.size()>=getMaximumRows()){
                liveResultVisible=false;
                liveExpression="";
                liveAnswer="";
                showPageFull();
                clearHandwriting();
                return;
            }
            liveResultVisible=false;
            animationExpression=liveExpression;
            animationAnswer=liveAnswer;
            liveExpression="";
            liveAnswer="";
            RectF bounds=new RectF();
            boolean found=false;
            for(int i=0;i<strokes.size();i++){
                if(erasers.get(i))
                    continue;
                RectF r=new RectF();
                strokes.get(i).computeBounds(r,true);
                if(!found){
                    bounds.set(r);
                    found=true;
                }else{
                    bounds.union(r);
                }
            }
            animationStartY=found?
                bounds.centerY():dp(100);
            animationProgress=0;
            animating=true;
            if(transferAnimator!=null)
                transferAnimator.cancel();
            transferAnimator=ValueAnimator.ofFloat(0f,1f);
            transferAnimator.setDuration(650);
            transferAnimator.setInterpolator(
                new DecelerateInterpolator()
            );
            transferAnimator.addUpdateListener(a->{
                animationProgress=(float)a.getAnimatedValue();
                paper.invalidate();
            });
            transferAnimator.addListener(
                new AnimatorListenerAdapter(){
                    boolean cancelled=false;
                    @Override
                    public void onAnimationCancel(Animator a){
                        cancelled=true;
                    }
                    @Override
                    public void onAnimationEnd(Animator a){
                        if(!cancelled&&animating)
                            finishTransferAnimation();
                    }
                }
            );
            transferAnimator.start();
            paper.invalidate();
        }
        void finishTransferAnimation(){
            if(!animating)
                return;
            if(transferAnimator!=null){
                transferAnimator.removeAllListeners();
                transferAnimator.cancel();
                transferAnimator=null;
            }
            animating=false;
            animationProgress=0;
            addSavedCalculation(
                animationExpression,
                animationAnswer
            );
            animationExpression="";
            animationAnswer="";
            clearHandwriting();
            paper.invalidate();
        }
        void initializeRecognition(){
            try{
                DigitalInkRecognitionModelIdentifier id=
                    DigitalInkRecognitionModelIdentifier
                        .fromLanguageTag("en-US");
                if(id==null){
                    Toast.makeText(
                        MainActivity.this,
                        "مدل تشخیص زبان پیدا نشد",
                        Toast.LENGTH_LONG
                    ).show();
                    return;
                }
                model=DigitalInkRecognitionModel.builder(id).build();
                RemoteModelManager manager=
                    RemoteModelManager.getInstance();
                manager.isModelDownloaded(model)
                    .addOnSuccessListener(downloaded->{
                        if(downloaded){
                            createRecognizer();
                        }else{
                            Toast.makeText(
                                MainActivity.this,
                                "در حال دانلود موتور تشخیص دست‌خط...",
                                Toast.LENGTH_LONG
                            ).show();
                            DownloadConditions conditions=
                                new DownloadConditions.Builder().build();
                            manager.download(model,conditions)
                                .addOnSuccessListener(v->{
                                    createRecognizer();
                                    Toast.makeText(
                                        MainActivity.this,
                                        "موتور تشخیص آماده است",
                                        Toast.LENGTH_SHORT
                                    ).show();
                                })
                                .addOnFailureListener(e->{
                                    Toast.makeText(
                                        MainActivity.this,
                                        "دانلود مدل ناموفق بود؛ اینترنت را بررسی کن",
                                        Toast.LENGTH_LONG
                                    ).show();
                                });
                        }
                    })
                    .addOnFailureListener(e->{
                        Toast.makeText(
                            MainActivity.this,
                            "بررسی مدل تشخیص ناموفق بود",
                            Toast.LENGTH_LONG
                        ).show();
                    });
            }catch(Exception e){
                Toast.makeText(
                    MainActivity.this,
                    "خطا در آماده‌سازی تشخیص دست‌خط",
                    Toast.LENGTH_LONG
                ).show();
            }
        }
        void createRecognizer(){
            try{
                recognizer=DigitalInkRecognition.getClient(
                    DigitalInkRecognizerOptions.builder(model).build()
                );
                modelReady=true;
            }catch(Exception e){
                modelReady=false;
            }
        }
        void scheduleRecognition(){
            if(recognizeRunnable!=null)
                handler.removeCallbacks(recognizeRunnable);
            int generation=recognitionGeneration;
            recognizeRunnable=()->{
                if(generation==recognitionGeneration&&isEqualsAtEnd())
                    recognizeExpression();
            };
            handler.postDelayed(recognizeRunnable,650);
        }
        boolean isEqualsAtEnd(){
            if(strokes.size()<2||inkStrokes.size()<2)
                return false;
            int n=strokes.size();
            if(erasers.get(n-1)||erasers.get(n-2))
                return false;
            RectF a=new RectF();
            RectF b=new RectF();
            strokes.get(n-2).computeBounds(a,true);
            strokes.get(n-1).computeBounds(b,true);
            float minLength=dp(12);
            float maxHeight=dp(12);
            float wa=a.width();
            float wb=b.width();
            float ha=a.height();
            float hb=b.height();
            if(wa<minLength||wb<minLength)
                return false;
            if(ha>maxHeight||hb>maxHeight)
                return false;
            float overlap=
                Math.min(a.right,b.right)-
                Math.max(a.left,b.left);
            float shorter=Math.min(wa,wb);
            if(overlap<shorter*.55f)
                return false;
            float distance=Math.abs(a.centerY()-b.centerY());
            if(distance<dp(3)||distance>dp(35))
                return false;
            return true;
        }
        void recognizeExpression(){
            if(!modelReady||recognizer==null){
                Toast.makeText(
                    MainActivity.this,
                    "موتور تشخیص هنوز آماده نیست",
                    Toast.LENGTH_SHORT
                ).show();
                return;
            }
            if(recognizing)
                return;
            recognizing=true;
            int generation=recognitionGeneration;
            Ink.Builder builder=Ink.builder();
            for(int i=0;i<inkStrokes.size();i++){
                Ink.Stroke stroke=inkStrokes.get(i);
                if(stroke!=null&&!erasers.get(i))
                    builder.addStroke(stroke);
            }
            Ink drawing=builder.build();
            recognizer.recognize(drawing)
                .addOnSuccessListener(result->{
                    if(generation!=recognitionGeneration)
                        return;
                    recognizing=false;
                    if(result.getCandidates().isEmpty()){
                        Toast.makeText(
                            MainActivity.this,
                            "دست‌خط تشخیص داده نشد",
                            Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }
                    String selected=null;
                    for(int i=0;i<result.getCandidates().size();i++){
                        String candidateText=result.getCandidates().get(i).getText();
                        if(candidateText!=null
                            &&containsDivision(candidateText)
                            &&isValidHandwritingExpression(candidateText)){
                            selected=candidateText;
                            break;
                        }
                    }
                    if(selected==null){
                        for(int i=0;i<result.getCandidates().size();i++){
                            String candidateText=result.getCandidates().get(i).getText();
                            if(candidateText!=null
                                &&isValidHandwritingExpression(candidateText)){
                                selected=candidateText;
                                break;
                            }
                        }
                    }
                    if(selected==null){
                        Toast.makeText(
                            MainActivity.this,
                            "علامت عملگر ریاضی تشخیص داده نشد؛ عبارت را واضح‌تر بنویس",
                            Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }
                    calculateHandwriting(selected);
                })
                .addOnFailureListener(e->{
                    if(generation!=recognitionGeneration)
                        return;
                    recognizing=false;
                    Toast.makeText(
                        MainActivity.this,
                        "تشخیص دست‌خط ناموفق بود",
                        Toast.LENGTH_SHORT
                    ).show();
                });
        }
        boolean containsDivision(String text){
            return text!=null && (
                text.contains("÷") || text.contains("/") ||
                text.contains("／") || text.contains("⁄") ||
                text.contains("∕") || text.contains("➗")
            );
        }
        String normalizeHandwriting(String text){
            return text
                .replace("×","*")
                .replace("x","*")
                .replace("X","*")
                .replace("÷","/")
                .replace("／","/")
                .replace("⁄","/")
                .replace("∕","/")
                .replace("➗","/")
                .replace("−","-")
                .replace("–","-")
                .replace("—","-")
                .replace("＝","=")
                .replace(" ","")
                .replace("\n","");
        }
        boolean isValidHandwritingExpression(String text){
            try{
                String value=normalizeHandwriting(text);
                int equal=value.indexOf('=');
                if(equal>=0)
                    value=value.substring(0,equal);
                if(!value.matches(".*[+*/-].*"))
                    return false;
                if(!value.matches("[0-9.+*/()\\-]+"))
                    return false;
                double result=new MathParser(value).parse();
                return !Double.isNaN(result)&&!Double.isInfinite(result);
            }catch(Exception e){
                return false;
            }
        }
        boolean calculateHandwriting(String text){
            try{
                String value=normalizeHandwriting(text);
                int equal=value.indexOf('=');
                if(equal>=0)
                    value=value.substring(0,equal);
                if(!value.matches(".*[+*/-].*"))
                    throw new RuntimeException("عملگر تشخیص داده نشد");
                if(!value.matches("[0-9.+*/()\\-]+"))
                    throw new RuntimeException("عبارت نامعتبر است");
                double result=new MathParser(value).parse();
                if(Double.isNaN(result)||Double.isInfinite(result))
                    throw new ArithmeticException();
                String answer=fmt(result);
                String typed=value
                    .replace("*"," × ")
                    .replace("/"," ÷ ")
                    .replace("+"," + ")
                    .replace("-"," − ");
                typed=typed.trim();
                if(savedExpressions.size()>=getMaximumRows()){
                    showPageFull();
                    return false;
                }
                liveExpression=typed;
                liveAnswer=answer;
                liveResultVisible=true;
                paper.invalidate();
                if(writeRunnable!=null)
                    handler.removeCallbacks(writeRunnable);
                writeRunnable=()->startTransferAnimation();
                handler.postDelayed(writeRunnable,5000);
                return true;
            }catch(Exception e){
                return false;
            }
        }
        void clearHandwriting(){
            strokes.clear();
            erasers.clear();
            inkStrokes.clear();
            actions.clear();
            savedPaths.clear();
            savedErasers.clear();
            savedInk.clear();
            redoStrokes.clear();
            redoErasers.clear();
            redoInk.clear();
            current=null;
            currentInk=null;
            currentPoints=null;
            recognizing=false;
            if(recognizeRunnable!=null)
                handler.removeCallbacks(recognizeRunnable);
            paper.invalidate();
        }
        TextView toolButton(String text){
            TextView t=new TextView(MainActivity.this);
            t.setText(text);
            t.setTextSize(27);
            t.setTextColor(DARK);
            t.setGravity(Gravity.CENTER);
            GradientDrawable bg=new GradientDrawable();
            bg.setColor(darkMode?Color.rgb(48,55,68):Color.rgb(245,238,226));
            bg.setCornerRadius(dp(16));
            bg.setStroke(dp(1),darkMode?Color.rgb(75,84,101):Color.rgb(232,218,198));
            t.setBackground(bg);
            return t;
        }
        void undo(){
            if(animating){
                if(transferAnimator!=null)
                    transferAnimator.cancel();
                animating=false;
                liveExpression=animationExpression;
                liveAnswer=animationAnswer;
                liveResultVisible=true;
                animationExpression="";
                animationAnswer="";
                if(writeRunnable!=null)
                    handler.removeCallbacks(writeRunnable);
                paper.invalidate();
                return;
            }
            if(liveResultVisible){
                if(writeRunnable!=null)
                    handler.removeCallbacks(writeRunnable);
                liveResultVisible=false;
                liveExpression="";
                liveAnswer="";
                paper.invalidate();
                return;
            }
            if(!savedExpressions.isEmpty()){
                int i=savedExpressions.size()-1;
                redoSavedExpressions.add(
                    savedExpressions.remove(i)
                );
                redoSavedAnswers.add(
                    savedAnswers.remove(i)
                );
                paper.invalidate();
                return;
            }
            if(actions.isEmpty())
                return;
            int i=actions.size()-1;
            int type=actions.remove(i);
            ArrayList<Path> old=savedPaths.remove(i);
            ArrayList<Boolean> oldE=savedErasers.remove(i);
            ArrayList<Ink.Stroke> oldInk=savedInk.remove(i);
            if(type==0){
                int n=strokes.size()-1;
                if(n>=0){
                    redoStrokes.add(strokes.remove(n));
                    redoErasers.add(erasers.remove(n));
                    redoInk.add(inkStrokes.remove(n));
                }
            }else{
                strokes=new ArrayList<>(old);
                erasers=new ArrayList<>(oldE);
                inkStrokes=new ArrayList<>(oldInk);
            }
            recognitionGeneration++;
            recognizing=false;
            if(recognizeRunnable!=null)
                handler.removeCallbacks(recognizeRunnable);
            paper.invalidate();
        }
        void redo(){
            if(!redoSavedExpressions.isEmpty()){
                if(savedExpressions.size()>=getMaximumRows()){
                    showPageFull();
                    return;
                }
                int i=redoSavedExpressions.size()-1;
                savedExpressions.add(
                    redoSavedExpressions.remove(i)
                );
                savedAnswers.add(
                    redoSavedAnswers.remove(i)
                );
                paper.invalidate();
                return;
            }
            if(redoStrokes.isEmpty())
                return;
            strokes.add(
                redoStrokes.remove(redoStrokes.size()-1)
            );
            erasers.add(
                redoErasers.remove(redoErasers.size()-1)
            );
            inkStrokes.add(
                redoInk.remove(redoInk.size()-1)
            );
            actions.add(0);
            savedPaths.add(null);
            savedErasers.add(null);
            savedInk.add(null);
            recognitionGeneration++;
            paper.invalidate();
        }
        class ToolIcon extends View{
            boolean isEraser;
            Paint q=new Paint(Paint.ANTI_ALIAS_FLAG);
            ToolIcon(boolean e){
                super(MainActivity.this);
                isEraser=e;
            }
            protected void onDraw(Canvas c){
                float x=getWidth()/2f;
                float y=getHeight()/2f;
                q.setColor(erase==isEraser?
                    (darkMode?Color.rgb(91,61,39):Color.rgb(255,225,190)):
                    (darkMode?Color.rgb(48,55,68):Color.rgb(245,238,226)));
                c.drawRoundRect(
                    new RectF(x-dp(28),y-dp(25),x+dp(28),y+dp(25)),
                    dp(16),dp(16),q);
                q.setStyle(Paint.Style.STROKE);
                q.setStrokeWidth(dp(1));
                q.setColor(darkMode?Color.rgb(82,92,110):Color.rgb(232,218,198));
                c.drawRoundRect(
                    new RectF(x-dp(28),y-dp(25),x+dp(28),y+dp(25)),
                    dp(16),dp(16),q);
                q.setStyle(Paint.Style.FILL);
                if(isEraser){
                    q.setColor(Color.rgb(218,218,220));
                    c.drawRoundRect(
                        new RectF(
                            x-dp(13),y-dp(17),
                            x+dp(13),y+dp(17)
                        ),
                        dp(5),dp(5),q
                    );
                    q.setColor(Color.rgb(245,245,247));
                    c.drawRoundRect(
                        new RectF(
                            x-dp(13),y-dp(17),
                            x+dp(13),y+dp(4)
                        ),
                        dp(5),dp(5),q
                    );
                }else{
                    q.setColor(Color.rgb(226,226,228));
                    c.drawRoundRect(
                        new RectF(
                            x-dp(6),y-dp(11),
                            x+dp(6),y+dp(17)
                        ),
                        dp(2),dp(2),q
                    );
                    Path tip=new Path();
                    tip.moveTo(x-dp(6),y-dp(11));
                    tip.lineTo(x,y-dp(19));
                    tip.lineTo(x+dp(6),y-dp(11));
                    tip.close();
                    q.setColor(Color.rgb(235,207,169));
                    c.drawPath(tip,q);
                    q.setColor(DARK);
                    Path lead=new Path();
                    lead.moveTo(x,y-dp(19));
                    lead.lineTo(x-dp(2),y-dp(15));
                    lead.lineTo(x+dp(2),y-dp(15));
                    lead.close();
                    c.drawPath(lead,q);
                }
            }
        }
    }
    @Override
    protected void onDestroy(){
        if(floatingShown && windowManager!=null && floatingView!=null){
            try{windowManager.removeViewImmediate(floatingView);}catch(Exception ignored){}
            floatingShown=false;
            floatingView=null;
        }
        if(ink!=null){
            if(ink.recognizer!=null)
                ink.recognizer.close();
            if(ink.recognizeRunnable!=null)
                ink.handler.removeCallbacks(ink.recognizeRunnable);
            if(ink.writeRunnable!=null)
                ink.handler.removeCallbacks(ink.writeRunnable);
            if(ink.transferAnimator!=null)
                ink.transferAnimator.cancel();
        }
        super.onDestroy();
    }
}
