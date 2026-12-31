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
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.view.animation.*;
import android.widget.*;
import android.animation.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.math.BigDecimal;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import android.content.ContentValues;
import android.graphics.pdf.PdfDocument;
import android.provider.MediaStore;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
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
    int themeId=0;
    int boardColor=Color.rgb(247,240,228);
    int boardTop=Color.rgb(255,252,245);
    int boardBottom=Color.rgb(239,230,215);
    int keyStroke=Color.rgb(231,220,205);
    boolean engineeringMode=false;
    boolean pendingEngineeringToggle=false;
    Keypad keypadView;
    LinearLayout converterPanel;
    boolean converterMode=false;
    TextView engineeringToggle;
    TextView convertToggle;
    void loadTheme(){
        SharedPreferences prefs=getSharedPreferences("calculator_settings",MODE_PRIVATE);
        String savedHistory=prefs.getString("history_items","");
        if(savedHistory!=null&&!savedHistory.isEmpty())
            for(String item:savedHistory.split("\n"))if(!item.isEmpty())history.add(item);
        darkMode=prefs.getBoolean("dark_mode",false);
        themeId=prefs.getInt("calculator_theme",0);
        // Migrate selections from the previous theme list (which contained Neon).
        if(!prefs.getBoolean("calculator_theme_migrated_v2",false)){
            if(themeId==2)themeId=0;       // removed Neon -> Classic
            else if(themeId==3)themeId=2;  // Water
            else if(themeId==4)themeId=3;  // Grass
            prefs.edit().putInt("calculator_theme",themeId)
                .putBoolean("calculator_theme_migrated_v2",true).apply();
        }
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
        boardColor=darkMode?Color.rgb(29,34,44):Color.rgb(247,240,228);
        boardTop=darkMode?Color.rgb(39,47,62):Color.rgb(255,252,245);
        boardBottom=darkMode?Color.rgb(24,29,39):Color.rgb(239,230,215);
        keyStroke=darkMode?Color.rgb(74,84,102):Color.rgb(231,220,205);
        if(themeId==1){ // iOS glass
            BG=darkMode?Color.rgb(20,28,42):Color.rgb(226,237,248);
            boardColor=darkMode?Color.rgb(35,43,58):Color.rgb(220,231,242);
            boardTop=darkMode?Color.rgb(80,103,128):Color.rgb(250,253,255);
            boardBottom=darkMode?Color.rgb(32,48,68):Color.rgb(190,211,231);
            BUTTON=darkMode?Color.argb(205,82,101,124):Color.argb(205,247,252,255);
            DEEP=darkMode?Color.rgb(150,205,255):Color.rgb(45,112,180);
            LIGHT=darkMode?Color.rgb(110,180,245):Color.rgb(105,175,235);
            ORANGE=darkMode?Color.rgb(75,155,235):Color.rgb(75,150,225);
            keyStroke=darkMode?Color.rgb(145,175,205):Color.rgb(255,255,255);
        }else if(themeId==2){ // water
            boardColor=Color.rgb(216,241,246); boardTop=Color.rgb(244,254,255); boardBottom=Color.rgb(174,222,235);
            BG=Color.rgb(226,246,249); BUTTON=Color.rgb(245,253,255); DARK=Color.rgb(25,75,94);
            DEEP=Color.rgb(0,126,165); LIGHT=Color.rgb(70,190,215); ORANGE=Color.rgb(0,150,190);
            keyStroke=Color.rgb(150,210,225);
        }else if(themeId==3){ // grass
            boardColor=Color.rgb(224,239,211); boardTop=Color.rgb(249,255,241); boardBottom=Color.rgb(190,220,168);
            BG=Color.rgb(235,246,226); BUTTON=Color.rgb(250,255,246); DARK=Color.rgb(43,75,42);
            DEEP=Color.rgb(65,130,45); LIGHT=Color.rgb(135,190,75); ORANGE=Color.rgb(90,155,45);
            keyStroke=Color.rgb(175,207,151);
        }else if(themeId==4){ // black glass with orange controls
            BG=Color.rgb(7,9,13);
            boardColor=Color.rgb(13,17,24);
            boardTop=Color.rgb(25,31,42);
            boardBottom=Color.rgb(8,11,17);
            BUTTON=Color.argb(112,190,205,225);
            DARK=Color.rgb(248,250,255);
            ORANGE=Color.rgb(255,112,24);
            LIGHT=Color.rgb(255,174,65);
            DEEP=Color.rgb(255,150,65);
            keyStroke=Color.argb(150,225,235,250);
                }else if(themeId==5){ // Light Minimal
            BG=Color.rgb(253,250,247);
            boardColor=Color.rgb(253,250,247);
            boardTop=Color.rgb(253,250,247);
            boardBottom=Color.rgb(253,250,247);
            BUTTON=Color.rgb(255,255,255);
            DARK=Color.rgb(38,42,52);
            ORANGE=Color.rgb(255,138,61);
            LIGHT=Color.rgb(255,170,92);
            DEEP=Color.rgb(242,122,48);
            keyStroke=Color.rgb(245,238,232);
        }else if(themeId==6){ // White Minimal
            BG=Color.rgb(250,250,252);
            boardColor=Color.rgb(245,245,247);
            boardTop=Color.rgb(255,255,255);
            boardBottom=Color.rgb(240,240,244);
            BUTTON=Color.rgb(255,255,255);
            DARK=Color.rgb(28,28,32);
            ORANGE=Color.rgb(28,28,32);
            LIGHT=Color.rgb(58,58,64);
            DEEP=Color.rgb(28,28,32);
            keyStroke=Color.rgb(228,228,234);
        }else if(themeId==8){ // Snow
            BG=Color.rgb(232,240,250);boardColor=Color.rgb(240,246,253);
            boardTop=Color.rgb(250,253,255);boardBottom=Color.rgb(214,230,246);
            BUTTON=Color.rgb(255,255,255);DARK=Color.rgb(38,58,86);
            ORANGE=Color.rgb(90,160,225);LIGHT=Color.rgb(160,205,245);
            DEEP=Color.rgb(55,120,195);keyStroke=Color.rgb(205,224,242);
        }else if(themeId==9){ // Rain
            BG=Color.rgb(205,220,232);boardColor=Color.rgb(218,232,242);
            boardTop=Color.rgb(235,244,250);boardBottom=Color.rgb(178,202,220);
            BUTTON=Color.rgb(244,250,253);DARK=Color.rgb(30,52,72);
            ORANGE=Color.rgb(35,120,185);LIGHT=Color.rgb(95,175,220);
            DEEP=Color.rgb(25,95,155);keyStroke=Color.rgb(175,200,218);
        }else if(themeId==7){ // Premium Blue
            BG=Color.rgb(238,244,255);
            boardColor=Color.rgb(238,244,255);
            boardTop=Color.rgb(238,244,255);
            boardBottom=Color.rgb(250,243,255);
            BUTTON=Color.rgb(255,255,255);
            DARK=Color.rgb(35,45,80);
            ORANGE=Color.rgb(70,175,255);
            LIGHT=Color.rgb(125,85,255);
            DEEP=Color.rgb(45,115,240);
            keyStroke=Color.rgb(255,255,255);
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
    DrawPlanPage planPage;
    ThemePage themePage;
    TutorialOverlay tutorial;
    boolean themeFromPlan=false;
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
    TextView brandC;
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
        if(themeId==7){GradientDrawable bg7=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{Color.rgb(220,235,255),Color.rgb(238,244,255),Color.rgb(240,230,255),Color.rgb(255,235,245)});root.setBackground(bg7);}else root.setBackgroundColor(BG);
        root.setPadding(dp(8),dp(8),dp(8),0);
        pages=new FrameLayout(this);
        calculator=makeCalculator();
        ink=new InkPage();
        planPage=new DrawPlanPage();
        themePage=new ThemePage();
        tutorial=new TutorialOverlay();
        pages.addView(calculator);
        pages.addView(ink);
        pages.addView(planPage);
        pages.addView(themePage);
        pages.addView(tutorial);
        if(themeId==8||themeId==9)pages.addView(new WeatherView());
        themePage.setVisibility(View.GONE);
        tutorial.setVisibility(View.GONE);
        ink.setVisibility(ai?View.VISIBLE:View.GONE);
        calculator.setVisibility(ai?View.GONE:View.VISIBLE);
        planPage.setVisibility(View.GONE);
        originalPagesLp=new LinearLayout.LayoutParams(-1,0,1);
        root.addView(pages,originalPagesLp);
        bar=new SwitchBar();
        bar.pos=ai?1f:0f;
        originalBarLp=new LinearLayout.LayoutParams(-1,dp(76));
        originalBarLp.setMargins(dp(18),dp(4),dp(18),dp(10));
        root.addView(bar,originalBarLp);
        if(ai)pages.postDelayed(()->maybeShowAiTutorial(),900);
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
        boolean darkUi=darkMode||themeId==4;
        if(Build.VERSION.SDK_INT>=23){
            View decor=getWindow().getDecorView();
            int flags=decor.getSystemUiVisibility();
            if(darkUi) flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            else flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if(Build.VERSION.SDK_INT>=26){
                if(darkUi) flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                else flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            decor.setSystemUiVisibility(flags);
        }
    }
    LinearLayout makeBrandWord(String word,boolean orangeFirst){
        LinearLayout line=new LinearLayout(this);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER);
        line.setClipChildren(false);
        line.setClipToPadding(false);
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
            final long delay=i*25L;
            letter.setRotationY(-85f);
            letter.setAlpha(0f);
            letter.postDelayed(()->letter.animate().alpha(1f).rotationY(0f)
                .setDuration(340).setInterpolator(new DecelerateInterpolator(1.6f)).start(),delay+60);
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

        FrameLayout transition=new FrameLayout(this);
        transition.setBackgroundColor(Color.WHITE);
        transition.setClipChildren(false);
        transition.setClipToPadding(false);

        // Keep the complete app beneath the intro; reveal it only after the crystal pass.
        if(appRoot.getParent() instanceof ViewGroup)
            ((ViewGroup)appRoot.getParent()).removeView(appRoot);
        transition.addView(appRoot,new FrameLayout.LayoutParams(-1,-1));
        // Keep the real calculator completely hidden during the white logo intro.
        // INVISIBLE preserves its measured layout without drawing it over the logo.
        appRoot.setVisibility(View.INVISIBLE);
        appRoot.setAlpha(1f);
        appRoot.setScaleX(1f);
        appRoot.setScaleY(1f);
        appRoot.setTranslationY(0f);

        FrameLayout logoLayer=new FrameLayout(this);
        logoLayer.setClipChildren(false);
        logoLayer.setClipToPadding(false);
        LinearLayout logo=new LinearLayout(this);
        logo.setOrientation(LinearLayout.VERTICAL);
        logo.setGravity(Gravity.CENTER);
        logo.setClipChildren(false);
        logo.setClipToPadding(false);
        logo.addView(makeBrandWord("Premium",false));
        LinearLayout second=makeBrandWord("Calculator",true);
        LinearLayout.LayoutParams secondLp=new LinearLayout.LayoutParams(-2,-2);
        secondLp.topMargin=-dp(3);
        logo.addView(second,secondLp);
        logoLayer.addView(logo,new FrameLayout.LayoutParams(-2,-2,Gravity.CENTER));
        transition.addView(logoLayer,new FrameLayout.LayoutParams(-1,-1));

        CrystalPassView crystal=new CrystalPassView(this);
        crystal.setAlpha(0f);
        transition.addView(crystal,new FrameLayout.LayoutParams(-1,-1));
        setContentView(transition);

        // Let the complete PREMIUM CALCULATOR wordmark settle before the camera move.
        new Handler(Looper.getMainLooper()).postDelayed(()->{
            if(isFinishing() || isDestroyed())return;
            // Keep the intro status/navigation bars white until the app is revealed.
            logoLayer.post(()->{
                if(isFinishing() || isDestroyed())return;

                // Camera target is the CENTER OF THE WHOLE WORDMARK, not the orange C.
                logoLayer.setPivotX(logoLayer.getWidth()/2f);
                logoLayer.setPivotY(logoLayer.getHeight()/2f);
                logoLayer.setCameraDistance(dp(1800));

                // A slower cinematic push-in makes the full title readable while approaching.
                logoLayer.animate().scaleX(10.5f).scaleY(10.5f)
                    .setDuration(520)
                    .setInterpolator(new AccelerateInterpolator(1.15f)).start();

                ValueAnimator glassAnimator=ValueAnimator.ofFloat(0f,1f);
                glassAnimator.setDuration(520);
                glassAnimator.setInterpolator(new DecelerateInterpolator(1.05f));
                glassAnimator.addUpdateListener(a->{
                    float value=(Float)a.getAnimatedValue();
                    crystal.setProgress(value);
                    crystal.setAlpha(Math.min(1f,value*1.25f));
                });
                glassAnimator.start();

                // Hold the crystal crossing briefly, then hand over to the app's own entrance.
                logoLayer.animate().alpha(0f).setStartDelay(380).setDuration(140)
                    .withEndAction(()->{
                        if(isFinishing() || isDestroyed())return;
                        if(appRoot.getParent() instanceof ViewGroup)
                            ((ViewGroup)appRoot.getParent()).removeView(appRoot);
                        appRoot.setVisibility(View.VISIBLE);
                        setContentView(appRoot);
                        applySystemBarTheme();
                        animateAppEntrance();
                    }).start();
            });
        },650);
    }

    // Animated translucent crystal lens with orange and electric-blue reflections.
    class CrystalPassView extends View{
        Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        float progress=0f;
        CrystalPassView(android.content.Context context){super(context);setLayerType(View.LAYER_TYPE_HARDWARE,null);}
        void setProgress(float value){progress=value;invalidate();}
        @Override protected void onDraw(Canvas canvas){
            super.onDraw(canvas);
            if(progress<=0f)return;
            float w=getWidth(),h=getHeight();
            float cx=w*.5f,cy=h*.5f;
            float max=Math.max(w,h)*.78f;
            float radius=dp(35)+max*progress;
            int save=canvas.save();

            // Soft blue and orange light blooming through the glass.
            paint.setShader(new RadialGradient(cx-w*.17f,cy-h*.12f,
                Math.max(dp(40),radius*.72f),
                new int[]{Color.argb((int)(105*(1f-progress*.35f)),85,185,255),
                    Color.argb((int)(42*(1f-progress*.25f)),40,125,220),Color.TRANSPARENT},
                null,Shader.TileMode.CLAMP));
            canvas.drawRect(0,0,w,h,paint);
            paint.setShader(new RadialGradient(cx+w*.19f,cy+h*.12f,
                Math.max(dp(35),radius*.58f),
                new int[]{Color.argb((int)(105*(1f-progress*.35f)),255,145,55),
                    Color.argb((int)(38*(1f-progress*.25f)),255,95,25),Color.TRANSPARENT},
                null,Shader.TileMode.CLAMP));
            canvas.drawRect(0,0,w,h,paint);
            paint.setShader(null);

            // Expanding glass rings and fine refracted edges.
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1.5f));
            paint.setColor(Color.argb((int)(125*(1f-progress*.45f)),225,245,255));
            canvas.drawCircle(cx,cy,radius*.48f,paint);
            paint.setStrokeWidth(dp(2f));
            paint.setColor(Color.argb((int)(115*(1f-progress*.5f)),75,170,245));
            canvas.drawCircle(cx,cy,radius*.64f,paint);
            paint.setStrokeWidth(dp(2f));
            paint.setColor(Color.argb((int)(115*(1f-progress*.5f)),255,145,65));
            canvas.drawCircle(cx,cy,radius*.78f,paint);

            // Diagonal crystal reflections sweep across the screen.
            paint.setStrokeWidth(dp(2.2f));
            paint.setColor(Color.argb((int)(150*(1f-progress)),210,240,255));
            canvas.drawLine(-w*.15f,cy+radius*.35f,w*.72f,cy-radius*.72f,paint);
            paint.setStrokeWidth(dp(1.5f));
            paint.setColor(Color.argb((int)(145*(1f-progress)),255,160,85));
            canvas.drawLine(w*.28f,cy+radius*.78f,w*1.12f,cy-radius*.28f,paint);
            paint.setStyle(Paint.Style.FILL);
            canvas.restoreToCount(save);
        }
    }
    void animateAppEntrance(){
        if(pages!=null){
            for(int i=0;i<pages.getChildCount();i++){
                View child=pages.getChildAt(i);
                if(child.getVisibility()!=View.VISIBLE)continue;
                child.setAlpha(0f);
                // Start much farther away, then rush forward into its normal position.
                child.setScaleX(.58f);
                child.setScaleY(.58f);
                child.setTranslationY(dp(46));
                child.animate().alpha(1f).scaleX(1f).scaleY(1f)
                    .translationY(0f).setStartDelay(65+i*30L).setDuration(430)
                    .setInterpolator(new DecelerateInterpolator(1.8f)).start();
            }
        }
        if(bar!=null){
            bar.setAlpha(0f);
            // The bottom switch bar also approaches from farther away, slightly after the keypad.
            bar.setScaleX(.62f);
            bar.setScaleY(.62f);
            bar.setTranslationY(dp(52));
            bar.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f)
                .setStartDelay(95).setDuration(450)
                .setInterpolator(new DecelerateInterpolator(1.8f)).start();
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
        h.setOnClickListener(v->showHistory(v));
        s.setOnClickListener(v->showSettings(v));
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
        display.setLetterSpacing(-0.025f);
        display.setPadding(dp(5),dp(8),dp(8),dp(12));
        scroll.addView(
            display,
            new ScrollView.LayoutParams(-1,-2)
        );
        upper.addView(
            scroll,
            new LinearLayout.LayoutParams(-1,0,1)
        );
        if(themeId==7){
            GradientDrawable card7=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{Color.argb(190,255,255,255),Color.argb(150,240,245,255)});
            card7.setCornerRadius(dp(28));card7.setStroke(dp(1),Color.argb(220,255,255,255));
            upper.setBackground(card7);upper.setPadding(dp(14),dp(6),dp(14),dp(12));
            display.setTypeface(Typeface.create("sans-serif-light",0));display.setTextSize(56);
            TextView live7=new TextView(this);live7.setText("●  Live result");
            live7.setTextColor(DEEP);live7.setTextSize(12);live7.setGravity(Gravity.CENTER);
            GradientDrawable liveBg7=new GradientDrawable();liveBg7.setColor(Color.rgb(226,239,255));liveBg7.setCornerRadius(dp(16));
            live7.setBackground(liveBg7);
            LinearLayout liveRow7=new LinearLayout(this);liveRow7.setOrientation(LinearLayout.HORIZONTAL);
            liveRow7.addView(live7,new LinearLayout.LayoutParams(dp(118),dp(30)));
            liveRow7.addView(new Space(this),new LinearLayout.LayoutParams(0,1,1));
            TextView deg7=new TextView(this);deg7.setText("DEG");deg7.setTextColor(Color.rgb(130,140,170));deg7.setTextSize(12);
            liveRow7.addView(deg7,new LinearLayout.LayoutParams(-2,dp(30)));
            upper.addView(liveRow7,new LinearLayout.LayoutParams(-1,dp(32)));
            LinearLayout.LayoutParams up7=new LinearLayout.LayoutParams(-1,0,34);up7.setMargins(dp(12),dp(8),dp(12),dp(8));
            box.addView(upper,up7);
        }else box.addView(upper,new LinearLayout.LayoutParams(-1,0,34));
        LinearLayout modeRow=new LinearLayout(this);
        modeRow.setOrientation(LinearLayout.HORIZONTAL);
        modeRow.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        modeRow.setGravity(Gravity.CENTER_VERTICAL);
        modeRow.setPadding(dp(18),0,dp(18),0);
        LinearLayout scientificGroup=new LinearLayout(this);
        scientificGroup.setOrientation(LinearLayout.HORIZONTAL);
        scientificGroup.setGravity(Gravity.CENTER);
        scientificGroup.setPadding(dp(5),0,dp(7),0);
        GradientDrawable scientificOutline=new GradientDrawable();
        if(themeId==7){scientificOutline.setOrientation(GradientDrawable.Orientation.LEFT_RIGHT);scientificOutline.setColors(new int[]{Color.rgb(85,165,255),Color.rgb(135,95,255)});}else scientificOutline.setColor(Color.TRANSPARENT);
        scientificOutline.setCornerRadius(themeId==7?dp(20):themeId==5?dp(14):dp(7));
        scientificOutline.setStroke(dp(1),themeId==5?Color.rgb(232,226,220):DEEP);
        scientificGroup.setBackground(scientificOutline);
        engineeringToggle=new TextView(this);
        engineeringToggle.setText("ƒx");
        engineeringToggle.setTextColor(themeId==7?Color.WHITE:DEEP);
        engineeringToggle.setTextSize(17);
        engineeringToggle.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
        engineeringToggle.setGravity(Gravity.CENTER);
        engineeringToggle.setBackgroundColor(Color.TRANSPARENT);
        engineeringToggle.setContentDescription("تبدیل به حالت Scientific");
        engineeringToggle.setOnClickListener(v->toggleEngineeringMode());
        scientificGroup.addView(engineeringToggle,
            new LinearLayout.LayoutParams(dp(30),dp(28)));
        TextView modeLabel=new TextView(this);
        modeLabel.setText("Scientific");
        modeLabel.setTextColor(themeId==7?Color.WHITE:themeId==5?DARK:DEEP);
        modeLabel.setTextSize(11);
        modeLabel.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
        modeLabel.setGravity(Gravity.CENTER_VERTICAL);
        modeLabel.setPadding(dp(3),0,dp(2),0);
        scientificGroup.addView(modeLabel,
            new LinearLayout.LayoutParams(-2,dp(28)));
        scientificGroup.setOnClickListener(v->toggleEngineeringMode());
        modeRow.addView(scientificGroup,
            new LinearLayout.LayoutParams(-2,dp(30)));
        modeRow.addView(new Space(this),new LinearLayout.LayoutParams(0,1,1));
        TextView convertButton=new TextView(this);
        convertToggle=convertButton;
        convertButton.setText("Convert");
        convertButton.setTextColor(themeId==5?DARK:DEEP);
        convertButton.setTextSize(12);
        convertButton.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
        convertButton.setGravity(Gravity.CENTER);
        convertButton.setPadding(dp(12),0,dp(12),0);
        GradientDrawable convertOutline=new GradientDrawable();
        convertOutline.setColor(themeId==7?Color.argb(190,255,255,255):Color.TRANSPARENT);
        convertOutline.setCornerRadius(themeId==7?dp(20):themeId==5?dp(14):dp(7));
        convertOutline.setStroke(dp(1),themeId==5?Color.rgb(232,226,220):DEEP);
        convertButton.setBackground(convertOutline);
        convertButton.setContentDescription("مبدل واحدها");
        convertButton.setOnClickListener(v->toggleConverterMode());
        modeRow.addView(convertButton,
            new LinearLayout.LayoutParams(-2,dp(30)));
        TextView planButton=new TextView(this);
        planButton.setText("Draw & Plan");
        planButton.setTextColor(themeId==5?DARK:DEEP);
        planButton.setTextSize(11);
        planButton.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
        planButton.setGravity(Gravity.CENTER);
        planButton.setPadding(dp(8),0,dp(8),0);
        GradientDrawable planOutline=new GradientDrawable();
        planOutline.setColor(themeId==7?Color.argb(190,255,255,255):Color.TRANSPARENT);
        planOutline.setCornerRadius(themeId==7?dp(20):themeId==5?dp(14):dp(7));
        planOutline.setStroke(dp(1),themeId==5?Color.rgb(232,226,220):DEEP);
        planButton.setBackground(planOutline);
        planButton.setOnClickListener(v->openDrawPlan());
        modeRow.addView(planButton,new LinearLayout.LayoutParams(-2,dp(30)));
        if(themeId==7){
            TextView hist7=new TextView(this);hist7.setText("History");hist7.setTextColor(DARK);hist7.setTextSize(11);
            hist7.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));hist7.setGravity(Gravity.CENTER);
            hist7.setPadding(dp(10),0,dp(10),0);
            GradientDrawable histBg7=new GradientDrawable();histBg7.setColor(Color.argb(190,255,255,255));histBg7.setCornerRadius(dp(20));histBg7.setStroke(dp(1),Color.WHITE);
            hist7.setBackground(histBg7);
            hist7.setOnClickListener(v->showHistory(v));
            modeRow.addView(hist7,new LinearLayout.LayoutParams(-2,dp(30)));
        }
        box.addView(modeRow,new LinearLayout.LayoutParams(-1,themeId==7?dp(42):dp(34)));
        keypadView=new Keypad();
        Keypad keypad=keypadView;
        keypad.setTranslationY(dp(6));
        box.addView(keypad,new LinearLayout.LayoutParams(-1,0,57));
        converterPanel=createConverterPanel();
        converterPanel.setVisibility(View.GONE);
        box.addView(converterPanel,new LinearLayout.LayoutParams(-1,0,57));
        Signature signature=new Signature();
        signature.setTranslationY(dp(6));
        box.addView(signature,new LinearLayout.LayoutParams(-1,0,5));
        box.addView(new Space(this),new LinearLayout.LayoutParams(-1,0,4));
        return box;
    }
    void toggleEngineeringMode(){
        if(keypadView==null)return;
        if(converterMode){
            pendingEngineeringToggle=true;
            toggleConverterMode();
            return;
        }
        performEngineeringFlip();
    }
    void performEngineeringFlip(){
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
        if(tutorial!=null && tutorial.getVisibility()==View.VISIBLE){
            tutorial.finishTutorial();return;
        }
        if(themePage!=null && themePage.getVisibility()==View.VISIBLE){
            closeThemePage();return;
        }
        if(planPage!=null && planPage.getVisibility()==View.VISIBLE){
            closeDrawPlan();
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
            p.setTypeface(Typeface.create((themeId==5||themeId==7)?"sans-serif-light":"sans-serif-medium",(themeId==5||themeId==7)?0:1));
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize((themeId==5||themeId==7)?dp(14):dp(18));
            if(themeId==5||themeId==7){p.setShader(null);p.setColor(themeId==7?Color.rgb(110,140,210):Color.rgb(244,166,102));}
            else p.setShader(new LinearGradient(
                0,0,getWidth(),getHeight(),
                DEEP,Color.rgb(255,190,45),
                Shader.TileMode.CLAMP
            ));
            Paint.FontMetrics f=p.getFontMetrics();
            c.drawText(
                (themeId==5||themeId==7)?"M O J T A B A":"MOJTABA",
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
    class WeatherView extends View{
        Paint wp=new Paint(Paint.ANTI_ALIAS_FLAG);
        WeatherView(){super(MainActivity.this);setClickable(false);setFocusable(false);}
        public boolean onTouchEvent(MotionEvent e){return false;}
        protected void onDraw(Canvas c){
            long now=System.currentTimeMillis();
            float w=getWidth(),h=getHeight();
            if(w==0||h==0)return;
            java.util.Random rnd=new java.util.Random(42);
            if(themeId==8){
                wp.setColor(Color.argb(215,255,255,255));
                for(int i=0;i<70;i++){
                    float sx=rnd.nextFloat()*w;
                    float speed=28+rnd.nextFloat()*45;
                    float sy=((rnd.nextFloat()*h)+(now/1000f*speed))%h;
                    float sway=(float)Math.sin(now/700.0+i)*dp(6);
                    c.drawCircle(sx+sway,sy,dp(1.2f+rnd.nextFloat()*2.2f),wp);
                }
            }else{
                wp.setColor(Color.argb(150,90,160,215));
                wp.setStrokeWidth(dp(1.4f));wp.setStrokeCap(Paint.Cap.ROUND);
                for(int i=0;i<80;i++){
                    float sx=rnd.nextFloat()*w;
                    float speed=320+rnd.nextFloat()*260;
                    float sy=((rnd.nextFloat()*h)+(now/1000f*speed))%h;
                    c.drawLine(sx,sy,sx-dp(3),sy+dp(13),wp);
                }
            }
            postInvalidateDelayed(40);
        }
    }
    class Keypad extends View{
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint glowPaint=new Paint(Paint.ANTI_ALIAS_FLAG);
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
            int center=equals?Color.argb(112,255,255,255):Color.argb(118,Color.red(ORANGE),Color.green(ORANGE),Color.blue(ORANGE));
            int middle=equals?Color.argb(58,255,255,255):Color.argb(58,Color.red(LIGHT),Color.green(LIGHT),Color.blue(LIGHT));
            int edge=Color.argb(0,Color.red(ORANGE),Color.green(ORANGE),Color.blue(ORANGE));
            float radius=Math.max(keyRect.width(),keyRect.height())*1.08f;
            float gx=Math.max(keyRect.left,Math.min(touchX,keyRect.right));
            float gy=Math.max(keyRect.top,Math.min(touchY,keyRect.bottom));
            c.save();
            Path clip=new Path();
            float clipCorner=themeId==7?((key.equals("0")||key.equals("="))?keyRect.height()/2f:dp(24)):keyRect.height()/2f;
            clip.addRoundRect(keyRect,clipCorner,clipCorner,Path.Direction.CW);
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
                : Color.argb(72,Color.red(ORANGE),Color.green(ORANGE),Color.blue(ORANGE));
            int mid=equals
                ? Color.argb(29,255,255,255)
                : Color.argb(29,Color.red(LIGHT),Color.green(LIGHT),Color.blue(LIGHT));
            int edge=Color.argb(0,Color.red(ORANGE),Color.green(ORANGE),Color.blue(ORANGE));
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
            if(themeId==7){
                float total7=0;for(String s:keys[r])total7+=weight(s);
                float x7=dp(10);for(int i=0;i<j;i++)x7+=(getWidth()-dp(20))*weight(keys[r][i])/total7;
                float w7=(getWidth()-dp(20))*weight(keys[r][j])/total7;
                float rh7=(getHeight()-dp(16))/(float)keys.length;
                return new RectF(x7+dp(5),dp(8)+r*rh7+dp(5),x7+w7-dp(5),dp(8)+(r+1)*rh7-dp(5));
            }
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



        protected void onDraw(Canvas c){

            RectF board=new RectF(
                dp(5),dp(2),
                getWidth()-dp(5),
                getHeight()-dp(2)
            );

            if(themeId!=5&&themeId!=7){
            p.setColor(boardColor);
            p.setShadowLayer(
                dp(8),0,dp(3),
                Color.argb(65,105,90,75)
            );
            c.drawRoundRect(board,dp(24),dp(24),p);
            p.clearShadowLayer();
            p.setShader(new LinearGradient(
                0,0,0,getHeight(),
                boardTop,
                boardBottom,
                Shader.TileMode.CLAMP
            ));
            c.drawRoundRect(board,dp(24),dp(24),p);
            p.setShader(null);
            }

            // نور ابتدا روی زمینه رسم می‌شود؛ سپس سطح دکمه‌ها روی آن قرار می‌گیرد.
            // به این ترتیب نور فقط از فاصله‌های بین دکمه‌ها دیده می‌شود.
            drawFingerGlow(c,board);

            for(int pass=0;pass<5;pass++){

                for(int r=0;r<keys.length;r++){

                    for(int j=0;j<keys[r].length;j++){

                        String s=keys[r][j];
                        RectF a=rect(r,j);
                        if(touching&&s.equals(down))a.inset(dp(2.5f),dp(2.5f));

                        p.reset();
                        p.setAntiAlias(true);
                        p.setStyle(Paint.Style.FILL);

                        if(pass==0){

                            p.setColor(BUTTON);
                            p.setShadowLayer(
                                themeId==5?dp(10):dp(12),themeId==5?0:dp(3),themeId==5?dp(4):dp(5),
                                themeId==7?Color.argb(42,90,110,180):themeId==5?Color.argb(38,180,150,130):
                                themeId==1?Color.argb(95,65,135,190):
                                themeId==2?Color.argb(85,40,145,175):
                                themeId==3?Color.argb(85,75,125,55):
                                themeId==4?Color.argb(125,110,145,185):
                                Color.argb(135,100,110,135)
                            );

                        }else if(pass==1){

                            p.setColor(BUTTON);
                            p.setShadowLayer(
                                dp(7),-dp(2),-dp(2),Color.WHITE
                            );

                        }else if(pass==2){

                            boolean glassOrangeKey=themeId==4 &&
                                (s.equals(".")||s.equals("÷")||s.equals("×")||
                                 s.equals("−")||s.equals("+"));
                            if(themeId==7&&oper(s))
                                p.setColor(Color.rgb(226,240,255));
                            else if(themeId==5&&oper(s))
                                p.setColor(Color.rgb(255,238,226));
                            else if(s.equals("=")||glassOrangeKey)
                                p.setShader(new LinearGradient(
                                    a.left,a.top,a.right,a.bottom,
                                    ORANGE,LIGHT,
                                    Shader.TileMode.CLAMP
                                ));
                            else if(themeId==1){
                                // Clear glossy iOS glass: bright upper reflection
                                // with a translucent cool-blue lower edge.
                                p.setShader(new LinearGradient(
                                    0,a.top,0,a.bottom,
                                    new int[]{
                                        Color.argb(220,255,255,255),
                                        Color.argb(150,230,244,255),
                                        Color.argb(112,155,190,222)
                                    },
                                    new float[]{0f,.42f,1f},
                                    Shader.TileMode.CLAMP
                                ));
                            }else
                                p.setColor(BUTTON);

                        }else if(pass==3){

                            p.setStyle(Paint.Style.STROKE);
                            p.setStrokeWidth(dp(1));
                            p.setColor(keyStroke);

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

                            if(themeId==7&&s.equals("AC"))
                                p.setColor(Color.rgb(240,90,110));
                            else if(s.equals("="))
                                p.setColor(BUTTON);
                            else if(oper(s))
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

                            continue;
                        }

                        float corner=themeId==7?((s.equals("0")||s.equals("="))?a.height()/2:dp(24)):(themeId==5&&!s.equals("0")&&!s.equals("="))?dp(28):a.height()/2;
                        c.drawRoundRect(a,corner,corner,p);
                    }
                }
            }
            if(themeId==8||themeId==9){
                long now=System.currentTimeMillis();
                for(int r=0;r<keys.length;r++)for(int j=0;j<keys[r].length;j++){
                    if(((r*7+j*3)%5)!=0)continue;
                    RectF a=rect(r,j);
                    p.reset();p.setAntiAlias(true);
                    if(themeId==8){
                        p.setColor(Color.argb(235,255,255,255));
                        p.setStyle(Paint.Style.FILL);
                        c.drawArc(new RectF(a.left+dp(4),a.top-dp(5),a.right-dp(4),a.top+dp(11)),180,180,true,p);
                        c.drawCircle(a.left+a.width()*.3f,a.top+dp(1),dp(4),p);
                        c.drawCircle(a.left+a.width()*.62f,a.top,dp(5),p);
                    }else{
                        float phase=((now/450f)+(r*7+j))%1f;
                        p.setStyle(Paint.Style.STROKE);
                        p.setStrokeWidth(dp(1.4f));
                        p.setColor(Color.argb((int)(190*(1-phase)),70,150,215));
                        float rx=dp(3)+phase*dp(9);
                        c.drawOval(new RectF(a.centerX()-rx,a.top+dp(2)-rx*.3f,a.centerX()+rx,a.top+dp(2)+rx*.3f),p);
                        p.setStyle(Paint.Style.FILL);
                        c.drawCircle(a.centerX()-dp(4),a.top-dp(2)-phase*dp(5),dp(1.3f),p);
                        c.drawCircle(a.centerX()+dp(4),a.top-dp(2)-phase*dp(4),dp(1.3f),p);
                    }
                }
                postInvalidateDelayed(60);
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
    void popPress(View v){
        if(v==null)return;
        v.setOnTouchListener((view,event)->{
            if(event.getActionMasked()==MotionEvent.ACTION_DOWN){
                view.animate().cancel();
                view.animate().scaleX(.93f).scaleY(.93f).setDuration(90).start();
            }else if(event.getActionMasked()==MotionEvent.ACTION_UP
                ||event.getActionMasked()==MotionEvent.ACTION_CANCEL){
                view.animate().cancel();
                view.animate().scaleX(1f).scaleY(1f).setDuration(260)
                    .setInterpolator(new OvershootInterpolator(2.2f)).start();
            }
            return false;
        });
    }
    void update(){
        String text=expression+input;
        if(text.isEmpty())
            text="0";
        display.animate().cancel();
        display.setText(text);
        display.setTextSize(text.length()>24?30:42);
        display.setAlpha(.72f);
        display.setTranslationY(dp(3));
        display.animate().alpha(1f).translationY(0f)
            .setDuration(145)
            .setInterpolator(new DecelerateInterpolator(1.5f))
            .start();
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
                    history.add(0,full+" = "+input);
                    while(history.size()>100)history.remove(history.size()-1);
                    StringBuilder hb=new StringBuilder();
                    for(String item:history){if(hb.length()>0)hb.append("\n");hb.append(item);}
                    getSharedPreferences("calculator_settings",MODE_PRIVATE)
                        .edit().putString("history_items",hb.toString()).apply();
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
        if(k.equals("=")&&finished&&display!=null){
            display.setScaleX(1.07f);display.setScaleY(1.07f);
            display.animate().scaleX(1f).scaleY(1f).setDuration(320)
                .setInterpolator(new OvershootInterpolator(2.4f)).start();
        }
    }
    static class UnitDef {
        String name,group;
        double factor,offset;
        UnitDef(String name,String group,double factor){this(name,group,factor,0);}
        UnitDef(String name,String group,double factor,double offset){
            this.name=name;this.group=group;this.factor=factor;this.offset=offset;
        }
        double toBase(double value){return value*factor+offset;}
        double fromBase(double value){return (value-offset)/factor;}
    }
    String formatConversion(double value){
        if(Double.isNaN(value)||Double.isInfinite(value))return "—";
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }
    LinearLayout createConverterPanel(){
        UnitDef[] units={
            new UnitDef("سانتی‌متر","طول",0.01),
            new UnitDef("متر","طول",1),
            new UnitDef("مایل","طول",1609.344),
            new UnitDef("فوت","طول",0.3048),
            new UnitDef("کیلومتر","طول",1000),
            new UnitDef("میلی‌متر","طول",0.001),
            new UnitDef("اینچ","طول",0.0254),
            new UnitDef("کیلوگرم","وزن",1),
            new UnitDef("گرم","وزن",0.001),
            new UnitDef("پوند","وزن",0.45359237),
            new UnitDef("تن","وزن",1000),
            new UnitDef("سانتی‌گراد","دما",1),
            new UnitDef("فارنهایت","دما",5d/9d,-32d*5d/9d),
            new UnitDef("کلوین","دما",1,-273.15),
            new UnitDef("لیتر","حجم",1),
            new UnitDef("میلی‌لیتر","حجم",0.001),
            new UnitDef("گالن آمریکا","حجم",3.785411784),
            new UnitDef("کیلومتر بر ساعت","سرعت",1),
            new UnitDef("مایل بر ساعت","سرعت",1.609344),
            new UnitDef("متر بر ثانیه","سرعت",3.6),
            new UnitDef("متر مربع","مساحت",1),
            new UnitDef("کیلومتر مربع","مساحت",1000000),
            new UnitDef("فوت مربع","مساحت",0.09290304),
            new UnitDef("ساعت","زمان",3600),
            new UnitDef("دقیقه","زمان",60),
            new UnitDef("ثانیه","زمان",1),
            new UnitDef("روز","زمان",86400)
        };
        LinearLayout outer=new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setPadding(dp(9),dp(5),dp(9),dp(5));
        GradientDrawable outerBg=new GradientDrawable();
        outerBg.setColors(new int[]{boardTop,boardBottom});
        outerBg.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);
        outerBg.setCornerRadius(dp(14));
        outerBg.setStroke(dp(1),darkMode?Color.rgb(72,80,96):Color.rgb(231,220,205));
        outer.setBackground(outerBg);
        TextView heading=new TextView(this);
        heading.setText("مبدل واحدها  •  هر ردیف را تغییر بده");
        heading.setTextColor(DEEP);
        heading.setTextSize(12);
        heading.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
        heading.setGravity(Gravity.CENTER);
        heading.setPadding(0,dp(2),0,dp(5));
        outer.addView(heading,new LinearLayout.LayoutParams(-1,-2));
        ScrollView sc=new ScrollView(this);
        sc.setFillViewport(false);
        sc.setVerticalScrollBarEnabled(true);
        LinearLayout rows=new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        final EditText[] fields=new EditText[units.length];
        final boolean[] syncing={false};
        for(int i=0;i<units.length;i++){
            final int index=i;
            LinearLayout row=new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(5),0,dp(5),0);
            TextView name=new TextView(this);
            name.setText(units[i].name);
            name.setTextColor(DARK);
            name.setTextSize(13);
            name.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
            name.setGravity(Gravity.CENTER_VERTICAL|Gravity.RIGHT);
            row.addView(name,new LinearLayout.LayoutParams(0,dp(34),1));
            EditText field=new EditText(this);
            fields[i]=field;
            field.setSingleLine(true);
            field.setTextSize(14);
            field.setTextColor(DARK);
            field.setHint("—");
            field.setHintTextColor(darkMode?Color.LTGRAY:Color.GRAY);
            field.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
            field.setSingleLine(true);
            field.setHorizontallyScrolling(true);
            field.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|
                android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|
                android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
            field.setSelectAllOnFocus(true);
            field.setPadding(dp(8),0,dp(8),0);
            GradientDrawable fieldBg=new GradientDrawable();
            fieldBg.setColor(BUTTON);
            fieldBg.setCornerRadius(dp(7));
            fieldBg.setStroke(dp(1),keyStroke);
            field.setBackground(fieldBg);
            row.addView(field,new LinearLayout.LayoutParams(dp(142),dp(32)));
            rows.addView(row,new LinearLayout.LayoutParams(-1,dp(35)));
            View divider=new View(this);
            divider.setBackgroundColor(keyStroke);
            LinearLayout.LayoutParams dl=new LinearLayout.LayoutParams(-1,dp(1));
            dl.leftMargin=dp(4);dl.rightMargin=dp(4);
            rows.addView(divider,dl);
            field.addTextChangedListener(new android.text.TextWatcher(){
                public void beforeTextChanged(CharSequence s,int start,int count,int after){}
                public void onTextChanged(CharSequence s,int start,int before,int count){
                    if(syncing[0])return;
                    String raw=s.toString().trim().replace(',','.');
                    if(raw.isEmpty()||raw.equals("-")||raw.equals(".")||raw.equals("-.")){
                        syncing[0]=true;
                        for(int j=0;j<units.length;j++)if(j!=index)fields[j].setText("");
                        syncing[0]=false;
                        return;
                    }
                    try{
                        double value=Double.parseDouble(raw);
                        double base=units[index].toBase(value);
                        syncing[0]=true;
                        for(int j=0;j<units.length;j++){
                            if(j==index||!units[j].group.equals(units[index].group))continue;
                            String converted=formatConversion(units[j].fromBase(base));
                            if(!fields[j].getText().toString().equals(converted))fields[j].setText(converted);
                        }
                        syncing[0]=false;
                    }catch(Exception ex){syncing[0]=false;}
                }
                public void afterTextChanged(android.text.Editable e){}
            });
        }
        sc.addView(rows,new ScrollView.LayoutParams(-1,-2));
        outer.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        return outer;
    }
    void toggleConverterMode(){
        if(keypadView==null||converterPanel==null)return;
        View outgoing=converterMode?converterPanel:keypadView;
        View incoming=converterMode?keypadView:converterPanel;
        outgoing.animate().cancel();
        incoming.animate().cancel();
        outgoing.setCameraDistance(dp(4200));
        outgoing.animate().rotationY(86f).alpha(.35f)
            .setDuration(175).setInterpolator(new AccelerateInterpolator())
            .withEndAction(()->{
                outgoing.setVisibility(View.GONE);
                incoming.setVisibility(View.VISIBLE);
                incoming.setRotationY(-86f);
                incoming.setAlpha(.35f);
                incoming.animate().rotationY(0f).alpha(1f).setDuration(245)
                    .setInterpolator(new DecelerateInterpolator(1.5f)).start();
                converterMode=!converterMode;
                if(convertToggle!=null)convertToggle.setText(converterMode?"Calculator":"Convert");
                if(pendingEngineeringToggle && !converterMode){
                    pendingEngineeringToggle=false;
                    performEngineeringFlip();
                }
            }).start();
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
    interface SheetListener{void onPick(int i);}
    void showBottomSheet(String title,String[] items,SheetListener listener,View anchor){
        android.app.Dialog d=new android.app.Dialog(this);
        LinearLayout sheet=new LinearLayout(this);
        sheet.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(themeId==4?Color.rgb(18,23,32):BUTTON);
        float r=dp(34);
        bg.setCornerRadius(r);
        bg.setStroke(dp(1),keyStroke);
        sheet.setBackground(bg);
        sheet.setPadding(dp(20),dp(10),dp(20),dp(22));
        View handle=new View(this);
        GradientDrawable hg=new GradientDrawable();
        hg.setColor(Color.argb(120,Color.red(DARK),Color.green(DARK),Color.blue(DARK)));
        hg.setCornerRadius(dp(3));
        handle.setBackground(hg);
        LinearLayout.LayoutParams hlp=new LinearLayout.LayoutParams(dp(46),dp(5));
        hlp.gravity=Gravity.CENTER_HORIZONTAL;
        hlp.setMargins(0,0,0,dp(14));
        sheet.addView(handle,hlp);
        TextView titleView=new TextView(this);
        titleView.setText(title);titleView.setTextSize(20);
        titleView.setTextColor(DARK);
        titleView.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
        sheet.addView(titleView,new LinearLayout.LayoutParams(-1,dp(42)));
        ScrollView sc=new ScrollView(this);
        LinearLayout list=new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        for(int i=0;i<items.length;i++){
            final int idx=i;
            TextView row=new TextView(this);
            row.setText(items[i]);row.setTextSize(16);row.setTextColor(DARK);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16),0,dp(16),0);
            GradientDrawable rowBg=new GradientDrawable();
            rowBg.setColor(Color.argb(28,Color.red(ORANGE),Color.green(ORANGE),Color.blue(ORANGE)));
            rowBg.setCornerRadius(dp(18));
            row.setBackground(rowBg);
            popPress(row);
            row.setOnClickListener(v->{
                sheet.animate().scaleX(.15f).scaleY(.08f).alpha(0f)
                    .setDuration(220)
                    .setInterpolator(new AccelerateInterpolator(1.4f))
                    .withEndAction(()->{d.dismiss();listener.onPick(idx);})
                    .start();
            });
            LinearLayout.LayoutParams rlp=new LinearLayout.LayoutParams(-1,dp(54));
            rlp.setMargins(0,dp(4),0,dp(4));
            list.addView(row,rlp);
        }
        if(items.length==0){
            TextView empty=new TextView(this);
            empty.setText("خالی است");empty.setTextColor(DARK);empty.setTextSize(15);
            empty.setGravity(Gravity.CENTER);
            list.addView(empty,new LinearLayout.LayoutParams(-1,dp(54)));
        }
        sc.addView(list,new ScrollView.LayoutParams(-1,-2));
        sheet.addView(sc,new LinearLayout.LayoutParams(-1,-2));
        FrameLayout wrap=new FrameLayout(this);
        wrap.setPadding(dp(14),dp(14),dp(14),0);
        int screenH=getResources().getDisplayMetrics().heightPixels;
        int sheetH=Math.min(dp(120)+Math.max(1,items.length)*dp(62),screenH/2);
        wrap.addView(sheet,new FrameLayout.LayoutParams(-1,sheetH));
        d.setContentView(wrap);
        if(d.getWindow()!=null){
            d.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            d.getWindow().setGravity(Gravity.TOP);
            d.getWindow().setLayout(-1,-2);
            if(floatingShown&&Build.VERSION.SDK_INT>=26)
                d.getWindow().setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY);
        }
        sheet.post(()->{
            float px=sheet.getWidth()/2f;
            if(anchor!=null){
                int[] loc=new int[2];
                anchor.getLocationOnScreen(loc);
                px=loc[0]+anchor.getWidth()/2f-dp(14);
            }
            sheet.setPivotX(Math.max(0,Math.min(sheet.getWidth(),px)));
            sheet.setPivotY(0f);
        });
        sheet.setScaleX(.15f);sheet.setScaleY(.08f);sheet.setAlpha(0f);
        for(int i=0;i<list.getChildCount();i++){
            View row=list.getChildAt(i);
            row.setAlpha(0f);row.setTranslationY(dp(16));
            row.animate().alpha(1f).translationY(0f)
                .setStartDelay(160+i*70L).setDuration(300)
                .setInterpolator(new DecelerateInterpolator(1.6f)).start();
        }
        d.setOnShowListener(x->sheet.animate().scaleX(1f).scaleY(1f).alpha(1f)
            .setDuration(460)
            .setInterpolator(new OvershootInterpolator(1.35f)).start());
        d.show();
    }
    void showHistory(View anchor){
        String[] a=history.toArray(new String[0]);
        showBottomSheet("تاریخچه",a,i->{
            input=a[i].substring(a[i].lastIndexOf(" = ")+3);
            expression="";op="";newInput=true;finished=true;
            update();
        },anchor);
    }
    void showSettings(View anchor){
        String[] items={
            darkMode?"حالت شب: روشن ✓":"حالت شب: خاموش",
            "پاک کردن تاریخچه",
            "اتصال به اکانت گوگل و ذخیره اطلاعات",
            "درباره برنامه"
        };
        showBottomSheet("تنظیمات",items,i->{
            if(i==0){
                getSharedPreferences("calculator_settings",MODE_PRIVATE)
                    .edit().putBoolean("dark_mode",!darkMode).apply();
                if(floatingShown){pendingThemeRecreate=true;restoreFullScreen();}
                else recreate();
            }else if(i==1){
                history.clear();
                getSharedPreferences("calculator_settings",MODE_PRIVATE)
                    .edit().remove("history_items").apply();
                Toast.makeText(this,"تاریخچه پاک شد",Toast.LENGTH_SHORT).show();
            }else if(i==2){
                Toast.makeText(this,
                    "اتصال گوگل نیازمند فعال‌سازی در کنسول گوگل است",
                    Toast.LENGTH_LONG).show();
            }else{
                showBottomSheet("ماشین حساب",new String[]{"نسخه ۱"},x->{},anchor);
            }
        },anchor);
    }
    void showThemePicker(){
        if(themePage==null)return;
        themeFromPlan=planPage!=null&&planPage.getVisibility()==View.VISIBLE;
        calculator.setVisibility(View.GONE);
        ink.setVisibility(View.GONE);
        if(planPage!=null)planPage.setVisibility(View.GONE);
        themePage.setVisibility(View.VISIBLE);
        if(bar!=null)bar.animateToIndex(3);
        themePage.playEntrance();
    }
    void closeThemePage(){
        if(themePage!=null)themePage.setVisibility(View.GONE);
        if(themeFromPlan){
            planPage.setVisibility(View.VISIBLE);
            if(bar!=null)bar.animateToIndex(2);
        }else if(ai){
            ink.setVisibility(View.VISIBLE);
            if(bar!=null)bar.animateTo(true);
        }else{
            calculator.setVisibility(View.VISIBLE);
            if(bar!=null)bar.animateTo(false);
        }
    }
    class ThemePage extends LinearLayout{
        int[][] palettes={
            {Color.rgb(255,251,245),Color.rgb(255,253,248),Color.rgb(39,47,64),Color.rgb(255,120,20)},
            {Color.rgb(226,237,248),Color.rgb(247,252,255),Color.rgb(39,47,64),Color.rgb(75,150,225)},
            {Color.rgb(226,246,249),Color.rgb(245,253,255),Color.rgb(25,75,94),Color.rgb(0,150,190)},
            {Color.rgb(235,246,226),Color.rgb(250,255,246),Color.rgb(43,75,42),Color.rgb(90,155,45)},
            {Color.rgb(7,9,13),Color.rgb(45,55,70),Color.rgb(248,250,255),Color.rgb(255,112,24)},
            {Color.rgb(253,250,247),Color.rgb(255,255,255),Color.rgb(38,42,52),Color.rgb(255,138,61)},
            {Color.rgb(250,250,252),Color.rgb(255,255,255),Color.rgb(28,28,32),Color.rgb(28,28,32)},
            {Color.rgb(238,244,255),Color.rgb(255,255,255),Color.rgb(35,45,80),Color.rgb(125,85,255)},
            {Color.rgb(232,240,250),Color.rgb(255,255,255),Color.rgb(38,58,86),Color.rgb(90,160,225)},
            {Color.rgb(205,220,232),Color.rgb(244,250,253),Color.rgb(30,52,72),Color.rgb(35,120,185)}
        };
        String[] names={"Classic Cream","iOS Glass","Water","Grass",
            "Black Glass","Light Minimal","White Minimal","Premium Blue","Snow ❄","Rain 🌧"};
        ArrayList<View> cards=new ArrayList<>();
        ThemePage(){
            super(MainActivity.this);
            setOrientation(VERTICAL);
            GradientDrawable pageBg=new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{boardTop,BG,boardBottom});
            setBackground(pageBg);
            setPadding(dp(14),dp(6),dp(14),dp(6));
            LinearLayout header=new LinearLayout(MainActivity.this);
            header.setGravity(Gravity.CENTER_VERTICAL);
            TextView back=themeLabel("‹",30,false);
            popPress(back);
            back.setOnClickListener(v->closeThemePage());
            header.addView(back,new LayoutParams(dp(48),dp(48)));
            TextView title=themeLabel("Themes",25,true);
            header.addView(title,new LayoutParams(0,dp(48),1));
            header.addView(new View(MainActivity.this),new LayoutParams(dp(48),dp(48)));
            addView(header,new LayoutParams(-1,dp(54)));
            TextView sub=themeLabel("Choose your style",14,false);
            sub.setTextColor(Color.argb(165,Color.red(DARK),Color.green(DARK),Color.blue(DARK)));
            addView(sub,new LayoutParams(-1,dp(28)));
            ScrollView scroll=new ScrollView(MainActivity.this);
            scroll.setVerticalScrollBarEnabled(false);
            scroll.setClipToPadding(false);
            scroll.setClipChildren(false);
            LinearLayout grid=new LinearLayout(MainActivity.this);
            grid.setOrientation(VERTICAL);
            grid.setClipChildren(false);
            grid.setPadding(0,dp(8),0,dp(14));
            for(int row=0;row<5;row++){
                LinearLayout rowLayout=new LinearLayout(MainActivity.this);
                rowLayout.setClipChildren(false);
                for(int col=0;col<2;col++){
                    final int idx=row*2+col;
                    View card=makeThemeCard(idx);
                    LayoutParams clp=new LayoutParams(0,dp(182),1);
                    clp.setMargins(dp(5),dp(5),dp(5),dp(5));
                    rowLayout.addView(card,clp);
                    cards.add(card);
                }
                grid.addView(rowLayout,new LayoutParams(-1,dp(192)));
            }
            scroll.addView(grid,new ScrollView.LayoutParams(-1,-2));
            addView(scroll,new LayoutParams(-1,0,1));
        }
        TextView themeLabel(String s,int size,boolean bold){
            TextView v=new TextView(MainActivity.this);
            v.setText(s);v.setTextSize(size);v.setTextColor(DARK);
            v.setGravity(Gravity.CENTER);
            if(bold)v.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
            return v;
        }
        View makeThemeCard(final int idx){
            LinearLayout card=new LinearLayout(MainActivity.this);
            card.setOrientation(VERTICAL);
            card.setPadding(dp(9),dp(9),dp(9),dp(4));
            GradientDrawable bg=new GradientDrawable();
            bg.setColor(themeId==4?Color.argb(215,18,23,32):
                (darkMode?Color.rgb(34,39,49):Color.WHITE));
            bg.setCornerRadius(dp(24));
            bg.setStroke(dp(idx==themeId?3:1),idx==themeId?ORANGE:keyStroke);
            card.setBackground(bg);
            card.setElevation(dp(idx==themeId?6:3));
            FrameLayout previewWrap=new FrameLayout(MainActivity.this);
            previewWrap.addView(new ThemePreview(idx),
                new FrameLayout.LayoutParams(-1,-1));
            if(idx==themeId){
                TextView check=themeLabel("✓",14,true);
                check.setTextColor(Color.WHITE);
                GradientDrawable cg=new GradientDrawable(
                    GradientDrawable.Orientation.LEFT_RIGHT,
                    new int[]{ORANGE,LIGHT});
                cg.setCornerRadius(dp(14));
                check.setBackground(cg);
                FrameLayout.LayoutParams chkLp=new FrameLayout.LayoutParams(dp(28),dp(28));
                chkLp.gravity=Gravity.RIGHT|Gravity.TOP;
                chkLp.setMargins(0,dp(5),dp(5),0);
                previewWrap.addView(check,chkLp);
            }
            card.addView(previewWrap,new LayoutParams(-1,0,1));
            TextView name=themeLabel(names[idx],14,true);
            card.addView(name,new LayoutParams(-1,dp(32)));
            popPress(card);
            card.setOnClickListener(v->{
                if(idx==themeId){closeThemePage();return;}
                getSharedPreferences("calculator_settings",MODE_PRIVATE)
                    .edit().putInt("calculator_theme",idx).apply();
                if(floatingShown){pendingThemeRecreate=true;restoreFullScreen();}
                else recreate();
            });
            return card;
        }
        void playEntrance(){
            setAlpha(0f);
            animate().alpha(1f).setDuration(260).start();
            for(int i=0;i<cards.size();i++){
                View card=cards.get(i);
                card.setAlpha(0f);card.setTranslationY(dp(18));
                card.setScaleX(.95f);card.setScaleY(.95f);
                card.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)
                    .setStartDelay(50+i*65L).setDuration(400)
                    .setInterpolator(new DecelerateInterpolator(1.7f)).start();
            }
        }
        class ThemePreview extends View{
            int idx;Paint pp=new Paint(Paint.ANTI_ALIAS_FLAG);
            ThemePreview(int i){super(MainActivity.this);idx=i;}
            protected void onDraw(Canvas c){
                int[] pal=palettes[idx];
                float w=getWidth(),h=getHeight();
                pp.setStyle(Paint.Style.FILL);pp.setShader(null);
                if(idx==7){
                    pp.setShader(new LinearGradient(0,0,w,h,
                        Color.rgb(220,235,255),Color.rgb(255,235,245),
                        Shader.TileMode.CLAMP));
                }else pp.setColor(pal[0]);
                c.drawRoundRect(new RectF(0,0,w,h),dp(18),dp(18),pp);
                pp.setShader(null);
                pp.setTextAlign(Paint.Align.RIGHT);
                pp.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
                pp.setTextSize(dp(16));pp.setColor(pal[2]);
                c.drawText("12 × 4",w-dp(13),dp(29),pp);
                pp.setColor(idx==7?Color.rgb(70,150,255):pal[3]);
                c.drawText("= 48",w-dp(13),dp(51),pp);
                String[][] keys={{"7","8","9","+"},{"4","5","6","="}};
                float cell=(w-dp(28))/4f;
                float ks=Math.min(cell-dp(6),dp(30));
                float startX=(w-(cell*4))/2f;
                for(int r=0;r<2;r++)for(int col=0;col<4;col++){
                    float cx=startX+cell*col+cell/2f;
                    float cy=dp(72)+r*(ks+dp(7))+ks/2f;
                    boolean eq=keys[r][col].equals("=");
                    boolean op=keys[r][col].equals("+");
                    if(eq&&idx==7){
                        pp.setShader(new LinearGradient(cx-ks/2,cy,cx+ks/2,cy,
                            Color.rgb(70,175,255),Color.rgb(125,85,255),
                            Shader.TileMode.CLAMP));
                    }else{pp.setShader(null);pp.setColor(eq?pal[3]:pal[1]);}
                    c.drawCircle(cx,cy,ks/2f,pp);
                    pp.setShader(null);
                    pp.setTextAlign(Paint.Align.CENTER);
                    pp.setTextSize(dp(14));
                    pp.setColor(eq?Color.WHITE:(op?pal[3]:pal[2]));
                    Paint.FontMetrics fm=pp.getFontMetrics();
                    c.drawText(keys[r][col],cx,cy-(fm.ascent+fm.descent)/2,pp);
                }
            }
        }
    }
    void openDrawPlan(){
        if(planPage==null)return;
        calculator.setVisibility(View.GONE);
        ink.setVisibility(View.GONE);
        if(themePage!=null)themePage.setVisibility(View.GONE);
        planPage.setVisibility(View.VISIBLE);
        if(bar!=null){bar.setVisibility(View.VISIBLE);bar.animateToIndex(2);}
        planPage.setAlpha(0f);
        planPage.setTranslationY(dp(12));
        planPage.animate().alpha(1f).translationY(0).setDuration(220).start();
    }
    void closeDrawPlan(){
        if(planPage!=null)planPage.setVisibility(View.GONE);
        if(ai){ink.setVisibility(View.VISIBLE);calculator.setVisibility(View.GONE);}
        else{calculator.setVisibility(View.VISIBLE);ink.setVisibility(View.GONE);}
        if(bar!=null){bar.setVisibility(View.VISIBLE);bar.animateTo(ai);}
    }
    void planTopAction(int index){
        if(index==0){closeDrawPlan();return;}
        if(index==2){closeDrawPlan();if(!converterMode)toggleConverterMode();return;}
        if(index==3){closeDrawPlan();showSettings(null);}
    }
    void switchPage(boolean next){
        boolean wasInPlan = planPage!=null && planPage.getVisibility()==View.VISIBLE;
        if(wasInPlan){planPage.setVisibility(View.GONE);}
        boolean wasInTheme=themePage!=null&&themePage.getVisibility()==View.VISIBLE;
        if(wasInTheme)themePage.setVisibility(View.GONE);
        if(ai==next && !wasInPlan && !wasInTheme)return;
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
        if(next)pages.postDelayed(()->maybeShowAiTutorial(),520);
    }
    void maybeShowAiTutorial(){
        if(tutorial==null||!ai)return;
        boolean seen=getSharedPreferences("calculator_settings",MODE_PRIVATE)
            .getBoolean("ai_tutorial_seen",false);
        if(!seen)tutorial.showTutorial();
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
    class DrawPlanPage extends LinearLayout{
        final int TOOL_LINE=0, TOOL_RECT=1, TOOL_CIRCLE=2, TOOL_ARC=3, TOOL_TEXT=4;
        int selectedTool=TOOL_LINE;
        boolean gridOn=true,snapOn=true,is3D=false;
        boolean wallMode=false,measureMode=false;
        String unit="m";
        EditText lengthField,angleField;
        PlanCanvas canvas;
        TextView gridButton,snapButton,viewButton;
        TextView lengthLabel;
        DrawPlanPage(){
            super(MainActivity.this);
            setOrientation(VERTICAL);
            setPadding(dp(3),dp(2),dp(3),dp(14));
            setBackgroundColor(BG);
            build();
        }
        GradientDrawable rounded(int color,int stroke){
            GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(22));
            d.setStroke(dp(1),stroke);return d;
        }
        TextView label(String text,int size,boolean bold){
            TextView t=new TextView(MainActivity.this);t.setText(text);t.setTextColor(DARK);t.setTextSize(size);
            if(bold)t.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
            t.setGravity(Gravity.CENTER);return t;
        }
        TextView pill(String text,int size){
            TextView t=label(text,size,true);t.setBackground(rounded(BUTTON,keyStroke));
            t.setElevation(dp(2));return t;
        }
        void build(){
            LinearLayout header=new LinearLayout(MainActivity.this);header.setGravity(Gravity.CENTER_VERTICAL);
            TextView back=pill("‹",27);header.addView(back,new LayoutParams(dp(48),dp(48)));
            back.setOnClickListener(v->closeDrawPlan());
            TextView title=label("♛  Premium Calculator",18,true);
            header.addView(title,new LayoutParams(0,dp(48),1));
            TextView settings=pill("⚙",24);header.addView(settings,new LayoutParams(dp(48),dp(48)));
            settings.setOnClickListener(v->showSettings(v));
            addView(header,new LayoutParams(-1,dp(54)));

            LinearLayout tabs=new LinearLayout(MainActivity.this);tabs.setGravity(Gravity.CENTER);tabs.setOrientation(HORIZONTAL);
            String[] tabNames={"▦\nCalculator","⌁\nDraw & Plan","⇄\nConverter","▦\nMore"};
            for(int i=0;i<4;i++){
                final int index=i;TextView tab=pill(tabNames[i],12);
                LinearLayout.LayoutParams lp=new LayoutParams(0,dp(64),1);lp.setMargins(dp(3),dp(3),dp(3),dp(5));
                if(i==1){tab.setBackground(rounded(Color.argb(220,255,165,55),Color.argb(180,255,210,145)));tab.setTextColor(Color.BLACK);tab.setElevation(dp(7));}
                tabs.addView(tab,lp);tab.setOnClickListener(v->planTopAction(index));
            }
            addView(tabs,new LayoutParams(-1,dp(72)));

            canvas=new PlanCanvas();
            LayoutParams canvasLp=new LayoutParams(-1,0,1);canvasLp.setMargins(dp(2),dp(1),dp(2),dp(5));
            addView(canvas,canvasLp);

            LinearLayout tools=new LinearLayout(MainActivity.this);tools.setGravity(Gravity.CENTER);tools.setOrientation(HORIZONTAL);
            String[] toolNames={"／\nLine","□\nRectangle","◯\nCircle","⌒\nArc","T\nText","▤\nClear"};
            for(int i=0;i<toolNames.length;i++){
                final int idx=i;TextView b=pill(toolNames[i],13);
                LayoutParams lp=new LayoutParams(0,dp(72),1);lp.setMargins(dp(2),dp(3),dp(2),dp(3));tools.addView(b,lp);
                if(i==selectedTool)b.setBackground(rounded(Color.rgb(255,170,65),Color.rgb(255,205,135)));
                b.setOnClickListener(v->{
                    if(idx==5){canvas.clearAll();return;}
                    selectedTool=idx;refreshToolButtons(tools,toolNames);
                });
            }
            addView(tools,new LayoutParams(-1,dp(80)));
            // Undo / Redo / Wall / Measure row - bottom center
            LinearLayout extra=new LinearLayout(MainActivity.this);extra.setGravity(Gravity.CENTER);extra.setOrientation(HORIZONTAL);
            TextView undoBtn=pill("↩\nUndo",12);TextView redoBtn=pill("↪\nRedo",12);
            TextView wallBtn=pill("═\nWall",12);TextView measureBtn=pill("📏\nMeasure",12);
            undoBtn.setOnClickListener(v->canvas.undo());redoBtn.setOnClickListener(v->canvas.redo());
            wallBtn.setOnClickListener(v->{wallMode=!wallMode;measureMode=false;wallBtn.setBackground(rounded(wallMode?Color.rgb(255,170,65):BUTTON,wallMode?Color.rgb(255,205,135):keyStroke));measureBtn.setBackground(rounded(BUTTON,keyStroke));Toast.makeText(MainActivity.this,wallMode?"Wall mode ON: Line draws double wall":"Wall mode OFF",Toast.LENGTH_SHORT).show();});
            measureBtn.setOnClickListener(v->{measureMode=!measureMode;wallMode=false;measureBtn.setBackground(rounded(measureMode?Color.rgb(255,170,65):BUTTON,measureMode?Color.rgb(255,205,135):keyStroke));wallBtn.setBackground(rounded(BUTTON,keyStroke));Toast.makeText(MainActivity.this,measureMode?"Measure: draw a line on a wall":"Measure OFF",Toast.LENGTH_SHORT).show();});
            for(TextView b:new TextView[]{undoBtn,redoBtn,wallBtn,measureBtn}){LayoutParams lp=new LayoutParams(0,dp(56),1);lp.setMargins(dp(2),dp(2),dp(2),dp(2));extra.addView(b,lp);}
            addView(extra,new LayoutParams(-1,dp(62)));

            LinearLayout controls=new LinearLayout(MainActivity.this);controls.setGravity(Gravity.CENTER_VERTICAL);controls.setPadding(dp(7),dp(5),dp(7),dp(5));
            controls.setBackground(rounded(Color.argb(105,255,255,255),keyStroke));
            LinearLayout lenGroup=new LinearLayout(MainActivity.this);lenGroup.setOrientation(VERTICAL);
            lengthLabel=label("Length ("+unit+")",12,true);
            lenGroup.addView(lengthLabel);
            lengthField=new EditText(MainActivity.this);lengthField.setSingleLine(true);lengthField.setText("3.50");lengthField.setTextSize(15);lengthField.setInputType( android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);lengthField.setTextColor(DARK);lengthField.setPadding(dp(10),0,dp(5),0);lengthField.setBackground(rounded(BUTTON,keyStroke));
            lenGroup.addView(lengthField,new LayoutParams(-1,dp(43)));
            controls.addView(lenGroup,new LayoutParams(0,dp(70),1));
            LinearLayout angleGroup=new LinearLayout(MainActivity.this);angleGroup.setOrientation(VERTICAL);angleGroup.setPadding(dp(5),0,dp(5),0);
            angleGroup.addView(label("Angle (°)",12,true));
            angleField=new EditText(MainActivity.this);angleField.setSingleLine(true);angleField.setText("0");angleField.setTextSize(15);angleField.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);angleField.setTextColor(DARK);angleField.setPadding(dp(10),0,dp(5),0);angleField.setBackground(rounded(BUTTON,keyStroke));
            angleGroup.addView(angleField,new LayoutParams(-1,dp(43)));
            controls.addView(angleGroup,new LayoutParams(0,dp(70),1));
            TextView draw=pill("✎  Draw",16);draw.setTextColor(Color.BLACK);draw.setBackground(rounded(Color.rgb(255,155,35),Color.rgb(255,205,125)));
            controls.addView(draw,new LayoutParams(dp(112),dp(58)));draw.setOnClickListener(v->drawMeasuredLine());
            addView(controls,new LayoutParams(-1,dp(82)));

            LinearLayout bottom=new LinearLayout(MainActivity.this);bottom.setGravity(Gravity.CENTER);bottom.setOrientation(HORIZONTAL);
            String[] names={"Layers","Grid","Snap","Units","2D/3D"};String[] icons={"▱","▦","⌖","⌁","◇"};
            for(int i=0;i<5;i++){
                final int index=i;TextView b=pill(icons[i]+"\n"+names[i],12);
                LayoutParams lp=new LayoutParams(0,dp(66),1);lp.setMargins(dp(3),dp(6),dp(3),dp(2));bottom.addView(b,lp);
                if(i==1)gridButton=b;if(i==2)snapButton=b;if(i==4)viewButton=b;
                b.setOnClickListener(v->{
                    if(index==0)showLayers();
                    else if(index==1){gridOn=!gridOn;canvas.invalidate();gridButton.setText((gridOn?"▦":"▧")+"\nGrid");}
                    else if(index==2){snapOn=!snapOn;snapButton.setText((snapOn?"⌖":"·")+"\nSnap");}
                    else if(index==3)chooseUnits();
                    else{is3D=!is3D;viewButton.setText((is3D?"⬡":"◇")+"\n"+(is3D?"3D":"2D"));canvas.invalidate();}
                });
            }
            LayoutParams bottomLp=new LayoutParams(-1,dp(66));bottomLp.setMargins(0,0,0,dp(8));addView(bottom,bottomLp);
        }
        void refreshToolButtons(LinearLayout row,String[] names){
            for(int i=0;i<row.getChildCount();i++){
                TextView b=(TextView)row.getChildAt(i);
                b.setBackground(rounded(i==selectedTool?Color.rgb(255,170,65):BUTTON,i==selectedTool?Color.rgb(255,205,135):keyStroke));
            }
        }
        void drawMeasuredLine(){
            try{
                double length=Double.parseDouble(lengthField.getText().toString());
                double angle=Math.toRadians(Double.parseDouble(angleField.getText().toString()));
                if(length<=0||length>100000)throw new Exception();
                double meters=unit.equals("cm")?length/100.0:(unit.equals("mm")?length/1000.0:(unit.equals("ft")?length*0.3048:length));
                if(canvas.selected!=null){canvas.resizeSelected((float)meters,(float)angle);Toast.makeText(MainActivity.this,"Shape updated",Toast.LENGTH_SHORT).show();}
                else canvas.addMeasuredLine((float)meters,(float)angle);
            }catch(Exception e){Toast.makeText(MainActivity.this,"Enter a valid length and angle",Toast.LENGTH_SHORT).show();}
        }
        void showSelectedSize(PlanCanvas.Shape sh){
            if(sh==null||lengthField==null)return;
            double meters=Math.hypot(sh.x2-sh.x1,sh.y2-sh.y1)/dp(35);
            double shown=unit.equals("cm")?meters*100:(unit.equals("mm")?meters*1000:(unit.equals("ft")?meters/0.3048:meters));
            lengthField.setText(String.format(java.util.Locale.US,"%.2f",shown));
            double ang=Math.toDegrees(Math.atan2(-(sh.y2-sh.y1),sh.x2-sh.x1));
            if(ang<0)ang+=360;angleField.setText(String.format(java.util.Locale.US,"%.0f",ang));
        }
        void showLayers(){
            String[] opts={"Layer 1  ✓","Add new layer","Clear current layer"};
            new AlertDialog.Builder(MainActivity.this).setTitle("Layers").setItems(opts,(d,w)->{
                if(w==1)Toast.makeText(MainActivity.this,"Layer added",Toast.LENGTH_SHORT).show();
                if(w==2)canvas.clearAll();
            }).setNegativeButton("Close",null).show();
        }
        void chooseUnits(){
            String[] opts={"Meters (m)","Centimeters (cm)","Millimeters (mm)","Feet (ft)"};
            new AlertDialog.Builder(MainActivity.this).setTitle("Units").setSingleChoiceItems(opts,0,(d,w)->{
                unit=new String[]{"m","cm","mm","ft"}[w];d.dismiss();
                if(lengthLabel!=null)lengthLabel.setText("Length ("+unit+")");
            }).setNegativeButton("Close",null).show();
        }
        class PlanCanvas extends View{
            class Shape{int type;float x1,y1,x2,y2;String text;boolean wall=false;boolean measure=false;}
            ArrayList<Shape> shapes=new ArrayList<>();Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
            ArrayList<ArrayList<Shape>> undoStack=new ArrayList<>(),redoStack=new ArrayList<>();
            float sx,sy;boolean drawing=false;
            float lastX,lastY;boolean hasLast=false;
            Shape selected=null;boolean moving=false;float moveDX,moveDY;boolean moved=false;
            float downX,downY;
            PlanCanvas(){super(MainActivity.this);setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{boardTop,boardBottom}));setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
            ArrayList<Shape> copyShapes(){ArrayList<Shape> c=new ArrayList<>();for(Shape s:shapes){Shape n=new Shape();n.type=s.type;n.x1=s.x1;n.y1=s.y1;n.x2=s.x2;n.y2=s.y2;n.text=s.text;n.wall=s.wall;n.measure=s.measure;c.add(n);}return c;}
            void pushUndo(){undoStack.add(copyShapes());if(undoStack.size()>50)undoStack.remove(0);redoStack.clear();}
            void undo(){if(undoStack.isEmpty())return;redoStack.add(copyShapes());shapes=undoStack.remove(undoStack.size()-1);selected=null;updateLast();invalidate();}
            void redo(){if(redoStack.isEmpty())return;undoStack.add(copyShapes());shapes=redoStack.remove(redoStack.size()-1);selected=null;updateLast();invalidate();}
            void updateLast(){if(shapes.isEmpty()){hasLast=false;return;}Shape s=shapes.get(shapes.size()-1);lastX=s.x2;lastY=s.y2;hasLast=true;}
            void clearAll(){pushUndo();shapes.clear();selected=null;hasLast=false;invalidate();}
            void addMeasuredLine(float meters,float radians){
                pushUndo();
                float px=dp(meters*35);
                float cx,cy;
                if(!hasLast){cx=getWidth()/2f;cy=getHeight()/2f;}
                else{cx=lastX;cy=lastY;}
                Shape sh=new Shape();sh.type=TOOL_LINE;sh.wall=wallMode;sh.measure=measureMode;sh.x1=cx;sh.y1=cy;sh.x2=cx+(float)Math.cos(radians)*px;sh.y2=cy-(float)Math.sin(radians)*px;shapes.add(sh);
                selected=sh;lastX=sh.x2;lastY=sh.y2;hasLast=true;invalidate();
            }
            void resizeSelected(float meters,float radians){
                if(selected==null)return;pushUndo();
                float px=dp(meters*35);
                selected.x2=selected.x1+(float)Math.cos(radians)*px;selected.y2=selected.y1-(float)Math.sin(radians)*px;
                if(selected.type==TOOL_RECT||selected.type==TOOL_CIRCLE||selected.type==TOOL_ARC){selected.x2=selected.x1+px;selected.y2=selected.y1+px;}
                lastX=selected.x2;lastY=selected.y2;hasLast=true;invalidate();
            }
            float snap(float v){float step=dp(24);return snapOn?Math.round(v/step)*step:v;}
            float[] snapToEndpoint(float x,float y){
                float best=dp(20);float bx=x,by=y;
                for(Shape s:shapes){
                    float[][] pts={{s.x1,s.y1},{s.x2,s.y2}};
                    for(float[] pt:pts){float d=(float)Math.hypot(x-pt[0],y-pt[1]);if(d<best){best=d;bx=pt[0];by=pt[1];}}
                }
                return new float[]{bx,by};
            }
            Shape hitShape(float x,float y){
                for(int i=shapes.size()-1;i>=0;i--){Shape s=shapes.get(i);
                    if(s.type==TOOL_LINE||s.measure){if(distToLine(x,y,s)<dp(16))return s;}
                    else if(s.type==TOOL_RECT){if(x>=Math.min(s.x1,s.x2)-dp(10)&&x<=Math.max(s.x1,s.x2)+dp(10)&&y>=Math.min(s.y1,s.y2)-dp(10)&&y<=Math.max(s.y1,s.y2)+dp(10))return s;}
                    else if(s.type==TOOL_CIRCLE||s.type==TOOL_ARC){float cx=(s.x1+s.x2)/2,cy=(s.y1+s.y2)/2;float r=(float)Math.hypot(s.x2-s.x1,s.y2-s.y1)/2;if(Math.abs(Math.hypot(x-cx,y-cy)-r)<dp(16))return s;}
                    else if(s.type==TOOL_TEXT){if(Math.abs(x-s.x1)<dp(40)&&Math.abs(y-s.y1)<dp(20))return s;}
                }
                return null;
            }
            float distToLine(float x,float y,Shape s){float dx=s.x2-s.x1,dy=s.y2-s.y1;float len2=dx*dx+dy*dy;if(len2==0)return (float)Math.hypot(x-s.x1,y-s.y1);float tt=((x-s.x1)*dx+(y-s.y1)*dy)/len2;tt=Math.max(0,Math.min(1,tt));return (float)Math.hypot(x-(s.x1+tt*dx),y-(s.y1+tt*dy));}
            String fmtLen(Shape s){double m=Math.hypot(s.x2-s.x1,s.y2-s.y1)/dp(35);double v=unit.equals("cm")?m*100:(unit.equals("mm")?m*1000:(unit.equals("ft")?m/0.3048:m));return String.format(java.util.Locale.US,"%.2f %s",v,unit);}
            @Override protected void onDraw(Canvas c){
                super.onDraw(c);c.drawColor(boardColor);
                if(gridOn){paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(0.6f));paint.setColor(themeId==4?Color.argb(55,190,210,235):Color.argb(90,185,170,150));float step=dp(24);for(float x=0;x<getWidth();x+=step)c.drawLine(x,0,x,getHeight(),paint);for(float y=0;y<getHeight();y+=step)c.drawLine(0,y,getWidth(),y,paint);}
                paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(2));paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);
                if(is3D){
                    paint.setColor(themeId==4?Color.argb(115,185,205,230):Color.argb(150,110,105,98));
                    c.save();c.translate(dp(9),-dp(9));for(Shape sh:shapes)drawShape(c,sh);c.restore();
                }
                for(Shape sh:shapes){
                    paint.setColor(sh.measure?Color.rgb(0,130,200):(sh==selected?Color.rgb(255,120,0):DARK));
                    paint.setStrokeWidth(sh==selected?dp(3):dp(2));
                    drawShape(c,sh);
                    // Always show length on lines / measure
                    if(sh.type==TOOL_LINE||sh.measure){
                        paint.setStyle(Paint.Style.FILL);paint.setTextSize(dp(13));paint.setColor(Color.rgb(90,60,0));
                        float mx=(sh.x1+sh.x2)/2,my=(sh.y1+sh.y2)/2;
                        c.drawText(fmtLen(sh),mx+dp(4),my-dp(6),paint);paint.setStyle(Paint.Style.STROKE);
                    }
                }
                // Selection handles
                if(selected!=null){
                    paint.setStyle(Paint.Style.FILL);paint.setColor(Color.rgb(255,120,0));
                    c.drawCircle(selected.x1,selected.y1,dp(6),paint);c.drawCircle(selected.x2,selected.y2,dp(6),paint);
                    paint.setStyle(Paint.Style.STROKE);paint.setColor(Color.WHITE);paint.setStrokeWidth(dp(1.5f));
                    c.drawCircle(selected.x1,selected.y1,dp(6),paint);c.drawCircle(selected.x2,selected.y2,dp(6),paint);
                    paint.setStyle(Paint.Style.STROKE);
                }
                paint.setStyle(Paint.Style.FILL);
            }
            void drawShape(Canvas c,Shape sh){
                float l=Math.min(sh.x1,sh.x2),r=Math.max(sh.x1,sh.x2),t2=Math.min(sh.y1,sh.y2),b=Math.max(sh.y1,sh.y2);
                if(sh.type==TOOL_LINE||sh.measure){
                    c.drawLine(sh.x1,sh.y1,sh.x2,sh.y2,paint);
                    if(sh.wall){
                        float dx=sh.x2-sh.x1,dy=sh.y2-sh.y1;float len=(float)Math.hypot(dx,dy);if(len>1){float nx=-dy/len*dp(7),ny=dx/len*dp(7);c.drawLine(sh.x1+nx,sh.y1+ny,sh.x2+nx,sh.y2+ny,paint);c.drawLine(sh.x1-nx,sh.y1-ny,sh.x2-nx,sh.y2-ny,paint);}
                    }
                }
                else if(sh.type==TOOL_RECT)c.drawRect(l,t2,r,b,paint);
                else if(sh.type==TOOL_CIRCLE)c.drawCircle((sh.x1+sh.x2)/2,(sh.y1+sh.y2)/2,Math.max(dp(2),(float)Math.hypot(sh.x2-sh.x1,sh.y2-sh.y1)/2),paint);
                else if(sh.type==TOOL_ARC)c.drawArc(new RectF(l,t2,r,b),190,160,false,paint);
                else if(sh.type==TOOL_TEXT){paint.setStyle(Paint.Style.FILL);paint.setTextSize(dp(16));c.drawText(sh.text==null?"Text":sh.text,sh.x1,sh.y1,paint);paint.setStyle(Paint.Style.STROKE);}
            }
            @Override public boolean onTouchEvent(android.view.MotionEvent e){
                float rawX=e.getX(),rawY=e.getY();
                float x=snap(rawX),y=snap(rawY);
                float[] ep=snapToEndpoint(x,y);x=ep[0];y=ep[1];
                if(e.getAction()==MotionEvent.ACTION_DOWN){
                    downX=x;downY=y;sx=x;sy=y;drawing=true;moved=false;
                    Shape hit=hitShape(x,y);
                    if(hit!=null){pushUndo();selected=hit;moving=true;moveDX=x;moveDY=y;showSelectedSize(selected);invalidate();return true;}
                    moving=false;return true;
                }
                if(e.getAction()==MotionEvent.ACTION_MOVE&&drawing){
                    if(moving&&selected!=null){float dx=x-moveDX,dy=y-moveDY;selected.x1+=dx;selected.y1+=dy;selected.x2+=dx;selected.y2+=dy;moveDX=x;moveDY=y;moved=true;invalidate();return true;}
                    return true;
                }
                if(e.getAction()==MotionEvent.ACTION_UP&&drawing){
                    if(moving&&selected!=null){
                        if(moved){showSelectedSize(selected);}
                        moving=false;drawing=false;invalidate();return true;
                    }
                    // Tap = select / set start point
                    if(Math.hypot(x-sx,y-sy)<dp(10)){
                        Shape hit=hitShape(x,y);
                        if(hit!=null){selected=hit;showSelectedSize(selected);}
                        else{selected=null;lastX=x;lastY=y;hasLast=true;}
                        drawing=false;invalidate();return true;
                    }
                    pushUndo();
                    Shape sh=new Shape();sh.type=selectedTool;sh.wall=(selectedTool==TOOL_LINE&&wallMode);sh.measure=measureMode;sh.x1=sx;sh.y1=sy;sh.x2=x;sh.y2=y;
                    if(selectedTool==TOOL_TEXT){EditText input=new EditText(MainActivity.this);input.setSingleLine(true);input.setHint("Text");new AlertDialog.Builder(MainActivity.this).setTitle("Add text").setView(input).setPositiveButton("Add",(d,w)->{sh.text=input.getText().toString();shapes.add(sh);selected=sh;invalidate();}).setNegativeButton("Cancel",null).show();}
                    else{shapes.add(sh);selected=sh;showSelectedSize(sh);lastX=sh.x2;lastY=sh.y2;hasLast=true;}
                    drawing=false;invalidate();return true;
                }
                if(e.getAction()==MotionEvent.ACTION_CANCEL){drawing=false;moving=false;return true;}return true;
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
        SwitchBar(){super(MainActivity.this);setLayerType(LAYER_TYPE_SOFTWARE,null);}
        void animateTo(boolean next){animateToIndex(next?1:0);}
        void animateToIndex(int index){
            if(anim!=null)anim.cancel();
            anim=ValueAnimator.ofFloat(pos,index);
            anim.setDuration(220);
            anim.addUpdateListener(a->{pos=(float)a.getAnimatedValue();invalidate();});
            anim.start();
        }
        protected void onDraw(Canvas c){
            float w=getWidth(),h=getHeight(),third=w/4f;
            p.setShader(null);p.clearShadowLayer();p.setStyle(Paint.Style.FILL);
            p.setColor(themeId==7?Color.argb(215,255,255,255):themeId==6?Color.rgb(238,238,242):themeId==5?Color.rgb(255,252,249):themeId==4?Color.argb(210,18,23,32):
                (themeId==1?Color.argb(205,115,143,170):
                (themeId==2?Color.rgb(190,229,237):
                (themeId==3?Color.rgb(204,227,188):
                (darkMode?Color.rgb(8,8,10):Color.rgb(239,230,215))))));
            c.drawRoundRect(new RectF(0,0,w,h),h/2,h/2,p);
            if(themeId==4){
                p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1));
                p.setColor(Color.argb(150,210,225,245));
                c.drawRoundRect(new RectF(dp(1),dp(1),w-dp(1),h-dp(1)),h/2,h/2,p);
                p.setStyle(Paint.Style.FILL);
            }
            if(touching){
                c.save();Path clip=new Path();clip.addRoundRect(new RectF(0,0,w,h),h/2,h/2,Path.Direction.CW);c.clipPath(clip);
                glowPaint.reset();glowPaint.setAntiAlias(true);
                glowPaint.setShader(new RadialGradient(touchX,touchY,dp(88),new int[]{Color.argb(68,110,190,255),Color.argb(30,120,180,235),Color.argb(0,120,180,235)},new float[]{0f,.5f,1f},Shader.TileMode.CLAMP));
                c.drawCircle(touchX,touchY,dp(88),glowPaint);glowPaint.setShader(null);c.restore();
            }
            float left=pos*third+dp(3);
            if(themeId==4){
                p.setShader(new LinearGradient(left,dp(4),left+third-dp(6),h-dp(4),
                    Color.argb(105,235,245,255),Color.argb(35,125,145,170),Shader.TileMode.CLAMP));
                c.drawRoundRect(new RectF(left,dp(4),left+third-dp(6),h-dp(4)),h/2,h/2,p);
                p.setShader(null);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1));
                p.setColor(Color.argb(170,225,235,250));
                c.drawRoundRect(new RectF(left,dp(4),left+third-dp(6),h-dp(4)),h/2,h/2,p);
                p.setStyle(Paint.Style.FILL);
            }else{
                p.setShader(new LinearGradient(left,0,left+third-dp(6),0,
                    ORANGE,LIGHT,Shader.TileMode.CLAMP));
                c.drawRoundRect(new RectF(left,dp(4),left+third-dp(6),h-dp(4)),h/2,h/2,p);
                p.setShader(null);
            }
            String[] labels={"Calculator","AI","Draw & Plan","Theme"};
            String[] icons={"▦","✦","⌁","◈"};
            for(int i=0;i<4;i++){
                boolean active=Math.abs(pos-i)<.48f;
                int color=active?Color.WHITE:(themeId==4?Color.rgb(155,169,188):(darkMode?Color.rgb(145,153,166):Color.rgb(125,120,112)));
                p.setShader(null);p.clearShadowLayer();p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);p.setColor(color);
                p.setTextSize(dp(18));c.drawText(icons[i],third*(i+.5f),h*.40f,p);
                p.setTextSize(dp(11));c.drawText(labels[i],third*(i+.5f),h*.79f,p);
            }
        }
        public boolean onTouchEvent(MotionEvent e){
            int action=e.getActionMasked();float x=e.getX(),y=e.getY();
            if(action==MotionEvent.ACTION_DOWN){downSegment=Math.min(3,(int)(x/(getWidth()/4f)));touching=true;touchX=x;touchY=y;invalidate();return true;}
            if(action==MotionEvent.ACTION_MOVE){if(touching){touchX=x;touchY=y;invalidate();}return true;}
            if(action==MotionEvent.ACTION_UP){
                if(touching&&downSegment>=0){
                    if(downSegment==0){switchPage(false);}
                    else if(downSegment==1){switchPage(true);}
                    else if(downSegment==2){openDrawPlan();}
                    else{animateToIndex(3);showThemePicker();}
                }
                touching=false;downSegment=-1;invalidate();return true;
            }
            if(action==MotionEvent.ACTION_CANCEL){touching=false;downSegment=-1;invalidate();return true;}
            return true;
        }
    }

    class TutorialOverlay extends FrameLayout{
        String[] titles={"با دست بنویس ✎","اگه اشتباه خوند، اصلاحش کن",
            "از مسئله عکس بگیر","نمودار بکش","حل قدم‌به‌قدم","دفترچه و PDF"};
        String[] texts={
            "توی کادر بزرگ با انگشت عبارت رو بنویس و آخرش علامت مساوی بذار. جواب همون‌جا کنار دست‌خطت میاد.",
            "گزینه‌های دیگه‌ی تشخیص زیر کادر میان. اگه اشتباه خونده بود، روی گزینه‌ی درست بزن تا جواب عوض بشه.",
            "دکمه‌ی Scan photo رو بزن، از مسئله‌ی چاپی عکس بگیر یا از گالری انتخاب کن. بدون اینترنت می‌خوندش و حلش می‌کنه.",
            "دکمه‌ی Graph نمودار تابع رو می‌کشه. کافیه یه تابع بنویسی یا از مثال آماده استفاده کنی.",
            "دکمه‌ی Steps حل رو مرحله‌به‌مرحله نشون می‌ده، برای معادله هم کار می‌کنه.",
            "هر حلی که انجام بدی توی Notebook ذخیره می‌شه و با دکمه‌ی PDF می‌تونی فایلش رو بگیری."};
        String[] examples={"مثال:  12 × 4 =","مثال:  12 × 4  یا  12 + 4 ؟",
            "مثال: عکسِ  25 + 17 =","مثال:  y = x²",
            "مثال:  3x + 5 = 20","مثال:  12 × 4 = 48  ←  PDF"};
        int step=0;
        LinearLayout card,dotsRow;
        TextView titleView,textView,exampleView,nextBtn,skipBtn;
        TutorialArt art;
        TutorialOverlay(){
            super(MainActivity.this);
            setBackgroundColor(Color.argb(150,10,12,20));
            setClickable(true);
            card=new LinearLayout(MainActivity.this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(20),dp(16),dp(20),dp(16));
            GradientDrawable bg=new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{boardTop,boardBottom});
            bg.setCornerRadius(dp(30));bg.setStroke(dp(1),keyStroke);
            card.setBackground(bg);card.setElevation(dp(12));
            art=new TutorialArt();
            card.addView(art,new LayoutParams(-1,dp(150)));
            titleView=tutLabel("",20,true,DARK);
            card.addView(titleView,new LayoutParams(-1,dp(44)));
            textView=tutLabel("",15,false,DARK);
            textView.setLineSpacing(dp(4),1f);
            card.addView(textView,new LayoutParams(-1,dp(74)));
            exampleView=tutLabel("",15,true,DEEP);
            GradientDrawable exBg=new GradientDrawable();
            exBg.setColor(boardColor);exBg.setCornerRadius(dp(18));
            exBg.setStroke(dp(1),keyStroke);
            exampleView.setBackground(exBg);
            LayoutParams exLp=new LayoutParams(-1,dp(46));
            exLp.setMargins(dp(10),dp(4),dp(10),dp(10));
            card.addView(exampleView,exLp);
            dotsRow=new LinearLayout(MainActivity.this);
            dotsRow.setGravity(Gravity.CENTER);
            card.addView(dotsRow,new LayoutParams(-1,dp(24)));
            LinearLayout buttons=new LinearLayout(MainActivity.this);
            buttons.setGravity(Gravity.CENTER_VERTICAL);
            skipBtn=tutLabel("Skip",15,true,
                Color.argb(180,Color.red(DARK),Color.green(DARK),Color.blue(DARK)));
            popPress(skipBtn);
            skipBtn.setOnClickListener(v->finishTutorial());
            buttons.addView(skipBtn,new LayoutParams(dp(90),dp(52)));
            buttons.addView(new View(MainActivity.this),new LayoutParams(0,dp(52),1));
            nextBtn=tutLabel("بعدی  ›",16,true,Color.WHITE);
            GradientDrawable nextBg=new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,new int[]{ORANGE,LIGHT});
            nextBg.setCornerRadius(dp(26));
            nextBtn.setBackground(nextBg);nextBtn.setElevation(dp(5));
            popPress(nextBtn);
            nextBtn.setOnClickListener(v->{
                if(step>=titles.length-1)finishTutorial();
                else{step++;renderStep(true);}
            });
            buttons.addView(nextBtn,new LayoutParams(dp(140),dp(52)));
            card.addView(buttons,new LayoutParams(-1,dp(58)));
            FrameLayout.LayoutParams cardLp=new FrameLayout.LayoutParams(-1,-2);
            cardLp.gravity=Gravity.BOTTOM;
            cardLp.setMargins(dp(14),0,dp(14),dp(18));
            addView(card,cardLp);
        }
        TextView tutLabel(String s,int size,boolean bold,int color){
            TextView v=new TextView(MainActivity.this);
            v.setText(s);v.setTextSize(size);v.setTextColor(color);
            v.setGravity(Gravity.CENTER);
            if(bold)v.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
            return v;
        }
        void showTutorial(){
            step=0;setVisibility(View.VISIBLE);setAlpha(0f);
            animate().alpha(1f).setDuration(240).start();
            card.setTranslationY(dp(90));
            card.animate().translationY(0f).setDuration(460)
                .setInterpolator(new DecelerateInterpolator(1.7f)).start();
            renderStep(false);art.restartAnim();
        }
        void finishTutorial(){
            getSharedPreferences("calculator_settings",MODE_PRIVATE)
                .edit().putBoolean("ai_tutorial_seen",true).apply();
            art.stopAnim();
            card.animate().translationY(dp(90)).setDuration(260)
                .setInterpolator(new AccelerateInterpolator()).start();
            animate().alpha(0f).setDuration(280)
                .withEndAction(()->setVisibility(View.GONE)).start();
        }
        void renderStep(boolean animateContent){
            titleView.setText(titles[step]);
            textView.setText(texts[step]);
            exampleView.setText(examples[step]);
            nextBtn.setText(step>=titles.length-1?"شروع کنیم  ✓":"بعدی  ›");
            skipBtn.setVisibility(step>=titles.length-1?View.INVISIBLE:View.VISIBLE);
            dotsRow.removeAllViews();
            for(int i=0;i<titles.length;i++){
                View dot=new View(MainActivity.this);
                GradientDrawable dg=new GradientDrawable();
                dg.setColor(i==step?ORANGE:keyStroke);
                dg.setCornerRadius(dp(4));dot.setBackground(dg);
                LayoutParams dlp=new LayoutParams(dp(i==step?22:8),dp(8));
                dlp.setMargins(dp(3),0,dp(3),0);
                dotsRow.addView(dot,dlp);
            }
            art.step=step;art.restartAnim();
            if(animateContent){
                View[] views={art,titleView,textView,exampleView};
                for(int i=0;i<views.length;i++){
                    views[i].setAlpha(0f);views[i].setTranslationX(dp(34));
                    views[i].animate().alpha(1f).translationX(0f)
                        .setStartDelay(i*60L).setDuration(340)
                        .setInterpolator(new DecelerateInterpolator(1.6f)).start();
                }
            }
        }
        class TutorialArt extends View{
            int step=0;float progress=0f;ValueAnimator anim;
            Paint ap=new Paint(Paint.ANTI_ALIAS_FLAG);
            TutorialArt(){super(MainActivity.this);}
            void stopAnim(){if(anim!=null)anim.cancel();}
            void restartAnim(){
                if(anim!=null)anim.cancel();
                anim=ValueAnimator.ofFloat(0f,1f);
                anim.setDuration(1600);
                anim.setRepeatCount(ValueAnimator.INFINITE);
                anim.setRepeatMode(ValueAnimator.REVERSE);
                anim.setInterpolator(new DecelerateInterpolator(1.2f));
                anim.addUpdateListener(a->{
                    progress=(float)a.getAnimatedValue();invalidate();});
                anim.start();
            }
            protected void onDraw(Canvas c){
                float w=getWidth(),h=getHeight(),cx=w/2f,cy=h/2f;
                ap.setShader(null);ap.setStyle(Paint.Style.FILL);
                ap.setColor(Color.argb(70,Color.red(ORANGE),
                    Color.green(ORANGE),Color.blue(ORANGE)));
                c.drawCircle(cx,cy,dp(52)+dp(8)*progress,ap);
                ap.setStrokeCap(Paint.Cap.ROUND);
                ap.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
                if(step==0){
                    ap.setStyle(Paint.Style.STROKE);ap.setStrokeWidth(dp(4));
                    ap.setColor(DARK);
                    Path path=new Path();int total=(int)(60*progress);
                    for(int i=0;i<=total;i++){
                        float x=cx-dp(70)+dp(140)*i/60f;
                        float y=cy+(float)Math.sin(i/60f*Math.PI*3)*dp(16);
                        if(i==0)path.moveTo(x,y);else path.lineTo(x,y);
                    }
                    c.drawPath(path,ap);
                    ap.setStyle(Paint.Style.FILL);ap.setColor(ORANGE);
                    c.drawCircle(cx-dp(70)+dp(140)*progress,
                        cy+(float)Math.sin(progress*Math.PI*3)*dp(16),dp(6),ap);
                    ap.setTextAlign(Paint.Align.CENTER);ap.setTextSize(dp(20));
                    ap.setAlpha((int)(255*Math.max(0,progress-.55f)/.45f));
                    c.drawText("= 48",cx,cy+dp(52),ap);ap.setAlpha(255);
                }else if(step==1){
                    drawChip(c,cx-dp(58),cy,"12 × 4",true);
                    drawChip(c,cx+dp(58),cy,"12 + 4 ?",false);
                }else if(step==2){
                    ap.setStyle(Paint.Style.STROKE);ap.setStrokeWidth(dp(3));
                    ap.setColor(DARK);
                    float bw=dp(56),bh=dp(42);
                    float[][] corners={{cx-bw,cy-bh},{cx+bw,cy-bh},
                        {cx-bw,cy+bh},{cx+bw,cy+bh}};
                    for(int i=0;i<4;i++){
                        float sx=i%2==0?1:-1,sy=i<2?1:-1;
                        c.drawLine(corners[i][0],corners[i][1],
                            corners[i][0]+sx*dp(20),corners[i][1],ap);
                        c.drawLine(corners[i][0],corners[i][1],
                            corners[i][0],corners[i][1]+sy*dp(20),ap);
                    }
                    ap.setStyle(Paint.Style.FILL);ap.setColor(DARK);
                    ap.setTextAlign(Paint.Align.CENTER);ap.setTextSize(dp(19));
                    c.drawText("25 + 17",cx,cy+dp(7),ap);
                    ap.setColor(ORANGE);
                    float scanY=cy-bh+2*bh*progress;
                    c.drawRoundRect(new RectF(cx-bw,scanY-dp(2),cx+bw,scanY+dp(2)),
                        dp(2),dp(2),ap);
                }else if(step==3){
                    ap.setStyle(Paint.Style.STROKE);ap.setStrokeWidth(dp(2));
                    ap.setColor(Color.argb(140,Color.red(DARK),
                        Color.green(DARK),Color.blue(DARK)));
                    c.drawLine(cx-dp(80),cy+dp(44),cx+dp(80),cy+dp(44),ap);
                    c.drawLine(cx,cy-dp(52),cx,cy+dp(44),ap);
                    ap.setStrokeWidth(dp(4));ap.setColor(ORANGE);
                    Path path=new Path();int total=(int)(80*progress);
                    for(int i=0;i<=total;i++){
                        float xv=-1f+2f*i/80f;
                        float x=cx+xv*dp(72);
                        float y=cy+dp(44)-xv*xv*dp(88);
                        if(i==0)path.moveTo(x,y);else path.lineTo(x,y);
                    }
                    c.drawPath(path,ap);
                }else if(step==4){
                    String[] rows={"3x + 5 = 20","3x = 15","x = 5"};
                    for(int i=0;i<3;i++){
                        float a=Math.max(0,Math.min(1,progress*3-i));
                        ap.setAlpha((int)(255*a));
                        ap.setStyle(Paint.Style.FILL);ap.setColor(ORANGE);
                        c.drawCircle(cx-dp(72),cy-dp(36)+i*dp(36),dp(12),ap);
                        ap.setColor(Color.WHITE);ap.setTextAlign(Paint.Align.CENTER);
                        ap.setTextSize(dp(13));
                        c.drawText(String.valueOf(i+1),cx-dp(72),
                            cy-dp(36)+i*dp(36)+dp(5),ap);
                        ap.setColor(DARK);ap.setTextAlign(Paint.Align.LEFT);
                        ap.setTextSize(dp(18));
                        c.drawText(rows[i],cx-dp(48),cy-dp(30)+i*dp(36),ap);
                    }
                    ap.setAlpha(255);
                }else{
                    ap.setStyle(Paint.Style.FILL);
                    ap.setColor(themeId==4?Color.argb(200,45,55,70):Color.WHITE);
                    float lift=dp(6)*progress;
                    c.drawRoundRect(new RectF(cx-dp(46),cy-dp(52)-lift,
                        cx+dp(46),cy+dp(52)-lift),dp(10),dp(10),ap);
                    ap.setColor(ORANGE);ap.setTextAlign(Paint.Align.CENTER);
                    ap.setTextSize(dp(17));
                    c.drawText("PDF ↓",cx,cy-dp(24)-lift,ap);
                    ap.setColor(DARK);ap.setTextSize(dp(14));
                    c.drawText("12 × 4 = 48",cx,cy+dp(6)-lift,ap);
                    c.drawText("3x = 15",cx,cy+dp(30)-lift,ap);
                }
            }
            void drawChip(Canvas c,float cx,float cy,String text,boolean selected){
                ap.setStyle(Paint.Style.FILL);
                if(selected){
                    ap.setShader(new LinearGradient(cx-dp(52),cy,cx+dp(52),cy,
                        ORANGE,LIGHT,Shader.TileMode.CLAMP));
                }else{ap.setShader(null);ap.setColor(Color.WHITE);}
                c.drawRoundRect(new RectF(cx-dp(52),cy-dp(24),cx+dp(52),cy+dp(24)),
                    dp(24),dp(24),ap);
                ap.setShader(null);
                ap.setColor(selected?Color.WHITE:DARK);
                ap.setTextAlign(Paint.Align.CENTER);ap.setTextSize(dp(16));
                c.drawText(text,cx,cy+dp(6),ap);
            }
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
            double v=power();
            while(pos<s.length()){
                char c=s.charAt(pos);
                if(c!='*'&&c!='/')
                    break;
                pos++;
                double b=power();
                if(c=='/'&&b==0)
                    throw new ArithmeticException();
                v=c=='*'?v*b:v/b;
            }
            return v;
        }
        double power(){
            double v=factor();
            if(pos<s.length()&&s.charAt(pos)=='^'){
                pos++;
                v=Math.pow(v,power());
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
            if(s.startsWith("sin(",pos)||s.startsWith("cos(",pos)
                ||s.startsWith("tan(",pos)||s.startsWith("sqrt(",pos)
                ||s.startsWith("ln(",pos)||s.startsWith("log(",pos)){
                int open=s.indexOf('(',pos);
                String fn=s.substring(pos,open);
                pos=open+1;
                double v=expression();
                if(pos>=s.length()||s.charAt(pos)!=')')
                    throw new RuntimeException();
                pos++;
                if(fn.equals("sin"))return Math.sin(v);
                if(fn.equals("cos"))return Math.cos(v);
                if(fn.equals("tan"))return Math.tan(v);
                if(fn.equals("sqrt"))return Math.sqrt(v);
                if(fn.equals("ln"))return Math.log(v);
                return Math.log10(v);
            }
            if(s.startsWith("pi",pos)){pos+=2;return Math.PI;}
            if(pos<s.length()&&s.charAt(pos)=='e'
                &&(pos+1>=s.length()||!Character.isLetter(s.charAt(pos+1)))){
                pos++;return Math.E;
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
        ArrayList<String> savedTimes=new ArrayList<>();
        boolean circleErase=false;float eraseX=-1,eraseY=-1;
        float tapX=0,tapY=0;long tapTime=0;
        int editIndex=-1;boolean paperExpanded=false;
        ScrollView paperScroll;LinearLayout actionsRowRef;TextView expandBtn;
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
        // --- AI offline features ---
        ArrayList<String> candidates=new ArrayList<>();
        String currentRaw="";
        String currentAnswer="";
        LinearLayout chipsRow;
        HorizontalScrollView chipsScroll;
        LinearLayout panelCard;
        LinearLayout panelContent;
        TextView panelTitle;
        LinearLayout graphCard;
        FrameLayout graphContent;
        TextView graphTitle;
        TextView pdfButton;
        TextView[] actionButtons=new TextView[4];
        int activePanel=1; // 1 steps, 2 notebook (graph is separate, always at bottom)
        GraphView graphView;
        LinearLayout keyboardCard;
        TextView typedView;
        String typedText="";
        boolean keyboardOpen=false;
        Uri scanUri=null;
        static final int REQ_SCAN_CAMERA=7101;
        static final int REQ_SCAN_GALLERY=7102;
        int cardColor(){
            return themeId==4?Color.argb(215,18,23,32):
                (darkMode?Color.rgb(34,39,49):BUTTON);
        }
        int softColor(){
            return themeId==4?Color.argb(120,190,205,225):
                (darkMode?Color.rgb(52,60,76):boardColor);
        }
        GradientDrawable cardBg(int color,float radius){
            GradientDrawable g=new GradientDrawable();
            g.setColor(color);g.setCornerRadius(dp(radius));
            g.setStroke(dp(1),keyStroke);return g;
        }
        GradientDrawable accentBg(float radius){
            GradientDrawable g=new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{ORANGE,LIGHT});
            g.setCornerRadius(dp(radius));return g;
        }
        TextView aiLabel(String s,int size,boolean bold,int color){
            TextView v=new TextView(MainActivity.this);
            v.setText(s);v.setTextSize(size);v.setTextColor(color);
            v.setGravity(Gravity.CENTER);
            if(bold)v.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
            return v;
        }
        InkPage(){
            super(MainActivity.this);
            setOrientation(VERTICAL);
            GradientDrawable pageBg=new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{boardTop,BG,boardBottom});
            setBackground(pageBg);
            initializeRecognition();
            setPadding(dp(14),dp(6),dp(14),dp(4));
            LinearLayout header=new LinearLayout(MainActivity.this);
            header.setGravity(Gravity.CENTER_VERTICAL);
            TextView backBtn=aiLabel("‹",30,false,DARK);
            popPress(backBtn);
            backBtn.setOnClickListener(v->switchPage(false));
            header.addView(backBtn,new LayoutParams(dp(46),dp(46)));
            TextView title=aiLabel("AI",21,false,DARK);
            header.addView(title,new LayoutParams(0,dp(46),1));
            TextView learnBtn=aiLabel("🎓 آموزش",13,true,DEEP);
            learnBtn.setBackground(cardBg(cardColor(),20));
            learnBtn.setPadding(dp(12),0,dp(12),0);
            popPress(learnBtn);
            learnBtn.setOnClickListener(v->{
                if(tutorial!=null)tutorial.showTutorial();
            });
            LayoutParams learnLp=new LayoutParams(-2,dp(40));
            learnLp.setMargins(0,0,dp(8),0);
            header.addView(learnBtn,learnLp);
            TextView avatar=aiLabel("M",19,true,Color.WHITE);
            avatar.setBackground(accentBg(24));
            avatar.setElevation(dp(5));
            popPress(avatar);
            header.addView(avatar,new LayoutParams(dp(46),dp(46)));
            addView(header,new LayoutParams(-1,dp(52)));
            LinearLayout badgeRow=new LinearLayout(MainActivity.this);
            badgeRow.setGravity(Gravity.CENTER);
            LinearLayout badge=new LinearLayout(MainActivity.this);
            badge.setGravity(Gravity.CENTER_VERTICAL);
            badge.setBackground(cardBg(cardColor(),16));
            badge.setElevation(dp(3));
            badge.setPadding(dp(14),0,dp(16),0);
            TextView dot=aiLabel("●",11,true,Color.rgb(35,190,110));
            badge.addView(dot,new LayoutParams(-2,dp(30)));
            TextView offText=aiLabel("  Offline",13,false,
                Color.argb(200,Color.red(DARK),Color.green(DARK),Color.blue(DARK)));
            badge.addView(offText,new LayoutParams(-2,dp(30)));
            badgeRow.addView(badge,new LayoutParams(-2,dp(32)));
            addView(badgeRow,new LayoutParams(-1,dp(36)));
            badge.setAlpha(0f);badge.setTranslationY(dp(8));
            badge.animate().alpha(1f).translationY(0f).setStartDelay(120)
                .setDuration(360).setInterpolator(new DecelerateInterpolator(1.6f)).start();
            LinearLayout content=new LinearLayout(MainActivity.this);
            content.setOrientation(VERTICAL);
            content.setPadding(0,dp(4),0,dp(6));
            addView(content,new LayoutParams(-1,0,1));
            paper=new View(MainActivity.this){
                protected void onDraw(Canvas c){
                    p.setStyle(Paint.Style.STROKE);
                    p.setStrokeWidth(dp(1));
                    p.setColor(Color.argb(themeId==4?90:75,
                        Color.red(DEEP),Color.green(DEEP),Color.blue(DEEP)));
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
                    if(circleErase&&eraseX>=0){
                        p.setXfermode(null);p.setStyle(Paint.Style.STROKE);
                        p.setStrokeWidth(dp(2));p.setColor(ORANGE);
                        c.drawCircle(eraseX,eraseY,dp(24),p);
                        p.setStyle(Paint.Style.FILL);
                        p.setColor(Color.argb(40,Color.red(ORANGE),Color.green(ORANGE),Color.blue(ORANGE)));
                        c.drawCircle(eraseX,eraseY,dp(24),p);
                    }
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
                    String result=liveAnswer.startsWith("x =")?liveAnswer:"= "+liveAnswer;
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
                    String answer=animationAnswer.startsWith("x =")?"   "+animationAnswer:" = "+animationAnswer;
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
                        String answer=savedAnswers.get(i).startsWith("x =")?savedAnswers.get(i):"= "+savedAnswers.get(i);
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
                    if(getParent()!=null)
                        getParent().requestDisallowInterceptTouchEvent(true);
                    int a=e.getActionMasked();
                    if(circleErase){
                        eraseX=e.getX();eraseY=e.getY();
                        if(a==MotionEvent.ACTION_DOWN||a==MotionEvent.ACTION_MOVE)
                            eraseAt(eraseX,eraseY);
                        if(a==MotionEvent.ACTION_UP)eraseX=-1;
                        invalidate();return true;
                    }
                    if(a==MotionEvent.ACTION_DOWN){
                        tapX=e.getX();tapY=e.getY();tapTime=e.getEventTime();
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
                        if(e.getEventTime()-tapTime<260
                                &&Math.abs(e.getX()-tapX)<dp(10)
                                &&Math.abs(e.getY()-tapY)<dp(10)){
                            int row=(int)(tapY/dp(35));
                            if(row>=0&&row<savedExpressions.size()){
                                current=null;currentInk=null;
                                startEdit(row);invalidate();return true;
                            }
                        }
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
            FrameLayout paperCard=new FrameLayout(MainActivity.this);
            GradientDrawable paperBg=new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{cardColor(),cardColor()});
            paperBg.setCornerRadius(dp(32));
            paperBg.setStroke(dp(1),keyStroke);
            paperCard.setBackground(paperBg);
            paperCard.setElevation(dp(6));
            paperScroll=new ScrollView(MainActivity.this);
            paperScroll.setVerticalScrollBarEnabled(true);
            paperScroll.addView(paper,new ScrollView.LayoutParams(-1,-2));
            paperCard.addView(paperScroll,new FrameLayout.LayoutParams(-1,-1));
            expandBtn=aiLabel("⛶",18,true,DEEP);
            expandBtn.setBackground(cardBg(softColor(),16));
            popPress(expandBtn);
            expandBtn.setOnClickListener(v->togglePaperExpand());
            FrameLayout.LayoutParams hintLp=new FrameLayout.LayoutParams(dp(42),dp(42));
            hintLp.gravity=Gravity.LEFT|Gravity.BOTTOM;
            hintLp.setMargins(dp(10),0,0,dp(8));
            paperCard.addView(expandBtn,hintLp);
            typedView=aiLabel("",23,true,DARK);
            typedView.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
            typedView.setGravity(Gravity.LEFT|Gravity.TOP);
            typedView.setPadding(dp(18),dp(10),dp(18),0);
            typedView.setVisibility(View.GONE);
            paperCard.addView(typedView,new FrameLayout.LayoutParams(-1,-2));
            LayoutParams paperLp=new LayoutParams(-1,0,1.15f);
            paperLp.setMargins(dp(2),dp(6),dp(2),dp(6));
            content.addView(paperCard,paperLp);
            paperCard.setAlpha(0f);paperCard.setTranslationY(dp(18));
            paperCard.animate().alpha(1f).translationY(0f).setDuration(420)
                .setInterpolator(new DecelerateInterpolator(1.7f)).start();
            // recognition alternatives (correction chips)
            chipsScroll=new HorizontalScrollView(MainActivity.this);
            chipsScroll.setHorizontalScrollBarEnabled(false);
            chipsRow=new LinearLayout(MainActivity.this);
            chipsRow.setGravity(Gravity.CENTER_VERTICAL);
            chipsScroll.addView(chipsRow,new HorizontalScrollView.LayoutParams(-2,-1));
            chipsScroll.setVisibility(View.GONE);
            content.addView(chipsScroll,new LayoutParams(-1,dp(46)));
            // action row: Scan / Keyboard / Steps / Notebook
            LinearLayout actionsRow=new LinearLayout(MainActivity.this);
            actionsRowRef=actionsRow;
            String[] actionNames={"▣\nScan photo","⌨\nKeyboard","▤\nSaved","▤\nNotebook"};
            for(int i=0;i<4;i++){
                final int idx=i;
                TextView b=aiLabel(actionNames[i],13,true,DARK);
                b.setBackground(cardBg(cardColor(),24));
                b.setElevation(dp(3));
                popPress(b);
                b.setOnClickListener(v->onAction(idx));
                LayoutParams alp=new LayoutParams(0,dp(58),1);
                alp.setMargins(dp(3),dp(3),dp(3),dp(3));
                actionsRow.addView(b,alp);
                actionButtons[i]=b;
                b.setAlpha(0f);b.setTranslationY(dp(16));
                b.animate().alpha(1f).translationY(0f)
                    .setStartDelay(90+i*70L).setDuration(380)
                    .setInterpolator(new DecelerateInterpolator(1.7f)).start();
            }
            content.addView(actionsRow,new LayoutParams(-1,dp(62)));
            // expandable panel: steps / graph / notebook
            panelCard=new LinearLayout(MainActivity.this);
            panelCard.setOrientation(VERTICAL);
            panelCard.setBackground(cardBg(cardColor(),30));
            panelCard.setElevation(dp(4));
            panelCard.setPadding(dp(14),dp(8),dp(14),dp(10));
            LinearLayout panelHead=new LinearLayout(MainActivity.this);
            panelHead.setGravity(Gravity.CENTER_VERTICAL);
            panelTitle=aiLabel("",16,true,DARK);
            panelTitle.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
            panelHead.addView(panelTitle,new LayoutParams(0,dp(40),1));
            pdfButton=aiLabel("PDF ↓",13,true,DEEP);
            pdfButton.setBackground(cardBg(softColor(),18));
            pdfButton.setPadding(dp(12),0,dp(12),0);
            popPress(pdfButton);
            pdfButton.setOnClickListener(v->exportPdf());
            panelHead.addView(pdfButton,new LayoutParams(-2,dp(36)));
            panelCard.addView(panelHead,new LayoutParams(-1,dp(42)));
            ScrollView panelScroll=new ScrollView(MainActivity.this);
            panelContent=new LinearLayout(MainActivity.this);
            panelContent.setOrientation(VERTICAL);
            panelScroll.addView(panelContent,new ScrollView.LayoutParams(-1,-2));
            panelCard.addView(panelScroll,new LayoutParams(-1,0,1));
            LayoutParams panelLp=new LayoutParams(-1,0,0.85f);
            panelLp.setMargins(dp(2),dp(4),dp(2),dp(4));
            content.addView(panelCard,panelLp);
            keyboardCard=buildKeyboard();
            keyboardCard.setVisibility(View.GONE);
            LayoutParams kbLp=new LayoutParams(-1,dp(282));
            kbLp.setMargins(dp(2),dp(4),dp(2),dp(4));
            content.addView(keyboardCard,kbLp);
            // graph: separate card, always fixed at the bottom
            graphCard=new LinearLayout(MainActivity.this);
            graphCard.setOrientation(VERTICAL);
            graphCard.setBackground(cardBg(cardColor(),30));
            graphCard.setElevation(dp(4));
            graphCard.setPadding(dp(14),dp(8),dp(14),dp(10));
            graphTitle=aiLabel("Graph",16,true,DARK);
            graphTitle.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
            graphCard.addView(graphTitle,new LayoutParams(-1,dp(40)));
            graphContent=new FrameLayout(MainActivity.this);
            graphCard.addView(graphContent,new LayoutParams(-1,0,1));
            LayoutParams graphLp=new LayoutParams(-1,0,1f);
            graphLp.setMargins(dp(2),dp(4),dp(2),dp(4));
            content.addView(graphCard,graphLp);
            LinearLayout tools=new LinearLayout(MainActivity.this);
            tools.setGravity(Gravity.CENTER);
            TextView circleBtn=toolButton("◯");
            circleBtn.setTextSize(20);
            circleBtn.setOnClickListener(v->{
                circleErase=!circleErase;
                circleBtn.setBackground(circleErase?accentBg(16):null);
                circleBtn.setTextColor(circleErase?Color.WHITE:DEEP);
                if(!circleErase){eraseX=-1;paper.invalidate();}
            });
            tools.addView(circleBtn,new LayoutParams(dp(42),dp(42)));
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
                if(!typedText.isEmpty()){
                    typedText="";updateTypedView();
                }
            });
            pencil.setOnClickListener(v->{
                erase=false;
                eraser.invalidate();
                pencil.invalidate();
            });
            eraser.setScaleX(.62f);eraser.setScaleY(.62f);
            pencil.setScaleX(.62f);pencil.setScaleY(.62f);
            tools.addView(eraser,new LayoutParams(dp(46),dp(42)));
            tools.addView(pencil,new LayoutParams(dp(46),dp(42)));
            TextView back=toolButton("↶");
            TextView forward=toolButton("↷");
            back.setOnClickListener(v->undo());
            forward.setOnClickListener(v->redo());
            back.setBackground(null);back.setTextSize(20);
            forward.setBackground(null);forward.setTextSize(20);
            tools.addView(back,new LayoutParams(dp(38),dp(42)));
            tools.addView(forward,new LayoutParams(dp(38),dp(42)));
            FrameLayout.LayoutParams toolsLp=new FrameLayout.LayoutParams(-2,dp(46));
            toolsLp.gravity=Gravity.RIGHT|Gravity.BOTTOM;
            toolsLp.setMargins(0,0,dp(10),dp(4));
            paperCard.addView(tools,toolsLp);
            activePanel=1;
            refreshActionStyles();
            refreshPanel();
            refreshGraph();
        }
        void eraseAt(float x,float y){
            float r=dp(24);
            for(int i=strokes.size()-1;i>=0;i--){
                RectF b=new RectF();
                strokes.get(i).computeBounds(b,true);
                float cx=Math.max(b.left,Math.min(x,b.right));
                float cy=Math.max(b.top,Math.min(y,b.bottom));
                if((x-cx)*(x-cx)+(y-cy)*(y-cy)<=r*r){
                    strokes.remove(i);erasers.remove(i);
                    if(i<inkStrokes.size())inkStrokes.remove(i);
                }
            }
            for(int i=savedExpressions.size()-1;i>=0;i--){
                float top=i*dp(35),bottom=top+dp(35);
                if(y+r>=top&&y-r<=bottom){
                    savedExpressions.remove(i);savedAnswers.remove(i);
                    if(i<savedTimes.size())savedTimes.remove(i);
                }
            }
            float typedTop=savedExpressions.size()*dp(35);
            if(!typedText.isEmpty()&&y+r>=typedTop&&y-r<=typedTop+dp(40)){
                typedText="";updateTypedView();
            }
            updatePaperHeight();updateTypedView();refreshPanel();
            paper.invalidate();
        }
        // ---------- dedicated keyboard ----------
        LinearLayout buildKeyboard(){
            LinearLayout kb=new LinearLayout(MainActivity.this);
            kb.setOrientation(VERTICAL);
            kb.setBackground(cardBg(cardColor(),28));
            kb.setElevation(dp(4));
            kb.setPadding(dp(8),dp(8),dp(8),dp(8));
            String[][] rows={
                {"sin","cos","tan","√","π","%"},
                {"7","8","9","÷","(",")"},
                {"4","5","6","×","x","y"},
                {"1","2","3","−","^","⌫"},
                {"0",".","+","=","✓"}
            };
            for(int r=0;r<rows.length;r++){
                LinearLayout row=new LinearLayout(MainActivity.this);
                for(int c=0;c<rows[r].length;c++){
                    final String key=rows[r][c];
                    boolean fn=r==0;
                    boolean num=key.length()==1&&Character.isDigit(key.charAt(0));
                    boolean del=key.equals("⌫");
                    boolean done=key.equals("✓");
                    TextView b=aiLabel(key,fn?14:18,!num,
                        done?Color.WHITE:del?Color.rgb(220,70,110):num?DARK:DEEP);
                    if(done)b.setBackground(accentBg(16));
                    else if(del)b.setBackground(cardBg(Color.argb(45,255,80,110),16));
                    else if(fn)b.setBackground(cardBg(
                        Color.argb(55,Color.red(LIGHT),Color.green(LIGHT),Color.blue(LIGHT)),16));
                    else if(num)b.setBackground(cardBg(cardColor(),16));
                    else b.setBackground(cardBg(
                        Color.argb(45,Color.red(ORANGE),Color.green(ORANGE),Color.blue(ORANGE)),16));
                    popPress(b);
                    b.setOnClickListener(v->onKey(key));
                    LayoutParams klp=new LayoutParams(0,dp(48),key.equals("0")?2:1);
                    klp.setMargins(dp(3),dp(3),dp(3),dp(3));
                    row.addView(b,klp);
                }
                kb.addView(row,new LayoutParams(-1,dp(54)));
            }
            return kb;
        }
        void updateTypedView(){
            if(typedView==null)return;
            typedView.setText(typedText);
            typedView.setPadding(dp(18),dp(10)+savedExpressions.size()*dp(35),dp(18),0);
            typedView.setVisibility(typedText.isEmpty()?View.GONE:View.VISIBLE);
        }
        void updatePaperHeight(){
            if(paper==null)return;
            int need=dp(160)+(savedExpressions.size()+2)*dp(35);
            paper.setMinimumHeight(need);
            paper.requestLayout();
            if(paperScroll!=null)paperScroll.post(()->
                paperScroll.fullScroll(View.FOCUS_DOWN));
        }
        void togglePaperExpand(){
            paperExpanded=!paperExpanded;
            expandBtn.setText(paperExpanded?"⤡":"⛶");
            int vis=paperExpanded?View.GONE:View.VISIBLE;
            if(actionsRowRef!=null)actionsRowRef.setVisibility(vis);
            if(graphCard!=null)graphCard.setVisibility(vis);
            if(paperExpanded){
                panelCard.setVisibility(View.GONE);
                keyboardCard.setVisibility(View.GONE);
            }else if(keyboardOpen){
                keyboardCard.setVisibility(View.VISIBLE);
            }else{
                refreshPanel();panelCard.setVisibility(View.VISIBLE);
            }
            updatePaperHeight();
        }
        void startEdit(int index){
            if(index<0||index>=savedExpressions.size())return;
            editIndex=index;
            typedText=savedExpressions.get(index);
            updateTypedView();
            if(paperExpanded)togglePaperExpand();
            openKeyboard();
            applyExpression(typedText,false);
        }
        void onKey(String key){
            if(key.equals("✓")){
                String expr=typedText;
                int eqAt=expr.lastIndexOf(" = ");
                if(eqAt>0)expr=expr.substring(0,eqAt);
                String ans=solveMath(expr);
                if(ans!=null&&!ans.equals("graph")){
                    if(editIndex>=0&&editIndex<savedExpressions.size()){
                        savedExpressions.set(editIndex,prettyMath(expr));
                        savedAnswers.set(editIndex,ans);
                        while(savedTimes.size()<=editIndex)savedTimes.add("");
                        savedTimes.set(editIndex,new java.text.SimpleDateFormat(
                            "yyyy/MM/dd  HH:mm",java.util.Locale.US)
                            .format(new java.util.Date()));
                        editIndex=-1;paper.invalidate();refreshPanel();
                    }else addSavedCalculation(prettyMath(expr),ans);
                    typedText="";updateTypedView();
                }
                closeKeyboard();return;
            }
            if(key.equals("=")){
                String ans=solveMath(typedText);
                if(ans!=null&&!ans.equals("graph"))
                    typedText=typedText+" = "+ans;
                updateTypedView();return;
            }
            if(key.equals("⌫")){
                if(!typedText.isEmpty())
                    typedText=typedText.substring(0,typedText.length()-1);
            }else if(key.equals("sin")||key.equals("cos")||key.equals("tan")
                    ||key.equals("√")){
                typedText+=key+"(";
            }else{
                typedText+=key;
            }
            updateTypedView();
            if(typedText.isEmpty()){
                liveResultVisible=false;paper.invalidate();return;
            }
            currentRaw=typedText;
            if(!applyExpression(typedText,false)){
                liveResultVisible=false;paper.invalidate();
            }
        }
        void openKeyboard(){
            keyboardOpen=true;
            panelCard.setVisibility(View.GONE);
            keyboardCard.setVisibility(View.VISIBLE);
            keyboardCard.setAlpha(0f);
            keyboardCard.setTranslationY(dp(22));
            keyboardCard.animate().alpha(1f).translationY(0f)
                .setDuration(320).setInterpolator(new DecelerateInterpolator(1.7f)).start();
            refreshActionStyles();
        }
        void closeKeyboard(){
            keyboardOpen=false;
            keyboardCard.setVisibility(View.GONE);
            if(activePanel<1)activePanel=1;
            refreshPanel();
            showPanelAnimated();
            refreshActionStyles();
        }

        // ---------- offline solver ----------
        String normalizeMath(String text){
            if(text==null)return "";
            StringBuilder digits=new StringBuilder();
            for(char ch:text.toCharArray()){
                if(ch>='۰'&&ch<='۹')digits.append((char)('0'+ch-'۰'));
                else if(ch>='٠'&&ch<='٩')digits.append((char)('0'+ch-'٠'));
                else digits.append(ch);
            }
            String s=digits.toString().replace("×","*").replace("÷","/")
                .replace("／","/").replace("⁄","/").replace("∕","/")
                .replace("➗","/").replace("−","-").replace("–","-")
                .replace("—","-").replace("＝","=").replace("²","^2")
                .replace("³","^3").replace(",",".").replace(" ","")
                .replace("\n","");
            while(s.endsWith("="))s=s.substring(0,s.length()-1);
            boolean equation=s.contains("=")&&(s.contains("x")||s.contains("X"));
            boolean function=s.startsWith("y=")||s.startsWith("Y=");
            if(equation||function){
                s=s.replace("X","x").replace("Y","y");
                // implicit multiplication: 3x, 2(x+1), )x, x(
                s=s.replaceAll("([0-9)])(x)","$1*$2");
                s=s.replaceAll("(x)([(0-9])","$1*$2");
            }else{
                s=s.replaceAll("([0-9)])[xX]([(0-9])","$1*$2");
            }
            return s;
        }
        double evalWithX(String expr,double xv){
            String s=expr.replace("x","("+xv+")");
            return new MathParser(s).parse();
        }
        // returns answer text or null
        String solveMath(String raw){
            try{
                String s=normalizeMath(raw);
                if(s.startsWith("y="))return "graph";
                if(!s.contains("=")){
                    String exact=algebraSimplify(s);
                    if(exact!=null&&(s.matches(".*[a-z].*")||s.contains("/")))
                        return exact;
                }else if(s.matches(".*[ab].*")){
                    int e2=s.indexOf('=');
                    String l2=algebraSimplify(s.substring(0,e2));
                    String r2=algebraSimplify(s.substring(e2+1));
                    if(l2!=null&&r2!=null)return l2+" = "+r2;
                }
                int eq=s.indexOf('=');
                if(eq>=0){
                    String left=s.substring(0,eq),right=s.substring(eq+1);
                    if(left.isEmpty()||right.isEmpty())return null;
                    if(!s.contains("x")){
                        double l=new MathParser(left).parse();
                        return fmt(l);
                    }
                    double aL=evalWithX(left,1)-evalWithX(left,0);
                    double bL=evalWithX(left,0);
                    double aR=evalWithX(right,1)-evalWithX(right,0);
                    double bR=evalWithX(right,0);
                    // linearity check
                    if(Math.abs(evalWithX(left,2)-(2*aL+bL))>1e-6)return null;
                    if(Math.abs(evalWithX(right,2)-(2*aR+bR))>1e-6)return null;
                    double a=aL-aR;
                    if(Math.abs(a)<1e-9)return null;
                    double x=(bR-bL)/a;
                    if(Double.isNaN(x)||Double.isInfinite(x))return null;
                    return "x = "+fmt(x);
                }
                if(s.contains("x"))return "graph";
                if(!s.matches(".*[+*/^\\-].*"))return null;
                double r=new MathParser(s).parse();
                if(Double.isNaN(r)||Double.isInfinite(r))return null;
                return fmt(r);
            }catch(Exception e){return null;}
        }
        String prettyMath(String raw){
            return normalizeMath(raw)
                .replace("*"," × ").replace("/"," ÷ ")
                .replace("+"," + ").replace("-"," − ")
                .replace("="," = ").replace("^2","²").replace("^3","³")
                .replaceAll("\\s+"," ").trim();
        }

        // ---------- exact fraction + algebra (a, b, x) ----------
        class Frac{
            java.math.BigInteger n,d;
            Frac(long n,long d){this(java.math.BigInteger.valueOf(n),java.math.BigInteger.valueOf(d));}
            Frac(java.math.BigInteger n,java.math.BigInteger d){
                if(d.signum()==0)throw new ArithmeticException();
                if(d.signum()<0){n=n.negate();d=d.negate();}
                java.math.BigInteger g=n.gcd(d);this.n=n.divide(g);this.d=d.divide(g);
            }
            Frac add(Frac o){return new Frac(n.multiply(o.d).add(o.n.multiply(d)),d.multiply(o.d));}
            Frac mul(Frac o){return new Frac(n.multiply(o.n),d.multiply(o.d));}
            Frac neg(){return new Frac(n.negate(),d);}
            boolean zero(){return n.signum()==0;}
            public String toString(){return d.equals(java.math.BigInteger.ONE)?n.toString():n+"/"+d;}
        }
        // polynomial: monomial key "a^2b" -> coefficient
        java.util.TreeMap<String,Frac> polyConst(Frac f){
            java.util.TreeMap<String,Frac> m=new java.util.TreeMap<>();
            if(!f.zero())m.put("",f);return m;
        }
        java.util.TreeMap<String,Frac> polyAdd(java.util.TreeMap<String,Frac> a,
                java.util.TreeMap<String,Frac> b,boolean sub){
            java.util.TreeMap<String,Frac> r=new java.util.TreeMap<>(a);
            for(java.util.Map.Entry<String,Frac> e:b.entrySet()){
                Frac v=sub?e.getValue().neg():e.getValue();
                Frac old=r.get(e.getKey());
                Frac sum=old==null?v:old.add(v);
                if(sum.zero())r.remove(e.getKey());else r.put(e.getKey(),sum);
            }
            return r;
        }
        String monoMul(String a,String b){
            java.util.TreeMap<Character,Integer> ex=new java.util.TreeMap<>();
            for(String s:new String[]{a,b}){
                int i=0;
                while(i<s.length()){
                    char v=s.charAt(i++);int e=1;
                    if(i<s.length()&&s.charAt(i)=='^'){
                        i++;int st=i;
                        while(i<s.length()&&Character.isDigit(s.charAt(i)))i++;
                        e=Integer.parseInt(s.substring(st,i));
                    }
                    ex.put(v,(ex.containsKey(v)?ex.get(v):0)+e);
                }
            }
            StringBuilder sb=new StringBuilder();
            for(java.util.Map.Entry<Character,Integer> e:ex.entrySet()){
                sb.append(e.getKey());
                if(e.getValue()>1)sb.append('^').append(e.getValue());
            }
            return sb.toString();
        }
        java.util.TreeMap<String,Frac> polyMul(java.util.TreeMap<String,Frac> a,
                java.util.TreeMap<String,Frac> b){
            java.util.TreeMap<String,Frac> r=new java.util.TreeMap<>();
            for(java.util.Map.Entry<String,Frac> x:a.entrySet())
                for(java.util.Map.Entry<String,Frac> y:b.entrySet()){
                    String k=monoMul(x.getKey(),y.getKey());
                    Frac v=x.getValue().mul(y.getValue());
                    Frac old=r.get(k);
                    Frac sum=old==null?v:old.add(v);
                    if(sum.zero())r.remove(k);else r.put(k,sum);
                }
            return r;
        }
        int monoDegree(String s){
            int deg=0,i=0;
            while(i<s.length()){
                i++;int e=1;
                if(i<s.length()&&s.charAt(i)=='^'){
                    i++;int st=i;
                    while(i<s.length()&&Character.isDigit(s.charAt(i)))i++;
                    e=Integer.parseInt(s.substring(st,i));
                }
                deg+=e;
            }
            return deg;
        }
        String polyText(java.util.TreeMap<String,Frac> m){
            if(m.isEmpty())return "0";
            java.util.ArrayList<String> keys=new java.util.ArrayList<>(m.keySet());
            java.util.Collections.sort(keys,(x,y)->{
                int d=monoDegree(y)-monoDegree(x);
                return d!=0?d:x.compareTo(y);
            });
            StringBuilder sb=new StringBuilder();
            for(String k:keys){
                Frac c=m.get(k);
                boolean neg=c.n.signum()<0;
                Frac abs=new Frac(c.n.abs(),c.d);
                String coef=k.isEmpty()?abs.toString()
                    :(abs.n.equals(abs.d)?"":abs.toString());
                if(sb.length()==0){if(neg)sb.append("-");}
                else sb.append(neg?" - ":" + ");
                sb.append(coef).append(k);
            }
            return sb.toString();
        }
        class PolyParser{
            String s;int pos;MainActivity.InkPage outer;
            PolyParser(String s,MainActivity.InkPage o){this.s=s;outer=o;}
            java.util.TreeMap<String,Frac> parse(){
                java.util.TreeMap<String,Frac> v=expr();
                if(pos<s.length())throw new RuntimeException();
                return v;
            }
            java.util.TreeMap<String,Frac> expr(){
                java.util.TreeMap<String,Frac> v=term();
                while(pos<s.length()&&(s.charAt(pos)=='+'||s.charAt(pos)=='-')){
                    boolean sub=s.charAt(pos++)=='-';
                    v=outer.polyAdd(v,term(),sub);
                }
                return v;
            }
            java.util.TreeMap<String,Frac> term(){
                java.util.TreeMap<String,Frac> v=power();
                while(pos<s.length()){
                    char c=s.charAt(pos);
                    if(c=='*'){pos++;v=outer.polyMul(v,power());}
                    else if(c=='/'){
                        pos++;
                        java.util.TreeMap<String,Frac> d=power();
                        if(d.size()!=1||!d.containsKey(""))throw new RuntimeException();
                        Frac dv=d.get("");
                        v=outer.polyMul(v,outer.polyConst(new Frac(dv.d,dv.n)));
                    }
                    else if(c=='('||Character.isLetter(c)){
                        v=outer.polyMul(v,power());
                    }
                    else break;
                }
                return v;
            }
            java.util.TreeMap<String,Frac> power(){
                java.util.TreeMap<String,Frac> v=factor();
                if(pos<s.length()&&s.charAt(pos)=='^'){
                    pos++;
                    int st=pos;
                    if(pos<s.length()&&s.charAt(pos)=='-')pos++;
                    while(pos<s.length()&&Character.isDigit(s.charAt(pos)))pos++;
                    int e=Integer.parseInt(s.substring(st,pos));
                    if(e<0){
                        if(v.size()!=1||!v.containsKey(""))throw new RuntimeException();
                        Frac f=v.get("");
                        v=outer.polyConst(new Frac(f.d,f.n));
                        e=-e;
                    }
                    java.util.TreeMap<String,Frac> r=outer.polyConst(new Frac(1,1));
                    for(int i=0;i<e;i++)r=outer.polyMul(r,v);
                    v=r;
                }
                return v;
            }
            java.util.TreeMap<String,Frac> factor(){
                if(pos>=s.length())throw new RuntimeException();
                char c=s.charAt(pos);
                if(c=='+'){pos++;return factor();}
                if(c=='-'){pos++;return outer.polyAdd(outer.polyConst(new Frac(0,1)),factor(),true);}
                if(c=='('){
                    pos++;
                    java.util.TreeMap<String,Frac> v=expr();
                    if(pos>=s.length()||s.charAt(pos)!=')')throw new RuntimeException();
                    pos++;return v;
                }
                if(Character.isLetter(c)){
                    pos++;
                    java.util.TreeMap<String,Frac> m=new java.util.TreeMap<>();
                    m.put(String.valueOf(c),new Frac(1,1));
                    return m;
                }
                int st=pos;boolean dot=false;
                while(pos<s.length()&&(Character.isDigit(s.charAt(pos))||s.charAt(pos)=='.')){
                    if(s.charAt(pos)=='.'){if(dot)throw new RuntimeException();dot=true;}
                    pos++;
                }
                if(st==pos)throw new RuntimeException();
                String num=s.substring(st,pos);
                int dotAt=num.indexOf('.');
                if(dotAt<0)return outer.polyConst(new Frac(Long.parseLong(num),1));
                String digits=num.replace(".","");
                long den=1;
                for(int i=dotAt+1;i<num.length();i++)den*=10;
                return outer.polyConst(new Frac(Long.parseLong(digits),den));
            }
        }
        String algebraSimplify(String s){
            try{
                if(s.contains("sin")||s.contains("cos")||s.contains("tan")
                    ||s.contains("sqrt")||s.contains("log")||s.contains("ln")
                    ||s.contains("pi"))return null;
                return polyText(new PolyParser(s,this).parse());
            }catch(Exception e){return null;}
        }
        ArrayList<String> buildSteps(String raw){
            ArrayList<String> steps=new ArrayList<>();
            String s=normalizeMath(raw);
            steps.add(prettyMath(raw));
            try{
                int eq=s.indexOf('=');
                if(eq>=0&&s.contains("x")&&!s.startsWith("y=")){
                    String left=s.substring(0,eq),right=s.substring(eq+1);
                    double aL=evalWithX(left,1)-evalWithX(left,0);
                    double bL=evalWithX(left,0);
                    double aR=evalWithX(right,1)-evalWithX(right,0);
                    double bR=evalWithX(right,0);
                    double a=aL-aR,b=bR-bL;
                    if(Math.abs(bL)>1e-9||Math.abs(aR)>1e-9)
                        steps.add(fmt(a)+"x = "+fmt(b));
                    if(Math.abs(a-1)>1e-9&&Math.abs(a)>1e-9)
                        steps.add("x = "+fmt(b)+" ÷ "+fmt(a));
                    steps.add("x = "+fmt(b/a));
                    return steps;
                }
                String work=s;
                if(eq>=0)work=s.substring(0,eq);
                String exact=algebraSimplify(work);
                if(exact!=null&&(work.matches(".*[a-z].*")||work.contains("/"))){
                    if(!exact.equals(work.replace("*","")))
                        steps.add(exact.replace("/"," ÷ "));
                    return steps;
                }
                for(int guard=0;guard<10;guard++){
                    String next=reduceOnce(work);
                    if(next==null||next.equals(work))break;
                    work=next;
                    steps.add(prettyMath(work));
                    if(work.matches("-?[0-9.]+"))break;
                }
            }catch(Exception ignored){}
            return steps;
        }
        String reduceOnce(String s){
            // innermost parentheses first
            int close=s.indexOf(')');
            if(close>=0){
                int open=s.lastIndexOf('(',close);
                if(open>=0){
                    String inside=s.substring(open+1,close);
                    if(inside.matches("-?[0-9.]+"))
                        return s.substring(0,open)+inside+s.substring(close+1);
                    String reduced=reduceOnce(inside);
                    if(reduced!=null)
                        return s.substring(0,open)+reduced+s.substring(close+1);
                    double v=new MathParser(inside).parse();
                    return s.substring(0,open)+fmt(v)+s.substring(close+1);
                }
            }
            // power, then * /, then + -
            String[][] groups={{"^"},{"*","/"},{"+","-"}};
            for(String[] group:groups){
                for(int i=1;i<s.length();i++){
                    char c=s.charAt(i);
                    boolean match=false;
                    for(String g:group)if(g.charAt(0)==c)match=true;
                    if(!match)continue;
                    if(c=='-'&&(s.charAt(i-1)=='('||"+-*/^".indexOf(s.charAt(i-1))>=0))continue;
                    int l=i-1;
                    while(l>=0&&(Character.isDigit(s.charAt(l))||s.charAt(l)=='.'))l--;
                    if(l>=0&&s.charAt(l)=='-'&&(l==0||"+-*/^(".indexOf(s.charAt(l-1))>=0))l--;
                    int r=i+1;
                    if(r<s.length()&&s.charAt(r)=='-')r++;
                    while(r<s.length()&&(Character.isDigit(s.charAt(r))||s.charAt(r)=='.'))r++;
                    if(l+1>=i||r<=i+1)continue;
                    double a=Double.parseDouble(s.substring(l+1,i));
                    double b=Double.parseDouble(s.substring(i+1,r));
                    double v=c=='^'?Math.pow(a,b):c=='*'?a*b:c=='/'?a/b:c=='+'?a+b:a-b;
                    if(Double.isNaN(v)||Double.isInfinite(v))return null;
                    return s.substring(0,l+1)+fmt(v)+s.substring(r);
                }
            }
            return null;
        }
        // ---------- chips / correction ----------
        void showCandidates(){
            chipsRow.removeAllViews();
            if(candidates.size()<=1){
                chipsScroll.setVisibility(candidates.isEmpty()?View.GONE:View.VISIBLE);
                if(candidates.isEmpty())return;
            }else chipsScroll.setVisibility(View.VISIBLE);
            for(int i=0;i<candidates.size();i++){
                final String cand=candidates.get(i);
                boolean selected=cand.equals(currentRaw);
                TextView chip=aiLabel(prettyMath(cand)+(selected?"":" ?"),15,selected,
                    selected?DEEP:DARK);
                chip.setBackground(selected?cardBg(softColor(),22):cardBg(cardColor(),22));
                chip.setPadding(dp(16),0,dp(16),0);
                popPress(chip);
                chip.setOnClickListener(v->{
                    if(cand.equals(currentRaw))return;
                    applyExpression(cand,true);
                    showCandidates();
                    if(activePanel>=0)refreshPanel();
                });
                LayoutParams clp=new LayoutParams(-2,dp(44));
                clp.setMargins(dp(4),dp(4),dp(4),dp(4));
                chipsRow.addView(chip,clp);
                chip.setAlpha(0f);chip.setScaleX(.8f);chip.setScaleY(.8f);
                chip.animate().alpha(1f).scaleX(1f).scaleY(1f)
                    .setStartDelay(i*70L).setDuration(320)
                    .setInterpolator(new OvershootInterpolator(1.8f)).start();
                if(i<candidates.size()-1){
                    TextView or=aiLabel("or",13,false,
                        Color.argb(170,Color.red(DARK),Color.green(DARK),Color.blue(DARK)));
                    chipsRow.addView(or,new LayoutParams(-2,dp(44)));
                }
            }
        }
        boolean applyExpression(String raw,boolean fromChip){
            String answer=solveMath(raw);
            if(answer==null)return false;
            currentRaw=raw;
            currentAnswer=answer;
            liveExpression=prettyMath(raw);
            liveAnswer=answer.equals("graph")?"":answer;
            liveResultVisible=!answer.equals("graph");
            paper.invalidate();
            refreshGraph();
            if(writeRunnable!=null)handler.removeCallbacks(writeRunnable);
            if(liveResultVisible){
                writeRunnable=()->startTransferAnimation();
                handler.postDelayed(writeRunnable,6000);
            }
            return true;
        }
        // ---------- actions / panel ----------
        void onAction(int idx){
            if(idx==0){showScanChooser();return;}
            if(idx==1){
                if(keyboardOpen)closeKeyboard();else openKeyboard();
                return;
            }
            int panel=idx-1; // 1 steps, 2 notebook (graph stays at the bottom)
            activePanel=panel;
            keyboardOpen=false;
            keyboardCard.setVisibility(View.GONE);
            refreshActionStyles();
            refreshPanel();
            showPanelAnimated();
        }
        void refreshActionStyles(){
            for(int i=0;i<4;i++){
                boolean active=i==1?keyboardOpen
                    :i>1&&!keyboardOpen&&(i-1)==activePanel;
                actionButtons[i].setBackground(active?accentBg(24):cardBg(cardColor(),24));
                actionButtons[i].setTextColor(active?Color.WHITE:DARK);
            }
        }
        void showPanelAnimated(){
            panelCard.setVisibility(View.VISIBLE);
            panelCard.setAlpha(0f);
            panelCard.setTranslationY(dp(22));
            panelCard.setScaleX(.97f);panelCard.setScaleY(.97f);
            panelCard.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)
                .setDuration(380).setInterpolator(new DecelerateInterpolator(1.7f)).start();
        }
        void refreshPanel(){
            panelContent.removeAllViews();
            pdfButton.setVisibility(View.VISIBLE);
            if(activePanel==1){
                panelTitle.setText("Saved");
                if(savedExpressions.isEmpty()){
                    panelContent.addView(aiLabel("Nothing saved yet",15,false,DARK),
                        new LayoutParams(-1,dp(50)));
                    return;
                }
                for(int i=0;i<savedExpressions.size();i++){
                    final int idx=i;
                    String expr=savedExpressions.get(i);
                    String ans=savedAnswers.get(i);
                    LinearLayout row=new LinearLayout(MainActivity.this);
                    row.setOrientation(VERTICAL);
                    TextView eq=aiLabel(expr+(ans.startsWith("x =")?"   ":"   =   ")+ans,17,true,DARK);
                    eq.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
                    eq.setPadding(dp(6),0,dp(6),0);
                    row.addView(eq,new LayoutParams(-1,dp(34)));
                    TextView time=aiLabel(i<savedTimes.size()?savedTimes.get(i):"",11,false,
                        Color.argb(140,Color.red(DARK),Color.green(DARK),Color.blue(DARK)));
                    time.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
                    time.setPadding(dp(6),0,dp(6),0);
                    row.addView(time,new LayoutParams(-1,dp(20)));
                    View divider=new View(MainActivity.this);
                    divider.setBackgroundColor(keyStroke);
                    row.addView(divider,new LayoutParams(-1,dp(1)));
                    popPress(row);
                    row.setOnClickListener(v->startEdit(idx));
                    panelContent.addView(row,new LayoutParams(-1,dp(58)));
                }
            }else if(activePanel==2){
                panelTitle.setText("Notebook");
                if(savedExpressions.isEmpty()&&currentRaw.isEmpty()){
                    panelContent.addView(aiLabel("Nothing saved yet",15,false,DARK),
                        new LayoutParams(-1,dp(50)));
                    return;
                }
                int rowIndex=0;
                for(int i=0;i<savedExpressions.size();i++){
                    final String expr=savedExpressions.get(i);
                    final String ans=savedAnswers.get(i);
                    TextView item=aiLabel(expr+(ans.startsWith("x =")?"   ":"   =   ")+ans,16,false,DARK);
                    item.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
                    item.setPadding(dp(14),0,dp(14),0);
                    item.setBackground(cardBg(softColor(),18));
                    popPress(item);
                    item.setOnClickListener(v->{
                        candidates.clear();candidates.add(expr);
                        applyExpression(expr,true);showCandidates();
                        activePanel=1;refreshActionStyles();refreshPanel();
                    });
                    LayoutParams ilp=new LayoutParams(-1,dp(48));
                    ilp.setMargins(0,dp(3),0,dp(3));
                    panelContent.addView(item,ilp);
                    item.setAlpha(0f);item.setTranslationY(dp(14));
                    item.animate().alpha(1f).translationY(0f)
                        .setStartDelay(rowIndex++*70L).setDuration(320)
                        .setInterpolator(new DecelerateInterpolator(1.6f)).start();
                }
            }
        }
        void refreshGraph(){
            if(graphContent==null||graphTitle==null)return;
            String fn=currentFunction();
            graphTitle.setText("Graph   y = "+prettyMath(fn));
            graphContent.removeAllViews();
            graphView=new GraphView(fn);
            graphContent.addView(graphView,new FrameLayout.LayoutParams(-1,-1));
            graphView.startDrawAnimation();
        }
        String currentFunction(){
            String s=normalizeMath(currentRaw);
            if(s.startsWith("y="))return s.substring(2);
            if(s.contains("x")&&!s.contains("="))return s;
            if(s.contains("=")&&s.contains("x")){
                // graph both sides as y = left - right + ... use left side
                return s.substring(0,s.indexOf('='));
            }
            return "x^2";
        }
        class GraphView extends View{
            String fn;float progress=0f;ValueAnimator anim;double range=10;float pinchDist=0;
            Paint gp=new Paint(Paint.ANTI_ALIAS_FLAG);
            GraphView(String f){super(MainActivity.this);fn=f;}
            void startDrawAnimation(){
                if(anim!=null)anim.cancel();
                anim=ValueAnimator.ofFloat(0f,1f);
                anim.setDuration(900);
                anim.setInterpolator(new DecelerateInterpolator(1.4f));
                anim.addUpdateListener(a->{progress=(float)a.getAnimatedValue();invalidate();});
                anim.start();
            }
            protected void onDraw(Canvas c){
                float w=getWidth(),h=getHeight();
                float cx=w/2f,cy=h/2f;
                gp.setStyle(Paint.Style.STROKE);gp.setStrokeWidth(dp(1));
                gp.setColor(Color.argb(70,Color.red(keyStroke),Color.green(keyStroke),Color.blue(keyStroke)));
                for(float gx=cx% (w/10f);gx<w;gx+=w/10f)c.drawLine(gx,0,gx,h,gp);
                for(float gy=cy%(h/6f);gy<h;gy+=h/6f)c.drawLine(0,gy,w,gy,gp);
                gp.setColor(Color.argb(150,Color.red(DARK),Color.green(DARK),Color.blue(DARK)));
                c.drawLine(0,cy,w,cy,gp);c.drawLine(cx,0,cx,h,gp);
                // auto y scale
                double maxY=1;
                for(int i=0;i<=100;i++){
                    double xv=-range+2*range*i/100;
                    try{double yv=evalWithX(fn,xv);
                        if(!Double.isNaN(yv)&&!Double.isInfinite(yv))
                            maxY=Math.max(maxY,Math.min(Math.abs(yv),1000));
                    }catch(Exception ignored){}
                }
                Path path=new Path();boolean started=false;
                int total=(int)(220*progress);
                for(int i=0;i<=total;i++){
                    double xv=-range+2*range*i/220;
                    double yv;
                    try{yv=evalWithX(fn,xv);}catch(Exception e){started=false;continue;}
                    if(Double.isNaN(yv)||Double.isInfinite(yv)){started=false;continue;}
                    float px=cx+(float)(xv/range)*(w/2f-dp(8));
                    float py=cy-(float)(yv/maxY)*(h/2f-dp(10));
                    if(py<-h||py>2*h){started=false;continue;}
                    if(!started){path.moveTo(px,py);started=true;}
                    else path.lineTo(px,py);
                }
                gp.setStrokeWidth(dp(3));gp.setStrokeCap(Paint.Cap.ROUND);
                gp.setShader(new LinearGradient(0,0,w,0,LIGHT,DEEP,Shader.TileMode.CLAMP));
                c.drawPath(path,gp);
                gp.setShader(null);
                // roots and extrema markers
                gp.setStyle(Paint.Style.FILL);
                gp.setTextSize(dp(11));
                double prevX=-range,prevY=Double.NaN,prevSlope=Double.NaN;
                for(int i=1;i<=200;i++){
                    double xv=-range+2*range*i/200;
                    double yv;
                    try{yv=evalWithX(fn,xv);}catch(Exception e){prevY=Double.NaN;continue;}
                    if(Double.isNaN(yv)||Double.isInfinite(yv)){prevY=Double.NaN;continue;}
                    if(!Double.isNaN(prevY)){
                        if(prevY==0||prevY*yv<0){
                            double lo=prevX,hi=xv;
                            for(int k=0;k<40;k++){
                                double mid=(lo+hi)/2;
                                try{
                                    if(evalWithX(fn,lo)*evalWithX(fn,mid)<=0)hi=mid;else lo=mid;
                                }catch(Exception e){break;}
                            }
                            double root=(lo+hi)/2;
                            float px=cx+(float)(root/range)*(w/2f-dp(8));
                            gp.setColor(ORANGE);
                            c.drawCircle(px,cy,dp(4),gp);
                        }
                        double slope=(yv-prevY)/(xv-prevX);
                        if(!Double.isNaN(prevSlope)&&prevSlope*slope<0
                                &&Math.abs(yv)<maxY){
                            float px=cx+(float)(xv/range)*(w/2f-dp(8));
                            float py=cy-(float)(yv/maxY)*(h/2f-dp(10));
                            gp.setColor(DEEP);
                            c.drawCircle(px,py,dp(4),gp);
                        }
                        prevSlope=slope;
                    }
                    prevX=xv;prevY=yv;
                }
            }
            public boolean onTouchEvent(MotionEvent e){
                if(e.getPointerCount()==2){
                    float dx=e.getX(0)-e.getX(1),dy=e.getY(0)-e.getY(1);
                    float dist=(float)Math.sqrt(dx*dx+dy*dy);
                    if(e.getActionMasked()==MotionEvent.ACTION_POINTER_DOWN)pinchDist=dist;
                    else if(e.getActionMasked()==MotionEvent.ACTION_MOVE&&pinchDist>0){
                        range=Math.max(2,Math.min(30,range*pinchDist/dist));
                        pinchDist=dist;
                        invalidate();
                    }
                    return true;
                }
                return true;
            }
        }
        // ---------- notebook PDF ----------
        void exportPdf(){
            try{
                PdfDocument doc=new PdfDocument();
                PdfDocument.PageInfo info=new PdfDocument.PageInfo.Builder(595,842,1).create();
                PdfDocument.Page page=doc.startPage(info);
                Canvas c=page.getCanvas();
                Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
                paint.setColor(Color.rgb(35,45,75));
                paint.setTextSize(26);
                paint.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
                c.drawText("Notebook",48,64,paint);
                paint.setTypeface(Typeface.DEFAULT);
                paint.setTextSize(17);
                float y=116;
                for(int i=0;i<savedExpressions.size();i++){
                    c.drawText((i+1)+".  "+savedExpressions.get(i)+(savedAnswers.get(i).startsWith("x =")?"   ":"  =  ")+savedAnswers.get(i),48,y,paint);
                    y+=34;
                    if(y>790)break;
                }
                if(savedExpressions.isEmpty()&&!currentRaw.isEmpty())
                    c.drawText(prettyMath(currentRaw)+"  =  "+currentAnswer,48,y,paint);
                doc.finishPage(page);
                String name="notebook-"+System.currentTimeMillis()+".pdf";
                OutputStream out=null;
                if(Build.VERSION.SDK_INT>=29){
                    ContentValues values=new ContentValues();
                    values.put(MediaStore.Downloads.DISPLAY_NAME,name);
                    values.put(MediaStore.Downloads.MIME_TYPE,"application/pdf");
                    Uri uri=getContentResolver().insert(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI,values);
                    if(uri!=null)out=getContentResolver().openOutputStream(uri);
                }
                if(out==null){
                    File dir=getExternalFilesDir(null);
                    File file=new File(dir,name);
                    out=new FileOutputStream(file);
                }
                doc.writeTo(out);
                out.close();doc.close();
                Toast.makeText(MainActivity.this,
                    "PDF ذخیره شد: "+name,Toast.LENGTH_LONG).show();
            }catch(Exception e){
                Toast.makeText(MainActivity.this,
                    "ساخت PDF ناموفق بود",Toast.LENGTH_LONG).show();
            }
        }
        // ---------- scan photo (offline OCR) ----------
        void showScanChooser(){
            new AlertDialog.Builder(MainActivity.this)
                .setTitle("Scan photo")
                .setItems(new String[]{"📷  Camera","🖼  Gallery"},(d,w)->{
                    try{
                        if(w==0){
                            ContentValues values=new ContentValues();
                            values.put(MediaStore.Images.Media.DISPLAY_NAME,
                                "scan-"+System.currentTimeMillis()+".jpg");
                            values.put(MediaStore.Images.Media.MIME_TYPE,"image/jpeg");
                            scanUri=getContentResolver().insert(
                                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,values);
                            Intent intent=new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                            if(scanUri!=null)
                                intent.putExtra(MediaStore.EXTRA_OUTPUT,scanUri);
                            startActivityForResult(intent,REQ_SCAN_CAMERA);
                        }else{
                            Intent intent=new Intent(Intent.ACTION_PICK,
                                MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                            intent.setType("image/*");
                            startActivityForResult(intent,REQ_SCAN_GALLERY);
                        }
                    }catch(Exception e){
                        Toast.makeText(MainActivity.this,
                            "دوربین یا گالری باز نشد",Toast.LENGTH_LONG).show();
                    }
                }).setNegativeButton("بستن",null).show();
        }
        void handleScanResult(int requestCode,int resultCode,Intent data){
            if(resultCode!=RESULT_OK)return;
            Uri uri=null;
            if(requestCode==REQ_SCAN_CAMERA)uri=scanUri;
            else if(requestCode==REQ_SCAN_GALLERY&&data!=null)uri=data.getData();
            if(uri==null)return;
            Toast.makeText(MainActivity.this,"در حال خواندن عکس…",Toast.LENGTH_SHORT).show();
            try{
                InputImage image=InputImage.fromFilePath(MainActivity.this,uri);
                TextRecognizer recognizerOcr=TextRecognition.getClient(
                    TextRecognizerOptions.DEFAULT_OPTIONS);
                recognizerOcr.process(image)
                    .addOnSuccessListener(result->{
                        ArrayList<String> found=new ArrayList<>();
                        ArrayList<String> rawLines=new ArrayList<>();
                        for(String line:result.getText().split("\n")){
                            String cleaned=line.replace("O","0").trim();
                            if(!cleaned.isEmpty())rawLines.add(cleaned);
                        }
                        // fraction layout: number above, expression middle, number below
                        if(rawLines.size()>=3){
                            for(int i=1;i<rawLines.size()-1;i++){
                                String top=normalizeMath(rawLines.get(i-1));
                                String mid=normalizeMath(rawLines.get(i));
                                String bot=normalizeMath(rawLines.get(i+1));
                                if(top.matches("[0-9]+")&&bot.matches("[0-9]+")
                                        &&mid.contains("-")){
                                    int bar=mid.lastIndexOf('-');
                                    int st=bar;
                                    while(st>0&&Character.isDigit(mid.charAt(st-1)))st--;
                                    String whole=mid.substring(st,bar);
                                    String rebuilt;
                                    if(!whole.isEmpty()&&st>0
                                            &&"+-*/(".indexOf(mid.charAt(st-1))>=0)
                                        rebuilt=mid.substring(0,st)+"("+whole+"+"
                                            +top+"/"+bot+")"+mid.substring(bar+1);
                                    else
                                        rebuilt=mid.substring(0,bar)+"("+top+"/"+bot+")"
                                            +mid.substring(bar+1);
                                    if(solveMath(rebuilt)!=null&&!found.contains(rebuilt))
                                        found.add(rebuilt);
                                }
                            }
                        }
                        // all lines joined (expression split across lines)
                        if(found.isEmpty()&&rawLines.size()>1){
                            String joined="";
                            for(String line:rawLines)joined+=line;
                            if(solveMath(joined)!=null)found.add(joined);
                        }
                        for(String line:rawLines){
                            if(solveMath(line)!=null&&!found.contains(line))
                                found.add(line);
                        }
                        recognizerOcr.close();
                        if(found.isEmpty()){
                            Toast.makeText(MainActivity.this,
                                "عبارت ریاضی توی عکس پیدا نشد؛ واضح‌تر عکس بگیر",
                                Toast.LENGTH_LONG).show();
                            return;
                        }
                        candidates.clear();candidates.addAll(found);
                        applyExpression(found.get(0),false);
                        showCandidates();
                        if(activePanel>=0)refreshPanel();
                    })
                    .addOnFailureListener(e->{
                        recognizerOcr.close();
                        Toast.makeText(MainActivity.this,
                            "خواندن عکس ناموفق بود",Toast.LENGTH_LONG).show();
                    });
            }catch(Exception e){
                Toast.makeText(MainActivity.this,
                    "خواندن عکس ناموفق بود",Toast.LENGTH_LONG).show();
            }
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
            savedExpressions.add(expression);
            savedAnswers.add(answer);
            savedTimes.add(new java.text.SimpleDateFormat("yyyy/MM/dd  HH:mm",
                java.util.Locale.US).format(new java.util.Date()));
            updatePaperHeight();updateTypedView();refreshPanel();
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
                    candidates.clear();
                    for(int i=0;i<result.getCandidates().size();i++){
                        String candidateText=result.getCandidates().get(i).getText();
                        if(candidateText!=null
                            &&isValidHandwritingExpression(candidateText)
                            &&!candidates.contains(candidateText))
                            candidates.add(candidateText);
                    }
                    String selected=null;
                    for(String cand:candidates){
                        if(containsDivision(cand)){selected=cand;break;}
                    }
                    if(selected==null&&!candidates.isEmpty())
                        selected=candidates.get(0);
                    if(selected==null){
                        Toast.makeText(
                            MainActivity.this,
                            "علامت عملگر ریاضی تشخیص داده نشد؛ عبارت را واضح‌تر بنویس",
                            Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }
                    if(calculateHandwriting(selected)){
                        showCandidates();
                        if(activePanel>=0)refreshPanel();
                    }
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
            return solveMath(text)!=null;
        }
        boolean calculateHandwriting(String text){
            if(savedExpressions.size()>=getMaximumRows()
                &&solveMath(text)!=null&&!solveMath(text).equals("graph")){
                showPageFull();
                return false;
            }
            return applyExpression(text,false);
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
            bg.setColor(themeId==4?Color.argb(105,190,205,225):
                (themeId==1?Color.argb(185,225,240,252):BUTTON));
            bg.setCornerRadius(dp(16));
            bg.setStroke(dp(1),themeId==4?Color.argb(175,225,235,250):keyStroke);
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
                    (themeId==4?Color.argb(175,255,135,55):BUTTON):
                    (themeId==4?Color.argb(95,190,205,225):BUTTON));
                c.drawRoundRect(
                    new RectF(x-dp(28),y-dp(25),x+dp(28),y+dp(25)),
                    dp(16),dp(16),q);
                q.setStyle(Paint.Style.STROKE);
                q.setStrokeWidth(dp(1));
                q.setColor(themeId==4?Color.argb(175,225,235,250):keyStroke);
                c.drawRoundRect(
                    new RectF(x-dp(28),y-dp(25),x+dp(28),y+dp(25)),
                    dp(16),dp(16),q);
                q.setStyle(Paint.Style.FILL);
                if(isEraser){
                    q.setColor(themeId==4?Color.rgb(235,240,248):Color.rgb(218,218,220));
                    c.drawRoundRect(
                        new RectF(
                            x-dp(13),y-dp(17),
                            x+dp(13),y+dp(17)
                        ),
                        dp(5),dp(5),q
                    );
                    q.setColor(themeId==4?Color.rgb(255,255,255):Color.rgb(245,245,247));
                    c.drawRoundRect(
                        new RectF(
                            x-dp(13),y-dp(17),
                            x+dp(13),y+dp(4)
                        ),
                        dp(5),dp(5),q
                    );
                }else{
                    q.setColor(themeId==4?Color.rgb(235,240,248):Color.rgb(226,226,228));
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
                    q.setColor(themeId==4?Color.rgb(255,155,75):Color.rgb(235,207,169));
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
    protected void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if(ink!=null)ink.handleScanResult(requestCode,resultCode,data);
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
