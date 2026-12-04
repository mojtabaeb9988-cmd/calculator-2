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


        // Photo-based glass keys extracted directly from the user's reference image.
        // Chunks are joined at runtime to keep every Java string constant safely short.
        String joinPhotoChunks(String[] chunks){
            StringBuilder builder=new StringBuilder();
            for(String chunk:chunks)builder.append(chunk);
            return builder.toString();
        }

        String photoGlassData(String key){
            switch(key){
                case "AC": return joinPhotoChunks(new String[]{
                    "iVBORw0KGgoAAAANSUhEUgAAAGQAAABkCAYAAABw4pVUAAA6zUlEQVR42p29a5Bl13Ue9q219znn3tuvmZ4ZYBoDYkjwMUOADwAk",
                    "KBAmREqibIqSqZiS5dCynHISpVypVBI7FaUqVcmvxKly4h95VJxKFaM4FkuyzYqcmIpB8QUSBDgEQGCIF2f4ADCNme55dc/07b6v",
                    "c/ZeKz/2Ps97G6DcQM/cud333nP22ns9vvWttWj7yg4AAqBQ1fBYFeWXNv/s/Lz8LSUFlOI/4rNU/wKB4su0+XR8D61+Ht+s9RsE",
                    "AERofikBpOh8hXeqXvNzfZWfq+X/f8HXl7er4RJV43uU90CtN6POa1pXEn/IVN0s1c9Wf9cP24vYEBQp6nfQ7tpVS6Vvsy7dC6uF",
                    "UT7feeO3+/fPKY+mYOgvKkwQqLFGIEZ7PZu/TY3X1I+7X7a5UgQKS1fu8sbGr07FopXVIIzmXZaLWYtCq4ulhkCpcVHlYyKaE6Au",
                    "kkrn/YgWyhjNs9r+Jy0WkP4bSzbcUVcNkHbekxbuHyLAVkcL2pQDiA5ZfMxppLkLa38Yxctc+JsdZTN3i3GbKQEwAFIAdm5vUfv9",
                    "Ou/liJAD8KoU5RouXbX9Wm2+nxKUBNCwTbSzGF3ZaWdTVfdETbVPb7eAsEoLtn1LxFo9pVoebWrvbgofplGS1SVpxwZoc5OH46dQ",
                    "cDzCCiWqP8AAlAKwABkAqwDuIsIqQIarU7PA1tQL7QEMAWyBMATIQ+GINAqofAutznjznKtStFdRzcQXULU+CijHz1KIlquvYKZ5",
                    "zROXmqix6ctV1LBetr7+WgjUkYsu3H1txbPoZNTrowvsAAEMMBiqSgAsg1MQrAImLvxdFATRJ6INItxHRBsgSsv3o66eptZmzAFs",
                    "Q/EqCNsAJlAMAd2KgvIAnCpyQFx5QyrxmsmAFQCX2oPAcaNpaQ8a54Fpfi0rAROBQJCW2JuOSnixre9A51UuugvctSPNg0sdQVFt",
                    "8LUhRqKuHbUA9UFYJ9BdAFaJqE/ABhHdx0QbxNQnojVm2iCiFTASmhMIhz3e1lcFlPZV8SCge6o6AbCtqq+GvzGpThBoF9CJKpxU",
                    "2kuhEh8xAFng5TWUiZaOzZzirLUFUxAK6WKPzs45jlFSVBvSlkEnWmz7WnufqKnsGt6SNpQiWQB9AMeYcY8CZwj4EDFtMHOf2awZ",
                    "QxtMvMqGLBNZYkqJiInBNGfb673auDCBYk0Vd4SToE5VhyJ4EEAlIAAvAnRRFZsiusOMCQCnIioc1VIMCzQaM+W4LJXukfCY6/Vr",
                    "hgrNk8zK0T411Wx4kZ2zL6oLTAi1Dk8ZO1B1VGmB/xpFUR6WYCcIhEoQAN1DhLMEPGCYzxqm08bwKltjjTHWGEqZiYmIK9tC4aRS",
                    "63oODSAMBKbceKIqgK6q4A4InKg6BYaqcj9gLgA4L6IXVLEJ6I4yTUjFQaEqFOQCKe0dhACVUh0z4me01f7iwCWsHrVtdHR7dc6W",
                    "6yKfkxYrM2rFCVTtCiKKfwcZA7Bg9Bk4psA9IDpLoAeM4bNMfNomZj2xPLDGMBhMbMCsVJ7YpqUOxlbjlug6JfVuJAXU1EbOBEfB",
                    "KMNCFKwkAqxCsQ7gtCrOssEFEZxXkQsANklpB4KJQp0yFErVonN1XIAoF7BqXGiKirRWWdra/VS5w9Tw2ylE6h0LotqKhLUZmRNa",
                    "R7Lc+Id5x0RkVdEn0DHicCJAeMAYc9YYPp0kdt0YHhjLhpmZOV6bzm8IEUBUICJQUagKRAERqW6MiEFMMERgZoAIzARiqrQvNU56",
                    "pdqC1zUWxa6KXILigoicF9ULpLSpKjuqNBEVpxqUV7Av5WIr1EulJ1uLJbUp11Y8pwsCw1acQC1/u2sz6nhcF0YUOh9KZABOENO9",
                    "BJwF8AARn00SczpN7XqSmgEzG2bilrbTCMcIIKIQrxAR5IWgKBy8d3DeQ53Aq9TXrEEgzATDDLYG1jCMMTCWYS2DmWFM+J3GZuJo",
                    "b1fgMQDROhSnQXyWBRcEep6UL4jgNVa6ocozqKiyhpNRbnZDEAFMXKNK6zMH/0o6bn9nvaOHowvi2qbfrB2XVltGFIsDNALQC3ED",
                    "fZSIHiPgfmPN6SSx62lqB0liDBniJhYTdl3YeV4E3nkUzsPlHkXhUbggCBEfrk605VIG++mjhiYQl55YOC3WEIw1SFKLxBrYxCJJ",
                    "DIi5vD8mAgO0AsLAEK2DcZpUz6roK0T6pHh+ToAtEE8JUJKwKaIPBVO6yBSur443GETSidXQsc1VHKINnxott7V8qAvOAHWClqjh",
                    "LYABEd1JwMNE9Bliejix9mSSJYM0YWNsvQKl0FUUznu4wsM5gXPxsQi8E6gXCAQghjG2cnk5bvDo9IKoDt6aUJVG1ebzArNZDiaG",
                    "sRZZZpGmCdLMwhgTlT4xAUyMFQUGLLSuLBsqtEYQC9FnAbqmijEMOeNJpbSbRMHQK0CsgNR2Lsi6E590gg6rHV+5qZg6IUQl2fqY",
                    "NU+XEkAZEZ0AcC8x3U+Kx4zlj6ZpeipNbWasYTZtuwQFvAuqKM/Dt4iHSPQkCWAmKBsYCotmTLAJzAzDwcuj+oprdSE6h8iqUhBM",
                    "FPpoNMV0kiNNLbIsRZKFU6PBr2MK0l4hcKqkRkCWgTUAr6jiNVW+IYwZkWgZpzAHe6ctFFsrz1NFWthXqacJBFvaiS7mULsFNeqr",
                    "EWykdghfyqlSUQAeI+ADJrH3ZllyPMtsZq1hrWBujYYZ8F4hXuBFQERIUwsvDOckemlB5xvLMMyw1sIYgJgjPEG1nevqAQmxgxOB",
                    "9xLgCak9MRGFF0GROxTOIc8nSKYmnJpeGtRZOIkMICPCKRjOQLohXl8m4ElVfQ7AFhNNgxfWFApVwWJ5cdLUMkqdaE2DDdFugDIf",
                    "+Dfiklov1moKPSK6C8AjAH2GiB62iTnZ66eDJE2MMcRaBlYSVEf4Dm9tLCMxFiU+JaJw3sF7hWEDmxgYY8CkC/Slor2pGm6GCbYw",
                    "BVd7zPsgHBUFGUICRi9LIAIURYHpJMf+wQR2mqPXz9DrJbCJDUIhyphwEkSrgJ4Ur2vMbAGcE5EtIkzD4Y8qq7QbnbxLrWmqO6i9",
                    "rEpGDTXUAsU7eNQC5KgH4C4AjxDRZwA8Yq051e+nWZolXIFyqvASXEOVsILGBpeU2yYFBkAC0wAnm0mk9o7qxFs1cNdx5ksv1Nhw",
                    "2kQQnINoeA0zkiQIYDrNMR5PsXf7AJM0wWC5h14vhbXEIGYGVsCaQsiUsRYznxORLQBTAlWpKqagObvJCYWi2oFax3JWqZshrJ11",
                    "bbrEncMSTX44GRROBkCPJKk91R9kWZYaLrOEIgr1Cikv3ppgA2hB4qmpOTt+xOHZgIYItMynvHVSgxlgYwAliBeIBheWDWNpuYc0",
                    "S3BwMMHoYILpLMfyUh9LyxmSNAEzMRNlYD3lgUfgOSbn+BxUtxQ6RURHROeC9EMReFXtYFl6CEg4l+pRUiAjog0AjxDCyTDxZGSZ",
                    "4RLUFh+8JwKqGABMh6UD2hlgPSyD93Z5vZ8nw1S/hzEMQ4D3HuKDiklSiyNHV5BmCW7fOsCt20PMZj2sLA+Q9RIYy0xMmSE6paqP",
                    "iK8+83sAtgiYSQsV1DnToapzeRZ72M1oeUqa3kHtfVkAJwA8DNXPgPBIkphTvX6apWnC5cKKVzjnw03HoIx4HubvIgKt3VSF12Um",
                    "bjGG8/NkcJtqo5kaiHsMzAbMFGyMKogJKyt9JInF7Vv7GB2MURQOS4Me+r0UNk3YWJMZQ6dU5RH1CiU4EJ5WxVWFFu1joS3vUusA",
                    "rAJyba3tDr+DVpgfUgIDAPcCeAzAw8x8KuulWZYlTNwQRuEBDvqZKARq/8Zfqn+hjHdJqGhLqhaJHpoODYIh0gjVKHq9BMePr8EY",
                    "wv5wguFwjLwokCYpsl7CvX6aGWNOqbiHVXRPVa9CdQjV/aAJ601eJagWfb5qIw7ReQ2l8zqDVCkjwp1EuB+E+5nNyV4vy7IsZTbB",
                    "wHgvcEU4sDx/Dua3tupiIsOiBcYclgM6JIPeVcBvTSvROTifuQxaBTYxOLq+CiaD4d4Ik0mOPPeY5QXywvNgkGbGmJNe3P2q8qoq",
                    "tlWRC3QKDegXGg6UVva6/fm2vtlaFZRobeuuAnybAdgA8DCIHiOie7NeOuj1UzYc4WdRFIWDSsAhVEPcy4Z+nqT8orRY0FKib31A",
                    "9G2eo85pa6aVEdDjxUm5+GuisMbgyJFlQIHh3gGKooDzHnnh4ArHy0v9gTV8b0H0mIjsQeGg2FLVmUoUSXQeKrdD22th2xyodu63",
                    "s0WtAieI8DAInyHg4TRNTvT6iTXBhof4ofBQH2MbBow1YMML5NDmmzQRaVATYa59966hoA7QWbvw9U9LVdfkS1WRe8M5pmhplRaQ",
                    "GBowDBvGymofoorh/gh5XoDYQUTgnNjlpf4Jm9iHyRdOVBxUn1bVqwotNF5OxIq7h6OO1JsZw+72ItIAwxD1AbyrshuG7+r10ixJ",
                    "DFF1MgIk4X2Iuk1qYQzPocXNT6NF2SVdiOMvJmLovPO7ENjRRmaxoT7qeLidmGspBrTJf8YYDAa9EFfJAcaTGZzz8KLkRLOVpd5d",
                    "1pqHvcieF9mGyp4qnCpp17PSBj1qzu19C+fSAjgWIfT7iOhklqVZmlouVZxzAlc4OOcAAL1+BmPMvPdDbZqSNn3ckqOjb6G+Gp6G",
                    "4hCypP4cTAFtMzNpPs8VPks6r6VwSpLUoNdL4X0fzgtG4wm8V6gSq5dsaal30li+zzt/VhVvqmKiqkWZBm769NrIItoys9c2ak0Y",
                    "hYgIfQD3gPAQgHemSTLo9VI2Jiyec4IiL5AXBbwTDJZ6SDPzliq/nTZ+Gweq4be3wqO3s0G6+AOpEURWgqH5o6kaUlcSA0kqaVAU",
                    "VHGaWLg0hS4piqLAaDyJB7DHCgwGg+ydxvBDzstFFd0Jp6SxlbRGICgCcrbL060FVN2JBfQYEZ0BcMZYPtbrpzZJTJUBc4Wv0Np+",
                    "P0Wvl7SOYVvI82tEoE4cou0F1HaatHkj6CQNuj/Xt7buh55GjcBkibGqBve9hCo4Bo+p81D1WF1dxmyWY3QwKjkGFqTHBv3sDDGf",
                    "gfebqjpRRdEyDYcHhjXNp3NUwukAHgJwOsvSfpYlREQRKQ0wdp47GGPQH/RgDLcgg7ciOlPHfuncyaiJ4CUlp6WPSOcpSTqf+Jmj",
                    "5NCC9WhgZSLahswVEAgoepOgIKA0tfDeo98jrKws4/qNXYzGExAZUmifiE5nafIQEV0EZEdVXetjO3GJbbIQFugBC8IxIJ4OY471",
                    "emnwqgD4XOCiL+5FsLQygLVm8a7Ujm4+1IDrHP1WFfCiEKcVg4UO5SK9nUDizWtHdaEBZTTY/BUaG0FC8hJOAAeLZo1BmiYQUays",
                    "DDAeTzEcHsAaix5ldjLBMVWcSRNzhog2AZmoomih1aV9bBv1tiInIlLVPoB7qHE6bGIIFCJx70NatSgKJGmCLDMhGpfDmanaWfCf",
                    "J+IWCd++Il8sYNl3ctWl2qq4KZWzoG0qTksg0tEW1OZmSoxXWEElhZQJ1hhYYyCJxerqEkajMSaTCYwxJFb7AE4T0ocSSxeJsKMh",
                    "PtFFEaxtbWLVJsErnA7CGQBnrDHHev3UMnOA0p3AeUGe5xAV9PtpSIG22RxzUXRbXbRJZC1bQqjUlHcC8dLa7aod4VLHjYsQf+nx",
                    "U8eZQyM40xatr/OWilYqu7RlrPUTzAyTGLAI+v0ellf62NkZYjqboU+ZzVWPMeEMU3KGmTdBMlFB0QYrgvtr26lEbSruPrVsR9JP",
                    "UkNEgPcx7eo8vPdIrEWS2gXsflpkbWPaES3SdSsYjMY0ME4E6nUhCNkKYnXBwrZc405uRBqFRE2JEsDQyH5vA4ElaaJMLTerHAwz",
                    "jCEkicHy8jL29kaYTCawxpK12s/z/LRheihN7UUAO4pgS1rBsSp43toHNJcI6yCcIcIZY+hYliWWuV4450PcIVrHHC1fgLAQ1e2S",
                    "o4lqFLT6lrANQ8SvVZBO1M5lqrb1f51Pb+/8Kiqmml/LHBZcS15VZLuUGq16XrsbpTb6Em1RmYMxHDKbg34P/X6GfJZjNptBRKzz",
                    "/lieF2eKwp+B0npVm1N6cjF654W1N6EOYwPAhwDck1jbT1JT8fXVhxSs9x5MFBgbfEiFRwU5LzodJeUIYfErDla4WREJqiZiYRUE",
                    "81Z4pTbAGArfzASbhkwhKFKMIAApjAmZSyJqJdK8LkgHaDwdUVIabVvpIpeUozQxWF4aACBMJjM4J+S99J339xTOfUhENqBI0eCg",
                    "aBNcXFDJY0FYQ2Cgr6Vpaji6e2Ug6JyD94JeL9oOWswzgjZ1cRfW11aiRhFUoU0Mbu7s4aWXLgTdbAlSeNx/31msH1lBnjvUJWHS",
                    "drQaqpABsGWoEq7f2MHm5hZu3tzFeDwBM2FpqY/jx47i1KlTOLp6BGwoGHZtgJqqc95WTU5oEtHDpmNiwBgsL/XR6yU4GE2RFz0Q",
                    "W+O8X2PPG8bxmjFssYC9YLuBb8yBWwolAn3DbJPUVJZXpfauAEWa2gpir0vimrtKG2SWBT9v/EoIMgv0+im++73n8d//D/8YSBgm",
                    "IYx3b+G//q/+AH/tNz+NwnmI14XAVUlTIgZsYnB7uI9zz/4Q3/zm03j2By/iyrVrmM1yGCL0exnu3jiBjzz4YXz8E4/gkY9+GEeP",
                    "rKKYuRazkAjtIoMSsaX6uiUaFqZQ69HLUgwGfQyHY8zyHIk15Ems975fEPWJrC1xMmoUMtk5HR9ik9WgsmgtsdaW3hOoFEjwegIt",
                    "x0QAkeaSLarBFkjkW7IpnaBYbdQwmIqQ6jUJYTrN8bVvfBsvvvojpP0esizFzpXX8bVvPIFf/ZVH0e/3MD6YgQ1XDkCTcUkQJGmK",
                    "S5ev4U/+2Z/iD//oy7i8eSXk8k0KEz3FnZ1beHNzE08//Sy+/P/+a/y7f/t38Hu/+9u488QxuFw6pDR0rrdhtyo7EqTEFBiSS0s9",
                    "EFPwRPsZRGC9lzVm2XBOVo3lIQFF84zYZl6KavtxkojuA7BhrU25YSB8tB8AkCQ120+7ZcAS7IJIfVJEgz5nahTDlDwtKIrcYWWl",
                    "jx/96A2cP/8SbJZhZXUVxIT+0Tvw9DPn8eOfbuIjD76/4wg0YxaPpUGGy1dv4h/9z1/EH/2TL8GBMVhdg7GMtZVlLPeWoAD2p2Mc",
                    "HEzhRXH96lX8g3/wD3Hr9h7+87//d3FkdQ0udyiZfVReZ3TRVBfYy8ZzxjD6/R7SxGKaO3ivRNCUWTYMy30e/gUQrhsmRzVquNCG",
                    "WIDWAGww86qxxlSUhOiNiAQDlqRJMLRa8u7b3kiziFRVAa/wQkgMV3XdPnJkBCEzR2zw7ae/j9c334S1FG2VQ29pBRd+8gae+cHL",
                    "+PAH3wdjGUUhMeQIH+S8Q5ommHnBF/+vf4F/+k/+CJwuwbJFxoLHHn0YH/uFB3HqrrvgPbB5ZQvPPPsifvDCi2B7J6Z71/CHX/zf",
                    "8a7Td+Pv/v7fgnoO/K1YhKPR0WgVJWmjiC26zGACK6OXpsiyBKPJDM45MFsjQqteZIOY1yBqAQSHSLvwe51KLQtq+sawNdZQ5QtI",
                    "gNlFJCCextTFOosL2Vs/k6jCnGpgn2jtZpaLuT+a4KnvPoPh/j5W1laRGAOCQIjhplN87etP4HOf/RTuPLGO6WQEZo4qEXCFw/Hj",
                    "q/jat3+Af/7HX4YXQtrrYTa8jc/9jd/Cf/lf/Mc4depYw/ATfvKzK/jv/tH/iv/nK49jcPQE9q78DH/yJ1/Gpz/9SZx9z7sw3Bsj",
                    "IdMORBv8tS6XrZl8szZBlqZQBYrCw1pD3qtllj6z9onUUoOHLBJT3nXdH1mAVkHYALBmDFvD1CrP8t5XLh5Hji1ogTCU4nczX0dx",
                    "Jwty5+G8VC5uUXj0+hleePECXvjhyzDGYDqZ4sEPvh8f/sD7IS5H0k/x9Lnn8IPzr8JYjnmYQHYrcgdrDaYzj3/1r/41XnvtDawc",
                    "PYrRzjYe+OB9+Hv/ye/j7ruPYf/gIEAb0xkmkynef+Ye/J2//Vs4eeIIxsPb6K/dgRdfegnfffqZuGmiC95gjFArZ0NzHrhGOCLg",
                    "XCkIkWIkChGxIromXjZUdFVVrTZcZ24U6xNRsB8A7iNgwxCnzcqNwMUNi2gMR5IzFlxQTXFZ2MVBAfFlpB8yjIFQQHj8a9/C5e1t",
                    "pL0+JuMJfufzv4a//vlfB3sBEePa1ja+8a2nMNwfI0kTFLmLAnVYGgyw+eZ1/OCZHwA6A6GAn03xG7/+q3jfe9+J0Xgc1C0zmLhS",
                    "QfeffR8e/ND9YO9wdP0oDDm88fomnFMYy2ETtliSLTey8uvbIWmwl2magIki50vJe0lFdMOL3iciJ1U0VYkhqmoZLVbCNiCsArpB",
                    "zKtsyLRSo3G3IJLemHkutVrHFNqCFubyqlpXZTrvsbzcx5Wt63jyyXOYeo/MC46vH8P9978HxiRYXepj9/ZtmMTga994Al/4G5/D",
                    "A/edxb6MItApyHopXr14EZuX30TSS5FPDjBYXsb73nsvjAGKwsGwDRsrlgfkM4e15SV87q9+FidOHMeRo2sY3r6FD3/g/ZhNXUXK",
                    "rnjFqu30AdX5eW1lPYPtsUlgaZaaRRXGi6yyyoYqr4qqIRWwUl302XEXLIAEBMvcOANUwguRDkqHqKvWKVmY+p6DUFQFWZbga088",
                    "iYsXf4YsHWAyGuHRhx7E+tGjOHJkDaffeRo//dnr6K+t4EevvIrvff8FfPDsGbAxkdlOMIZwefsqbt8eIrEWPp9g0D+CwfJSjK84",
                    "AqBBnRIHu0NE+K3PfQa/8/nPVNGsF0I+zePppToX0yTdEs2j2I0ay8rOmuCAiAogRCxqRTTxIpaZqIKAtKxJ7DJ+Is+iu+BepP4w",
                    "pla3ggrJ1Xl+my5M2FGVnexlCUbjKb75radwa/8ASZYBIPziLz6K9fWjWF0Z4GMffxhZagDkYHeAJ775BK7euInBUgYnDmQCY+T2",
                    "3j6mRQ5jDMR7JGmCJE1alB+Oi6VVIxigyHNMxznG4xlGoylmk2kANrV225sZxDrWQue5dn4v8AoCAtDC61RJo/1swoh8WP0u03wd",
                    "eNOgG8PtFIR2MV7q5FfqbkEluMeG4b1gaamHl179Cc6ffwVJmiKfTrBx8k48+vEHMej34JzHL3/qE7j77ruQj/aQDlI8c+4cXv7R",
                    "j9HrZ2DjAeOrhfXR3qiWNWocYXNtUXuq6CleS6mGuYxgGwFuDWZqyzvUJr9qIVsmAjyxBKOM6kUkxDW+FBCV0YOiS5aj8j/ilqCk",
                    "oT9DXR7P94NSbZKjsLAGjuqdyRz++Pp3nsLm1hYGgwEmB0M8+gsP4ez73gXvPKbjHB994D488JEHIM6j1+vh6tYVfO/cc8gLh34v",
                    "hYpvVXdpe9U6+Jo2Oi60zULNaNE5ZnoT9RXUQiqPSZe3W1YFlwZbGuhF/X7tx9yEl5s0jHnKTBsKZ4rlBI3DUPZe0UPzs43+UpFt",
                    "3u9n2BuOcO6p5zDOHYgNLDM++YmPYf3oUUymOQ4mMywPUjz8Cw+jP1hBXhDIMr7z7Sfx5pUtLA+WQ9cSAtIkDbFRBZM3qnSpk1LW",
                    "Tn5FFa3t31h0kQ5TXdunovIpVRu9XUKZQpnxrEoz4iaRlgoLkMZcOQI18q3aAAbLErH51lvUYmXrW7Yro5ab6L1H1h/gie89h1de",
                    "vojUpvBFgZWVVdwe7uOrX/8Ohvv7yJ3ijmNr2BuO0Osv4/ZwH7a/hhdffBkvv/Rj3HfvvUgo2InV1WX0UgsRgbUJZnmBWVHUrqnq",
                    "XC6TYyl1lQpgAnmBc1Lpf7S6+dBc0qsFbEZXqMwEeu9j/Uk4AdK0R1rjYqpN6ETbJPNFPaLqpFI0itTqMrUgIJmvNCnPn6jAGILz",
                    "gse/+nVs37iOZLBcCfR/+d++GBaCBIABs0VR5BjNHIxNYbM+Rje28NRT38ev/+on0V/uAQrctXEH1laWcHv/FvpZHwf7B7h9e69B",
                    "7wmVvC1WCxH29vZxe28Iaw2cd1heWsbq8iqccxW7sNzNtNBV7CSV4s/KiuKKWkQNFdUkzUVg1LYpDtRmEFZUmLahKIstWx3nGiqB",
                    "9DDGYH3OnXNYWhrgzSvX8fTTzyF3Hv3Ewuc5puN9DPcKKAko0NQi5qVgk4KNBRkDshme+O5T+PEbl/DBs++GOMG97zqNkyeP48aN",
                    "LayuHsH05i4uX74CL4okYag6ECVVmXSapfCi+NN/+Ti++9RTWFpexWh0C7/8qU/jd7/wW1DxcE5riCh2P6MmBUkblYJU1wNDEWrr",
                    "Cxc3QS2MtrqqHQO70F8rNZTIXBVTmRVbzDR8C1qhaktHiwiSxOLPv/FtvPbaJWRZCvUCUsWJ9fWweEDogBDzD1BFnjvsjaYQn6O3",
                    "uopXXnoF33/mB/jQB94L5xze/a534D3vfTde+MELUBgQCb7/vWdw9Qufx7H1JRzsj6pCTO8cVteWcOEnb+CffulL+MFzT6E/WMdw",
                    "7ypOv+PdSFKDyVjaBbMd5vzCDgBlax5VzGYzFM7HzdA24FUKt6HobYs5U9mQSAouMRamKvZolSrMXdHimoBm3oAoYFlpkmA8nuFb",
                    "3/oudvf2sLp+DOPbO/jwhx/A53/zs1hdG6DIXcSTJPBmAYwmM/zpv/wKzv/wBawePYJ8OMHXv/ZN/OZf/Ss4cWwNR1YGeOyTn8Sf",
                    "f/VbGO1PkA6O4Jvf/Cb++J/9Kf6d3/ttZGkWEGsAWZbhxs3b+Bf//P/Gjy9ewJHjJzGbTnHs+DvxwIMPgBnIiwLG2HmGI82zairn",
                    "Mq6XF8FkEgWSpo2IX2OtrrbY+EDDhlDNvHQEKlTViap6r0SmJgcEV5U61a6HlcV1A0SNBDuP5fVlPPPCRbzw/Ish6lWBzqb4wm//",
                    "W/gP/r0vQKQINxDhGSZCURRYPbKELLW48MpLkHyCweoqnv7eM3j+hy/jNz7zKRS5w2d/7Vfw9a9+E1/5yleRrhzB8GAH/+P/9I8x",
                    "y3N88rGPYanfhygwnk7w9W88jf/ji1/CNJ9idWBxsLeL3/zcr+Lhhz+M2bSILj6gvpnuaZPbFja0ZMDNHMbjWeAexKRY9IidKgpE",
                    "5knDSW/bEAA+9I/SbVUMRWTVe2GjHCuKeN44dOIQJsBXfaS0puhEiNxXTBKDr/75N3Fl6zIGy32M9nZwzzvvxV/6+EdACtzaGcJa",
                    "G4FAgrUG+WyG5ZU+fuWXHsMff+ndePHll7B+4k5cvbyNJ554Gr/8i49ARXD3nXfg3//9v4OfvfYmXr34I5jeMq5sbeO/+W//Ib58",
                    "5n14x6mTAIA3Ll/FT378M3h1GCwtY//WHt75zjP4W7/3N3H3qRPYvbkPY0xnYzVs7AJeGFU9FIHpNMdoNG7lTyiuMYDtsNbwaPD3",
                    "uPVRqjmgVxX6qqhuq0gu3qtGklqg+jQYFof1Eu2qLNTRrSs8sl4PN3f28OQT38FoFHCnfP8WHvtLj+KeU6cwm87AZGCMDY0DIh7U",
                    "G2SYjme478y9+PBDD0GEUDgFW4NvP/EdXPjxG+j1M+ztHeAv/9Kj+IM/+E/xwfvOgtXBJBZFnuPF8y/gK3/2FXzlz/4ML/3whzFx",
                    "lKCYOtx99734e3//P8Nf/vRj2N+bVPX0zUC32WZJF3ii1OAeHIzHGE0mMWarqB45QNsAvQrgavh39LdUYVvRYmiDNwSwDZU9UXIh",
                    "5A8/N9ZUxr6dljlELAtwLS+C/iDDU8+dx/WrV3HH+jr6/R56J0/gE489ipWVFezv7YHJgCo6T7CoxhjMZjkGKwP80qc+ge9+50kc",
                    "jKZYe8cpXH5zEy+9+Co+dP97wczY2xvhr/+1z+DI+hH84f/5JVx46UXc3NnBNM/hy/IuEPppimPrR/He970Xv/s3/2382l/5FGaz",
                    "KaZThySx1cnuJvLqiL+u8uJGjw/nPfb3R5hNZ7DWNhtCO5DugXQbwFAJrrlWttlLMH6GC80gdSIiTkRUREm8BrynzA+oHsqJWkjb",
                    "jm0JiQLCatTjNz7360gyG5qNicHHPvJB5PkMItLgYFGbtW4YLnf4pcd+Abf/o/8QN27exPJSHzvXrmN9dQnj0RTGGOTFDLdvH+CT",
                    "H/8oPnD2PTj3/Rfw/PkfYntrGwejA6gq+v0+Nk6exAMfuh+PfvxhbNx5J0ajEQrnYa2Nur/J8+0U0VeMw/lGbnnuMByG9xos9Wru",
                    "KsERMAEwIcA1a1aICPTmpetNLi0RMCDgQ4b5d9mYz6aJuTvL0iTtJbDWYjgMFMm1tWVkWToXHKkG6qf4QI6u/G7RYD9EIqUhAHpN",
                    "56CYORSFj/EGVc3ISmSZiEGxg5KxJpYvh0sQr5jlOVzhA4lPAw1VvMDY0ILJiWA2LTCbzUIPlDTFoJchsSY0n5kVMY8Rk29lCygG",
                    "5hq3Ve0sqIrNSsNt2WBveIDnz/8I12/exsrqCmxiYI0p0sRetjb5/5LEfilNzIuJMWNjWQ0bWGvmIvWo43BVVF8l1Qe9lzu8Fyte",
                    "SY0isRajmDJNs6Tj9ikOI7drkzUn4S+Xu7pIn+paiRBEdZRhDMRCSgGQwkG1qJmEDU5wqHzSqsOcKxzyWR76qxBjqZcBFHonziZT",
                    "TKRMKXC7C2vc9CJNxj21iNiB/hlQ4hpuUuzvjzA8GMEmNmwukDJRDmCbCK8y4SoIOVHonV16b3ZBTBPtiG6LYE8ZzvuQajUS7AgR",
                    "YTqdod/PYGMAN6ejaL4Gu87dc5V3NmxCD5QyYOyiEk0ORSexomg00K1O4nwOJuT/OTJmBCLU0OkMZm1R8+kQ131hpVzkFjAznAtu",
                    "cu4cdnZuYTbL0Rv0K/QcIAeiPWbaBmhIIFcR8GJxltU297uUsAMo2hF13ot650li/0JrLSbjMabTGZas6UAr1O3Re4gDFppQSaNH",
                    "dBMbazQ57fbibTV1qOCdVoA1b4ipRT7r9gqaRxa0ZSpK4cRmPFyna5kpusaBcJFYi+HBCDd3bwGgwJqJySBickw8IdCEmVwz3dHu",
                    "YtpAaBve1p6KbovKnoh4733VVCyUcQlGB5PQsaEDqCEGkXWbPWr8FxJCxKi+S1Z9NTKC5jtKVNC11N0VQkZP6tZPWrPZqZMqq3Yz",
                    "lSkAqlMIZVVWSeIre9F3UdkuC55QcdOKwlX9uG7cuIXbwzGSxIJjJbJh8gTsEdE2EfYAdSCt16GM4zBfAKNQzVV1W1ReFJFNEZl4",
                    "79W5UPZsTaDdj0YTTKezGqZvJqFikEgdFdTt185ROAtw/QpxVmkDcSVDvqquapC268qpemPUwojX0dgMaPQkaGtJXZCK1tb1pFmC",
                    "LEsC17kowEwYjSfYvraDonBI0qTE/pSIJkS0SYQXKXTTzomglascbaedM7yRcwboriouwstFgpxm8n0gwKRJ7E84Hk+wfzAKzb1S",
                    "W6Odpoz742mIxOhQ7kZ1Q4JWLSF1ypYam0Q73Yk6BZplB+2FrSDRbtJfpVS1LkfWVq14g7yk85Vf5e+lmcWg36sAxPJzr13fxY2d",
                    "20G1G1OmhR0x7TDjIhMugrBLBEedWSvUrg/RZo93BTBRwaaKPu+9v+S8n4j3WhQFiqJAmiYwxuBgeIDxaDoXQFEzTUvUXpiubWkU",
                    "5NCcvmrvTKm+per+2aQdlTEVoX06GZib1lA9phqFrnMV6KCzcYOIgJnRH/RhDGMynqKYFTDMGO6PcPnKdeTTAsbaaCdZmWlCwCUi",
                    "ep6ATSJMmErKBTUBl0BFxVwlUggQFdgR1Yte5KLzfseLOO8Fs2kOqKLf7yEvCtzeG4aajW4tCKOV8u0SKuiwEJ/a+ZNW94aWXkeH",
                    "ydFRMY1ArhtDUEc1RJC7lR8/zIZkWYrEGkwmM4zHk0AUdw6Xr1zD9Ru7IENVs2Y25Ai0o8BFgC6CaYeIHIHBlaqu1Ti3YOP2YVGE",
                    "QvdNEalPiao65zGb5kitRZKmGA73Mdw7gHe+42/GHc/UkYLOkyMICwtF20WeaMUbbd2+AFlupBUOy/PTIYnOFuWn2TnbhPKL2SzH",
                    "cG+EWWTI37hxC29c2kKeO1hjo2YwysQTQC9B9XkAmwSagEibR7Z7ktveDFp626nqjqpeFNFwSrx3ipAnKFyBfi+DeMHOzi5Go0lF",
                    "xG4zTNqeRK2qaGGzgPkmAoT5iFPnjGw3AaSd7hB11S81QiXt2M9uEqnxmEOfkyJ3OBhOUBQ5rA29GX/2+pu4dWs/Iggo6w0dM+2A",
                    "9CKAiwzsUBjB1JzK1hllUXGjdYEnHm0JsCkabEnh/MRHg5HP8tDgPctwsD/Czes7mE5mFRudGmEJNbyuxY3KtEVCWESU6IqpKhAt",
                    "1VnFMDmc96J1g4YFp4PQLlxvZLSZQs9gZuSzAkVewFoL5xxee/0KNi9fh1KI2K1NkFirzDQB4ZL3+jwzbRLThGKlHMVu3N0UNy9G",
                    "ZVvlxNUp8V4uevE7znlX3k2e5wEeYIPd3Vu4eeM2ZtO8MVcjupyNwS7haP487fp0nntKmG8cox06WLN6VtuG/rCKiXk9prHwhpBm",
                    "CQaDHvr9NFR/iYAMQZSwtX0Tr71+Ga4QpIlFlqbI0hTGsEus3VHRiyJykYh2COSasVC9K+oraRRpdElV1W5VVUxEdVNFnxfv3/DO",
                    "jb0XAQfmoXMOWZbCOY/rN3awu7OH2TQPsQJqA88mtAYvPakFPckWxgCHN48BDusye8gqt0qrsei0NphKSWqxvNzH6toSlpb7sIaR",
                    "5wVEQgZw5+Yt/OSnlzAajZH1UvQHGVaWB7CGJUuScZKYN4qieJ5Am0wcTkeTk0BdX4a6rTW68y2aUAp2RPWCCl4l6F0KpMycMRt2",
                    "eR588zTFZDrF9Rs3QYZxZDW0WS2jYKhGkraAKKC/TrQ9oq8zn0QbnYHmfq9UM6TzRaf1WIIG4ZtaR6meuBaDU9Gq60/aS7C81A9d",
                    "rTnYjcl4FoSRGOztHeDiTy5hd2cPvX4Pa2tLOLK6DFIIMc9WV5evTmezV13hLmS9XvCsmFtubgm5V7ZUqxZ/izsltEMBnajq66r6",
                    "JAFrqmrV4C4i9IiJxHnYxMI6g/39EYh3AAVWVpaQZUkFStanIyKs4uFiVe0CRmfDC+sOCyg5urqgZdOiHPMhiZvOhCGbWPR7KfpL",
                    "PdjEQn0YFDA+mGIynoGYsb8/wk9+/DquX7+JrJfg6Poajh1dA0TVFfns2PraFoif3RsePMnGvM6GJogTEUsCO7W0Qf3IaqctaXMX",
                    "do6+U9UbgD4ropaIrCgeZcIGgRJigjiFtQmKwmPv1l6swPVYWV5C1stCrURM/Zb5A/YhzyHk4bwP2TztCKfZw2vhRMcFdAtatOY6",
                    "F+aUvDJrGEmaoJ9lSDILopCIK/IojOkMbAn7B2NcvPAa3nzzKvr9BMdPrOPY0SMQJxiNx+7EiWM3BoPBs5uXrz7unH92aSm9QYCr",
                    "p/xQWbbWqt2IExwbNKBO3cMC1qICmKliW4FnRWSNRE8KYY2IViiwiqvq3ImbYWfnVmiqf8JhRZaRZVms3OVW45aECcIM8gz2YZCL",
                    "iLTnTM11FTrEHtNhPXl1HlKJ9Rs2MbHxfgqOdrEoCkzH0+BRxevZ3x/h4k9ew9aV61hZXcI992zg6NE1HOyPMJpO5MTxo+Pjx9Zf",
                    "u7J1/cmDg9GzvSzbZmBGTBqSXg0UY1EZObWa8S9WWe3NRarQmSquqeIVUbmPQj1iCiBjZpbYVjxJLCZ+ips3b6HIC9xx0mN1eRm9",
                    "XgabWBhj65KHmJVL2cBzSDJ7IXjfbCRGLSic5loy1W066NAJzcHvN3HUhU0MklgpayyH/KrzmE5nmE1ncIWLfV08dnZu4ac/u4Sr",
                    "12/i+PEjeP/Z92BldQnXrt7E/v6+3HHi2OzUXSevXr22+8q1G7uvJElyzVgzA5Oacs4JU+XUtByaBrfQtuaFHJIb6DwnAMYAXgPw",
                    "pIiuqaoB9BQUGTFXHm2SJlDJsbt7G7O8wB0n1nHkyGolFGttdAG18jyIQl2fuvrjvITyZ4JCiBoDHMtuc9xGBqLfK6rtQWHMSJKQ",
                    "Kk0SC5Nw1SHOi4a+kdMceZ5XfN7RaIytrZu4fHkbw/19nH7HBu6/771YXh5g881t7A/35c6Tx2f3nNq4MtwfP3t569qTongtTewY",
                    "gBg2obN3g2xI7eg43EncTPUcwwbdhYgatSDt5pPRk3EK3FDVZ1XV+pCme0RFT6lqBjCDQuMYmyQAFPv7B5hOZhiPpzh27Aj6gx4S",
                    "m8ae8HU1FlUTFeKUmuiZaSNZxC0AspxrSDUCTAQyDMuAZQNjbRCADdN5Spe77PvlvUcxK5AXLpYFCPLCYXd3D1tb13D92i6ICe9/",
                    "/7vx3nefhjEGb17exsH+gbzj7o3ZXafuuDLcG5376c/efHwyzZ9N0uQGoM4YU92bobImk1vAKzqF1baJH+kcS1rnIt+mPUEYY3oO",
                    "Vdc3eURFTqlIFtIPDMCHWU9gzPIcW9vXsH9wgOPHj2F1dQW9LAqFuO5HVbHBcTjFiJrocTllp4RpQuefMm8ThgDUuFZVyeQlzrxy",
                    "YcqPKpwrsD88wLXrO7hx8xYm4ymWVwa49957cM87NjCbzfDmm9sYTyZy6q6Ts5Mnj1/ZH43O/fhnm4/fHo7OpUm6TcDMGKNsQg+t",
                    "qjKLuIFoo+H2tro21Jgq0M4zSdcVpjozGNm/Uyi2oDjXgD4eUdVTIpoFqhLFHDYjTRN457E3PMBoPMXa2hqOra9haWmAXi9BuaMq",
                    "ZnN7KimaNfVzwSVxwOsYVWWXqEILV4ckzTHfqrEk28cmngVG4zF2dvewc3MXBweBcXjixFHce/puHDt2FAcHI1y9egPeFXLqrjtn",
                    "6+tHr9y6NTz3k9c3H7+1Nzpnrd0CYcrGaDmaw0ShlDakmTCjjrFTaMipz88MW2w+FnHaCZgC2AJwrnF8HlbgpIgMxIsRVS4LJJkZ",
                    "aYzqb9zYxXBvHyuryzhyZAWrKwP0exmMtbH66C/wFYdMEpq9E+sNVLmdzJF9HyDzySzHaDjC7q097OzsYTQaQUTR62dYP7KGjZPH",
                    "sbw0wM0bu9gd7gkT+ZN3Hh8vryxdvX7j5rNvXNp6fHgwOWeN2SKmKTOpMQQbZ2Yxm5DG5RJo5UZ2Ulu5kHnWyaLheI2Z6FJNF2vO",
                    "c1UFYUqgLSI6B+LAzIN+AMC9Cj0O1UxVudn9ILEWTKEz3Y0bt3Dr1hDLSz2sri1jdXUZ/f4AWZogseHUUKMkrk52tU8SU4Oi01AL",
                    "1ShYhBYXeZ5jMplh/2CEW7f3cfvWEKPRONS6ZwlWluN1LC9FmP0As1kuvV4yO3bi6M3MJq9d2br28ta1m0/OZu45a80WEU+JOXhU",
                    "MVtoIlQfVFWd/yBuTMxuwUeLm89gUd1UuesO8cFUgSkRXWHWXJWvEumrRPQYE31UgVMCyQCtaxqrOm6O3dwEt/b2cXtvH1maYDAY",
                    "YGlpgOXlPvr9LMwaTBMkxkTaTQ07ELXbMwX74GPeXZDnIec9zR0m4wkODkbY3z/A/ijEGVAgSxP0ejYAhFkCX3jc3hvCi8IQZGV5",
                    "MFtbW7kiXp7bvLb95PWd2684J68ZY28QMAORcmxXZaMgjKmbK5TXW7X9XWDYiaiMQ6iquW6XN8dRbyrzeezYqIuil0uiqiozEF9l",
                    "lqEqbauaPQBO4R9W0EnvMYjjgrmuJIror2EknEC8YJY7TKZ72Nndg7GhWXEvTdDv9dDLUqSpDbEMx8kLje4EAoU4QeEK5LlDUThM",
                    "pzmmsxlmsxz5LA9jWzXMoEpSC8uBBYlIc4UKCjYwliXLUr+y1B+vLC9dnc7yZ6/d3H18bzh6FoprxtgxERyHKcrg2HORq9MRc+om",
                    "CoPmBxN0AVY73/fiMIx1waCthpFnUiiRMlAI0ZCZclX1AAdKkeJ+VTktIuuqOhARAxCXQqkrfAnGWphYciaqmEwLTCYz3No7AGuZ",
                    "7KKqMKaOo2KTTh9qGDXSV6WRpArvn1Qns6x39IU06KAQY43v97Lx0lJvN0nspZ1be6/s3t57cprnzxF4yxgzJYLWte3cFkTslFR9",
                    "N+KP9sloj4Cyuij261JYy1Z0rWi5zm+UKigMU1QQkTKbqSquAKHEAaCXADwAwlmFnmbwuqgOoDClfRHRBgMjJoWqvhKN6TSNPHfV",
                    "87VJ/9FaQbMJuZewBlIr7qqRQJwERAbGGEkS63tZOu710t00Sy/NZvmF6zu3zo9Gkwuq+pqx5oZhM2MmLZsMlE0QwokwFRLAFLKH",
                    "lcA6OQOi+aSDXZRCPTRQp3JCHwHdUoQK6g7UTO+9MvMsCEP3VHVTVS8AOAvoA0J6Vr2eJvh1IhqoqNGoykjD8Piy9wdVEz0jxhLa",
                    "GDXUKFfMxeB3yIIKFWpls0IHBy5TrWKt8TbkMHYN86W8cBcOxpPz4/H0Qu6KTWPsjrVmwoadYQ7CMFEgxGBLMGSqSXTlzK1Wg55W",
                    "rnbRmtMCcFHrGohyt4o2ENfyZ40KopL1LXVxdhj0rqpEWgSkWCaq2CGiTRAuEOlZQB8gwlnyehqq61AZKIFrLCRsbW1O3VlQZ97p",
                    "IA5tlXC3GoaUiIDG6xZrWZIkHRvDuwK5NJvlF7z354vcXfCqm0S0k9p0woYdM6uxgY9cTpzjBjTCUcClR8UNyKSc19tNTFFDJRw6",
                    "0OXtRnNQo2iFqDPQsSScMYXuCihVGBdQOC86MWx2CLoJ+AtE5iyRPkAsZ0XotIisKtRGlzxFV0Cd/itVg7SWGjDVjitJ6aV/QkQS",
                    "KsXgiNkRYei9v1R4d8F5d169XgCwCaIda3hCxM6w0dK+WMt1qUQDIyPiVsuqcnpp6WE1Y6Kq9XkDAirTHnaRBLQDT1Bj/m1zviBX",
                    "xfRVGTZIFSRBjSgLvDKYNBa9qIJMIaqOSCbE2PFeNon0AjOdUdUPiecNgfShoW8wgLaA4jB65mZXN9NiF9Z1zBBiCAE5iFwoZJUh",
                    "CNsE2gMwiSOJXhTCRYA2jeUdUkyIyTGzgmPH6spwh91PbCr+MkcBMIWhmZVgSlZ7k+HehEyaKYNI4rZtE0HVkPma8t/MnVLruGln",
                    "vlBInVPd2jiOWVYAHlrNByTxCuLCKzkinqjIjoheUujLyrqqyn1R3QBwH4ANBfpQXYPSBkhXQj+vun2FVH3cNTLUq8ssQNgHdFsV",
                    "e4EThW0FXiVgG4qJkhkC2DKgXWZMAokt5r5L48xczWJselWg0mEILi1T+Vw0ERHNm8/r1zalq43eYgYVzTfrmpseHY4GqVRYDGnZ",
                    "RSh2GS2FpVzls5kCfd+oKrMWKuxiivgGoFZVjSpWFXpelVYB7QO6oUpV/qVirBO3DnlFrAjNQXMA26J4VdVvq2Ki4GGEeoYa9okD",
                    "kBPgQNASqi8j/3LnM6Ollppsei4DVG50uUDTu8Ncc+SquUAnjWvn7Mai1m/Nud9xlGeLfFCOREYN4JW4Vdnphhs1FXOkNoaqaqFQ",
                    "R4hT4aD7AtyIqsowY5XA5wm0SgxTo73caukhjeb6BHgvEgVghxJKkF2sNvYi0Fg/qCraAi856pvQZB9VeR3ANR5V2go06vjLFHUz",
                    "CKTu9G2aU/9lyzrbnanRZoC3Ck+r8LB806oNd3R3m7hx8zw1y720NR+q3YpNG1U3xCQcClxgDJO1Zt8YvgElGxoa1xVTFUsxTn2u",
                    "Pj+UKrgQC5EvU/WioiLlHHmtKb1xOIg2+GQaBcKIED44zElv9K8JMQe3MLVQ9sAtQJBw2HBNnVdZVWyxIFXazWk3e5Zrtz67kVCS",
                    "sg0HLWrJUbuu5Ws4crdsLNLM0kQ5gItKIFFRF+ByB+dDJjE0Igh1bMLcqKSqr1zicS5LIMrWelWMIrFTTxyTp5BYZlcXjjDVlU7N",
                    "xS9PBnHbSJeBUnMD17t3QYq57PXbmiNIzXIxapSXUWOmX8NochmvUKsAp3wPVqpqMagTnVKjwoqZkaUWWT9Fv5ciDcy/0O9WFd6F",
                    "nEXhnVYtBplAZGC4k5RGWzU2A5E5lRnbNWmzXV9Zh6i6eHx4RVCI/eypU4LBtJDERzT/JOm8YOzbxRnzwXpXVVF7PGqVUq0RjSqI",
                    "aDSrZzZIEhOoN/0MS0u9MGmBuZrAkBcOeV7AFx5eyiEqgGgobSn5WkRl6w/qFOlobEXYqEdsdTsKp0ukoQJLtdfs/tYCVqnZwWqR",
                    "D9XZeIxFUysXTYwmAv5/R/ELHZfVKYMAAAAASUVORK5CYII="
                });
                case "⌫": return joinPhotoChunks(new String[]{
                    "iVBORw0KGgoAAAANSUhEUgAAAGQAAABkCAYAAABw4pVUAAA7XElEQVR42o29e5RlV3kf+Pu+vc85996qruquVktdalCDDHQjYRkw",
                    "sjXGciDEY5lHxvFiOckkk2TGZMU4xK8AtlfAhthg8/YjMY7zYDlZGTKDPWHNTCbMZOw40RqQkRAytkR3YgvUUnd1d3V1d92qe889",
                    "j/1988fe55x9zr0taFZR6qrquufuvb/n7/f9Nl34+mU0f4j8Z23/r/kaIf6j2n2TCFBtfoIAUv85/IxixZ+VX/xmfkijZ6He1zX6",
                    "qqqCKP5+//n9D3Xvt/0CMPh33W8nUO/V/Tp8E89PFD1Xt34rXgYAYOOHWX68FW+meRFV/x2Nf+LWT0jf7F4QDd4prdiM6DmXHx9M",
                    "tPQ68eIr+r+fABBzexCJtH1JDT9BFD3J0mHV590gWnoWuuVK2OGJaE88DX5h+II2GxH9ABF1VhP+rbankHpvhFbusfaPQe+HqF02",
                    "9b91+c3GzxL+ygAkPAsRhcfzP8fBkhUAMbWvwP6bUO1ejRuDf/5T1G2QNvZKgw345v7Yb3hge2b7/IuBwblTNG82nDNWqPQXrvkj",
                    "PfOh5vQ174VUYRhIQd0z+292h4GIut9JACuBSGtVlAAchaOvwWe0TxdcXHMORBWkDA7m3y6vBtsKP0ir3HLw2hoOKQ0OC4JVEygc",
                    "0OAQyT+HJUK3cKqR2fnt1sYvqA5emAb+eMmkwPHqBNNh01hgswAKFQpv3juG8C0DopRB1v83Ngi4E0QbAEx88mIXQv3ncgCmAC6F",
                    "zw5ADWjp/zvaoMhaGd7ESAYutA2yw3ij3cFQ7/78Z+o7Ae7HV+5MMhwm6luIEg1cNa1w8dS5rYFP1GhjKPpdfqG43VTmeDEZZJSC",
                    "tabhswGwwUR3wtCGAY9BtE2k9xBoG4SUiJf8cM8tESDeMnYAfSp8zrsNoqmqOlXUAEpVqb23YTAFy6DOz5ICEo4uh0PcWmazyMTt",
                    "SQ9vt7eUjT1xOHGyIpGwtwjbz++niQHSwb51FsFNsOUmGFITbcFxUCMiKCyUxwpsEemdAG0ANDaGtpnpHja8zcRjItok0m2AjhAh",
                    "6aUSuhxUw8JUAA5U9VWq2Ac0h2JHoU8BvKOquahOCbikStfVf78mUHPYoSzejjTEHo1jRmcxGv1333KiJWozkMZNUTDk5kArLA1N",
                    "sTnYFEcy726oSztan9BkGhRtRuvDgxlqlJEwE1SVALZEGBPhOIjuAnCGiO7zG0Bja3mTDW0T0QZAFiBLpClAHL9MuyG6KvFUIcWm",
                    "KG6HolZorSpTVbwKin0F5ay6I6JfIcJ5gC4A2FNBDmjNBBWwD9JMIBEQAyL+vUnsylT9+hBBRbs17HKwNnnQxurawxNCBQF08dnd",
                    "ZdNHdKpX7TRRm4k1gbXZbYqDHrVhIaSiFNwk+Y0A7mKis2z4lcw4S2xOG8sbhmCJ2RJRqlCGthtAK81ZB2+BtJfVqYZYISoKEVWU",
                    "qlqrolbRqUKeUaVzAJ5Q1XOquADVPVXNFVSritKSJfpF1PD1OOnRpUOiUW2n3yDLiouk5ihrlIRSv6hprImZehkRDbIcYmoDGxER",
                    "EVsmjInoOEB3EdNZJrySDZ21hk8T0xaxmTCDQwjwj6HULjA0SskVkeUF96jaZjBxoUfwZqoEA7BRhQ2LJhDdEKUtAKdVcVYV51T1",
                    "CaieE8EFJd2DmlxF6m41tZd/Nm5Hw8M1KbfGMUIbq+GwsSGVCtbRWE/fZdFyAtXsSlxYxdlM7LII1HNVIBAxedfEdJxAdzHTWWLz",
                    "SmNwlplOE9OWYZ4oYMJ7WeoWiPMPLSIQEThxgCgkKl84xCtmBhOBDbcHpP3onp984kiGGIZUj0AxUcWWKk6r6FlVOUekT4jiHIAL",
                    "yrznY4zW3uIUIvHeNG6doko82jSiQWegMaW+0dteUYdVdTt6bQMaFITUtlDCZjSbQ0TMyEB0gojuJqKzzOaVxvJZNnzaMLaIaQLA",
                    "qCrHry4CiBOIE1TOoSpq1LVDWVWoqwq1qyHe+YCIwCCwZRATLLPfFGNgLcMmFtYYWOs/G8vdgQuLZECsCobqEVVMlLAlyqdF5awR",
                    "nBPRJ4jonCqeVmAX0EKVlMnHFido3bUqloL6sIInAlRWV+v9Sl2Xo0lrCY2VEKJNaL5OrZsKfydiGhHRnUT0GhAetGzuNdacNpa3",
                    "wJiQT20ZUX9HnKCuBUVZoViU/qMsUVY1xDnUtYOItEGRiWCM8QstFswER67ra5FPIpgZ1hqkaYIsS5CkCZLEwhjuek2+3uJQyB9h",
                    "xQSOt8B6GoSzUHlShR4WyGNEdElUFwixybB4aw2vKW06vKorFrWbVhTVNrYKXZXwErx9U9zNaAL40mYQEVlmnhDRHQDuZ+aH2PD9",
                    "1vJJY2gCWrERIiirGou8wHxeIs9z5EWJuqohTnzub7wRWWvDQjOMYb8h1iAxFsYaMHN7cKAIG1mjqioURYnZzG9OlqUYjVJkWQqb",
                    "WF+kdRbPALFhPSLQCatuqeNtsG4y2IqTR4noCoC5AjWBlSEhyHcxVaMugA4La14d322ckPnaot/M8o23KHQ1m0FRqhsCN5gyJj5B",
                    "RHcz073M9KAx5jXGmlNskAFgH8+8KYoIqrpGnpeYzXPMZnMURYW68iUTEyPNEu+GDLennYnbhe+swIRH9s9ojPGxLE0AAE7Eb0xd",
                    "oywrlOUMs1mOLEsxHmcYjzMkaeJrqcYLMDETWB2OKCNVJSMqlpg3ATwJ1acJuqtChS/DB03JpskZhwSlpS5y2xEBwcbt0jY7oTiw",
                    "DzOW/maQocZ/jZjoTiK8hokeNIZeYay52xi+jQgZFKxNqugEde2Q5wVm8wVm8zkWRQUVgbEWa9kYifFG5F0Sh01nMIfAzQxm0xyG",
                    "KGjqUn2i0BBHDDJkEGlcY4GiKJHPC4zGKSaTESaTEZLEtllAszEgZOr0FCllRNiG6p+A8LAqPQbSSwQsFI0T69ceS2VE28GgQarY",
                    "c1m6sjvZ7CLF7qqJH41lgEbMfCcRPUBMD7Gh+401J401EwouKlQAECcoiwKHswVmsznmeQlRgU0SjEYZ1iZjjEcjEBR5XsCJwLIP",
                    "2I2b8jGBQWTBxrcymuyPmXqtFIVCxIVEwccXFUaSEMbjFHUlyBcL7ybnC+TjEdaOTDBZG8FYE1J3H19YkQlwkkQ3CHRSgU1ALYBH",
                    "FHSJFIu4G7gUzNvWv/a/F9UXtvVl2t+MPiyhXWrbaxgub4a15gFj6JSxJmvSWFXvMqqiRlGUODycYTZbQFUwGqUYjUYYjVIYY5FY",
                    "A2MYdS1h8am1hGYz/H9Ti33cqrvduDRjbXjiBCIK1yQHorCZRZpajMYZ5odzHM5yzPIcGxvrOLK+hmycdilzcGEAHVFFCoHpeoX6",
                    "CIBL2ljKihChiLrFqoNWj0I11CE6aENQBGhQ7811bzI0xkfEdCcxPcBEDxlrHrCJOWUMZeFcQUVQVYJFUWA+y5HnCzgRjMejzkUE",
                    "P79YlCirClwzRHyfPkmSyDUBpqkvmAKuMQCglnEsqDRx0Df9bGoANRDnN0XEwBiDLLHIsgzTgwNc39tHPiuweWwdk7UJbEJtAW0M",
                    "s3OagXAKigeapdawKQibsoSwtpW+9pHItm+isKraq0NWvakYLYvMI2OmbQI9QAiWMdgMEUFZVJgd5jiYzVFVNbI0wdFjG1hfG8Na",
                    "EwU+IE2tz6zEZ1bGcHCLCJbS1TsdrrAa+B0CYaE47opdgs/cDMAOEBUYTsBr3h1Op3PMDmdYlCU2jpTYPLaOxFiIKox/DlZoptBT",
                    "AB5oXaTqF1T1EoAi7uzHAF5cXuggNFiNfkL7sFeXPi7vkSWiE0R8PxE/ZC0/YBJzyhrOQGCId1FFUWB/f4aD6QwKwubRdRzdXEea",
                    "JW3/p7VI8hsiLkGeVz6FJY8t0C3ckmrXotE2we/w7xa97AJKhEf0s0gDhjhBkhiQyUDEMEyY5Tmu39hHWVbY2toAM6NSILEWxMpQ",
                    "ZKp6CqqNpdSq+nkAl1VRtQdeuxpEI+S11wNThV12dF3Kq1gJuTKIJkR0N0APWkP3t26KlFV9q2OxWOD6zSmm+zMkaYI7TmxhfWPi",
                    "cQCRQTyKyp6Q0saxgaKT0T8Y2scchm53GFjj/lJwZbG745DZJcYnEFAFMSE3JQ4OZ3Cq2Dp2BCKKuqphUwvDxKqaieCUqt7vu8i4",
                    "rKpTCA4UkDbbU11pzfF7sopBmx3dAVrB2yAQZQDuUNC9xtC9NuGTHCxDFXC1IJ8XuLG/j5s3pxiNxtjevg1ra6NQwdLqE6+Aq301",
                    "3mRO2m4a3WJRh4SFYctv8Na1/1PaW5GQTQZgyVjG+sa4zV2MYUynM0AVm5trKJ2iqGtkSQJjmAFkqnpSFfeq6lNQ3RHVEsAiOIN+",
                    "TdJCvBxjjj6GDDkGA0/cuC4CkAHYBtH9RHjQWr7bJmaCgMC6WpDnBa7f2MeNm/sYT0Y4dep2TCYZnJNeSjq0SlcryrKGivqWBijC",
                    "WRqINDBCGi8bQLKIzDDIDDta0BJDQJdPKvfwHm8x6xsT1JWDYQNAMd2fQVRwZH0NtRPUVY3EJkhTw6qYALgbqg+q6n5o8V9S1aI5",
                    "Su0yqy63U4jChsQ0IsS97WYhKMQNnABwP4CHrOX7bWJOgNlCAakc8kWBGzcOsLd3E9kowQtO3YHJxBdit9oMVUVdSdgMgWHjH5tC",
                    "Dz7Gq5fy+eFp15WJydL3hi3UBqIN7o8Nt//WGMKRo2uY3jjEeDSCqwWzeQ4oIRslcE5RFjWcS5Ek1jLTCVXcL6J12JDPq+plAFXv",
                    "0YbPFizGNi6AYpoPLYUTAjBWohcT8CAT7rfW3MmGM1WQ1oJ8UWD/5iGu7d0AAJw6dTvG43gzaGlhRARV5VCVDioKZl4i+jSm3MfM",
                    "9ZZY/5ABFr9kF1u0reo750AR5qItlAAASWowHo9xeDjHeJzBicMiX6CuaySJr23yRYGqdjTK0owIdypwv6juQ7GjqvueXAGNaTEa",
                    "shFq6pIuy0IPsO/K/pbQYBV0nFTPguieJDEnbWIyAtg5wSIvMJ3OcG3vOopFgdMvegE2N4/AOeeDY5TRNAsk4q2iLJ0/icy3PD3a",
                    "Qp9osecOHtUenQd0C9pXlGh9Iw6Bc55zRNy4Q/I9tYUFnGA0yiCiKBcVaufdmSrDOQdV5TRJMmKcVNV7VPUsFM+CkEM7K1lmgvq4",
                    "ajXKxShqU0YLQ6I6ZqK7oHi1MfyiJEkmTMQiirKocHAwx971fUwPZrj9xBZOnDjaYhWr+FrOORRljaqUtjkZJxI6zCq0nwSqeqJW",
                    "03PTXreoa9QNWDtdhdyQ5RDHnejwKvnnD26Mjf+3NrVwixrGWoxGI6hT5EWBmmqkSQIyBlpUEBHO0mQC4EUAXq3AeQL2ANTqCQU9",
                    "iCCu5G2TIw8XDdRajSWi46p6hojOJNYct4mxqkBVCWbzAvvTA9y4MUU2znDq1O2wliCCpQxJAUjtUBQl6koAcLCgQUMwxmhXgDVx",
                    "K7thhLQsmAaCpvh30i3cG54HmPOb4nthPstKEoOqMh7/tQodp6idQ57nEFEkaQJlb/1Q2CQxx4noDKBnVPUCFHkcS/rP5N9fm2UR",
                    "xSTqtuFFSjo2nhXyamY+nSR2DIBEBIu8xMH0ADeuT6Gq2D55AutHJm2d0T+l6juseelT24bDFCeoqojZ28MuqcYFrPZZkF2/TVvw",
                    "bKliD4Vk/31qLzHwKXmAh9UzsaAKptDWZ1/diwiS1GI8HqEsCywWBVQVSeI71EVZEaDjJLGnGyuBeivx5qi9/mHz1m2celGP/AWE",
                    "XtdxVZwhxpk0s8eNZasiKIsah7McN28eYp4X2NrawO23H4NzbslVqSqqymGxqFDXtU8hm4fA6jRV4yZoVN22bku0Xxg2WEggRXTB",
                    "m0CrzCB2zQPrEIksMHyzrqXtpakqEmuglSBNE4wnY+SLKfJFAQUhCe+nLNUS0XFjOFgJLgDBSnSw3h0eoivSxIbEpmMG3wXg1dba",
                    "02mWjAlEtXNY5AUOpoc4OJiDmXHitmNIEwvnpGVNNW0Lj314y/D5/K2Y4YRBH24ADMQuq6t+RZehgx7BITQVEaETce6vEXMEKgPi",
                    "uK+FRKSBGwJCGvAYA9+tzgocHM5QUNX06z0XtHLjjOg0EV4N6HkF7QFaQ0ibg7MiqHcuKwLoLUDHAZwh0JksS44nibHqFGXhcDhf",
                    "4PBwhqIosHVsE8e2fFY1PG91JZjPCtSVAxszIEkMCTXakpBvvRldptVuiAz6I4HU59FEH6wpYndoR92KnqNjD8bxpU0g4IkX7SaK",
                    "whgDhbeWydoYs/kcZVmG92lDkV9by3Tc2GAlwAVAcyJUqn2ymSo8ihcDIsFdkAJjCrHDWHM6TZMxQOTEA0eHhzlm8xxEjM3NdYxG",
                    "KXQwT+OcYD5boCjq3jjDSuBiZSoY+EvUfPQhgLj13mDzogINnxvakKqExpUEOwj8HQ3fu0Uq2nyIKpwqnBPvziKyNZPH9cfjDKNR",
                    "5mHisoSrHZwInHNUOTcWkdOqeDWgdykwVlVq8qnuvaJpLnZG27TlQbQF6BmAzqRpEjIr396Y5wvM8xxFUWEyGmFzY325cSaK+WyB",
                    "PC9hGsvQLpD2WeqD+KHaQrVEDW2uX5WrKMQphP0igcRTa6KX4cC2Z6amZd52DDRkX02d1FpGzBBsUI5eHSO9TI1D/ZQlwNraBNOD",
                    "Oeq6Rl3b1t252lln+LhhnAFwBsAzAOUErRoYQcN4g42r4S5P0ZRA26q4j5nuSlM7JgV5+LVCnhdYLEqoKMbjNDQOJbICDzbNZoVn",
                    "jLSrpEsYcszO8GQEILGeSvPV//KnmM3nSLO0t9miAnUe+PLwrMDVAheCcbOuzJ6tYq3fEMOmHRFQKJwoNtbXcPeL78Z4lKKuavQo",
                    "K02rvv29upSA+PY/AxaYTMYYjRLkeRmKYo9sOufIOR4zmbsIdB+AP1boLoAaBA2sPaDrZfUHT4jIquomEW0nid1MUmNEFXXlUBRF",
                    "qCNqMANZmngELlrnoqhwMF343Dwxz1sdx/QjEQ/+GGvwhS98Eb/6a/8IV/cOsTbKIIxma+HU+Q1wzhPqROHEE+saF0OBzUOGYWyD",
                    "xRuYZsiH/IbcdvQI/tp//5fxQz/4JtRVNShCtcv42nqNljISNgxSwihLsTaZYD5fwDkHY9jzCFghIkaENpl5G8Bm02nnJsVX6pqL",
                    "GtLiyI1YVR0DGKdZYo0x5OoaRVkjX3jimooitRbWmsD89i9e1w6zw6bPY5cWfan4btrp4WBkWYo/fvKr+KVf+jD+88O/D6IjPqhy",
                    "mOHheKavGZKhbpZD49YKg6zxjUo2YLb+3wfchYhQzm/i8u4NvPG/fQPGI0ZZSR+Vi9sDcYlAwxrJU4/W18a4fsOENooNMYzhnBAT",
                    "WSIaAxh7Rr9naTJTRwMS1XhsMcQV2gB02zBtpkni/6FTFGWFsvR0TgCeCThKwca3pstFhdm8RFXVPgPRFq4LbiTqAAxOIgEYjTM8",
                    "/cxz+OhHfw3/6Q9+D+mRk7j9thPYvv0EYDzO7/lW/uFr5/whcM4HXmkCeUN6JpBteFwWNrgsUaCsa1y5ehVKjKtXruHm/gGOrG2h",
                    "KOpAiEbfOjA0kH4FRQESHo1GyLIU87kncah6S2SfDVoR3SRgG4QNAFMQddkWE6xz4gNem3ZTqqonAb3HWrttjUlVlOpaUJW+meac",
                    "B5FskiDLMtjEoFiUOJwtUJUOJjGDXq22LfP2oEm/OBtNEly6cg0f+5XfxGd+5zMgs4mto1v422/7W3j1t70CSoraeatMglVWdQXn",
                    "BFVVwYVmpXM+u9EwQEQMGJvAWEbCCZgJde0wPZzhAx/8BA7KazC8Bg4brnE7Rm+RFcYgXjQ9QAQkicVknOHgcO4xICNgEYgwObiU",
                    "CNvMfA8UXybgKhHVzaoQEawLObxpsWm1ADaJsG0Ts8GGjKsloHk16rqGKgIdM8EoSwEF8rxEWVSwgUFCQNQaoYhpgd6cHUgxGmW4",
                    "eu0GPvHr/xyf+uf/EiY5gsnaOv7aX30rfuodbwOzb1MAip3Le9jd3cXLXno31tcnqKq6A5wkDGwSoaxq7OxcgWHG7SdvQ5alUCdt",
                    "pnU4W+Cjn/jHEFc3g2qQNmZolI4OJrM0pD+0YtySCNYajMcjX4M5ByOmTb+F2IjqBkS3ibAJH6t7w6tWRDs2IgARWLCMLZuxNcaq",
                    "gkR8Dl7XDq52vqK0BlmWwSQWxaJEPl/4NLUhJa04UqqAUL9vNl7LcPNghl/5jd/Gb3zyn4JtgnSU4Qf+u7fgx3/0h5HnOVSAybrg",
                    "q+f+FP/605/FU189j7/+138Ib/2Bh6BwKIvK/24n4NAJ+A+/9//h//ncv4NNUnz/m9+IN7zutchnOQwTRqMU1/emqKoCytziLE06",
                    "rU0vawVArEsOKx458G5nNMo88duFDFAExgkciIjEKmPMzGNudQL8mogIrH+ApjcEC8YGnG6z5U1jfO3hnIQP16ZznkmeQpzg8DBH",
                    "7RysSTp7Zooyxz4G3vShslGG+aLAb/327+Aff/Kf+iIrAf786x/ET7/zHRiPxzg4WODYxhrEET7zO/8ev/rxX0G6dhTn/+zrWB9P",
                    "8KY3vc6PJzQHJbH4/COP4/2/+EF89akvgYVg0zW86ftej8VsARNGFrzFC1R9mSjqn0tVIY3FqQ4anKvzRYroLUyeS5amFotF1RaS",
                    "ogJSghOyIN0k1W0lbIAwBVBx8+8bBp+KkkJTVT2pwD3MvM2GUxEh5/yQjKgPnmwYSeIzrKqqUIYg3tBwelBdVPFqeNOebmPhRPCv",
                    "/s3/iY99/FfhyhzEjPu//T78zLt/DC84dQcOpjNYZiwWJVytuPflZ/Dye16ONFvDpYuX8bPv/QB+/z9+wY/8q2/8/cm5/4oP/vLH",
                    "8dSTX4ZJNnD6RS/B61/3IBbzwrtcpwGprFG5brQBzcI5bRexa2npChvp89Wo4x4gTRMkSdpaiITALqIkoqk43fbgFU4ClBIaZQMF",
                    "N3m7+IzAKHQDwLYxvEFExg/GCMQ5OBfiTSAus/F+t+1c9nyqLg1kCnxLw1gDMgb/x+d+Dx/58Mcxm16HMQnuu+db8M53/RRe+a33",
                    "4uaNg1DDCIqqwmJe4C1v+Qt498/8LF548gSIgK99/QL+/rvfh//w/34BJhnhzy7s4CMf/XU8/J/+I9iu4bajm/jbf+dH8YbXP4iD",
                    "gxwKAydALYSqrlE7B5Uw1tkclsZSpOuXtak5RYGcBiyWqCdoDCNNkjbjU+nqI1U1qrqhqtsANlTVxGindQHzDqk2QWGZKWHD1uMe",
                    "GvyghlkNnwAYY6Ix4dV6JfFsRHO2DBNsavD7D38ev/TLH8HVyxdhxkfw8he/AO961zvxva/7Lty4PvUcqQgQXxQL1K7CD7z5dTDW",
                    "4P0//348t7OLc0+dx3ve+4vg5H343c/+e/zbz/wv4HSCraOb+JEf+Xt42//4NzE/mEFC5S4OcA4og/ttg3jYDHEKMtrrBDdzI3Hz",
                    "lVZxJQNmwQTYxERu3oQmp0JIiAlWlZJA1KaGiEotKz0m/obcl8NCNqNjTfPOnwADZuODd3RiiJZp3z0FHDBsmuAPH/8yPvjLH8Gf",
                    "/ZevIllbw7ecugM/8ZM/gb/4xj+P6f4UIO2zVEKOX9cOB/tzfP/3fTd+6p3vwm1bR2At4+tPfxXv/umfxWf+10+DbIpjG+v44bf9",
                    "CN7+d34Y+WyG2kmb8Uk49M7F77lBBjtLGXJyhxnXEkxAkZBNmE9RDTXSwFKC5VGvq91MhWko+vwP9iWIVLRlbDfFl581N4E7NdCL",
                    "uZW8UTh52SjDxZ1dfOhDv4qvfOkxTDaO4OTWOn7sHW/HD731zTg4OADChvelMvwHW4PaCfLpAj/4F/8C3v6Ov4fjt22AWTHdfQYT",
                    "WyPLEvyV/+Fv4p0/9nbM5oeonYTCtd+wkW+S8aCDHk8MH/fb9PHO+C6wCHoJkbQHHAN3iDZmcRNMOhxgcLrD15000hkc8W0HhLpY",
                    "B6SHcvgsxhiDnZ1r+PKXvozRZAxxNe6443Y88B2vgaKGd5/cpeHcka19y4NAhv2JF+CN3/s9eMGLXwZVQTIagUiwtr6G73rgOwDj",
                    "3RFbE4sv9LD2peGjlUJF2rPyfmu+W8iePFb0PQkborGFYPA7tQPdWHpZkLS/rF1cCa2cENAb1Ix6SI+uklIaZCKKsijw0m85jb/0",
                    "1rcCYuCcwVNf/TN8/Ff+Eb7+9YuYjEdt26MHZDVInfqe23hthKvX9vBPPvkv8MTjj0E5xWyhWBSEGzcO8PGPfRiPfOkrWF8feRxl",
                    "1Rhs0Czxw1EUMH4/5tCKxtyKaCkrMaRoErdLCpw0eEpo6UB7/q4HiKlvsfR6Nj1ErnlR0WjUjcAcpYKKgaIB9TIrDY0eZsYiX+Do",
                    "kXX89E/+XTz0pjdD1SKvCL/7v/9f+OhHfgO7e9cxHo+CQA2F9rWfFWQiGGKMRimuXNnFJ37tk/itf/abcPMpLFs88F2vw5GjJyEi",
                    "ePzxx/Dz7/t5PPFHT2I8SkHsIdx2rqSxvIbUDW95zWu23w/9kMaqaKWuSn9Rm/Ws6zC6HYAylSEa2TLiPHQR1pE7mnw3jxfvsF9k",
                    "GUzdErByQggr+rpo2XkE4GA6xR23H8f73vvT+HOvez0IBDEZPvPZz+Jjn/gtHB4e+jaHdgCVZ8MbpFmCC89dwsc++mv41L/4TXCS",
                    "IMsmeMub3oKPffgD+Bt/46/iyGQdPNrElx/7In7mH7wXf/zkVzGZZD4ZYYUxHhvhIMJF6CaxEKyjHUr6Jkh1y60u75r8hjQDQU1p",
                    "0SQO3bhdNwfZWoj2+v7NTrU72xOTCRO3De6tUUGk2tP/6NrjkacIA/3T6QFO3XEbfv49P4lXvfI+oK5QqsWnP/0/4zc++duo6wWy",
                    "UeILpTDsmU0yfO3Z5/BLH/4w/vW/+RSYGQkx3vjGN+M9/+DdeOHJ4/jxt/9P+MG3/mVYItjJJr7yR1/Gz73vF7Bz5QrWxhmYFcYE",
                    "7i4Uqq6Z8/LEjAYeZu8FWvfVaEsuyUHpEqesSYCKsoKIixQomkM+8EiDpIGhXdoX/8+FCnPYPKNhzUqrreVWGQuxdz/TgwOcfclp",
                    "vP9978KZMy8Dq2BeKj75T34Ln/qXnwGRwBr2fSDDSBLGH/zB5/G//e6nYbMMWZrgjd//JnzgF9+DU9u34WB/hs3Ndbz/vT+B73vo",
                    "IZAqkvE6Hn/0C/i3n/132NhYg8BTRJmaFolE7jmOgP0Cd5WuoEb+YDh045mZZSu90duUFclTb/imPxXa+EHRJiMYMv44LChB+8OH",
                    "6ERrCLFw2YoXDSlzPp/jv/n2+/Bz73s3vuXFL4Jhi4N5hY9+9Nfxmd/9vzEaZwAo4ByKl7/8JXjxS14Bo34zfvEXfhZ3bm8hz3OM",
                    "JwmKssQddxzHL7//3Xjwwe/GC7Zvxyu+9VuxubmJWmoY9kihx8WlTWT6NUXUd4tmAbWH6cdE7n76LMFdFUXXx0KcSXXWoT1Oddhk",
                    "259ygypQQ1GpaK1OFMZQNwdO/ZMTgq2oxolvTyPLQ5OhBUzdkzP7wc75fI43vPbbUb7nnfj5n/sQLjz7NPau38A//MDHcNcLT+G7",
                    "X/tq7O/PoJridd9zP37ix9+BLz32R3jXT/4oXvLS05juH2CyPvGj0vDB9MxLX4RPfOj9+MIXv4wXnroT33n/t6KuaqRZ0rqjNDVt",
                    "/4poSND7xvauEbDXkC2b2FuWFYpFscRHbifbVGv1ZLl6aCpW+7MjThVTQHdEZOpEN6yCiagdUW6VG9DElMBaV9cT7Wod2crpgeZU",
                    "GIhzKPMFHnrDazE9+Lv4wD/8IC7vXsFzz34Nv/DBj+AjH/o5HDt2DDenB3C1w4OvfS2+8zu/E5wkOP+nz/qiTw+C8gO1scFai+/5",
                    "7u8AiLC7dzOI4gSqjTU4uDn11hGOd9OZaHEQjUYZdLXmlaIv+dp0MxaFl/FoDuaA6+UUmAZluykAFxeVdlAClVC9rEpPOZFXicrt",
                    "ClhmJmv9aLJKRyCI3Zhop+UbU3Sft/qFH+mqyhqqC/zgW74X165fxyc+9BHcnE7x2Bf/ED/1rvfhvm+7D2UlKPPSuxsmiCOYJPFc",
                    "W2KvhxgWywdTF2bL/UGywdUygDRl3Lw5RV1XXpqPutaQikJoxfjbgHVCK/RaPadAMM8LFGUVsBkavvWgA4mnVPWy+rG39jfbVgrQ",
                    "/3jtRSJpR1X3VbRuLMKr5xjU6qkyDdnAE9g4YMbi9Z9Iu4Cv0YiALvcj1AcVlGWJERv8rb/yl/DshWfxrz71z1Ar4Yt/+Age+cLn",
                    "AxOwS7vZpK0+FQWucKu60AiDiSdjOO3wjXZBDcCGIAH+FUVLhFuef4xcmfaVkjSCb0UUVe05z1XtMBolGPgLeLI17Suw470R6jix",
                    "sDQYZyOiOhCCcyeuFhE1zGSNhbUWdV33ZMQ1iIcxcaCQ3YKZqFjBxYrfnEG+WGAynuDHfuRtuPjcs3j4P/8BsvSoB3eIBhO6pq/b",
                    "1QwGcdRXC+sn2odkKaTSdV3BFXOcPn0a1vgZeRUf8rtNWdbmjYWSCR0vV8ShLCsczua9fC0erQ8bkIfRhDoe6daG/c792RC/g6o7",
                    "4nSqqhvEzMZ44GWxWAQZ1P70LjOBBf3OMZZ1EOn5pAcJWCwWuGNrE+/88bfj9AtOwRCFof4gQmYNDPtuc1MjcCPxR9xTtOPQc2vD",
                    "r1KUthLKcoHaOXzbvffCWkZZVK3rGU4KK5Y5WY0cbBNb69phsSgwm+VBMCemvRKIWh3hHcCPuekAwLNtehqEmQAtFXpZlJ5yzr1K",
                    "VG8nwLJhStPUZ0eh1AfFPnR57lwjQiYNLIZWDHMyeUx+sVjg5Wdegve99++3cyTcNjSp31ke6Ib0Wzpx0dsAT/GQpS9WxQmKxaLb",
                    "CK+C26bv2lP1iWfE/f8b45OTqqowPZxhUZStSkWUmSoRSiLsENFTAC4ToWxKaQ0MSdtIgiMoGoBCHFHdEZV9ca4mDtpVaYI0S1EW",
                    "pe+kGhvY4X3J2LiRpdGwCZZkLyK6ZqPyFMy1KitfVYeNWHLs2jmTXu8Mg45s6LK2lbJoT7Y23pj2a0K9wR5VjUSVI7iQACYPReTz",
                    "HGVR4fqNqWfGJyaSA2mL6pqI9gnYIaJpEHHuyBUaNiSCVtopAgVyEc1dLXXQCSZrDSbjMYqF566mSFrf3FgZE8G1sG7TEI60ezWi",
                    "ApF2YwE9NnsgRVOkdjscrunhEhTJg9Ag96do+Mfz/eOjQasaVpF19fQwhnpXhmATi7p2KBYF5vkC+/sH3q1GIpzBpSkx1SAfn8Mk",
                    "VeuXmte0oNAJ5a7KJkUNpX0odpxz++JkwxrDSp5dmBwmgZ/VZBrShTemoKzfHxUYuqfWSXJfaCHCo8JPUNf0HKKQvdqgX6xpRFSQ",
                    "XiVOq1uhrZRrd5KG5OrhDIo1vtA83J+hdg57N6coyxqjLOuso2Pdu8460IxJt4S7Bp0NTc5IU5G4zZVV8RXn3IW6rvPG1zXMPC+Z",
                    "57r8XXUwnoVlNYgVIyGrrl0hdHh2PKMxfC2Rflca2sciZNDuXkKhnkeUuTcfIt3van6vMQY2schnOcqixKKscO3aDS+yFuJH02Zi",
                    "ImVDOQEXmOgrAHYIKKOeb9sDi1xWcyoVRFQT9Dqg50XkfFXVp0eiY2bvo0ajDPN5HqaFuM2yuzSPoSRDmZj+0F4Tcwa3CMQCBr0K",
                    "dyCoRkPJI1rCfpapoPHAb/yaOhDdGepaRZU7M5AF0bWyLDE7nEMA7F67icN8gVGSgQ117HsisKHaEO2x4fPEOE9E1xVad3MpzQUU",
                    "6rP2SGO0G/Uj5Kp6QUQfr8rqmbquc4BURJBYiyRJUFVVkG7VdhQgns27hcjpUsMyKC77NkxkvhJqgg5HGFpM5Jqk66LGmdWt5xnj",
                    "mkgj6b3wmsH6nJOWGiSisDbBZDyGOIeD/UNUTjCbLXDl6p7Xu7ImzKZwwGBImSgnomeY8DiAC+TjiA5xFQkQdpfh9J+4BrCnqudr",
                    "584XRbWnqnVzYrI09Y20ooA242NhUwLW0xNZbuNB2xymNsX0mciAG7UKs9ZhwNVB465fAK6clhuKC+lg/l2X3aSG+RM27BFNURxM",
                    "Z1gUBera4fLVa5jNF0jT1HuMEDvY10I1M+0ZpvNMdJ6I9sKgTu+UNM9uMeAZUV9DMlfVC87J42VZnqnr9LgxbJ2rqRmCKRaF189l",
                    "AyFFErQRQQyF3II9TpECajdO1rBf+pRZbWHgrsmnLelZwzCnkkajDzq4mWB1j1NXjNI1z+M3XnoMxvFoBMOEw4MZpgczqAqmh3Nc",
                    "3b0BJkYSdIMbyJlASkQ5Mz8Dop510OC6jXZE7nmFJFVrge4p5Hxd1+eLotgTr3ADVwsSm6CqasxnOeqWHe/a2TsbVOFA0ZhyMyYQ",
                    "KYhqICRLj9WxrN7Q4jYt/BnlWsNZ9sgcWglJ3PoWNh3QceLPIgJrvYL24WGOm/uHqKoKi6LEpUu7KMsKqdfNgmFuZyqZqWamPWY6",
                    "Hz72CFRT5DV6uYQClpfw8SDk1Y52aK5KF5yTx4tFecZae1yhtqoqalSE9vcPoUrIRqnn/jL7uYggeqzqGinv5fquEdXX52kLqw5Y",
                    "tf1Osg5I3T3PFF/ltlJ7ZTU60G5G+Ka1FkVR4uaNA+SLBZwKrl7dw82bB0hHKZLUhpG7tpWvxJQz0zNE9DgRXSAfS5SGlx9EL8zd",
                    "k2v/xHR/r1V0zzk5X5b1+WJR7ImTWgTtpFRZVti7fgNF4aeniqKAqwXi/MxgU203+HjD/tAoWHcjF7qiTR+xO4biYz2WzPP8CQVW",
                    "f7Q62jmKl6H7XYYpjO0B0+kM83wOJw7Xb0yxc/kajDEYZanvr4UR6XANX83Me8R0nihYB3HdCT+39tvbEjvcpWVtEVKF5Ay64Bwe",
                    "XyzKl6UZtgAcqWvHIgpjLW7e3AezwbGtTcjCKzaMxiNEeve9O9t8waa3QOe+8c2IdOv+5MqM6lbXTK6KMdYwTGJbUkdVCeaHCxwe",
                    "HEIgmOUL7Fy6Cihhc3Pdu97AvmcGRFSIeE5EX2fix4npAkA5M+mtb7Xzr29bjKEnGkmDtqzWorqn0HOq+pRC7wQ4BZBVdc3G+EC2",
                    "e+06jDFYWxtjlucAM8aj1Lut3lWXCMVWjANFfC661eL3HWvE6+7qkvg6vEhbPb6iqadN1wRUaNCat5iMx0jHCUj9RPH1vQPM53MI",
                    "/BjDpZ2rcOJw5523wyYGi3kOthajNIFCpK61sEyXmegpYj4X4kgdZ5Y964zeqB1qfS5fL6pN2ygn0q+Jcw+7hWxaaywR3akiI3GO",
                    "kjTFbJ7jyuVd3HHyhB9vCHdOZZnt/f6GozTgDK0MEEuWsPIvgyHS1fc83KIuChojxmA0yrC+sQZrvWRGWVSYH+Y4mB6gcn6c7+Jz",
                    "V7CYLfDiF5/C0c0j2Lm8C2bCZJIhTRI9OJwVAC4R8CgRP8yErzFxzkzau9ZvFXVVGzWghgpE0dnSvtpZ0A/cJeBRVbEiagH6LmLa",
                    "VvUCOGmaYj7LcfXKHm4/eRsAwowJRBOkYfaw0ybR3glviufedXQrxsL1+ZzZQDtl6UabmFUZcBSb+BsY1iYTZKMEZMhfFlDWuLG3",
                    "j70bN1G6Eot8gZ2dXSzKAi95yV244/Yt7OxcgTqH9fU1rK2v4eBwVhdltZum6aMg+hwRPUrEu0xUt6lwdGdhE8goQiTtElS5wjl3",
                    "jBUtRHVHRR8V0U0AJ6G0SURHCGBrDdIsRb7Isbd3HbcdP9ZSYzY21pFY23GIv7HcyQrBseGFWLeIKtQfDxhmYBzECWwo9CZro258",
                    "oKpRLioc7M9wfe8miqrCdHqIvd0bcK7Gy176ImyfPIHnnruMPF/g6OYRHD26ieksl+nBfA7ipwn0MAiPEtEOMxVEXvpmVZwe/rFL",
                    "munap7bEUKaqqooWqnrFiTypovcosG2MSY3hjJk5SROwIRSLAtev38TRraNtgbU2GYdp2uEYGLVaKHFrvRO1DBR+aK/6b/Th4yJw",
                    "OYHo4pINo3hJ6mcAk8S2V1M451CVNWazOQ6ncxTFArXUODiY4frePoxhvPzld+OOO27DxYuXMZvlOHZ0A8dvOw5Xq+zuXSqc6OU0",
                    "tU+C6EkmvsJEBRErN0x+Gqjs0dDWqZkCDffW9nCLZVZCaGWLqs6dk6dV9WFV3VSoYWNOGWMyVWUiAzWMqq5w8+ZNuPV1/4arCpO1",
                    "CUaZBbO/aoLiG3xWFgQh7nBEShZtuV1thc3oTXS192WFHUpSi/XJCKOxb/41q+FE4EovcTs7zL10yKJAWVXYv3mA6f4BxuMML3rR",
                    "Kdy2dRSXL+/i8HCOrWMbOH5sE0mWyX99+kJRFNXFLMseJaKHmelpwzxnNsIUsemjfiERY3indaQoh0FWshxrYzZ8QLp2VfVREbXi",
                    "J5QeMMacUtVModyyMkRxMD2ESA2XZXDOocz8jTZpmrQaJH5wH8uoYkiPDYVWhnT6WL0mYjvIz2EOMmicsK+ak9QgDYIGdeWAIDlY",
                    "lRXyfIHFwpPbaqkxm+XYv3mARVFgc/MIXviCbawfmeDq5T1MpzMc3dzAbVtHkaSpfP3ZnWLvxv7FxNpHiPE5ZnqUmXeNiWqOGAiL",
                    "GDurMsoo7V3Gwgdo7DC9KQJY/4h2vN0H2NApVs5EhRtSGjOjKiu4SiDjZhK3RplYpFkKaxMkgWPlL22JsOigYO1dGfda4Q0NlFr4",
                    "uVH84fZmBSZPRXW1w6ysACU/UewEdeXnDIuqRFFWmB3O/Ue+AClw4sQWXvjCk0hNgqtX93B4OMPGxhqOb20gSUfy3KXd4tLl3YtE",
                    "5hFi/hwTP2IM71jDBTEpMQb3rQBYmlEc1EDDW55jGYxmyllvnXMuAFwC6SMdRM0PMMspdf7OKb8pDFZCLYL5PPdoo4wh4lA7gTEV",
                    "0jSFtd6nW+GIKRnfR8hddRvFuEazvXO/GnD5uuXaxpe4NO38uvYj3fO5v8Tl8GCGclFjPMmwvX0CJ27bQu1qXLl+DfP5wm/GsU3A",
                    "GHnu4pXi2YtXLyr4EWP4c8aaR6wxl6wxC2NYvRwURzcRNbh6pxbeKJHG+tC20/58PkXoW5bG0abgEeounbyfiE6q6kRVTV0LWzat",
                    "clBd15jNZrCFQTrKkCZJT3tPxUClGZ2TCF8PzclGqinmTrkQ+KWZVooHLTtSg9dE8Y3B+XyO+XzhCQpVDWbCsWMbOHHiGDaOTDA7",
                    "9JqSIoqjG+vY2FgXhbrnLl6eX9y5dtmpPmotf47ZPGKsuWSNXVhrtLk9rkVjW/ye+hjd0C2BIhrQLa7s7t9PzD25PQ56LUxYKOES",
                    "Ex5R4ppI95n1Fc65u52T21QpA4MNGNYYpAm36fAiL1AuSoyqGm7sMEIGThkw3tfGitdNz6quFYDrRsu0j63H6CIzQ5yfhl3kC8zn",
                    "C0wPDzGfL1CWpReIIcJknGFz8wg2N9cBUezuXkdZVrDWYuPIOtbWx5IviuLSlWvX9m5Mn1alP0mMeZgMP2YMR5thoquZutvkfA2C",
                    "nsLFKqFoO2xH91U6V08LNYVNdJ2EEmjBjIuqWgrhMhGeIsKDKvoaV7tTypKJsh+hM0BiDZIkQXPbqqtrzA58gE2TFKMsQzpKkCZJ",
                    "YHGY3vyfqvjYoo0Ebh/UqmqHsixRlTUWixLzRY754RzzfIGqrsN1rZ7aNB6PcGR9DYYZhwdzlEUBgJGNEqyvr8FYI7vX94trezcv",
                    "Hs7yxwB6OEn4SQI/TYZ3jTFFYhrL4Pba1/Y6c6LVHQNdBstsd7ftEi2hV1Dpirs6EPJr1jDK4KRg5stGdaqqO0S6D5IaqvfXTk6K",
                    "yMSJGscSJrcM0pRgbeJnN0JLpSpLVGUJzHyQNobB1sAwwxpuGYpAx7cSDXIZlb9Esqq8tldZOQ/DuroVXk6MbQN/miRBzSgPwjqE",
                    "LEswHo+RJYlUtXO7127ObxzMLtd1/agx5nPM9Kgx5goRzQ1zbYzR7qLLRp+L2ptPNbpusC93Sks8AjuM8zSYGVpBBO/0bBthMmaQ",
                    "10BRca4CYcpMpQg5Jq4d3D6Ae53IaSeyJSQTETEuMX5jBECSIEkIlkzXmlcfF+rawVUlNEDEGsjRon6xm6zJk6W9fEczYgCQ30Sb",
                    "tpdWaUN5DfGECKhr429ryzLYxEot6g5vHswPDmfXF2X1DIietNY8zMY8ZpguGTYLNqwmYD6Ne+XouteWfAgsZbJYoSpEzFGlDhr4",
                    "6o4kRTSQLIiqYWJAXcfHIjJgX2cujNGLgJaiuMzq/tg5vFJVz9bqTkslW7VzE+fUuFrYD9cbJIl3T2zY319oucNoQqAWEdTSaC56",
                    "+owYaSlCseaiF810ETUIqKW5eMxL/yVJgtQmIMNS1eIO5rP5vCiuV2X9DBHOWWOeYMPnjOGnjTG7hrkwzMqmg2ypzapocNklLeMC",
                    "eqtt0Q4PGcqjxoyMXjueegqm3jLYRxEXrJCZoDDKikLJXTbM+070ArOcU8VZEX2lEzkrqqcV2HLiJpVzJq0tJ7UJcKl3TWwbtns3",
                    "j2JMcJVMUKNwjtqsqtXuVUBqCaMIDWvEW1FDDm+u5INCFmXlirKal7W77sQ9A+AcG/OEtfacNXSBDe+xMbk1XDP5eNG0REzUFmkU",
                    "LqIrzPGNkbMo7aUez7V/l4U2+IEO73yiJSVsAkM5BFkomAQEowAqwNVEJndEe6p6gUjPicpZKF4pKmedw2lFvSUqk8oZTgyz11Mh",
                    "4uaNdwzy1QyRZjPiDWmYIyIImgjBHfpmX12LiDip6nrunFx3Is+A6Zxh8wQzn7PGXLDW7BnDORuuvVVwKGC7W+QaC2lcZEOQi8d6",
                    "lqP56s2xcbMrboXrCosZ1patCl2rWUZQdr6YE4KQ+E0ClEgrYqqd05xI90j4gkLOEXAWoFcCOOtETiuwISKWa7HESP217GAyAa2O",
                    "5DxUJcSESEBHm2H9pi4RiKgSNQqAIk60hFKt/lqiqYM+A6JzxtoniOmcYb5gmPeMNbk1pjYhg+pG+3gwANtA07FUR5+l31N6uAWp",
                    "hNCTmAvpLlPPItDXghvS15fY7P5hG1U2hQkZUaDuKKCVqtTMmqvSHggXoDgHwhki3EeEbQXGorIJp9tEtCFQCyFLoBSkTIEy3dB/",
                    "2mH8lt3eWox4nRktFahFUStCBgjaB1EO5h0DfIU8Z+oCM++x4dwYrq0x2rBI2puquZs94Ugpu7s5m3u3yHWjFrQsghbJPjVfsu0X",
                    "nw+Dpt5tb53k64qZCSaCC3JIhr1gmL8S0OMgxtP/FapVAL1yMPZAeAaKPwGwAcIYwDYU96jqtirGRLop0G0QjhA8INYbW+71uFow",
                    "sgLhQMOIHgg5gXaI6Cki2gkskCmILhHR9YDsBYsI9+9ylEEF94mg+R4TFuI+FRMvMThXwdANKBg7MhvfOdVT9WkCegxaRxT+PqGt",
                    "j1w3wsAKhZJXfXZwMNK0y7nhVilUKxDV6u9o2iXfPTCk2FDVJ7zqGsaAbqvoPVDdViBtZla6y+P7WiOsClFTQnVHFU+p6o5Cc3it",
                    "3EsEmhLBEXFNRCUz1wTSRp684VaZgWUQcTQ81E0hd/jRMLOiHgI7gPgHAFwYi+5+o6zg3XY9JF1pMdS72a2pgMVLNsMEgWNjTFD7",
                    "lE4gLJq6IaYKfqAF5IGZAwC7YTDVhI15wluQl8WjJXaK9qRBVOGgmKrqJQWmqurUU2RLInLenRMIrBRGvQ17eXKmbiOaoN1sSJvS",
                    "8jLrkwbFXizA01609jz4vl019NdK22m/KqReYRhlXQ0jMbSHG+EYpW5iyTNCAgWUtbsYUqPZdwonlFmZSQIvFkRERDhQ1V2AbKte",
                    "HSOL1GOfBr6xhz9EtfTa+6LSvXTfK1B8ewK11xvFndo2/SYMRBQiYZ7BnL5ixY2kS9W2Rrws9K8rpVWb0g08RVfqoScUAPWsO+lZ",
                    "l79tx6BD9no3XRLCQL9XkTOGYa2/39z/vWH5qYqoOCe1qCfgaXM3SK8q6t/H2Ab7zkEGNTdpga/hIsUnnEEg09+wpragnkhC7Kai",
                    "aa4V7qnvXqJ1D4NPlnRFIG9H6Pxpbk7xcJ4oFqXRCHFspDQU3krQWEqPYeIFxMgwEmuRZR6kSpLQpgcgzvlsLWRPxqg6UUhQi/PW",
                    "R4hr1+iGoDbQi4ahrlCf6GAgZ8gLXkrtexclczejHkPFvQEV7Y+CazR/2Zt36V/VB6IB6yRa5O5WplgdjvragoR++oX+xWcUB3vL",
                    "0UUrDJsYZIlBliZI0gQ2IIaqnnjdFJ0kBKeuvZKiroNSA6RlvlN7VWsgEyAOthxxg3VpM9rp3DAT0hAqgpRMD+kbMqqY+tnTrSu2",
                    "5+Naooc//f9VgTO1QAZcaQAAAABJRU5ErkJggg=="
                });
                case "%": return joinPhotoChunks(new String[]{
                    "iVBORw0KGgoAAAANSUhEUgAAAGQAAABkCAYAAABw4pVUAAA6hElEQVR42pW9e7Dl11Xf+Vlr/37ndfve2+puSX27ZbUsG0uWjS0L",
                    "t5GZUXAgMRoIAWKIPTA8HJgMMFRm/kml8sdkqlI1NY8wlZokQGB4hBAKwqNITfEwEAKOwMjID9nYcjfGsrsldbfUfW/f13n8Hnuv",
                    "+WP/nuecbhxVXd2+957z+/3OXnu9vuu71paXrrwGgJkhwpf/ny39LKu/FwTDQOKfbc3bpfP+5jW2fCNZvc+6ZwCk+hBm1nuRINQf",
                    "sPss9Wc2QA1M2ucWkeaF1lyn+rnzAbS5k/Su139h/6HN6mfq/zXpfxD78gVyF+GJSHyO6sO1b7F1S9zbCFL9r34/Jqu3lfgCu8sj",
                    "CYKpQYiLVC+udFZMFYLFy+mSpJrnrtfMBJXuRurcvyPouy2PdFdB1r8mkf8itVinKNZb9PqRVdvHljtIT+4q1FUlkJ505Y7aER9A",
                    "UMBcAMNEBFVpNqxKXBQnqxtk3aqK3HkPdjXprht1SefXC6R+Ua2q1llGqU1Z+0G6uxwBtWgKGs3UrlzsDjtFUBFMjFVj1rMHUglW",
                    "zMyZMBAkAYvPpfFaUr9FpFm4ZhuIliC5mHlUTKxSwOb18RehFlT1zCG0migicQ0ACaFar/g76ZnHO1hw6fyj1sY1Gh4Fol0bUe9s",
                    "7T0ItEKRJU0QlY6NbveaYa2JqB5I4s3i5o47oLq+1K+Pe1xFMHMiMgBJAIexZSLnBLYMcY05sb7SNBslPocXODTkGtihgEesBHIM",
                    "LyL1HU07W1wAp9WCNc9cmzDt2LXobUQqAXZ8SL2e9fr0FXvVl1GtV1L/oJW0Q73QsmoRpSP2ZVMn0vcPKgKVidDKSFfbkkoGKFpr",
                    "iSiSoDIwSLDgRHUL4xywJSJjYAeRxwR2EAb1bruTQKrf5sB14AWM68DcsEPMrgGHIuLNKgGJlHGzW8deWutkGpcWl1H7BrqWay9I",
                    "6XkarTTW7mLGBBJp5FSbKWlUvjENS283ubPz0vrh6+to6yCl4xUrzRFMElHGwCk1OWewhbqxiOxgPAbsCIxN2FaRHRHZREjbqEka",
                    "M7r8MAKFwRHGO4ADw+ZRMPaCGdcFiQKCa8CeGXOw0qr9rWYEQlTYZuNbZUGWjPBKlFkbfqVVir6ZWg5CBEFuvHKrvVHXa1ZWzDpS",
                    "l44HaWxwx7HJOge7dM0oNBXDEmAsIqcFHgR5BHibiOxUAtoG2RHYAklESERlICIq1Zas1V/uaLwtRKWX3OJCl5gdAtfN7ACYY1w3",
                    "+LRZuIxw1ZBdgs3j68XiJSqbb/Vlre83OlHBsj+Rrgmvf2d3jmblxrXdLy/ctTU5hMiKAGTN72s/YoaISiIwBk4DD6rIowKPA4+K",
                    "6AVEtlRJEEmAgSCKiDoXL6bCGp+lPS1ZtssgVi1UMCxg5AYlwUozDs3CFYNLhj0PXCLIVSPsmjE3KMFMzAihsiUhNILhTg7arOMn",
                    "qme1uwVi1uYhIlpJ1poP2jrwJhCPHza0ZslonXLt+LsCqU2UCIJIosoY5DTwoAiPiujjYI8KckFVTonIRERUVVQ0vql2/HVEZUu7",
                    "w0L9YSuN0dYFSGXpzaz+EM7MnEBiCBYsmIUtM3cKuGBmj5pxCbHnzdwlg6tmYRfTuYmVKsEsGEEUxaKPDGCEuNuA0E10l5LkRih1",
                    "oGQdYdVL/NqNvY5A7c7KIqtqSDdiaIRR29QmK0xEZCxwWkQeRHgUeFxFHkXkgsApVZ2oipNaEBKFLqKNqocQCAF8CATvKUtPCAEf",
                    "QqUoglPBJQ51Dq3yDhHBOa00tYMEWE/bA2beYGbGnlm4YsYlC/a8mV0S46oZu0FsbsGXwXcWysAsYBYXOVjo2027E0axPtZKehFK",
                    "+Kuz9X7mLW3m3BWKNlIZKnKvCA8bPCoij6vyKOgFETulqhMRceq0EoTUUSYEoyjjwhdFSVEU5Hn8XhQleVHigyf4EHerKIlTktTh",
                    "XIpzSpI4nFMGaUKapiRJQpIkuKRNzaVFP9RgE2MSzJ0yCxcQHjWTS2b2vBqXMF4MojdVLTOrt7shotGcValCu8F1BWupQya7g/FK",
                    "urtG7pI+W2OS1viNjlZUpkUQGQlyToR3ishTAm8RkQuqnBKRiao6UVVVQVwbNlgIFGVJlhUs5jnzeUaWF2RZhi991BBroz/VKAgR",
                    "8GJY4SkLA4nPq9VXmqQMBtXXaMAgdSRpgjptNL0WjAqbZjpB7BRmF4LJoxif1RCeAfmYIdfMWBghpk/BUIGAdo1WL55djq/E+nlJ",
                    "/dekpw/Kl2eyOhrR7gpBo51JRGQicL+IXASeRuSiqpxVlYmKOFFUVaPwItCELwJ5kTOfZczmGfP5PAoiL7BgVa6kOFVSdahTnCjO",
                    "KWnqcM6RuARxNDmVCZgH7z3BexZZxiLLSecZg0HKcDRgOEpI0gTnXINnRMGIApsgE8FOge2o020gCdhzmL0qprNgoRQRixs2+uAQ",
                    "lhCNOm+7W3RV7Ybo1E3WYFNW5RtSpz6tf++Esqpag3ciIkNE7hWRh0XkLQJPicg7ReS8KEOXqLavj+/3wcgWGdPjBdPZnNl0TlYU",
                    "BN+kqCTqSBLFJQlOBdXaRyiq0UdETakElShOo7nSyg81pq8s8T6QFyVF6ckzx2CYMhylJIOk+jyNKVbDVEU3DQaYOTUSsG0L9lmE",
                    "F4GbIYQsyr9CM6QNj2v4qbZA1ktipYNGN1iW9GLpBigTWfIbtpSNRKdbLa4AI0TOicg7ReUpgbdWgjmjToeqos4JolF9QzCyrGB6",
                    "vOD4cMrRdE5R5HhvcZFVK5vv4nenlbMGVdfAI+qiSUK0ceIxuorPp04QcaRJwmAwoPSe0ntCGQjB40vPfJZRFCWDYUI6iP7GJa5r",
                    "DRQYEjgvKkNgJ8BnCDwjKh8T5BomCwthedk7KWI3d7PlvLIRQdL+2foaZUsh77JDl+ZLRGQEnBORJ0XkaUEuqnBWXcdXuBbTKvKS",
                    "2XTGweGMw8MpRVFGk6TR/KRpJQiXoALOubi4Gk2Uc1pFVYpqBbxoJRiiYOq4PZghhOhvnGOYOAZA8FEY3of4FTyLRU6eFQwGJcPR",
                    "oNGYKjJVRIYmnFWVLSycNbVtNUkQfTYI14CFhWB1tBnCao4SI/QWHanXpA7ME6ulJW022sWnzKQHefQDAxOQEdF5PynwNPDkqomK",
                    "dwvemM8z9g+OOdg/YLrIsRAYpCknTowZj0ckSUJZlpRliYprTY/TSgDxeqrRZEkjkKgxtXC6AWWMIK2Ds0E6SGCYUFaRnPeK9w7v",
                    "PVlWkBcFw8GA4XhAkia1GVNE1Mw2RWVgwVxjWYxnDa4JLKxOfdZUf2y5GGhdfBCSWgJ1yl/7ELP2TtZFbfuKNgLOgT0J8nSlIedF",
                    "GLrEaTQX0a76wnN8NGN394DDoyl5UeCc4+TJTe45ucn29gnSNMUM5os5x0cLQggkLjrcKABBqc1QFUi4Dj6murZWIVj1N1uJgJLU",
                    "kSRREEVRErwSkpS8yJhN5ywWGZONMaPRMEZkbcY5FJHzhj3Z5HvwLHDNYNH34NZZ38qE9YxbG4Qk3UTJVoTWFpfqC0qLHw+BHeDJ",
                    "KpJ6EjhPJQznWgS0yD2HB8e8dnOPw+NjVBwnNje4554tzpzeZjBIMGt0lcl4TOISZrMFBBCnJE3GHjVA6jBbWt+3HP0taXOnAigr",
                    "v3apw6WOIi8pCs/QDUlcwny2YP/2EZONkhObk+hbqqDPjKHBeeDJFujiTyuwMjOr7VWV3HZv2LM4lZgMkjoCaFSJPqC4JIhacxLB",
                    "7qUOa5EnBc6LyNA5py5xiEbHXWQ5t28f8drNXY6nc8bjEafPnOT++84wHCaEYIQQOmBk3CkxsUswHxBVVKqEU2onLsuJ6B2rh9YN",
                    "OevCma7Pt9JBzE3KwqMSI7fj6Zyjo2OKsmRr6wRp6ur1UjMbYpy3YE9W618a9hEzu2FmBfVGs34cu1KYr+shFmwthrhS1mwDagUm",
                    "Bg8LPAVcJO6SoTrUJYpKFMZ8lrO3e5tbt3aZLXK2tzd54IH7OXlys4FDVouZQvCBLCsJITp6lX4xa6Ug36nf19GM3KmobUufT7rO",
                    "ptKWyl9Fp+85oRN0JkxnC8rCs729QZKmTSkpWBgGC+ct2EWwAzNuhMChmR2ZRbjYzO6I1IpYwyFIeqhlk+jpir3rQIlDEbsf5C1m",
                    "vAU4K8JQRNQ5h1MhmDGbZdy6uc+tW7eYZwvOnDnN6y88wHCUtnH5yqpJEw4XRdmYKO2YqFVQ1ZqkyzqhTO1U62StKTOLrZYbbA0V",
                    "RsCl2kA5k8kYUI6mU8o9z9bmCQaDtKkomDEMZmcNewvGC2Z23cxyM1s0ha8VSH6p+lqbrJZ+0/Ue3QyzucoQ2DG4WGnHw8BEBE3S",
                    "mJQZRjbPub23z+7uLtPZnHvvPcXDr38dg4EjhBDDUpH+LjYofSDPSvKiQJDozFsn0da4q0yorffbWl5Qz2yZ3Y091CZySxooqrg0",
                    "JnGj8ZBggaOjGXu3D9na3GA4HDRCwZiEYA+b2VPAQTArwa5hZFblFevQwi4GlnRNq/RMmzUaUz1hAtwLdlFEnka4GH8mSdKEJHWI",
                    "QJYV3L59yK1b+xwdHXPmzGne8PCDjeNWlZXw2Qx86ckWOUXpUQUVVyG+0gssVrDTtQSD5dRrbTGn5UfJ3Tln0ZfEtRiNhnhvHB9P",
                    "2d8/5MSJCaPhsN5kicG9ZnbRQihNKME+gnHDoLgbdFIrQdKrITdkgypOtoZ9IsSi0utp/IacA4ZJ6iRJY1ab5579vSNu7d5m/+CI",
                    "e7Y3efgNr2MwSGgZDF3NEMwCRR7IFhne+yb5q7PtmDTZEkbQdQnWB7StXwUyaxkoDYxRl5qtXgbp88k6cJ9USZpzYCQEb4zGA8qy",
                    "ZHocE9ty4hkNBzjnREWGHs4ZXLRgB5hdR+TAsLJnuqTrDhpsoRLIOnl1CAmGJZicFrFHQR4DOQsMnXM6GKSoE3wZODqccmtvn73b",
                    "BwwHKQ8/fIHxeNASBZZKvsEH8rxkPssxCw1c3kORrVv8s5ZVuMb0d5gASwzK9Waivzf7ofByOmeAOiFJFB8c49GQIo+I9MzmeO8Z",
                    "DlKSJFERGYrIWTN7zOBRzF4ymIMVfWqmtXWUapMk60xBz/ZiIsYY4UEzeUKEh4AJoINBTNosBGbTBbf3DtnfPwSD17/+ATZOjFtM",
                    "YCmW8t6zmBdki7yKbByqDulXWpakUgnFZC0WxAoVdT23saspvar3MluyCcVbPXSJI/GBkDjG41FVmykqfC4wGATSxGlV/XzIzJ4A",
                    "LmO2S6zpWx1gWIe7ZgamdmcNaag9RoLIaeCR+CWnseg3XOpAjDzzHBwccXBwwGw+5aGHHuTMvfc0Fb+GytnxF4tFRpaVCBbrEk1k",
                    "J51cSDpcWFsp7/yVNADrlnOF9eRTu7P/6CaXtedWYmZfBgaDlNFwyHFZkudFTG7NMEtJnEtU9bSqPhJCeMTgKmZzKl9iK7zfGGEm",
                    "toJ89fi5IsIYeNDgCREuVEwRGQwivhNC4Phoxv7+EQeHh2xvneDcuXtxqhiBLppsQFmUTKeLCqvSCByiHYJCpz6+xmm3MYbdOWRa",
                    "5hhja4mR3SCmyykWWZWXdP4XAU4hccpoNGSRZWRZ1miKAZaYpGk6FuUCIk9gdhnYBcoQellqh8ewrCFGB8eCaNJa7RCR0yKSDIYJ",
                    "SRoXcTErODqecnB4RPCB173uHMNB2tmNNSxgFEWE2/Pc45IIp/esdBVmd31AG+UtC8BWyOWyNqNdzmvXa5H1CGd2x5I1EkuKLlWc",
                    "jyXjwWBAnhcE7ymsaIgeoi5JetaFq2Y2ByvaMLstu0dwsesiKwZHFdsLyFiEB6m0Q0TGTkUGgxQRpcgDs9mC6XTK0dEhZ8/ey6nT",
                    "91QgnPWA/iIvODqaURYBTRStyGYNhGE0pNt+nkHDiLGuUJYIhtbJIXpsD6FxnC3lc1VD+q+/QxYfyy6YSFVh9GAwSByDQUKeB7z3",
                    "5LlVtRsnIjoW0QvAEwiXMXbNKOsAb9mfJQ3+hSG9qFES4LQZj4jKI6p6WpBkMBrgEkdZBrI8Jy8y9m8fIsADD+yQJq7P3a3M1PHx",
                    "vKp7aIeMYStwDsv9ItYS9tZS+7vcqM577uZXuqZPpe9PlpmkiDXMRcFQHx2JSsvsdIljOBhEizGfUxQe50qcJsRCppwGecSwR4Cr",
                    "YHMLFOu8YVLf1PoGWsAq7ZAnBC4oOlaptEOFbJGT5yXT6ZzDw0Puve8029ubqGuRVkHwPnB8PGOxKNoWhRAjCmO5H8M6dbEllLnm",
                    "hVlXm+7gyDtm0MKqJljH7Pmmf4TVsLc2HB0w0gNKvKgFw0IM19M0Jr5lWVDMYwUyTcvIM0DGzskFM3sCs8tm7IKVYD0oUZvEcCnH",
                    "BRITThnyiJg9IiKnzSxJB5FeE4JFSk5ecvv2ARaMcw+cxSWus4BRMNPpnPk8r5ZUKtS286HrDbHEkm7gc4nOs9k0FQcgWKz0tYxJ",
                    "6Tf6rMvkbckFyXr4Yh0q2TWJ5g2rnLBqLJ4lSQz/h8Mhi0VGnucROY67MFHV0xiPmNkjhl3BmFudl3S0NGlu1N2fwkBMdjB7GyIP",
                    "isjYMElThyjk84Ky9MznC27v7TMZj7nnnq1KWKFhLS4WOdPpvDUDTd1el5x5B26T1nS4xOFU2T845LWbt8jznCRJ2Nra5PTpexgM",
                    "UsrSx6qm2JJfsMbL+9A6fOtuf1tKczrRVY8kIjT+1cwIPhLiQrBGu5xTLHEMSUnThOl0QZ7luFgYE5FkrCoPBrO3mdmfY9w0rFwG",
                    "GpII9mkv11WzBGHbTHZEZFsQp0qjAdmiIATP0dGUxSJjPB6tgOi+9BxWkVdXADUYWNe9m4Ci8jtiECxEp4nw/Kc/y+/93of5zOcu",
                    "MZ0eMxwMOLtzlne+4+18/dc9xX33naH0vrlEsNbpq6sKWiGWj+NmsQ4jRNZwqO5MgfLe8MFjIQqj3nhmFhNki4IaDgdMp3OyPG/J",
                    "Eogz1W3DdjC2MUtqtnFjr1RIumpfO7YQSFRlbMIYJDEzSQYp6pTgjXyRU5aew4MjnCrBBw5uHzNMU6RigRwcziiycol4rf0PbS0M",
                    "HsEcq2rfxmRjwH/6o2f5v370X/Kxjz9PIOCcEEpPXnp+/df+P/7b7/y7/M8/8gOcO3cveVY0K+p9YDhMmM0XXL/xKie3tjm5tU2o",
                    "6vo9YkHltFfqJd1cKBAZKj4QyxudsnZt/52iPtZRBoMBqkJeFCR5THpFRJxZUvW6jEMISdfpqUXT7H74h/6nfo8cpIjcK8g7VOVi",
                    "krhzgqTjyUCSJKHMS44OF2R5zmuv3iRNEjY2T+DLko3xhOFoQFkG9vcPm4eWDodKlloVatNS5+FlWTDeGHH12qv8o3/8T/nIn/4Z",
                    "k81t3vDwQ1y8+FU8+thj5IWxv3/Is8/+GZub27zr4tsZDAaxhgIURcH2yRP81u9+mB//iZ/lC59/kXvvO8O9Z07HRa3N6h0TS+m1",
                    "qZZlqIRhPUZ/90tFK78ZMIO8KJjPFxEpVldXOD3GvmFfNAsvgR3XlV3nhOFoSOK9jxtUtY58ByJy1rDYLCMyQJBoQqIzD8Ezmy3w",
                    "wXNiY4ONyZjgI+Ftsjnm8PCYsgzcraG0zqCbSCsYQYzgA5PxkF/59d/izz/zWdLRBmfOnOKD3/t+/sbXv4fJZMIv/+pv8q9+/GeY",
                    "zzL+7S/+Gt/w3vfw5Fe/jSzLKLOC0WjAtRs3+Zmf/UV+77d+m8FoxKkz9/HmN30FToU8j2XhBtLpIBTdcKsmc9fMSenUcGRN34uo",
                    "oE5J04ThcIiFQ4q8wKdpJBLCwER3RHgM4ZNm9poIpYBpxcLUYEawWHKtcpLEzLYjgUG2zMw5jdmpBSPPCoIFptMpqspoNEDV4ZIE",
                    "nCNbFBwfzXr4Va8eX8Ej1r1nVXcuvSdJlNm84Nk//SilJMxnU97zX72b7/2u9/EVDz/A2TMn+MH//jt54xsfwlzKiy++zCc/+Tl8",
                    "CLUDZTga8cu/+tt8/LmPI5rwjne9m3c/eREVR5EXTdTUfrWE+Pp3IcQkz5clZqGvTdKGyjUdVqitQKS1jgYpiXMURVHRjAJl6Z0P",
                    "YcsH2wnBts0sqX2RU8GpI/HeEAmYRi1RSCDaORGSEII4F3Er7wO+omBmWUGSpCRp0qC1IMymi6YW3kvyumHWUmxah5whGIPhgP2D",
                    "Kbs3d6OdLzwPPvgAw+GQsiyZzXJOntzk3M79MTAoPVdeeoUsK7AAGycmfPz5S/zcz/8Su7f2OHPmDD/0A9/DO594K9PD4+iMnTSw",
                    "RYdf0Po02k1zZ9SStrWt242tMdKs2fbzeUZelNV6mFQh8BhhrFJ3QUdhOhGSYAFfQyZmiQlbCDvAtookMVpxUSAV+7zICgiBQRrp",
                    "/eqUdJAQQiBbLFCnvRp422Ooa1objD5KYaQVUSJy/D2HR0f4KgGr2xYqOwcYi8WCbJEzGQ25efs2//z/+XEuf+4ySOCb/tY38zfe",
                    "827y+aJZGKvS/1BPbzCWUOWWh9anF3UxHpq27hggWs9fRgpszfcq4rPH6yVg2yKyE5AtVQ4FisioMTTScIzgTcxsYMZZkMcE2TGz",
                    "AZi46kOUZXRseZY3lJmW4hlvvjqlYbmfRCO7sOs6q9eoE/I8Z3vrBPedvZ+yzFEHl/7i8+ztH0RoIXHs7R9y/foNfCgBz4mNSSTR",
                    "JY5/94u/wX/83d+nzKY89IZH+J7veh+nTp5kNls0WmiVX7BQ0Uh9ZJeEEO7ac77+F/1PXPsZ55Q0SQhmFEVZ30O89wPvw04I4bFg",
                    "4ayZDZC4ImYWfUjHnjpgy8x2qu8OiSFdCEZZRA0pvUdVonZojBC0yqRcpU3tMxrdqFK0ahfQdgfW81CcU0ofGAyUr373u0g14IYD",
                    "PvrRj/Gbv/X7XL16jddu7vJLv/qbXPrc5zBfsLE54uE3XGBjY8ynPv05fv7f/gK39/cZDhzf913fztu/8lFmx9NmsWMnVoiZfvNv",
                    "W0N87mtKu4Okp9/CKnhWd22lVWm79BWHON7PhRC2QrAdM9sycFLxW82MJAQjSIhzPCKjLAFSwxKraMGY4UujKDxF6fHBV5BGXPya",
                    "c9v0OaiskAdU6JNYO+jusq9ZzDK+6emv59d/9dd4/tOX2N27xf/5z/4Fn/z4p0CM3/zQ73Pr9h6WL3j3X/9avvri2zk+nvGvfuyn",
                    "ePELXwCf8cSTT/Gt3/I0gyTh8GiOOImQR6efrd4My5NKeuNA1rIgVmF6sy6DsmokSitT72OnV1AhRHOQAKmIJjVfSYgRplq1cxoG",
                    "o3VKRdYCemWrdoRKE7Tqv1CtMKo6LlehdhcislLG6DrOtnWrYu6lCUdHU9708IN839/7IBcunMcwrly5wk/+1E/zU//6J3j1+jWc",
                    "wVc8/Hr+3ge/i0fe9CC/9Tt/yO/89u+T5wWnTt3DBz/4XVy4cJ6j46OmzGFiGKEP43dJ0N3mwyUnbt1W6CYy7Edn/SispTFF7Yya",
                    "GOqozhDrXsdiUpzUIW/oNJZ0qaU19B2bLKNAanafSEV2XqqIxnkAFcm5k4CZ9BfC1s5CifHk0cEx3/m+v42FwL//97/Gyy+9RFZk",
                    "pKqc2Jjw4Ose4tu/7Vt4+r1fy5Wr1/jxf/3TvLa3h5jxjd/4zTz93vdU1JzI240IX4yMvDd8GaoeA73LUJyKCrWGu2Wy0iG/VPEV",
                    "VFwHFbbeelIh0aGKKswbXjyJhYCptg0ljbSlyQ/MrHJ6Ua2kISV0CG9LhYgVpqHUvZxtUX+ZGdpEOKoE7yHP+O++41t5+1vfzMc/",
                    "+Sn29/YYj8ac29nhLY++mfPn7yNNh/zkT/07PvX8pyB43vCmN/P93//d7Jy9nxevXOXKl17mtdd2CWVg++QJzt53hrNnd0jSFO9L",
                    "TKyCNlpzs0ywE+mbL+sQE3rl3Q57shlYY20BbeVriZzR+JCureqrpzQ/+9opNkNqpEN6k7vsMlbKtHettVaN+VSqPptOeeub3sjb",
                    "H3sTZVkBUAYHB8eMRkM+/Mxz/Mqv/AbT+YKN8Zi///3fw9ve9mae/bNP8iu/9h/48B9/hGsvX8OXgXvuuYdH3niB9773b/IN7/16",
                    "Tp0+SVmUMVNvAFC5O3+o6zO6xflgiNYmPjTlh3pTe8BZu77BDDXpeaOG/W7LFNKq39qZ69BVGgeAVo5cRKvBPdLjy9ZxetN42eFQ",
                    "rA0dlyqCjY+p2tOmxzOC+VjYCkqelUwmIw4OZvzYT/40V195CYqCp77hb/K+v/PfcOkvXuQf/uP/lY9+5COYGePxkCQZcPVLh3zp",
                    "S3/JM3/yUV56+QY/8j9+P9ubJ1hki4Y/3G6Utse8m5ushsUdZkywHvwfmo5hmtyn9detCWukYVTQSbBeqbTbotB4oC61sm6eadrI",
                    "1qwwdxsjsfzq1jRap4HIQnXvqtFT1CEYaerYPnmCX/jl3+Aj//mPMV+yc/48P/w/fJATmyf43/73/5tn/+SPUJdy7oGH+ZZv/Ta+",
                    "94PfyxNf9QSTrTPkRcH/+9M/yx9++COMRsNYy1hD+VnHVqmfqd2p7XM34UJl7mvIpGu2Qs+frF5LLbQSbBx5P/Tok8q0arSsmjDr",
                    "XvDVkU59FFfWmTKx9vrW7zRqhEK7WQTDh4J7zmzysU+/wM///L/h4OiQ4WDA333/+/hrT13kw898lOee/Si4E6gkfOAD7+NH/9k/",
                    "5Uf/j/+Ff/JP/hEPXXgdOjzB0cEBf/iHf8zR0TGT8bhtM1tr91ldo6W1rCueVpH4QqgSwtI32uM7gghL2tIMeuoCfHcymFEVpSEe",
                    "O62+OrBCF7uSv4q93I2+7kBAsN7wyWgKy7JkPBkyXcz5Fz/+E7z44l9ACFz86q/hA+//dra3tvjMZz7HdOGhLHjgwfO8/zu+iTOn",
                    "7+HW7j7f+PRf4+v++n8da0KScvnzX+TW3m2Gw7RbCOktULMu1s85rBOJ9pxA9U8fAnlWRPTCLIa9VSLaaH/js0NzH12Ohekwgite",
                    "L8FC1XJMA5PEL21MlzTc3XaKWM9t93IPlimud+kRaKtERmBz6wS/8Ev/gT/6/T8geM/Zszv80N//IK9/6EGCN6bzBaYCtuDh1z/I",
                    "ye1NskXGIlsA8ODrzjEeDAHH4fGU+XzRNvV3+vtWzOdSrtGa2K5/aKXlSx/LAaVfRbYr8KzXRlEVvrTdEFb71hIogLINva1ZdFVB",
                    "K4E0TfbCytiNL4vquRzGiKzVKFWlKApOntzm45+6zM/+3M9zcHBImg74wAfez9d97ZOUeYH3kDhpQI0y1PvA46ppfmURKvxGK4Ra",
                    "1wQ1fb5Xz3yxZNIr7bGOL4xFspJFlkeTZbSQTTAzs5LY7lYaZu0kpnZkZX1tX01Yu25x0JevaweqLYjYmKyqZ7wWjHNdX9IuTK8f",
                    "0GStmUKWfGnHRHjvGQxS5kXJv/zJn+GLf/kXgOftX/Uuvvu7P8BkNCFbZCQOzp69n+EwARnxxS+9zOdfvIKqsnniBLt7B3zu0osU",
                    "Ps41u/f0STY3J3FqhHWCHVsVRrdbud+X2c3W2/flRcl8keGtnbpZBU3ejEOD6waHZuZjoBDhpWTJQORVs+ILwDsM7gOSYEiElLXT",
                    "Hx6hgdiwGQFGs/g9hCV+7DpTJHcN83vRWAiB7e0tfuznfpk/+N0P4cuce06f5od/4Pt4/evOMZ3PERXmi4J3XXyC150/x/7tI15+",
                    "+Qb/5hd+nWE64P77z/DhP36OZ/7kz+Iu1sBXveMruffMKRZZ3ilarWlbkDUM+R6XrB2KWI8LmVdzVbC6uaqZ8Zcbdt3imMEbFiyv",
                    "tGZ5+IzEDlLjELgemxet7O6KJEkas1WbkvrfUo28EGlf39QtZDm+p9+oKbau2QOpnONwNOTweM7Hn/s4W5sTVHK++Vu+hfd87dc0",
                    "QwbSNGH/4JC3v+Uxvu1bv4lXbtzk6HjK7/zOH3DtlRvcd989fPLTl7h1aw8JJW/9yrfyzd/0XiaTEfu3DxCVJvzvaqn1Oeidn603",
                    "itsasDKiu7PZgkVWtGXfxtxZiXFQzX48NLMy4lzRsSdrWGQlxrwZCClYCEEMoybKed9GVHUdpDFLoqgGmgZbW1WVOsGqhSZ38utV",
                    "02d8bckP/uB385mn3sXLL73M3/nb38zGZEyWZU1NxpclRZbxwe95P7cPpvzOh/4jt/cP+OwLL/DpTxWkown3bJ/godc9wD/4kR/g",
                    "icffzHFVRaxrJass+05DT+fbSlgo7Tiloig5msbhCIlLlhIuK4nDOOdA2SSQPtKLElntfS7N7KDqIj00s63YZWqkacJgOGhmk4jE",
                    "glEdwkbH7+pcvw8oLpdLV5iFttpoU5MviL0YT3zlW7n4+NvIi5JQBvIs6zXgJEnCdDbj5PYW//Af/ACPv+0x/uRPPsprr93ElyUn",
                    "Njd54xtfz996+r285bGvYJHNKfKiGkC2mgP9l/zXbZlbLBYcH88IIeDSGusz4rAoDivtOMCsjA4/RmVmlUA6gJqJkBt2I45StXcQ",
                    "7D6MxPsgzgnD4YDZbNZAA7G/g6aOXo9RjfiX9UnRdqfWuTUpy9KoUQvGYjbv1FM6U4s68b+qYz6dMxoN+Y5vfZpvfO/Xsn9wjPcl",
                    "JyYTTm5vEhCm02nTJ98VRn/khS2T+JcscNthJcQRg6X3TI9nLOaLauCN0syKhlyQakxtuGFIbiZWEyqCD7HI3h1eaTHsPTTjuoXo",
                    "R2IiE23ccDQgTRMWi4LSh6asWlYZqYogzhEDB9/Q/3snH8jyAQg1ibXjHK1P6azrC6GLvXWwpd7cECeUZWRWusRx35mTiMZC0Wyx",
                    "iBQlkx7LpLv+tiYEtLt0Wgmx/QARskXG8fGUIvdxnGCDZigiWiIcIFyPa2xlzPOEMgTKsiSpS6lL5IMSYx59iZXBByu9iS89w/GQ",
                    "4XDIfJZRlrFoNRgNCD4G/VpRKp0IpusjF2y12WaltWnFfLWa0PVB61YoWDVoQKWi35Tt8KL6/cF6yd2dNFd6sPpSy0IHfk8SR1lE",
                    "7ZhN54QQTbzTJk8zUUpgDjJHKGv8MpY3AmXp0f400WZdSuDAzK6HYAfBzPtqjJEFYzQaISIUeUGe51jVDNlWGWvgUXuEMlnC/jtz",
                    "dTuxpPQS9FVSmixlzqtFLyoA0EJbRujlFyECgaFTTlhXs+jnHctoLQ0mFT+7Mp1OOZ7OmWU5aJw0JFoNXlPxInIgItdFOADKujxu",
                    "IRaoyjKW0ltwsH20GCubfdp7fzWEMPeltzzLKYuSNE1J05Q8LyL1PitwiVb2OPR23XLz/92wX5E7MztWwc/VGS3GXYpBHbS1DjH7",
                    "4OmSAGoIfSlR7L4nhFDN3kqZz+YcHU2ZzhYsFnnTP6mxRGECc4GrovJpkOugeUPZrzjXsU/ftcMorX2o0sz2DLtsZpe9D7sh+DLP",
                    "coq8QEUYjUZxsOQi5/h4hveRN1UXaGx5ZpXSgVg6guqwAG2JPNcivUs71zphaaNR0kJAtpRRB1YB1M44qFXBsaZu0Udoo2CN4WBI",
                    "KAP7BwfMFxlH01kcF5imsWakICqlqO6KyGVBLouwJ0LZUlmj6QoGyR2KfgbMzbgaQvhE8P6RoJwuCksWWSZJkjIcpqgqi/kCFWEw",
                    "SNjcOoFaVa/ulnOrfKRtnZPekH+707gelrCkbra81JDZ7bVvpussO+olxHYZvbKVv9v6KUlVYjgaDUnShNde2+XoaBbD3aNpDEAS",
                    "F09EqLQD4QoinwCuishcK+2InVnWaEmiHQh9ydiXZrYLcjlYuBy8XEB1vFhkaZqkcX7haMTe7i7OKYdHwnA0YJDGXruy8N15MSyP",
                    "XpAlMLebElsHsOuBRUsosd11pq31ehD77MT1Q/WNPoQurINSYv/KcJAyHo84PDzm1q3b+OA5Op6R5QWj0ahib4JGMvWuCJfjl+yK",
                    "SCmdProuM0d7Awv6O67SErvqvX3CB7sSQpjnWWGLxYKyKKPZMpjO5sznGbf3DilDwNUDitfWRpaJpNZv8sSWkfCVcNNWdnNrxlZN",
                    "D009ojE7dJFb6xXlrEsKWi69Vs5XRNnY2CCb51y5cp3ZIsIkR8cLpOm9bwrZc+CKwCdU5KqqzJsCRW+acrQgifbG5fWdbzzegV3E",
                    "LvsQLoNewGw8ny9SM3DqGI/H7N7aQ7UKd5OUU6e3Y89dxVZRVeq2B6PPzuhiQe2qdvvT6TPU1+z45grCChRgnTLr2vEbtmSu1px0",
                    "0CNiC2xsbBDM+OKXXuL2/gHjjRHHR1PK0jMcDprakYiUgu0Kte+QXYGy29bQwPaVL9Ru00mv16Hdj3OMq8GHT/gQrvjg51mW22IR",
                    "85DJeISIsrt7QJ4X3L69z+H+cYe7pW201bVXa86dsm7U0wH3emS0XuS1NGqyY27qWezLfmAZOl+tA6zibl3Swmg0ZDhMuXr1Otdu",
                    "3MIljtl0zvHxPEJLA1dHGyZC1A7hEyJyNeYfUnezLs1DrtoJpTuAWNqXdh6qNLNdwy6HEC6HYLvehzLLcvI8R1WYbIzJ84y9vUPy",
                    "POf2/j6HB7NqDIVUs2+lGl65MjR1JTS1XkWuYzpg9bUreUN/0IDd6cAHa1mTvb247uyT6mrD0YATmxNuvrbHlauvgMTuqqPDGarK",
                    "cJBWtSJB4hFKu4hcRjvasRKod/9p0WTdaQB/iwXa3IyrZvYJ4E2YnbLSbwq5apIwHA4YDoccHh5VI4wS9vcPERXG4xTV2LNnJgTT",
                    "ONiym+B1GjHDMhtlmYZ0l2EAsjzG4c6EnbYbf0kTatC2mb9CZDgOhwM2t05wcHDMF75wFe896XDA4UHExDY3J6RpQvAe5zSo6sws",
                    "fEmFT6jo1SoPacgEJu2gpLrOaAZJA5trS6laPiHRgpWI7JrZJWLx6lwIYQA2dMTB+uPxiCyLUx0Sl3DqjOP4eEoIQyaTUUXAdjgT",
                    "AkR6DH0H3Bsx2NMM6biGbuQjq2TtDhHPOgfodaqtbT9Hc9xGf7iMdJZJRaNmbJxgejzn85+/wmw+ZzAcMp3OImi5MWFjMiLPCzAL",
                    "aZpkwcINC7wgopekGjojKh2ugSyF4fFzJcvUSWHtuNvoS+CLZvYMsB3MEiv9OQuMEJPRcFCNv/Ps7e2TpI7UOaZT34zGU625wLGb",
                    "d9mQdxHWVRDYvgykuGXW90LYXtnV1r5X65nAjVkQ0iRhPBqycWLMdJrxl395hf2Do2oCUDTZmxtjzpzeJi8KyqKwjckkU9VrxSJ/",
                    "zrnkGVX5YoVf2TLlqz5dRxpox6o8pHtmYc0e6ZiT6ilLsJuGPVdNEUqC2deEYDvqJNUkaklZnf1xe/eA1CVsndxgNptRFp7xZNj0",
                    "usds3pZAw9W5Jt2xe8szSejWwGyJAdkFBZcZ952KX93nkqZJ7AIOJZgwHKZsnJgwGAw4Pppy6dIXeO3WXuwyLgqKLOOe7U3uu/cU",
                    "FgJHx0dsbIzLyXh08/Bo+pyZfEide07gpqqUfWbO8uZpk+VE1owhuiNJBLJY3uU5w7bN7GywsG3IJoimacpoNIygnQ/s3T5AHJyY",
                    "bFCWc3zwDIcVU7CTHWpTFbRV0NfuNAernQu5MlJOWOIqL0MnsaEmSZXhcMh4MkZEmE9nJOKYTMaRqyXCwf4Rn//8l7j56i7DUZwc",
                    "keUFJ7c32dm5FzBu3txjNBqGUydPzvYPjl7MsuKZ4XD4HHAdkUxEbdkKNdRa6Wtz0kYSK/Ful2ZQq7yJSGZmrwKfBR4zsx3vbRDn",
                    "+UahDINR5AUhBPZvH0OA8WQEVVvDcDAgGbhqxFHt0EI7U0SWYPG6c7kzGkNVOrXsNa1lPQAgCk+rmY5pGqGfiCwkOJewyLI4+2oY",
                    "f5dlBYeHU27cuMlsPmNjc8J8nlHkBadOb/PAufvBPDdu3CJJk3D2vjPZ0XR+4+h49ll1yWdVeRWhEUYPTRfpd2J3TGjSJXpWnW4r",
                    "LPZ+vC4BbAa8aPAMsG0huGDVqHFVHaRpjJh85CJNZ3MMYzweV/B3ICkTBqMBaVI1tZi2xxhVXNsemGdV56yxNL62M5qjw6mIbco1",
                    "l8w1i52mLnZ+aTtss6gOkBmOBoQAt28fcnQwZZ7nVRNqwnw+pyw99913mgfO308Inlev75IkLuzs3J8VefnKzVu3n/PBnhkN9UVg",
                    "JiJBtFtZaDf/8hGttY9PasS0AblsfZdja6stFrCQm2DPWcVcCSE8Kch5RIZORNMkpZSyuUKW5YjEvnZJErIsxwePT1NGo0FlxrSi",
                    "WAYstAcCm1VHndr6hLBGbmuWS5xu6ppO2CRJSRJtnr8OGprSafV9fpQxPZqRFTm+LMlLz/HxjKPDKYZw/vx9nN+5jyLPee3mLVQ1",
                    "nN+5LwN55cqr15/NsvxDiUufA7spzpVOOx1m2t34nTW1/gS9pAv1CutbI9bQ8A3IJPqTZ+u/eLMnCeE8IkPENEkr3lbNJCxLFgvD",
                    "UmMwTAkhMF9klL6Mh3WlQ9RBPEiqD5P0D/2RtdiGEVCnjEej6rQ218e+QlXfCJ7gjaIsWSxijWeR5cync0pf4gks5hnTadSKJEm4",
                    "995TnD93H3kljMS5cP/OmUxd8sqLV1959uho+qEkSZ51KtdVXeZULSbFzWSZtZhhU3bo+ZAGGZV6EunSsdOrtqvqEV0Icg14tj6B",
                    "wFt4ksB5gaGoqGp79odTRQy8L8kzYzAakCQJVOdQFXmJSx1pMqh60rUZNd4tSjV1dq2evQqzVByaRPMUAwUaUrOvaDZFGSjynMU8",
                    "Dq0svafMq7OpLA50Pp7OKYoijhcfDTlz+h5OndxiejTl9sEho+EwnL7nnszEXrn68vVnb+8dfUide9apu+ZUFs6pNYzOqmWj4bKt",
                    "UFU0RrTVh0pWhxbLGrKzrR3MUtmvSij2bCc/uBhCOCumE1V16pzWJGyXxiMgao3Boo121UDMMi8r6F6rw1aSeMpONTSgNgFx+gG9",
                    "M81rGx2CxXY1M4KPPivPC4qyrJpX6970Mp6w4z2LPGd2PCfPMnwwVB2bWxO2tzcZDYYcHh6SLfJwYmPit7Y2Z3mW33jp2qvP3d4/",
                    "/JCIPKvOXXOqlTBcexpQddRG3TlQe/N+u1/t5AOJWNWzbEtZoa3D3WR5znd08yoLMblmYs8KUprYgcFbLYSHMTtTigyTxCkVQGeu",
                    "Pmcq+gzvPaUvI2yt8QQdC7GmUuRF3EUVmuCqGrWrPmxzXHuPhxvnWdUEAglCIDR0n2BRYItFPEVnPl+QZTkWDJckTDZSNiYTJhsj",
                    "LBj7+weoStg+uZUN0vTW/u3DF2/c3P3M8XT2DPAx59w1dbpw6izynV3D6oy8srYrmZVTHmr6RPRxyV8xmKDXrLOsKTVcH8f+y0KQ",
                    "VwTJBbkhIi+Y2VPB7J1FWZ43syGgJoKKj4NinMSETGi6jXxeVOMz4slqNTAZqsO7cuvAVdrjAjT/rrNu51xFegBvkX2SLXIWWcZ8",
                    "PiOb5xR5iaojTQcMh2nFF0iqvGSBN894NAqT8Tgry/DKzZuvfezW3uEzeVl81om86JzeVJXMiZpT7R/PVElh+QCCtmXDOgeEVbPf",
                    "ZYluwpoJPiLC8iluUp2IFn2OIgQzkQzhBsihql4PFa8rBLtYWHnWsEnFENJ2WFpooiLnoBSpzrotKfOiiQDrcwtpwlVZcvJCtysl",
                    "lNFM5UVBWbFj8qKgKHwzLytJEkbDIUlaHdXqFO8DWZYTfGA8GYWNyYZ3qrP9/aMbt/b2n5vOsw+Z8Zxz+qqozkSlVFXrtmio9o9m",
                    "QmWl+bqNtKzD+5Iq7L1j/1914Zp0rFJVzNo8QFQh+A7zUQqFw2DkIviWmspbSh8umJWngoVJCMEFc5qUlTASJanDxMSROPAGZVli",
                    "wVNUOY3vQCSiKyX4mGBadcJniL31NXSiCqNhWvWQa1youn05GLHG40mSJGxsTHySJrPp8Xzv9sHBlaOj6WdLb8+oajRRogtVsRi0",
                    "1D6j1Yym8KedITtSBx9LgzX7ieGd2n87w1Y7AwHqrirRSJOwSiVDqCAQqcu/tjCzV4JZrnDDsD8HHg8WHi1KuxBCOFV6N0mccy5x",
                    "6op4omd9UKRUE9oUwWo7LIpY6GXswUIHKrHmGUnA4eLo+kZooRnfR4BgvilkhUjyC5PBwIPMZvNs7+jW3pXpdH6pLMvnBb3knL6o",
                    "WpkoFXPa9spo49O0V31tD83un6vU4IaVtqq66NTv2iPbZedJ51jRzuRnqadTm8UMO9Q8X7MQQiZwQ5wemNlVM7sEPGrY4z7Yo6Gw",
                    "C6UPp7QsJk6cc061DRHb3ds9cdlEltBfa5S+Zd9XUEwF9VfdYtWUuLrGIQ3Kqk6DGL7wfjadLfbm8+xKVpSXgvfPm3EpSZKrguyK",
                    "6lxVS1WxtoNMm3tqLYS6zNdNBvuhbAvyd46XwjTWQ+5W/OmlMc1B8u1R7nHqZ0zI2vzFaiTXxEJRcVjnccx2uGrGJbBHMXvcl/5R",
                    "L1woCacQJopUBzwLKlUWossTIaQ5dSEY7QiPerc66Y3AqI84jwKL6FaVnoQyWCiyfLbIi708L66U3l8ys+cFueQSjYIQmYtoKSKm",
                    "jVmtzuSt7llrRjvdQjqBqdA90KY74KZbkYyHzzeSkrWFw2U0OBZ2OmxDs/hAFXEMUdTihLpouzV20ZkVCGUwmYuFXTOuUgnGjMd9",
                    "8I+a2YVqLFQSR5PIQERUm0N3m/MTWtNEd0RHdSKo04pw1ow7t8jGJ5hZCMHysvRlWfrSe3/oy3DFB7sEPO+cXsK4GsuvzEWkVFGr",
                    "e1D6p4xq5S9o/FI9poN1sxnvMh5Cq/kwbWLYITXLynSbVX2xDgW1PVuqOpPQaTU6ouauVhMNxMwFCnBlCGFuZrsYVzG7hPAIxttC",
                    "CDvBbGzBtjHbQWRLRBJBElEG1W21PtKi7i2PPscjFii9ECcrSkAJVRtZGQJlCOEwmF23YAch2Dxg10Xl007kMnDVsN1YjJMSEdOa",
                    "ua51h5g2vOWWwyxNf0wcd9tWHVvTrh34p1ZbeuyT1qkvZYEmspSWrHY/9X7uNKxo52etfZZTtK5HOMOCmaoWFqwM2BxsV4UrQcJn",
                    "RHQLC2OwHYPHLNhOPMPEtgnsAJsIaUPG6EwWFQEJnY5goRDkSESuG3YQK3dcF5EXTOW6qs3VOMS4ZmZ71d9LqwbNV7YzXr8Tekst",
                    "jE5vTXeiReNFuse9LrNuRNuWuY7wkiWi35ITtzt2bHZdT5fCKdX0OZXQ1C2M1REUUmmMmBVmVko0DzdFLEFwQdgKwZ7H2ALGgu2A",
                    "PBan3cmgR9nvnN7TbT0TkRyR64i8oJF1Pgc5BK4pxC7jYGXV7FpKFY+FepGrHEKkPvi4JYRoJ2TuFZ+0P9LQVkpNbc9h6JSb42lE",
                    "IeYhslIFYckh0TbUNGd6tHWIOuqsJ3KqVvWN+rijqgBVn8jjnDSnN2MBC2YiUohYKWqoId7LUQjcrPyJE2MLIQqo7pvrkBPaVuze",
                    "IDUvyqGIXFORQ4lt3qURc6T2VFTr84Wkzw1qoqeuo67D8mZQW+cwzqXDz3qYVUdjYrNen1uQrPc1fccj3WMiaIfYW+cDNA9Wwxlh",
                    "ucnGYRaaTt04uKvaGRbqfMBiT4dacBaCWVlPClPkCLgp0kaG3cM1evuyU+MRoVSRXES8tDvIqpHqS70hYS28r71dr81NtXcMoHTQ",
                    "HLlDm4WtLK+KNhtTkE49ZPn8P+oBXIHe2eC2nlTWHXBv1h6C0uPldYbyN0eASYzEamynDmMrDayCVzGNKUVp63r+1nZgdoblqJjW",
                    "Se0arC6EDsE7xPRRulPvhLX8KO1N1LEeeNOc+CDLBzuzyjzv+JhEloTRP3xd2vayzgk2zQzLztS0OqOXL+eQrsoM0Amh64RQVHrw",
                    "tPWY13SyDuud3NabTEefl0XlD0S6KaXUnDO6k677w3i6PDDpjyrsnKNrHRPUOfakPZymMvE12Ng9zLN33hbVGVR3o5msnGAqd+AD",
                    "LtUl6vp42whUO0Paub3NuI54VHdSnRfSCLg+FqLq6LVmvGsfbq/zgO4Qztp8NllzQ4jojHsSwdwyTZU2TK8/dGiPP8IqR71M6q7+",
                    "3GmKWqnv9U8UDT0GR+2H/39DioOAxK7GqwAAAABJRU5ErkJggg=="
                });
                case "÷": return joinPhotoChunks(new String[]{
                    "iVBORw0KGgoAAAANSUhEUgAAAGQAAABkCAYAAABw4pVUAAA3wElEQVR42oW9S49l15Xn91tr73Nv3IjMSCqTryQlpsR6MJuqUqnk",
                    "YoMwWuiBYbdswO4e2IYNowFPDAOe9BfwuOGJ/QXchicGPPGkYcNQD/xqucqEKauEsiSTPVCVsouZycyMZMbr3nvO2XsvD/Y+5+xz",
                    "blAVRDAjbtznWXu9/+u/5PG/fEb+svx/A0FAOPiSxQ9ii78Pt4/3NAQwWT5W5s9Xv4JYfisy/bV+mfz+ym1miAx/l9l96i/DqieR",
                    "+lYQwWx4zeF5WTxXfYNUT1MeVL+D8SJIeX/VtRCZvzdb3B/DS3V5bLgmfM2XSP2xy3OVR4sthMH4ZnX4VQWtLtggqOE7VR9IRfLv",
                    "HAoAAxUwye9ZLN/fbLheNruwcoNg64syXMj8KFsIQ25+0M0XqPrJDu51eFDmBxnAi8jsDQu/RSCLBw8vrZWE5eASCCpzUYlMp7F+",
                    "PZVaO2UUZHUOi7QW2jk8v8wFaNig8ZaFf/Cg/PfhtFt14YT6mFYPs0PtW1wzqQ+dlWuiC0WbCcrGx/vJVOTHYHaj/A8FJeNto0kS",
                    "QYpQpJJg/tCCyniEMSkCELCU37CaIJp/L9osZlIMmTkVWSF4syKUlF8o2eJ6FXMBgqqFZHQC0UwGgzNe88nkTe95PFqyNHV2oP3T",
                    "cZmsiw1SLv/mtzuJdtIMqcxpvq8fbJwsbLvVshxUX6X6XVBd+oNsJ7WcVhuENpwO0fwYA9NByIK5/KFEEUNATQQcsDIVTzJn6Cli",
                    "74CcgjkkP68h6HhOKz8oiohFkAvFHht2IUgEgpl1IhKH4ycmNp10AZ0+I1Iu8HgR5o5GRi0ZfrrBQEqtMZP85r5t0BCVyT/dYA2H",
                    "Azc5J8Hp4VnJ99GZA5PiW1TmCj3erXxAFRUwj7EyEQ840FMz3gE7xcnG4L4ZHyJyH2SFQRpEroIkIxVVVTEs60IHPAH5FdgTE9th",
                    "XAjyGLgwiIIEw7ryr81M80J1zG7SD1kchN/mWeYOxWpDXh7oVaSyhNxgD2W066P8RQ5eRIojHhzyKL5B4KMvKc7CRgfkxWSDyF2B",
                    "dwxOQTaIZAGY3AfbmHAHk/sm3MZokmUTN54lFcRsdMTFYvTAJcIfY5yD7MCegP0qC4odcAHy2MxeisgOLGRbVa6L1UGPHZz8QUoH",
                    "5mhmwuaH1EZ1KeZeqoP//OnLyv4av+1LF3GvyqSiw4upZCFodYpkvE2GaEYAj7BRuGfIewgfiPA9Me4n2IDcEeG+GacGXjAPrBKi",
                    "mKkxNwNWfVBLY3icDEvJrMMImIVkdlGEcW6wM7MnZvwF8DlmjxDOzGwHEgabYtmwjYECVtn/MaKTmauXm1QFmRuzKuwdrp+vVfPm",
                    "J7HKLB269aUfUal9XDZPMmiHqgBe8wW/Z9h7ovJQjO+LyEPgAcKpy2bLG6yyR0GHM+dqtzbECEa5aEU4ycCMZDg1c2J4s4QZyRmn",
                    "ZryZIAiErCH2XeAzkJ8DnyE8AjkzimDGaNqmXKmyFkVsN4e4w90HT1NFETaGDzJ+Fi8HyZiVX2UK8WwuDB3foZTbbZJyUUFBimPN",
                    "70kED2wQ7onqe8BDBkGoPhCRu8BxjnazGAcDq1WAMIvyB5W3IdKyIpCEJcu+Od8gFoWUcCAOwWs2bwnhFLhrZg8QHmKVYOCRwRki",
                    "O8zCwmVUiaJVLlEmkzSPiW7IReYJqczDXptlUjLLng9/1OqX7CfyBXNaaYcgouJF2AD3UHlP4CEi3wceisgDVO8ieoyIG552fIWi",
                    "fcMJI6WsCZYgJVJKxTkaMkhmjN3yf6aCmGA4RIxkhiUbjpfLf+A2cGxmdxEeYDwsAvk58JmZPaISTLZgVcZfh9p2g8zMZs7eKumI",
                    "zO/t51nFTWnOzbmIqMwdv4DTnIeUTFpwrEV4Q5D3gYcI3wd5CPIAJQtC1eXwTObZp5E9gEVSCKQYiH1P6kP+PUUsBlJMRSAl2HCK",
                    "iEe85qdWB07LSzhUsqCTCZbSYG60KP5t4BjsLvAA5oIB+zXwHGhn2Ry/Pem70Q0clFAGgcjCKxizvMQOS1CzCKL46RxZSQ6bRERE",
                    "OBLhHUT+BPghot9FeIBwV0SOTcQhqmPaXoJ1Ayz2WAjELpBCT2j3hK4jdB0xRFJMudBiKSeVOXvJia3miy9OUFVQh6pHnEN8A65B",
                    "XbFcIqPJK59Ti3CyYIy7YINgfgn8BOGnGI+BvS2P/uL032iqpI7cGJPm4crmxPC3RFcyZPBjZDVXmUEQw51E8KgcA28BHyHyI4SP",
                    "gLdN5FhUnJGP6UwbU8RCT+h6+v2Ofr+nbztCHwh9T4yRmNKYlmd/JYgKTgTnXTadTqf3ZDnkstCRAtC1mDpEPXiPOI96n88FQpyu",
                    "6E0acx/kDmYe+BT4EthihKrUNs/h7DDaylUIG62AyPx+Hptn5kOGfVBDnZVHsqS1CKTEQCIia0TeEOF9Efku8ENU/gR4F9E1OmhE",
                    "FQKmhPV9FsD2mna7Y79r6UNPCIGYjBQiNghA8sl3UkySc9lM+WymvHOoU9QpYpa1hISlNPgPUkqk1GMpEKMD9Vl7RKaiZj7GWTDG",
                    "bWBlZs4Mj3AH+CXGr8Gem9Euo9mlObLDNH3M1oUp8vK1UzqoUMrCxMkyYZysmIgcIbyDkk0U8gcivI/I61aEMWTyY74QesJ2R3t5",
                    "xXZ7Tbvb0fWB2CcS2QGLKtqs8N6jzuGKSVIFKT7CFfPkVBGv+Xbv8E5x3uMah5mRUszCDSG7qBCJMRFTIHaGiGLOlSBvZjkUWAPv",
                    "AmvM7hv8AvgJxk/BHoPszcyGk26zqrExhBGyCNDqSjYlFB2LciZVwUyqTHLh1IfQdnA0AkcC7wjysSA/EtVsolSOcS477TpxMiP2",
                    "Le3FBduvztlud3R9n0/uUIh0nkbLaS+aoDqYo0lTVHU0nQikZKQUkBTpEZom4ZLHr1a4ZoVf5UJ/jJHUB3zMQUKMiRgSfUwkBJMh",
                    "EChVimRqxhp4O1cTeBvjjmHejE+yUIpfWVSD61aAFQdi9cUday6Gr7PHmY+qagEizGo1o6yzth1h8g7Cx4j8SJCPgXdRXY/RU11j",
                    "TYn++orrly959fIl+10LqjjncM7jXb7I2d8PQtAikEkIKpK1RyZ/QvEpUvIjK6lM6gIhRKJmjdFVk7VufUSKgdC2uBghJpoYaUOk",
                    "7XtiEsS7kswJZjkaM7gtwsoMV9mpTwweg+2rZhFfVyv+uljWW1WLkap2U7eb6kjExt8tmyl4B/gY5EfAxya8i8o6G/GpRyIYqe9p",
                    "Ly549exLXp69pA+Jo5MTTk5vs/KOvu+JIWVbPpqj6Vt00A5FxwtvqJai/6Ap1ALSqgEFZonUdkiImHeo96xObmExEruOVYo0KdF0",
                    "PbtdoO07zLLGMpqjbMIM3jXj40rxP7GiKTLViw/yR6nKMMuqoGfo1E1e5qBFaZY925DEZFmwzpEHHwM/EuFjkOK83dx5WyLs92zP",
                    "zjj78ksuLy9x6zWvv/kW33jzTVZNw9XLl+z3e0QU5zzOuewznEed4pyOApnKPFJM1VDml7FCMNpWnRLFMfoqF8hizMmld6hv8MfH",
                    "OcfpOo5UWfmG651ysd3StwHvcvhsOe9SgzXGuxgfjxdc+L/MeAzW1j01uSk3qZsxSw2Z1fLrQsxYoihtouxvPCJvAB8BP0LkY5B3",
                    "RWVdrtyklinSX19x/uWXPH/6jD5EXnv9DV5/5z7Hd+6Ac8SuH0/QarXKGuGzuXLOIU6yox78R91SHs3V1L8U1VJFnQSyrFAPghxM",
                    "taXc7VKfQ+HYdah03PYb1AtffXXFvu3wjS8C11yp00ko5akDJn9m2FOg52/6kqoEb+DTQde99h02RmpjdVVEBY7NeD8JP3QiH0kx",
                    "U5IdwNT/joH9xQVnTx7z4tlztFlx//3vcO+d+6hvsBggJdR7jk9Pift2Zqa0+BOclkKlFoFYVV6ZtGbshlW+ZPx5zHsmzR+FWffU",
                    "S8TpViuiKqndc3y0Ql+7xYsiFNWsvSoODBVkjfCumX0kIucCTzEucunf0qwaIstssb7Nag2ZJGXLSm/VNDRjbfBWEr7rkO8CbwNr",
                    "cU7NuXzhkmFdx+78FV9+8ZgXL844OT3lm7/3u9y6e5cUcx1KnRuDBnVK0+RcwDtXQlrJ1k8HgchoqoZG9agdMpmxXFAbQ8Fc5hGd",
                    "evQHMfzCrJQP67xHZUN/fUXjHXfv3OL5V5fs2h7nE84ZkhQRUdEcgQHfBYZ+SwfsReaN+INGVnWDH0/zDVFAnUGamaiytsT9pPKR",
                    "wg8N3geOca4kBgKxCOPVVzz567/m+fMzXnv9Db7z8PdZ3bpFCvHgwsa+Jez3iEjWDtWMUFGd/EJ5jA11tLr1LNXvw/sQKbZ+Eoyp",
                    "HJSf5pWKQ+SFOEdzfEx7dYV3koXy8oJd1+O9ZW1RRU1UhGMTeV+QH4rIORBAJn8iy75JnRrmF84a8lsbU2Or0ZvxBthHZvYjTD7C",
                    "eANVrz6XpSwZsW3Zn5/z9IsnfPnsBa/du8u3B2HEmCOioU5mRgo93eUlYb8vTjyHt6KTqan9xHiBZUJJyFTHGbphVUWh1HXGCGku",
                    "kqlGKDfFM/l371mdnLA7v6Lxxr3XbvHs7IK27XBNg/d+MIFehDcMPlIhIATgzzCeotmfzLEL8lvCXqtL71MrVIeGqLAxs++IyA+B",
                    "jzB7B2GtjRNxLpej2pb95QXPnz3ny2fPOb59yoOHv8/61gkpxrlTtkToWrrLK0LboupwIkUYJawdhKDLjDR33eetzEkQB3ijxQFb",
                    "9izmJsRuzBLUNxzdOmF3ecnKO+7euc2zs1eEPvvtHJarqMpasHdM+Ci3jXmCyLmZBbXicYoFs/HQTJ9Nbei2jf/a7PeUq5bezO6Z",
                    "8dDgQ4y3EVk773QURtfTbbecn5/z5dMvEed58Hu/y/HpHWKMizzJCPs9+4sLQtvincd7VyyfzjXEZZ9QmyJxVRatc20ZhTBD0xij",
                    "JSifLzfibNYHlgqsMIdg5edy6xXr42PAOFo33Dk9wcwIfShVBsMsZ/Rm9rYZH5rZQzO7h2X3MG9eHTY7tGpI18n0+AEsmZjZJpm9",
                    "Z/ADkG8Dx857dY3Pxbiup93t2F5d8eXT5+z3Le8+eI/X3nidFFPBe5UXTol+u2V3fkHse7z3pRY1aMd00CdbblMjTGU8UaKDoMr3",
                    "TCjLCl/1PTTdvxYYaFWjfv5ot16xPjpCJHGyWXNrsyaESOgDFiIxxkEox2b2beAHZrwHbEr2M/boqRLWyWQxRwvYQZ9RfEp2T5UP",
                    "gA/M7J42zjcrj3NK7APdfk+73fLi+RlnL8546603eftb72KiYHFKgGKk2+3ZX16SLNJ4hxZhjOZsaknOEI64+upNQhnvKAcA49IE",
                    "tRmA4+v6O38z9LRUHZyjOT4ixECKPae3jth3HV0XMkRqal974J4ZH4jwgRmPQHZIyU0qMN2yPT5+pZTL04PZymK0jVl6z8x+YMYD",
                    "Edn4xotzjhQi7XZPu99zeZm1o2ka3v32t1gdbzBLI1ZLLNFut2xfnZNiwDud9TRG7RByIljnFjMcmEwJYbnQYglSrGyN3OgwpyNf",
                    "vlNlwmzxN7N8mCwdgMrVOVZHRyVUd9w+Oco+se9JIRFjIo2WhQf52tl7hm3K7V8bQOk8nbeCh7WhV+3N7B7YB8AHwL2m8b7xnmSJ",
                    "dt/SdR3tvuX5sxdst1veeuc+r73+OpZSlXgJ3W7H9vyCGELOwmUoZVQGu8BW6txiPPWDpmjuCk5RU8JSHOzsAuQqCyTh5Des+tcs",
                    "laSw/k6MSBOzOURKBb9asVo1qCibozXHmxUxxlzEjJEQI2aD77UPUrEuOZD6utbuvBk4ez/58NnGzN4z4wdm9kCETdM4UVX6tqPd",
                    "tYQQuHh1wYtnZxwfH/Pm/bfR1WpqTQqEtuX64oIUQi49MPfDE2pluI5Wgqax+ZX/56ZIytRhmptLuNyazZgkHQuNtfWX+oIzgCPS",
                    "5E8qgELtdGVyqnMAoRNc04yh+q2TY1SFELKDjzGSkgnGxowH2ORLbEQV2QJjWj5unZlXJmuUrpl9gHHPOfXeO1KMtLuWFBPdvuXF",
                    "szO6fcvd1+9x+7XXSClN1fsQ2F1cEPcdjXe4IohcPh+ur0x+YNCUWju0cuCqmHrQBtRh1mPdKwhXlTZpaQoZIlU0VQlj+Feq79Fs",
                    "DTncqEmTSRxzloJVHvKm9brh5PgogzJK0dKyg/fAvWJhPhgjrjHam/tsX4eE03CKSTI2wHvADzQjMDbee8GgbTv6NiCWuLq64vLy",
                    "guPjI75x7y7NqiEUc4UldldXtNstjVNc8RU6w2/NffIBVHIo5JWfTbJWWHcN//LPsb/+/+DqKbg1vP67yO/8Mbz27QpJVy4ohx9+",
                    "loDMZm9kdv8xR4wRhjC/mKZBQ8zg1q0jrq53hBDwIkSJaFIx0Y2QtQThc+AsZ/HLBq1kRN+E/LMBFuMx7iIU3yH3nFfvnCOESLfv",
                    "wBJ933P56oIUI3fu3ePk9q2c7FgGKXbbLbuLC8QsgxAqQahWUZPO25FWQtpBECZDhC5ZIHFH+uyfYf/0v0L++jOkizmAODmFv/Pv",
                    "I3/vP4M738ZirFDTNqvNHQzscIjMOUDtCLlOZ0bsA2ZWWgOOGBNH64ajdcPl9Q7nHcmEZAkx8ZjdI0dbHwC/yThj+mVdS0NIUwKY",
                    "v8XMVmZ238y+Z2bvARvvnDinhD7SlzfT7vdsr7ccrY44uX0b5/0YhaQ+sH015Bpu0gqdhDHz3XVZpMonbLBrQ+NGHZz/Fel//se4",
                    "X/05/naDe22Fu7NBri7gf/on2J/+t/l+KTt8swIbmkGip5xk5tSpkuObArSUhZGhSOUiajZbTpWT4w1gGSVjiZgiKaXij3kP+B5w",
                    "H2MldmgYNIZIDKmEvGPW7i3ZHYt238zuoOKcc2CWQQgxkszYbrfEEDg5OcZ7TwwRdQpm7C4vaXe7LIxSLJSSc+RIap78lS7pNPpQ",
                    "NGWMlmzCGtnTX6CPfoa8cxuLeyzsSbEn3V5hdoX96T+D/UvErSB1QASLJeayefi7CIWXIfCsX1QQMDHGWZfWucGXKJvjNU3j6GMo",
                    "CBcrAIvkzOyOGffBci/+JisdYskuB1VMiZTMJ7NNwjYYPldIHCEk+q7HzOj6nu1uh6hytNnk2/YtlhL9bsf24hI1Ckpk3veekjo5",
                    "SOpslqIvDpD4LJKrp0gv0MScHZsRUiKYEU3h7AzO/kWOvKwnA3tKRDVqShp9i9XOPi2FMWlMipEY8oWuU0hRLeA7YbVqWK/X4/1K",
                    "TkJKJsnMk6/pJuMZDg2lhpABaEOPwix5s3RqZO0QxefunRCH0gDQti1927FerXIfAyH0Pe3VNdvLS0LX4RqXi7BD4icZIrDUjHm5",
                    "Qw5/r8JYA1jdzlCDlMYJp2QFXtobFgBpwCbtyL4y5VB3EIYszBQLYVR5Sko5erJF8XFoaw++xDllsznCDGJMIw6silzvGNw3OC0R",
                    "GNW4yGCyMj4pxSRmrFKyt83sQ8zuq+jKORUzyzF2zG+s3e8xM1arJqMHnUJMXLz4iv3VdjRdwwee9ZWkghpVFU+RxQCEzOepxWL+",
                    "8e0/IL3zPnbZgSQk9mjscbs9Ej38zvfg3vtYd1kCpkoYlnIGPmgJKWtQ0RKpchMbgHXlMzObn5wbHFf6IoKwOVqhIuXwFi0ZfXOZ",
                    "BDPeBlbGfIBNY0wMWhKzankzu5OS3QdOnYpz6kgp0YWeZEYXAl3boao0jS8aUKq4fQ9muHGwcDptejACV812z6q0dV9j6F8Xr54i",
                    "+vpD5F//R9jdb5KBhIaSUH+C/NHfhb//n2CygrhjigaGjDsd+pBZflJpxqAVBZRdm7G6nzKO7ZTcat00rFd+KDRO1QAzZ2anloF2",
                    "dzDxNZgRwA8OKkcLCoJXYSN5qMarqjjJSPGcfcaMQi/NJnXuxuGeWciYjKgJNZ3mDepGU6k9WR4XLUVRyyBqWwzzxxb0CPe3/2PS",
                    "6Tew/+d/QS6+zAnjNz/Aff8fwP0/wtpX2TwSsbF5kqqZflmUEXVRrci2vy5Y2vITLgZ1VIUUs7VYr1Zs99dTWyMZpuMIyAazjYl5",
                    "sTnyxIfSqyi20IvIaULuq3JHwOeEzDLsP+aoYRDihJWaWqHjaNuIOSpHICWSgpgideIhlTYsB/qTHYCLBcP6HWiD/K3/APlb/xZc",
                    "PgW/Qo5ew6KQwhW4hCNWtl4XUI+hlKwTjLYoQopp0oQ8GkwF86lsvoxaIwXpOBRLm9UKs+tZb6nc1wN3gPtmdgpcmNEP0vYxxgHR",
                    "Lma6UpW3ReRDMbmPyEoRMctCSEVDsj3N4d5slK1M3crBRHvBd6WUP1jd2x7HHg4bTIbcNFiXO36ph9RjuoKTbwIRi13OO4hVZOWK",
                    "QUmMhbFkVSg9JwywCSQyZ2SwqudeERMcWIei7atVUyroCac6CEUKaPu+wYcCfw72LA+a5ifwMaapXVrGkVW5b8ipCA7N7c4QE8kK",
                    "ijylcepWReZQHJaHf14XSWaQImJlCHSczCjpu/l5+1WW40I6sQ2Y5Sgq9dkhWyqTuKX8bq7c380bLCL5o4qUCMwmH1W/pk1Y3MMU",
                    "ft5MGQAhWnAATRmPmGYfR01xGKeY3Ufk1Io9tfK+fYqJpEKauu9eRJsyByFCNlcZJZ7D41xaH9gZpt6DqswddjVvOAuhDCwapgmx",
                    "YtjUQb8lvfgiMz6oy98jKqSc8lTlEyki1kMKU+Rk1TTxmGlWiHbNMiQlODpB7r2fNXcocYstMB/FLFXEMVaxNcxmBsptKjnqEmSa",
                    "fRzzGcTyqSvXeN4f8WaJZJqh/6NDy3eaUH0Fyp+MaGm0ySPweYDsDB0/YTbrN4PPa9XVS4ZoyibGHxF+83/T/Q//JUfrFaw95poM",
                    "cLNU8okAMeT+B3EcazML5ZRPyLKMDyt2fYDZaJ61sx7YXsMbv4P9w/8C0dtYbA/9GPXYtU0+oxbUgjVoGHQdcq9BM5LV1eNivpat",
                    "ZgE/lduZ5q4TJC1OKBpRYonHc6KTx6EnJKEW5z6bPZQFzGUhKIpmkFKh1vCk519g/9uPkXuvY6s+c5mMxiELRdKQ6GWNiDYFZVRA",
                    "QAWc1eWZoclViCK+auHuS/gPO+TIY7avZs8PLdQEUJAZRCgflonPZSynFKhMvr450kxaoi1nh0w+5X37OdKkfC8mRsfJ1xxLl0ii",
                    "jAcUELRKzkVmhUJdogJlHkLOYnvQtcPf8XDHzRpXJd6d4s50iK+0BRXF2NVwVPAgBfFgTZbW6THIepZxHwxvlk72AXzNrKqKLYa2",
                    "i2CXEVb9Xg/ecxGyj+UkDRcmmWVWnhs/bH55XQDYXCEQyONjczAYC64UqY6D1YN3ZGdvMUBMmItIqiIeKyYrxew7CKjloN5quH/l",
                    "uxWdY7Wk9EakzCpaxfM0DtJUn7cesjmgc+LGMdoRYTlczzQnNfibmFD8vGZT/zwXp1STVlpmv+soK2cXMgIIWYLAmHOqVCioci1y",
                    "IhZa8DugqTviQ9cuf0vJnNVY4HWn4IlSNxsSQNMSbVkOQWmzjJ1YmYxN09+YtbJzH6amV7oJS1dyEdXJVMWYFiMHxqwxOWMSGk1W",
                    "Kc6l3O40mYPKZsdlMC0qRYukal/ULD9ygLWxr6HuGAHgaY9tTom/87eJR6fYUcRJ6TymEt5aDzGipTwzRFyzjEWHHrFN3UVcNlWD",
                    "fzOH3e5J938fp6uSu9T5yfSxk7GknDlkhKuSz6H1myPSiHpf9VoqCqlKGFaJxlsyYjJUa5O16AssSC1cOQnDkMzQ857VA6Vycjf0",
                    "aMenl1yETP2W5sF3cf/oH4OswAmZ0qoIJPVZIClCCBD7UUCWwjhjb66Ey1oqvs7n5xOfn3Mo0USHHn0DkzWp78nTarXPlLmtH6aT",
                    "x4pEPbUp44EzhJQiIQRCMlYseFis4t8yOwC357A3CSmVMC0VOzAVxFgyjahkQNhsGlcnxzhjeajB0JSkbSyZw8DxZm2PNLeRb34P",
                    "KbUnGVGGxX9YqDBVqTp0NpU0hv6wa7KJUl9OrptzVpgglkj7toARpgHN6cItezJ2c2u+mjcZrM3QyMvphrEEtX8dMsunNI+wiqQq",
                    "Qqc0ko6pDkSVufGUHXwZARhqTUOVV+ZRbu3os3ksJyvlefd8jXus203YcImlOpty6d1CnjkHzBSThmmQOLdrxdIEIRJXII+aIWgF",
                    "6Tic/vxZ3UwT6ogqjVOuMmeNq4h6yjDoGPqn0pDat11u8xqHCeViblqqo+3zEL2QkmZB5CyrNyxkweQenhtGkAeIlJOx5CBiU698",
                    "xoyzqHwsGe0O5lKshAa115MFtZ3mi+w2SOzh/Cm0V8jRMbL5BtbcBusxYo6y0OJDdN6JlBl8d86JZROPoy2RJ4PNt5rWz8ZIMsXs",
                    "O3a7tjrgB+NAIY+7SVgWkH2dFFrOsy4MnpjZhSU7LVEuouCdoy/5wQB9oU43aj7fquFR86aYzCPNpTmQOjwd82OrnKEDv4H9BfHn",
                    "/yv88v+A7TPc6VvwrT9EPvy72Fu/h/VdLrXogndk/LxSmScrApBZeDpqy9eEuFaBgQdmvhgDXR/Y77tZ7leNe0SDgUTtAsuMHiNf",
                    "llWMjIZ1hj0141eW7I9TsjdLuVhUSldQsirnOpZOp2ORYwwscvJbiHCkKjjqnLOtaoKUxpIWU+E2SNwT//l/Q/jv/2t03yGN5Isv",
                    "/yP2r/yf6H/0n8Prf0javkDEl+dKmZOxIgur+k6L5K8SVkU8lsb6lVXaZYVhSEkpN/vatme3b1FV7KA7JIUHkl9h9hToaqCqDnxT",
                    "BZMV8rCiPTGzc7MUUnHsWsbNBsclQjXJZlRTAlMYXE3KGnLI13EjxnlCT87HJCz7gfUR9lefEv/pP8G3Pfa6w04EO3H5mf/0n2P/",
                    "+3+HHp/O1HA+H5IY8GijxkyI0QGDfUCz9HXfQ5U3hBxd7fZ72q6b/On8Kwh5kKdYo3DIlzXVMSjsNjsz26WUQorRLCWh4I680+x8",
                    "sezYUwkki0ZUCNUbtFwmAgKZCnRSmYC00J5xxjEZNCuEFvvLn+Ke7+GbK+gTiRzqpluCskX+8tcQ96iuilmdXtTG5Ewmv2GLvKBK",
                    "x+sals1M3mFCFbqePgQur7eEEFgfTewYMtEVh0y+abviS2amzc+Y5PIrBszOMZ6kZBcxxFOzpJBJXpxz9LErU7R+nG4XzRqTrOZU",
                    "p7C5cdDOuYmn8LeMcpdPU5Ks/hoFkhbhO0cqEVWutOf3lNTnHMVqxw2WpCTAlROf1a6mX6zWkAOaviExLuaqD/R94PJymz+7Hhjs",
                    "iIz+47yEjTOLocg8OjdLox9JKT2JMXYp5nxVRfA+jzLHGBEE52TyIeOgJiPfyHSAKiTczKFO5iAtJwKssu8olgKmR9jdbxGPQIPg",
                    "BbwYTsGZIdLAG/cxf1zIAIYwN/cmBsqtNFViqnxmDjxPC9M0xRY1miZTQYU+0HUd213L9fV+LKFU7BEmwuQ/kKdlbNrqTE11ZL0Z",
                    "j2Iwswsze5KM85BSCKH0G5SRHCaWvrMrfFWMw5puTn+xGLycAwNtZsPn35Jp+ExIVupQMWGsse98RPjOt2CX26NeMvGXdh125z78",
                    "0d/DgpWWscsCSTKb00kGsfYXN/iGuuBqi37GqOHlI7ZtS9cHLi6v2Xd9zktk4n4s1yQA5yI8kcwXHGaQohytLWpQOXoLhdN2F2MK",
                    "IURLMTHkI965keHNzSZml1QX1Wz5rHh1WDIYOrJDQzCNF68U9izPtKV9i779hzT/xn9KvPttTG+R3Jpoa+Ldd7F/7d9Dvv9vk7Zf",
                    "5TpWVZccnjfNBDEPJIZMO1V9jPpvow8qn8EX7djvW/q+46tXl8Ro03j3ABwv+YcIuwK0Dgdtb8DfNN8nEDA7t8QTi5yHkE5jiJoH",
                    "NBXvHaEL9CFwrCvcWOoonIeFrCZVzq+u4cxHkiua7jENZTbAbzZlytZ3RHeM/zv/kHD6LuEXfwbXr4jrY/TDj1l99O+QtCGFXSYd",
                    "TTZ265LNc4tl4maF4nk+sWAT1GGoX5VSjVPFqeP6ekvfB66v91xdbas+UTZnheMrInKOSfYfImEGMB+irDF31apmLWOs/BfJ+G6M",
                    "8fUQol9ZEqdC4z2h6+i6npASvnETm7RQSATSbNbCFkOXh5mhzcjpq1Y6iQm7hSmp6wirE/RP/l3cH/+b2P4a15wgq1vEFIm7bc7m",
                    "RyEUAKkdNoisyriT1UQLMgNaM+vjZN+xWq0IIbDf7ulD4KtXV7RtT7NqRoa7jPnFRNgJPAL+QpAnxZ8cMJv6idBFamBCEOQlwucm",
                    "fJ6MByHETQqpaVYe7/NceQyRdt/hm820qWYM4wrX4ddow5iZz3mIalxBRYpeFfpKtzC1e2Lf5TZyc5pP/u4aYilGJsb2aRpCXJsn",
                    "fCnd1Dv/mvMiQ8iebxxYiy7PLwkxsN22vHx1mVGbxVwNs/cl1D0DPhfhc8RegsxM1rQ/RJjxjxdCfROVHdgj4GfJ+CDGeC/E4L05",
                    "cc7R+BVtu2O/71itV/jG5wteIpsFlmbe9hxgNzbvD1R9rMXWgRGmUCifytWKseSyiylds4pyvEwXz3KQCZZT78Kx0ljicLRpVuVt",
                    "jtasN2uuL6+53u6JMfDi7BXbXZsHWp3DqcskOmCZ5J/fiMjPipbsctR1uNbJS4Wfmo0MZKdzBnxu8Hk0HoSYNilZ45zDrxr60NH1",
                    "ke225fgY/Lq5gTzYJv8wO4a2aNfkC6N1C2YMQ4VYk24OqyqqrTmz021T+SXVE9CL22yWa8yTRhE7EHLC8E3D5nhD1/W8enVBHwJX",
                    "1ztevrrIfqXJWrFqfKlsZO0Qkc9F+FxUzkQIE2ZAZ6gcPwLetF5JVNLbLNlHBj+Lxgcx2r0Qk1en4nxme2u7lrYLmQkTYb3xGXNl",
                    "tkAKVDzyCxzTeAgXQcCNDD0yrTJiscZo1jU4yHWWuU2lJVL5kOG9lORxop8zcI7j2yeA8fzpGdvtjgQ8e/YVXZ99qXcO7z3NqhnG",
                    "XXZm/EZVfiaiWTtEbLE2pHbq1RB+TYGXz04wkTODz834PCR7EELYeCeNU6FpGtqupQ+5cdR3EdGGZuWxPo4+QocuRrXUq9aL8ZwO",
                    "ZqUGShzgaW2GzVlu1pmFCIup4zQzVUZK82UstabMXsYSqHDr1oamaXj+9Dnn5+f41YqXL8+5uLzGe0fT5EO6WjU0jUNUgpmdqcrn",
                    "IvK5qpypaljSGohNp83LcgxgRmMmBuwMeZTMfhZj/KAPcs858TReBlvZdj3J5VGENiTeeuvNPGfY9RMLBvO9VPOxV+Nwr5kckkQN",
                    "jaUlZfENtN62GIRhoRX18H5KBxW0idqwVKOPjo/ZnBzz6uUrXjw/Q51ydbXl2bOXmW5jDHY86xxlWTLb5QFPfqaqjyTnHyZy00av",
                    "/IbHLW3yNTR/udhoZ8ns85D4XEN8oMoGaFQyR2Hat+Mg6O7lBSKOt956Hdc4YggFRC6jfxhhmDIlhQcrHw5CLsbC43LYfqwzSeUj",
                    "bir53ySUpc8bh7WEVPTVrRqONhuuL695/uVzjEQfjCdPnxOicXxrlXlb1LFer1itVhgWUkpnqvq5iHyOcEbxHQfymK3NOwQUVozL",
                    "ee+AGbtkPIqSftZHfl867lriduNFByh+6
