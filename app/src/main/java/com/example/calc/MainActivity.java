package com.example.calc;

import android.app.*;
import android.os.Bundle;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.view.animation.*;
import android.widget.*;
import android.animation.*;
import java.util.ArrayList;

public class MainActivity extends Activity {
    final int BG=Color.rgb(255,251,245);
    final int BUTTON=Color.rgb(255,253,248);
    final int DARK=Color.rgb(39,47,64);
    final int ORANGE=Color.rgb(255,120,20);
    final int DEEP=Color.rgb(195,65,5);
    final int LIGHT=Color.rgb(255,125,15);

    String input="0",expression="",op="";
    double first=0;
    boolean newInput=false,finished=false,ai=false;
    TextView display;
    HorizontalScrollView scroll;
    ArrayList<String> history=new ArrayList<>();
    FrameLayout pages;
    View calculator;
    InkPage ink;
    SwitchBar bar;

    int dp(float v){
        return (int)(v*getResources().getDisplayMetrics().density+.5f);
    }

    public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(8),dp(8),dp(8),0);
        pages=new FrameLayout(this);
        calculator=makeCalculator();
        ink=new InkPage();
        pages.addView(calculator);
        pages.addView(ink);
        ink.setVisibility(View.GONE);
        root.addView(pages,new LinearLayout.LayoutParams(-1,0,1));
        bar=new SwitchBar();
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(76));
        lp.setMargins(dp(18),dp(4),dp(18),dp(10));
        root.addView(bar,lp);
        setContentView(root);
    }

    View makeCalculator(){
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        LinearLayout upper=new LinearLayout(this);
        upper.setOrientation(LinearLayout.VERTICAL);
        LinearLayout toolbar=new LinearLayout(this);
        IconView h=new IconView(false),s=new IconView(true);
        h.setOnClickListener(v->showHistory());
        s.setOnClickListener(v->showSettings());
        toolbar.addView(h,new LinearLayout.LayoutParams(dp(52),dp(48)));
        toolbar.addView(new Space(this),new LinearLayout.LayoutParams(0,1,1));
        toolbar.addView(s,new LinearLayout.LayoutParams(dp(52),dp(48)));
        upper.addView(toolbar);
        scroll=new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setFillViewport(true);
        scroll.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        display=new TextView(this);
        display.setText("0");
        display.setTextColor(DARK);
        display.setTextSize(42);
        display.setSingleLine(true);
        display.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        display.setTextDirection(View.TEXT_DIRECTION_LTR);
        display.setTypeface(Typeface.create("sans-serif-medium",0));
        scroll.addView(display,new FrameLayout.LayoutParams(-2,-1));
        upper.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        box.addView(upper,new LinearLayout.LayoutParams(-1,0,34));
        box.addView(new Keypad(),new LinearLayout.LayoutParams(-1,0,57));
        box.addView(new Signature(),new LinearLayout.LayoutParams(-1,0,5));
        box.addView(new Space(this),new LinearLayout.LayoutParams(-1,0,4));
        return box;
    }

    class Signature extends View{
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        Signature(){super(MainActivity.this);}
        protected void onDraw(Canvas c){
            p.setTypeface(Typeface.create("sans-serif-medium",1));
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(dp(18));
            p.setShader(new LinearGradient(0,0,getWidth(),getHeight(),
                DEEP,Color.rgb(255,190,45),Shader.TileMode.CLAMP));
            Paint.FontMetrics f=p.getFontMetrics();
            c.drawText("MOJTABA",getWidth()/2f,
                getHeight()/2f-(f.ascent+f.descent)/2,p);
        }
    }

    class IconView extends View{
        boolean gear;
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        IconView(boolean g){super(MainActivity.this);gear=g;}
        protected void onDraw(Canvas c){
            float x=getWidth()/2f,y=getHeight()/2f,r=dp(13);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dp(2));p.setColor(DARK);
            if(gear){
                Path a=new Path();
                for(int i=0;i<48;i++){
                    double t=Math.PI*2*i/48;
                    float rr=i%6<3?r:r-dp(3);
                    float xx=x+(float)Math.cos(t)*rr;
                    float yy=y+(float)Math.sin(t)*rr;
                    if(i==0)a.moveTo(xx,yy);else a.lineTo(xx,yy);
                }
                a.close();c.drawPath(a,p);c.drawCircle(x,y,dp(4),p);
            }else{
                c.drawArc(new RectF(x-r,y-r,x+r,y+r),205,270,false,p);
                c.drawLine(x-r-dp(3),y-r,x-r,y-r+dp(6),p);
            }
            p.setStyle(Paint.Style.FILL);p.setColor(ORANGE);
            c.drawCircle(x+r,y+r,dp(2.5f),p);
        }
    }

    String[][] keys={{"AC","⌫","%","÷"},{"7","8","9","×"},
        {"4","5","6","−"},{"1","2","3","+"},{"0",".","="}};

    class Keypad extends View{
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        String down="";
        Keypad(){
            super(MainActivity.this);
            setLayerType(LAYER_TYPE_SOFTWARE,null);
        }
        float weight(String s){
            return s.equals("0")?1.55f:s.equals("=")?1.4f:1;
        }
        RectF rect(int r,int j){
            float total=0;
            for(String s:keys[r])total+=weight(s);
            float x=dp(12);
            for(int i=0;i<j;i++)
                x+=(getWidth()-dp(24))*weight(keys[r][i])/total;
            float w=(getWidth()-dp(24))*weight(keys[r][j])/total;
            float rh=(getHeight()-dp(24))/5f;
            float d=Math.max(1,Math.min(w,rh)-dp(10));
            float cy=dp(6)+r*rh+rh/2;
            if(keys[r][j].equals("0")||keys[r][j].equals("="))
                return new RectF(x+dp(5),cy-d/2,x+w-dp(5),cy+d/2);
            return new RectF(x+w/2-d/2,cy-d/2,x+w/2+d/2,cy+d/2);
        }
        String hit(float x,float y){
            for(int r=0;r<5;r++)for(int j=0;j<keys[r].length;j++)
                if(rect(r,j).contains(x,y))return keys[r][j];
            return "";
        }
        boolean oper(String s){return "+−×÷".contains(s);}
        protected void onDraw(Canvas c){
            RectF board=new RectF(dp(5),dp(2),getWidth()-dp(5),getHeight()-dp(2));
            p.setColor(Color.rgb(247,240,228));
            p.setShadowLayer(dp(8),0,dp(3),Color.argb(65,105,90,75));
            c.drawRoundRect(board,dp(24),dp(24),p);
            p.clearShadowLayer();
            p.setShader(new LinearGradient(0,0,0,getHeight(),
                Color.rgb(255,252,245),Color.rgb(239,230,215),
                Shader.TileMode.CLAMP));
            c.drawRoundRect(board,dp(24),dp(24),p);
            for(int pass=0;pass<5;pass++){
                for(int r=0;r<5;r++)for(int j=0;j<keys[r].length;j++){
                    String s=keys[r][j];RectF a=rect(r,j);
                    p.reset();p.setAntiAlias(true);
                    p.setStyle(Paint.Style.FILL);
                    if(pass==0){
                        p.setColor(BUTTON);
                        p.setShadowLayer(dp(12),dp(3),dp(5),
                            Color.argb(135,100,110,135));
                    }else if(pass==1){
                        p.setColor(BUTTON);
                        p.setShadowLayer(dp(7),-dp(2),-dp(2),Color.WHITE);
                    }else if(pass==2){
                        if(s.equals("="))p.setShader(new LinearGradient(
                            a.left,a.top,a.right,a.bottom,
                            ORANGE,LIGHT,Shader.TileMode.CLAMP));
                        else p.setColor(BUTTON);
                    }else if(pass==3){
                        p.setStyle(Paint.Style.STROKE);
                        p.setStrokeWidth(dp(1));
                        p.setColor(Color.rgb(231,220,205));
                    }else{
                        p.setTextAlign(Paint.Align.CENTER);
                        p.setTypeface(Typeface.create("sans-serif-medium",0));
                        float size=a.height()*.40f;
                        if(s.matches("[0-9]"))size=a.height()*.70f;
                        if(s.equals("."))size=a.height()*.90f;
                        if(s.equals("="))size=a.height()*.58f;
                        if(oper(s))size=a.height()*.73f;
                        p.setTextSize(size);
                        if(s.equals("="))p.setColor(Color.WHITE);
                        else if(oper(s))p.setShader(new LinearGradient(
                            a.left,a.top,a.right,a.bottom,DEEP,LIGHT,
                            Shader.TileMode.CLAMP));
                        else p.setColor(DARK);
                        Paint.FontMetrics f=p.getFontMetrics();
                        c.drawText(s,a.centerX(),a.centerY()-(f.ascent+f.descent)/2,p);
                        continue;
                    }
                    c.drawRoundRect(a,a.height()/2,a.height()/2,p);
                }
            }
        }
        public boolean onTouchEvent(MotionEvent e){
            if(e.getActionMasked()==0){down=hit(e.getX(),e.getY());return true;}
            if(e.getActionMasked()==1){
                String s=hit(e.getX(),e.getY());
                if(!s.isEmpty()&&s.equals(down))press(s);
                down="";
            }
            if(e.getActionMasked()==3)down="";
            return true;
        }
    }

    void update(){
        display.setText(expression+input);
        display.setTextSize((expression+input).length()>24?30:42);
        scroll.post(()->scroll.fullScroll(View.FOCUS_RIGHT));
    }
    double calc(double a,double b,String o){
        if(o.equals("+"))return a+b;
        if(o.equals("−"))return a-b;
        if(o.equals("×"))return a*b;
        if(o.equals("÷"))return b==0?Double.NaN:a/b;
        return b;
    }
    String fmt(double n){
        if(Double.isNaN(n)||Double.isInfinite(n))return "خطا";
        if(n==(long)n)return Long.toString((long)n);
        return Double.toString(n);
    }
    void press(String k){
        try{
            if(k.equals("AC")){
                input="0";expression="";op="";first=0;
                newInput=false;finished=false;
            }else if(k.equals("⌫")){
                if(finished||input.equals("خطا")){
                    input="0";expression="";op="";first=0;
                    newInput=false;finished=false;
                }else if(newInput){
                    newInput=false;
                    if(!op.isEmpty()&&expression.length()>=3){
                        expression=expression.substring(0,expression.length()-3);
                        op="";
                    }
                }else input=input.length()>1?
                    input.substring(0,input.length()-1):"0";
            }else if(k.matches("[0-9]")||k.equals(".")){
                if(finished||input.equals("خطا")){
                    expression="";op="";newInput=true;finished=false;
                }
                if(newInput||input.equals("0")){
                    input=k.equals(".")?"0.":k;newInput=false;
                }else if(!k.equals(".")||!input.contains("."))input+=k;
            }else if(k.equals("%")){
                input=fmt(Double.parseDouble(input)/100);
            }else if(k.equals("=")){
                if(!op.isEmpty()&&!newInput){
                    String full=expression+input;
                    input=fmt(calc(first,Double.parseDouble(input),op));
                    history.add(full+" = "+input);
                    expression=full+" = ";op="";newInput=true;finished=true;
                }
            }else{
                if(finished){
                    expression="";op="";finished=false;newInput=false;
                }
                if(newInput&&!op.isEmpty())
                    expression=expression.substring(0,expression.length()-3)+" "+k+" ";
                else{
                    double n=Double.parseDouble(input);
                    first=op.isEmpty()?n:calc(first,n,op);
                    if(Double.isNaN(first)||Double.isInfinite(first)){
                        input="خطا";expression="";op="";newInput=false;
                        update();return;
                    }
                    expression+=input+" "+k+" ";
                }
                op=k;newInput=true;
            }
        }catch(Exception ignored){}
        update();
    }

    // پنجره‌های تنظیمات و تاریخچه با رنگ هماهنگ
    void styleDialog(AlertDialog d){
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(BG);
        bg.setCornerRadius(dp(24));
        if(d.getWindow()!=null)d.getWindow().setBackgroundDrawable(bg);
        d.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(DEEP);
        if(d.getButton(AlertDialog.BUTTON_POSITIVE)!=null)
            d.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(DEEP);
        ListView list=d.getListView();
        if(list!=null){
            list.setBackgroundColor(BUTTON);
            list.setDivider(new ColorDrawable(Color.rgb(239,230,215)));
            list.setDividerHeight(dp(1));
            for(int i=0;i<list.getChildCount();i++){
                View v=list.getChildAt(i);
                if(v instanceof TextView)((TextView)v).setTextColor(DARK);
            }
        }
    }
    void showHistory(){
        String[] a=history.toArray(new String[0]);
        AlertDialog d=new AlertDialog.Builder(this).setTitle("تاریخچه")
            .setItems(a,(dialog,i)->{
                input=a[i].substring(a[i].lastIndexOf(" = ")+3);
                expression="";op="";newInput=true;finished=true;update();
            }).setNegativeButton("بستن",null).create();
        d.setOnShowListener(x->styleDialog(d));
        d.show();
    }
    void showSettings(){
        AlertDialog d=new AlertDialog.Builder(this).setTitle("تنظیمات")
            .setItems(new String[]{"پاک کردن تاریخچه","درباره برنامه"},(dialog,i)->{
                if(i==0)history.clear();
                else{
                    AlertDialog a=new AlertDialog.Builder(this).setTitle("ماشین حساب")
                        .setMessage("نسخه ۱").setPositiveButton("بستن",null).create();
                    a.setOnShowListener(x->styleDialog(a));
                    a.show();
                }
            }).setNegativeButton("بستن",null).create();
        d.setOnShowListener(x->styleDialog(d));
        d.show();
    }

    void switchPage(boolean next){
        if(ai==next)return;
        ai=next;
        View from=next?calculator:ink;
        View to=next?ink:calculator;
        float sign=next?1f:-1f;
        to.setVisibility(View.VISIBLE);
        to.setPivotX(next?0:pages.getWidth());
        to.setPivotY(pages.getHeight()/2f);
        to.setRotationY(-sign*90);
        from.animate().cancel();to.animate().cancel();
        from.setPivotX(next?pages.getWidth():0);
        from.setPivotY(pages.getHeight()/2f);
        from.animate().rotationY(sign*90).setDuration(220)
            .setInterpolator(new AccelerateInterpolator())
            .withEndAction(()->{
                from.setVisibility(View.GONE);
                to.animate().rotationY(0).setDuration(240)
                    .setInterpolator(new DecelerateInterpolator()).start();
            }).start();
        bar.animateTo(next);
    }

    class SwitchBar extends View{
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        float pos=0;
        ValueAnimator anim;
        SwitchBar(){super(MainActivity.this);}
        void animateTo(boolean next){
            if(anim!=null)anim.cancel();
            anim=ValueAnimator.ofFloat(pos,next?1:0);
            anim.setDuration(220);
            anim.addUpdateListener(a->{pos=(float)a.getAnimatedValue();invalidate();});
            anim.start();
        }
        protected void onDraw(Canvas c){
            float w=getWidth(),h=getHeight(),half=w/2;
            p.setColor(Color.rgb(239,230,215));
            c.drawRoundRect(new RectF(0,0,w,h),h/2,h/2,p);
            p.setColor(Color.rgb(255,225,190));
            c.drawRoundRect(new RectF(pos*half+dp(4),dp(4),
                (pos+1)*half-dp(4),h-dp(4)),h/2,h/2,p);
            p.setColor(DARK);p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(dp(14));
            c.drawText("Calculator",half/2,h*.79f,p);
            c.drawText("AI",half*1.5f,h*.79f,p);
            p.setTextSize(dp(19));
            c.drawText("▦",half/2,h*.40f,p);
            c.drawText("✦",half*1.5f,h*.40f,p);
        }
        public boolean onTouchEvent(MotionEvent e){
            if(e.getActionMasked()==1)switchPage(e.getX()>getWidth()/2f);
            return true;
        }
    }

    class InkPage extends LinearLayout{
        ArrayList<Path> strokes=new ArrayList<>();
        ArrayList<Boolean> erasers=new ArrayList<>();
        ArrayList<Path> redoStrokes=new ArrayList<>();
        ArrayList<Boolean> redoErasers=new ArrayList<>();
        ArrayList<Integer> actions=new ArrayList<>();
        ArrayList<ArrayList<Path>> savedPaths=new ArrayList<>();
        ArrayList<ArrayList<Boolean>> savedErasers=new ArrayList<>();
        Path current;
        boolean erase=false;
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        View paper;

        InkPage(){
            super(MainActivity.this);
            setOrientation(VERTICAL);
            setBackgroundColor(Color.WHITE);
            TextView title=new TextView(MainActivity.this);
            title.setText("✦  AI");
            title.setTextColor(DARK);
            title.setTextSize(23);
            title.setGravity(Gravity.CENTER);
            addView(title,new LayoutParams(-1,dp(58)));

            paper=new View(MainActivity.this){
                protected void onDraw(Canvas c){
                    c.drawColor(Color.WHITE);
                    p.setStyle(Paint.Style.STROKE);
                    p.setStrokeWidth(dp(1));
                    p.setColor(Color.rgb(210,220,235));
                    for(int y=dp(35);y<getHeight();y+=dp(35))
                        c.drawLine(0,y,getWidth(),y,p);
                    int layer=c.saveLayer(0,0,getWidth(),getHeight(),null);
                    for(int i=0;i<strokes.size();i++){
                        p.setStrokeCap(Paint.Cap.ROUND);
                        p.setStrokeWidth(dp(erasers.get(i)?24:2.5f));
                        p.setColor(DARK);
                        p.setXfermode(erasers.get(i)?
                            new PorterDuffXfermode(PorterDuff.Mode.CLEAR):null);
                        c.drawPath(strokes.get(i),p);
                    }
                    if(current!=null){
                        p.setStrokeWidth(dp(erase?24:2.5f));
                        p.setXfermode(erase?
                            new PorterDuffXfermode(PorterDuff.Mode.CLEAR):null);
                        c.drawPath(current,p);
                    }
                    p.setXfermode(null);c.restoreToCount(layer);
                }
                public boolean onTouchEvent(MotionEvent e){
                    int a=e.getActionMasked();
                    if(a==0){
                        current=new Path();current.moveTo(e.getX(),e.getY());
                    }else if(a==2&&current!=null){
                        current.lineTo(e.getX(),e.getY());
                    }else if(a==1&&current!=null){
                        current.lineTo(e.getX(),e.getY());
                        strokes.add(current);erasers.add(erase);
                        actions.add(0);savedPaths.add(null);savedErasers.add(null);
                        redoStrokes.clear();redoErasers.clear();
                        current=null;
                    }else if(a==3)current=null;
                    invalidate();return true;
                }
            };
            addView(paper,new LayoutParams(-1,0,1));

            LinearLayout tools=new LinearLayout(MainActivity.this);
            tools.setGravity(Gravity.CENTER);
            tools.setBackgroundColor(BG);
            ToolIcon eraser=new ToolIcon(true),pencil=new ToolIcon(false);
            eraser.setOnClickListener(v->{
                if(!strokes.isEmpty()){
                    actions.add(1);
                    savedPaths.add(new ArrayList<>(strokes));
                    savedErasers.add(new ArrayList<>(erasers));
                    strokes.clear();erasers.clear();
                    redoStrokes.clear();redoErasers.clear();
                    paper.invalidate();
                }
            });
            pencil.setOnClickListener(v->{
                erase=false;eraser.invalidate();pencil.invalidate();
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

        TextView toolButton(String text){
            TextView t=new TextView(MainActivity.this);
            t.setText(text);
            t.setTextSize(27);
            t.setTextColor(DARK);
            t.setGravity(Gravity.CENTER);
            GradientDrawable bg=new GradientDrawable();
            bg.setColor(Color.rgb(245,238,226));
            bg.setCornerRadius(dp(16));
            t.setBackground(bg);
            return t;
        }

        void undo(){
            if(actions.isEmpty())return;
            int i=actions.size()-1;
            int type=actions.remove(i);
            ArrayList<Path> old=savedPaths.remove(i);
            ArrayList<Boolean> oldE=savedErasers.remove(i);
            if(type==0){
                int n=strokes.size()-1;
                if(n>=0){
                    redoStrokes.add(strokes.remove(n));
                    redoErasers.add(erasers.remove(n));
                }
            }else{
                strokes=new ArrayList<>(old);
                erasers=new ArrayList<>(oldE);
            }
            paper.invalidate();
        }

        void redo(){
            if(redoStrokes.isEmpty())return;
            strokes.add(redoStrokes.remove(redoStrokes.size()-1));
            erasers.add(redoErasers.remove(redoErasers.size()-1));
            actions.add(0);savedPaths.add(null);savedErasers.add(null);
            paper.invalidate();
        }

        class ToolIcon extends View{
            boolean isEraser;
            Paint q=new Paint(Paint.ANTI_ALIAS_FLAG);
            ToolIcon(boolean e){super(MainActivity.this);isEraser=e;}
            protected void onDraw(Canvas c){
                float x=getWidth()/2f,y=getHeight()/2f;
                q.setColor(erase==isEraser?Color.rgb(255,225,190):
                    Color.rgb(245,238,226));
                c.drawRoundRect(new RectF(x-dp(28),y-dp(25),x+dp(28),y+dp(25)),
                    dp(16),dp(16),q);
                if(isEraser){
                    q.setColor(Color.rgb(218,218,220));
                    c.drawRoundRect(new RectF(x-dp(13),y-dp(17),x+dp(13),y+dp(17)),
                        dp(5),dp(5),q);
                    q.setColor(Color.rgb(245,245,247));
                    c.drawRoundRect(new RectF(x-dp(13),y-dp(17),x+dp(13),y+dp(4)),
                        dp(5),dp(5),q);
                }else{
                    q.setColor(Color.rgb(226,226,228));
                    c.drawRoundRect(new RectF(x-dp(6),y-dp(11),x+dp(6),y+dp(17)),
                        dp(2),dp(2),q);
                    Path tip=new Path();
                    tip.moveTo(x-dp(6),y-dp(11));tip.lineTo(x,y-dp(19));
                    tip.lineTo(x+dp(6),y-dp(11));tip.close();
                    q.setColor(Color.rgb(235,207,169));c.drawPath(tip,q);
                    q.setColor(DARK);
                    Path lead=new Path();lead.moveTo(x,y-dp(19));
                    lead.lineTo(x-dp(2),y-dp(15));lead.lineTo(x+dp(2),y-dp(15));
                    lead.close();c.drawPath(lead,q);
                }
            }
        }
    }
}
