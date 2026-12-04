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

        // صفحه معرفی فقط هنگام ورود اولیه نمایش داده می‌شود؛ با recreate دوباره اجرا نمی‌شود.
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

        // نمایشگر چندخطی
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

        // انتخاب حالت، بدون قاب و دقیقاً بالای ردیف اول صفحه‌کلید (AC)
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

        // کل بخش صفحات (ماشین‌حساب و AI) و نوار انتخاب صفحه منتقل می‌شوند.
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
        // برای دستگیره تغییر اندازه در گوشه پایین راست، فضای خالی رزرو می‌شود.
        floatingBarLp.setMargins(dp(8),dp(1),dp(40),dp(4));
        floatingContent.addView(bar,floatingBarLp);
        shell.addView(floatingContent,new LinearLayout.LayoutParams(-1,0,1));

        // آیکون دو مستطیل فقط ظاهر دکمه بازگشت است؛ عملکرد قبلی آن حفظ می‌شود.
        restore.setOnClickListener(v->restoreFullScreen());
        close.setOnClickListener(v->closeFloatingAndExit());

        // جابه‌جایی پنجره با کشیدن عنوان؛ دکمه‌های برگشت و بستن مستقل می‌مانند.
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
        // عرض 74٪ و ارتفاع 54٪؛ مساحت پنجره نزدیک به 40٪ کل نمایشگر است.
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
            // اگر ساخت پنجره ناموفق شد، هر دو View به چیدمان اصلی برگردند.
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

        // مرکز هاله دقیقاً روی محل تماس انگشت قرار می‌گیرد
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

        // کلید اولیه تا لحظه برداشتن انگشت قفل می‌ماند؛ فقط نور حرکت می‌کند.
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

        // اگر انگشت در فاصله‌ی بین دو دکمه حرکت کند، نزدیک‌ترین دکمه را دنبال می‌کنیم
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

            // فقط داخل محدوده صفحه‌کلید نور را به نزدیک‌ترین دکمه وصل می‌کنیم
            if(x<dp(5)||x>getWidth()-dp(5)||
               y<dp(2)||y>getHeight()-dp(2))
                return "";

            return nearest;
        }

        // نور کوچک روی خود دکمه لمس‌شده؛ شدت آن عمداً حفظ شده است.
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

        // نور پخش‌شونده‌ی بزرگ زیر انگشت، آزادانه روی کل صفحه‌کلید حرکت می‌کند.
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


        // Compact transparent WebP sprite atlas extracted from the user's reference photo.
        // Keeping one compressed atlas prevents source-file truncation during mobile copy/paste.
        String photoGlassAtlasData(){
            return joinPhotoChunks(new String[]{
                    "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",
                    "7U/8fk4/Pn6z8u/79+4P2n/zf/H5C/nH9f/5PUO/JP6d/mf73+2/5edC8A79M/u/+4/yf7rf6n4f/yvSL7Sf878uPoK/of9g/1H90/dD/M///7s8Wf172Cf59/f/+Z90/01f5f/u/2fqK/NP9P/4/9B8B38w/s3/F/xH+a/8X+h////q8rfof/uKXJ+q+e6cr7Qh7/hLXiYlkbr/heaYzvJeixEc0Jt1Fzln0SPNNZhu/QlxNI7rMirOfevOqkO9StC1pEYxVxEM/20/8ltkxWN+naEqXyfcrJWosxZQ6F3TXwwICV94w9wDY1GtrG9g0MWmm5ZigZCDbTBVzOQTEAaXjnn7OgwJQSmeuKHH3Ius5Jq1DkNDxQmw3dfHjgfa2QoJB6alS4nu0GarWK6Y/YqvqaoWXAfVxrYu3VfapfsapCfOjmFgMLqUO99K21foCYzYW3/NnhRKdg2j2AtUApY/hwYKjMKZmYMKEu1GESxgcU8F58o2z13o00j56oD/6tieU8rl/VRkOIndHXsWGuyrsU8qeFfRNAOfIp4xKggNARQxUr7JC3SRznkiTnsFkzOCq+DOmxuHCniJ2jgck+iD5081gcwvQ1tnK+DQYr+Zt+N0BbxE0HO3mB92LNb49QDJidBQBPR/B6jln37M2RQc6EiPcD+XzZtNZ7yixJk7LGe9CgFaRJ5/sZmHj0EfHZKCT2Jbn9IU0Q2W3hdEDi5GCpbzv0HLVjdRm1RtmhwXeH9jKf32H4YdwUzi9UPQ50VGVNgAylfivZ1ewQrZHsUQ+kjVPKB+seb5qQNwQAwG3KCKbcoFa6L5ThCVIRyP84mgG4Kdx5gvRT+eRQyyE/gx2H2wmpiGDH+/FCGmiJ3uEcizXbDOxJQ2ynYoEiKDbc40RsZ2H6P1IXj0SxxxRB+4Wnk82FCAhV9DbAXLeWBzIU/E3SMenFlwCmXMZbMA9OBSl/UXlZMJqJUw9O+QatTuXYkoxDL68lGhvNxYnvpeJNQUv3WiAc+XVvwe5m2VnSAHen1ELc4XOJ0IweL6zo0QeMgFzIazL+J2wRJXf5XbsYV604XX+VtudkLAEjQmscIR3JOKDjUwsD5pIJPuwreU7cOVrwxmBtQO96MD1LeEsvBdb0lVhFVeQRX1H+9ezAHT+bYP/TOjaxmcInjfE/uZzGXXXzEWmmNAW7JyuMIF1WfvF3bpeIRizOiXrqYOnfKEPAYY619+ObZvxzc7MXMJig7eZTKUSiKrVWzXSDe3UneeFHfPcTPC17TsgwVztupIcWX53Aa66Rv8IEhXzjZGC/l2dtnZ92ZP8m4BUNfsQ9xIQI6g0Oz78BaoO+T3YfqBwmPMQqtmo87SUrsTSXCG/xzHPWuz2HtKaMt16THeuybjv+8HzBgBXbrM6D/ydX3n1RFGJPwu/XH8m3GFZ4YNA9B6DVZD4Pt8Y57czWYYrQ4qq0wO7gHRX0i1oQOeWbVt+gIP/7psCw3YGlO6lmzWYGGg8SJRI9WUReYQVkvPjqmxRy+jeqVzxo2/FHWg6PCPLsmkN/voH+2euz97AfYNjKRS6PyoZQsNb5H4XNIEWYOtU93ElR07oTO/0nwdCT+oS1MvBwcaj4h12Y/8rmN2iMSN4EEpKahyIo4qfXyoctnmQM9aMHtWKCV5IudcoDFpGUP+7hWMlFDMlpNcp1OFy9nw/688GEZsiVTEP7+mQ6oVaOVfCj8tyWeHqv1ONqY7/Ap0UfWdVwbz4mQVIX7+feRrAUWore+WGQ9BbTh9pxwMGsOp5gQkHG/ZWYUnt6jERR0lXtrpeOeRNKfDqNxwfXgKWTDcxNaeVZnSvsnKXgBL5RFuxAVbXzDlU5qt6830u+/DsYSsrHrSB42GyiCCuhY8FSPqfZGgoliFmp6gTRwlB2gE92kw63eyG+rAl6G4KsDzS64nk0dGQd2kYnyNYeyC9VxDwL+S4AjhzAjipEgkJkE/ApBB4SrPerAqD3WJG7BHGcNpq3bSiLzX45nyo8h/rscqkRA4xZMSBP7tSi/dJTVOMKVe3eMT4HxBzSha6kGzbej/22ICe8b+FjBDKhyYCn8LXYUqs++cnp1Mps8uBP04eGfmIGCMpg4+bUv5yzr7I7U14ErWpN7CwY8SFlEBDfwJs97hzhViwqeD54I5HVgxlOtEruEuEuelWAyxJoux8mZem5Ry89ZcHj5sytb1SuVwU4Eo0SBFtB4H5GK3ddC58LyYdIH2ZQ2QS010mUr68s9OkZNJfDASqqetJUpBj7LW0pCWlYyiCX0eNQBxBw7s2Djb670bPLOK3ZgKcakh5vklP8l/tVaYQEIOPDP+JX00JqqhgbEDIH6C0OhjvMUQEB2Ac9iI3w9Kk014qaKDsrfyVZrIlEUsMnpWkjVTJI08pkMWWAqmbeloLv2WmEmT7sd9DzHbLPy0bZ2tKLPrNFnxHex4hxPpixbDbWXb2R08Gmm/pJW9mhC8+72g/n/7MdxcoX2eed3AUS7I6VLazqrc/37rpYZkfOoeK0THpNBebzOP5PqymrQJYJAkUjR4vDDW9HHYfGwJzvqX1a+HSWtaHn5DlkmNOjogw9XuMhv0hNik9qb7lGAvvV35KKcpriCeF7dx4AHVx1GksFjEqsN9H5gCYPHq7WArPEJgxilr6C+ColyuExjzzmEEfH4dAnMUZ02ZRGNQnAi58mMD+Tm4zTZGfRrOjD41+X8Hf1MoTAqOeEI4us0dbFS3rkc/2PJL5oJhKnSljGjjDCdw0hyusFUbyBW2p2GeNapiXLE/nzl80S2YH3qn2iV9IYASrkCgxmgBpzYEHI2lMhq5xz14Kn43l4SRSRXX5SJQhUGPa/XhJheQBcToyTzOP+RZnNddXt2RS6tyntf8+88AHnfFs7VHij1jQwXeaw8YWaUfkPFcIBb4gHxcUvaDulQaHz8aSDN59ORlBLa2QeX3FVoPlkI4SDuAINmdm86FyPl0PGoX3dymVeGU+jYUXzRO6QOmq+ou0HTahg6TrzNImtBvcp2IKYLfgZ4Isasn76Yg/zovn0ITat+SbVF4NijxMGS3ALQS/71686cnRQLIrt0L+EO81lfU5wG3iWQmiV/jn9SVha48N3aTWMKXNCjmGAoxFjvjYoyPk2hqaJJQsFdPNaTmhAp8sa3HvMDl0KnV6GpxWu+yprcryM8A/7Edu0Iiguv2VHtgbVPJVT5jOa3TCLsWvUuphKSWFOS8qkAsjUFOPtJ/qlHNvZ4rt27L5hH7noDCNHMtE2N8rdIKTwtG8PLMUI41BsOdnPyahKWb7DI+955E//cgKO/jsVYBZHsnQTD1BD4VfRJ5H2hNwhyKdrCX9zBifwx3aEeYvcW2t8PQEOpREzKvxM26Mt/rpSePjLLzPkNC4N4I5TMaEw2am/3IRLe+vune4d2g9FgXOxKmS8Jz9hMJuM5tDCLXrhfqpb6+bSjfuw+qJZv7S6Kfni//nxDBXZ/U5ArXdBg1zsLtIviBbf6zEekAfanw5mVXa9+T4wkWu3EKaUOURkE5Y28iyDKR6Qyl0Yny/PWERvWnUAMN8K3wRNiV00UCKIj3PYfVHRS1sXaQFwOgBk5MmijgaRAm4mXYMHuqoQXxBhfJg8ebP1sNs4/8hSaSiV2WVQv1P06TUwzcM1qQPrjd7k6dMBsiYIrB6i90QDkVmCVL4mOfhjEaubHNcmeyoykfB4H2HnYFBI/fBWbz4mms6QI3ShWXhAu/XRuMlemgUyb39bawAC21nFWBceMSSq7DNBIfKLl2Cp5w4yA/qLE5KdxBqHJEZyKHYyV3hIu18WhAZ+yeq4b03B9MppJKFZ1aOBjWkZ6p3LbC2BHRMxlrUJZqpsqpiN4hDWVcONmoMfRJtEnCag0T97XCOWyAyyehGAs7DKgPQA01WwxuV1siyJXKiNALLc87Ti07Im7E+3NItDqgXocmDs+C7fGxVrRR3FaGk5/b9utArbEYjuEXScoa6fcxuJEuKUZ1umnN",
                    "hvZZYQQqdKnejGVypFFZLcV2jv2OpSX6FwmT0hfsrGSTtgrCWdC8flVwRb2woMA1gPNZeSmotRQL/s5xpHKW+GK53DVwTwvCgHg51mvkwNy27oKzB2S+TzWO2Yp0KJB51H5RgZCmHi/boaNeERIgjVL0maZIDphRkvvswAPMrFWpY1TSdphClrUnG3LSE/sE9Jz2blacFfBWH1XMaaGILFlCqMLP10vi7Zb5B1VTFGtTda7mKBPQcR6talZx/zCEhByoGK+vEvMr9YuCAbjVS+/wGCjFY1WeK5Rp8kBNXcn7G/wkxKTdfTOT1CeJX3nW9MnLrACgfyP5Mme1jIg/ag4ITf7/ucMazX7CpVJDqGI/xoG7OSQqLP2M7AX5RiFq3/BueRe2Bqbi1vaOyQTXA+2iNd3oq/F+TDYpCzX5UNJTgVnR5geManIT3Twpzh86aZNXd6SLgQbw2odJn4rkg2HkVaFQw7QJnGS3tEm+1Ldz3G2+XE+Csi7b0Q2is5xGAlb4xrE3+cGpUmraj/Sgu2BvMfc2omknvzMh/tPHmtNTfBJnCPS/YF7sGIk9pY+UIfvobuIsfNn8iWvubfza+EwdpOrwOD1L2voebt9qSNb1USZqqV/2DG15r0FIdHgwDIngt149vZkL6ZdkrhAYBLxGy3U7bpvJuh3EILJ08b/1oaEt48wcnVmYV+mzzY9AOTgXWKFkKYZLJK8dVIf1ageNtKxcv6XhdpfWkO3JqMzeWXFkNFFFRnHWdUmSgJk9CNaE3ALK12qMeCqhExHXWOKIDkV8VKJzs17Zno7jTx7Mk+xx/MefV7Q3f2WJ7/VSrTKDVJvTFSGnV/VHETw/FPp3K62bacwFI8MxRIUDNOkPOA4xgrik8bXGt9YZqymfQODNEGgJeNn5i11wJGJVfklhtCIllWRmxWCLx5jl7KKZG82DjhqwPPit88ZQ57YGhhLEilUPdpJgfxkaVa3rg35H02tehAml/fM532o72IXVSnG//ntyakAFYF/TFfjNuuZGvZ6dYHPjOqwGybeLgQMzl/qSUKZ6oL28/EKvm5w0CzmEkGD/NppNhaOzfNc2kDk87uhih7vRscrPit88ZZbqRvLwkFgc9SnSjv6ekBc7tfxasDdI0zvnu6lN2cd7fnmtnn/Qdu1L1Mogi8vSfMg0dTdgwGZIK9QwPFmGzGwcBXWm6fOG39cfWBqXxWpSL9SCbHrZlDM7YGNJfjRJ4PEOP+mHU5QPQ4PzMkiiVDVE40mhM3L2lDJauhpZU37sRKJRJ8xSRachIYC9jtHT9h2uppKOECUgLW+g92n/tjxh+doU9pv/7w5YSpQtA8fmrZTgnEeQF7rxOfgElxIdQDrnavv0/CWXyFVWn9x/+GzjCsb3zF5ZjynGQOiZL8h3aFrfPGWXnlNfnJmeR9oWt88ZZinMzxnNULo57ESiUSiIAAD+7u97H9LC37yQWYAc/YcIe904agtDscKvg7LG18raoU8CH0pgPihggJshRH5/C3iv3/JlHnHSshrHnSl4ULaRypVqG4+GRWWpp0Dz+h8jjqNNfKIjT/Wn0csNPFYYX6yjg4mVIAF1ToqfiSCVzEo90jk4covSPD9yB/t/tSSxuJPAZKBTVjQXDYXD2R96AJ0CrU8S8PLYbYveGMjP98nSVXm5aSvQwwaOGqjJmQ4VwZABeG84AZN0mkbFwWf1fFvk0QM/DCF39sFAf1kyn8cKnwdOUpFACPandLn4yacib5imohpvU5AKP+OECEgXwey9CzlJDvs2DHceIqF59CC8/p6MUjCh69CjEs0l/qVyU/q+LED7miZCbabd9AalpqrYYOmO/9jbQ5UkHJhAiFI5zXBBMzmeXJDNvriK2qYjryTUDEo4rJF0lGF9+MPnKnKyCz150GMwKr+c+2GN9TP3ZEs2B/qOdgWx7wSVd//hov//wR/4NM3LyRbSc46Eo4sf0gnW0DF24EJHhRU+Z4m3s94HpTGCBJwwO2qA7cJ8giU+Qeu6vYxuQW6O7IQ47TPEdyh1lDiKms+Z5W1Cx504dYM7uHCVqvDw8pnSXeDAN4ja2jIL9Qychoqxg/WAXvQIfbwHiRb9a/eJfI1BA/C4OsrILByjKwHn8gvCTh5ZCOwYer32U7ov2VRSphH6tDz+Z3+fBtAPSFZPsMm4MiDVQW8QJmtbQDEzlzVCC7BpQxkawEo2uugULvjhvYdQ2msVbhSDMh9uJfQ09iDCfvFIoDC/UMyH6HXZC3IW7EhkYoS1SeTRjEcB5UAftFICgmMlDnidP96uyyYRhubAZm0O09qalzdS2SmygRuk2RVGew9Dj4hoTjCzOACoGZGY3/CzMuuhkqYXMricqmF/FP19tUmgQbs8bMD/9rJGzZq18Q0vovy1WOK6WFnXnHGcwiv1lBfuTn+h39qI1IihR08q8aN08Iy4QWmyaWd+XfYfdy0xt/KAFyHicenIV9Ff3xE9D9pcaiZifRtOBo1YEI8jugv26HbQ146lZkZQwkCet4Gs46r+wp4hmq2PZ1FWi+oLOdNxIT6JeCBQrWdeKmTCCrn/29yX3ULhSTWxg0TklrcvGAPJm+DPs/EHNYLV11h2wnrvNXgab/SAvBm2txdxc9/kMnL0bcjk0IoiQ1a9UpcsT9tB39BtxXe7MXn/jFCwly87jurSP7EtKp7WbdeiAM6XZ84uHgXlR/H0Cgeh4tO6Cy/+F4xbWGdbPXcMWzN/E6/JgIAn0+nU8eORVFJ0D0VIqjI4uoC5R6UesEvqJjw7zPg9YrzDfAzQuXJZq+GYkFgX6tSIu0ugd/yg6GkORTGOkNmkxDuxsA1r0ktl4N44I8Dq9j5w/MOC364bIQ2wVK55BwuVC/7nKMNfgz1pFBu4Dc937TixuPl2VkOgZhISIIkJ4UI6P6PAQLHT3VUsXz2b3Cpwt/iYp1fWdYpXjcVtuaRfrF+6Oq22SbmRQOlFLhWdtrp0BNOeNLD+MrWKs4Ly17xub/wNiUIhr1eMkkP52ytRQtYMRy9RQ4626aUIEBpYb3H030Pi5P/P0Fr5Dehv6/1x3FKwpQ7ub2MdDVQhaXbfj6zeSYNjTXj2b7wHq375ByohkBe+wZyuLQix7SMPzW+3n1IxgEC3iU/vkWWK/HtAPDoAq/JQHahz//aZNXzQ7ZH6wZOZstW/g7puW2DgogL/9Y+m0Rqamo9DI0KfQq07+st/578g7koXleiupcsY7UBbmo8kWazxHLeOZmvek1SY84hH/DFrJeNrnYCi7NpAOW1+DM01BCY7QCoza+U83PrfmewGw9Nsu9LxuF8t982Atwsi6moBlaS/Yye8VBWcNYG9em+Dz9GktLJXOiwjcGca3fLdsulhwXKsRNsBblihNYVTJuMCunRhfJLo706+3VX5MRZ2lJQigZFqvEDjgHKv7P88/4khUWVoEmfVzKzzjMyLQa696J10KDTIWoWsOwVLgW/dIQSVScv2rvieYRHtc6+fVPGX2CE49YU1We2f50y/w1/A8h9BREHP17q0mVs61jOKPxE/peZcBVVmWok5lca6KKwqiP0aKknfl6kz+w8M3opKoxrvLFtQ24EAViJLZRVArx00RnWCTFqMrex9xxIe/7rgrmCK123T/7lq/jU8kSLqY3wSwft3HJXxyXGxWcbZjl3c0M3iXSxfxGnXVakPaLnyYCJwOuinKh2rIU9fxleAIgdMwMyb5H8bfHzdCYFoh8wB9kYze/8Qq5YsvmWQGCbiC/zVGznZyKs0cte9OsZlPymLMKr0aKuvqrdNdyHN+JwDpBMm8nxxw/2jPYN/yMM1LEwrDmGnRty2WKmvD8r8eCvT/YTls4TUUNQcq3dkKxPdk0Gtr0UTfYJwq/pkz8OMo9V4ET39TIrBo55A5pGH4hgpCmGFfo2f/arMMhoaiIGnQLysIBRWyza0gMJ+C58OUOZSIfSUE8UQ86QFjHVRRc0cMDNKLlCxYohGDbW4nehPb0/fd0FD",
                    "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",
                    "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",
                    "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",
                    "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",
                    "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",
                    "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",
                    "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"
            });
        }

        Bitmap photoGlassAtlas(){
            if(photoGlassAtlasCache!=null && !photoGlassAtlasCache.isRecycled())return photoGlassAtlasCache;
            try{
                byte[] bytes=Base64.decode(photoGlassAtlasData(),Base64.DEFAULT);
                photoGlassAtlasCache=BitmapFactory.decodeByteArray(bytes,0,bytes.length);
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

        // Soft optical-glass rendering matched to the supplied reference:
        // milky convex glass, broad curved reflections and a soft lavender contact shadow.
        void drawKeyGlass(Canvas c,RectF a,String key){

            final float w=a.width(), h=a.height();
            final float radius=h*.5f;
            final boolean orange=key.equals("=");
            final float d=getResources().getDisplayMetrics().density;
            Path shape=new Path();
            shape.addRoundRect(a,radius,radius,Path.Direction.CW);

            // Soft contact shadow: broad and diffused, never metallic or hard-edged.
            p.reset();
            p.setAntiAlias(true);
            p.setColor(Color.WHITE);
            p.setShadowLayer(dp(8),dp(1),dp(4),Color.argb(76,74,78,105));
            c.drawRoundRect(new RectF(a.left+dp(1),a.top+dp(1),a.right-dp(1),a.bottom-dp(1)),radius,radius,p);
            p.clearShadowLayer();

            c.save();
            c.clipPath(shape);

            // Milk-glass body. Keep the underlying key color; the orange equals key stays orange.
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

            // Soft convex shading around the perimeter gives the button a domed lens shape.
            p.setShader(new RadialGradient(a.left+w*.48f,a.top+h*.30f,Math.max(w,h)*.76f,
                new int[]{Color.argb(0,35,42,65),Color.argb(0,35,42,65),
                    orange?Color.argb(0,75,20,0):Color.argb(24,83,91,125),
                    orange?Color.argb(74,110,35,0):Color.argb(74,94,101,137)},
                new float[]{0f,.52f,.79f,1f},Shader.TileMode.CLAMP));
            c.drawRoundRect(a,radius,radius,p);

            // Broad curved white reflection across the upper third (the defining glass cue).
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

            // Small soft specular highlight near the upper-left, like a studio softbox.
            p.setShader(new RadialGradient(a.left+w*.22f,a.top+h*.16f,Math.max(dp(12),w*.27f),
                new int[]{Color.argb(orange?190:210,255,255,255),
                    Color.argb(orange?88:112,255,255,255),Color.argb(0,255,255,255)},
                new float[]{0f,.42f,1f},Shader.TileMode.CLAMP));
            c.drawOval(new RectF(a.left+dp(3),a.top+dp(2),a.left+w*.58f,a.top+h*.48f),p);

            // Curved upper-left glint; intentionally partial, avoiding a chrome-like full ring.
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

            // Subtle refractive rim: white outer edge and a very faint cool inner contour.
            p.setShader(null);
            p.setStrokeWidth(dp(1.25f));
            p.setColor(Color.argb(225,255,255,255));
            c.drawRoundRect(new RectF(a.left+dp(1.1f),a.top+dp(1.1f),a.right-dp(1.1f),a.bottom-dp(1.1f)),
                radius-dp(1.1f),radius-dp(1.1f),p);
            p.setStrokeWidth(dp(.8f));
            p.setColor(orange?Color.argb(62,120,40,0):Color.argb(48,111,119,153));
            c.drawRoundRect(new RectF(a.left+dp(3.0f),a.top+dp(3.0f),a.right-dp(3.0f),a.bottom-dp(3.0f)),
                Math.max(0,radius-dp(3)),Math.max(0,radius-dp(3)),p);

            // A soft lower reflection creates thickness without a dark metallic bevel.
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

            // A softly illuminated pearl/lavender glass tray, matching the reference image.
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

            // Soft white outer highlight and faint lavender inner edge, not a metallic frame.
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

                        // In standard light mode, use the real button artwork extracted
                        // from the supplied reference instead of approximating glass in Canvas.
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

                    // بازگشت به عدد قبلی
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

                    // تغییر عملگر بدون تکرار عدد قبلی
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

                // ورودی جدید خالی می‌شود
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

            // نور لمسی پشت شیشه باقی می‌ماند.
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

            // سطح انتخاب‌شده؛ اندازه و حرکت قبلی آن دست‌نخورده است.
            p.setColor(darkMode?Color.rgb(66,49,38):Color.rgb(255,225,190));
            c.drawRoundRect(
                new RectF(pos*half+dp(4),dp(4),
                    (pos+1)*half-dp(4),h-dp(4)),
                h/2,h/2,p);

            // آیکون‌ها و نوشته‌ها روی شیشه قرار می‌گیرند تا کاملاً خوانا بمانند.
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

        // تاریخچه Undo/Redo محاسبات ثبت‌شده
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

        // وضعیت انیمیشن انتقال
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

                    // هنگام انیمیشن، دست‌نوشته به سمت بالا حرکت می‌کند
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

                // نمایش متن دیجیتالی در مسیر انتقال به دفتر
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

                        // اگر انیمیشن در حال اجراست، نتیجه را ثبت کن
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

        // ثبت نتیجه در دفتر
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

        // ثبت فوری نتیجه، مثلاً هنگام شروع دست‌نوشته جدید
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

        // شروع انیمیشن انتقال به دفتر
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

                an
