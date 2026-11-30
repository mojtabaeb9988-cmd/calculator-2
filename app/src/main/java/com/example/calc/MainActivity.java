
package com.example.calc;

import android.app.*;
import android.os.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.view.animation.*;
import android.widget.*;
import android.animation.*;
import java.util.*;

public class MainActivity extends Activity {
    final int BG=Color.rgb(255,251,245);
    final int BUTTON=Color.rgb(255,253,248);
    final int DARK=Color.rgb(39,47,64);
    final int ORANGE=Color.rgb(255,120,20);
    final int DEEP=Color.rgb(195,65,5);
    final int LIGHT=Color.rgb(255,160,35);

    String input="0",expression="",op="";
    double first=0;
    boolean fresh=false,finished=false,ai=false;
    TextView display;
    HorizontalScrollView scroll;
    FrameLayout pages;
    View calculator;
    InkPage ink;
    SwitchBar bar;
    ArrayList<String> history=new ArrayList<>();

    int dp(float v){
        return (int)(v*getResources().getDisplayMetrics().density+.5f);
    }

    public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(1);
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
        LinearLayout.LayoutParams lp=
            new LinearLayout.LayoutParams(-1,dp(76));
        lp.setMargins(dp(18),dp(4),dp(18),dp(10));
        root.addView(bar,lp);
        setContentView(root);
    }

    View makeCalculator(){
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(1);
        LinearLayout upper=new LinearLayout(this);
        upper.setOrientation(1);
        LinearLayout tools=new LinearLayout(this);
        Button h=smallButton("↶");
        Button s=smallButton("⚙");
        h.setOnClickListener(v->showHistory());
        s.setOnClickListener(v->showSettings());
        tools.addView(h,new LinearLayout.LayoutParams(dp(52),dp(48)));
        tools.addView(new Space(this),new LinearLayout.LayoutParams(0,1,1));
        tools.addView(s,new LinearLayout.LayoutParams(dp(52),dp(48)));
        upper.addView(tools);
        scroll=new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        display=new TextView(this);
        display.setText("0");
        display.setTextColor(DARK);
        display.setTextSize(42);
        display.setSingleLine();
        display.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        display.setTextDirection(View.TEXT_DIRECTION_LTR);
        display.setTypeface(Typeface.create("sans-serif-medium",0));
        scroll.addView(display,new FrameLayout.LayoutParams(-2,-1));
        upper.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        box.addView(upper,new LinearLayout.LayoutParams(-1,0,34));
        box.addView(new Keypad(),new LinearLayout.LayoutParams(-1,0,57));
        Signature sig=new Signature();
        box.addView(sig,new LinearLayout.LayoutParams(-1,0,5));
        box.addView(new Space(this),new LinearLayout.LayoutParams(-1,0,4));
        return box;
    }

    GradientDrawable rounded(int color,int radius){
        GradientDrawable d=new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    Button smallButton(String t){
        Button b=new Button(this);
        b.setText(t);
        b.setTextColor(DARK);
        b.setTextSize(23);
        b.setBackground(rounded(BUTTON,22));
        return b;
    }

    class Signature extends View{
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        Signature(){super(MainActivity.this);}
        protected void onDraw(Canvas c){
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(dp(18));
            p.setTypeface(Typeface.create("sans-serif-medium",1));
            p.setShader(new LinearGradient(0,0,getWidth(),getHeight(),
                DEEP,LIGHT,Shader.TileMode.CLAMP));
            Paint.FontMetrics f=p.getFontMetrics();
            c.drawText("MOJTABA",getWidth()/2f,
                getHeight()/2f-(f.ascent+f.descent)/2,p);
        }
    }

    String[][] keys={
        {"AC","⌫","%","÷"},{"7","8","9","×"},
        {"4","5","6","−"},{"1","2","3","+"},{"0",".","="}
    };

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
            for(int r=0;r<5;r++)
                for(int j=0;j<keys[r].length;j++)
                    if(rect(r,j).contains(x,y))return keys[r][j];
            return "";
        }
        boolean operator(String s){return "+−×÷".contains(s);}
        protected void onDraw(Canvas c){
            RectF board=new RectF(dp(5),dp(2),
                getWidth()-dp(5),getHeight()-dp(2));
            p.setColor(Color.rgb(247,240,228));
            p.setShadowLayer(dp(8),0,dp(3),Color.argb(65,105,90,75));
            c.drawRoundRect(board,dp(24),dp(24),p);
            p.clearShadowLayer();
            p.setShader(new LinearGradient(0,0,0,getHeight(),
                Color.rgb(255,252,245),Color.rgb(239,230,215),
                Shader.TileMode.CLAMP));
            c.drawRoundRect(board,dp(24),dp(24),p);
            for(int r=0;r<5;r++)for(int j=0;j<keys[r].length;j++){
                String s=keys[r][j];
                RectF a=rect(r,j);
                p.reset();p.setAntiAlias(true);
                p.setColor(BUTTON);
                p.setShadowLayer(dp(12),dp(3),dp(5),
                    Color.argb(135,100,110,135));
                c.drawRoundRect(a,a.height()/2,a.height()/2,p);
                p.clearShadowLayer();
                if(s.equals("="))
                    p.setShader(new LinearGradient(a.left,a.top,a.right,a.bottom,
                        ORANGE,LIGHT,Shader.TileMode.CLAMP));
                else p.setColor(BUTTON);
                c.drawRoundRect(a,a.height()/2,a.height()/2,p);
                p.setShader(null);
                p.setTextAlign(Paint.Align.CENTER);
                p.setTypeface(Typeface.create("sans-serif-medium",0));
                p.setTextSize(a.height()*(s.matches("[0-9]")?.70f:.55f));
                if(s.equals("="))p.setColor(Color.WHITE);
                else if(operator(s))
                    p.setShader(new LinearGradient(a.left,a.top,a.right,a.bottom,
                        DEEP,LIGHT,Shader.TileMode.CLAMP));
                else p.setColor(DARK);
                Paint.FontMetrics f=p.getFontMetrics();
                c.drawText(s,a.centerX(),a.centerY()-(f.ascent+f.descent)/2,p);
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

    String fmt(double n){
        if(Double.isNaN(n)||Double.isInfinite(n))return "خطا";
        if(n==(long)n)return Long.toString((long)n);
        return Double.toString(n);
    }
    double calc(double a,double b,String o){
        if(o.equals("+"))return a+b;
        if(o.equals("−"))return a-b;
        if(o.equals("×"))return a*b;
        if(o.equals("÷"))return b==0?Double.NaN:a/b;
        return b;
    }
    void update(){
        display.setText(expression+input);
        display.setTextSize((expression+input).length()>24?30:42);
        scroll.post(()->scroll.fullScroll(View.FOCUS_RIGHT));
    }
    void press(String k){
        try{
            if(k.equals("AC")){
                input="0";expression="";op="";first=0;
                fresh=false;finished=false;
            }else if(k.equals("⌫")){
                if(finished||input.equals("خطا")){
                    input="0";expression="";op="";fresh=false;finished=false;
                }else if(fresh){
                    fresh=false;
                    if(expression.length()>=3){
                        expression=expression.substring(0,expression.length()-3);
                        op="";
                    }
                }else input=input.length()>1?
                    input.substring(0,input.length()-1):"0";
            }else if(k.matches("[0-9]")||k.equals(".")){
                if(finished||input.equals("خطا")){
                    expression="";op="";fresh=true;finished=false;
                }
                if(fresh||input.equals("0")){
                    input=k.equals(".")?"0.":k;fresh=false;
                }else if(!k.equals(".")||!input.contains("."))input+=k;
            }else if(k.equals("%")){
                input=fmt(Double.parseDouble(input)/100);
            }else if(k.equals("=")){
                if(!op.isEmpty()&&!fresh){
                    String full=expression+input;
                    input=fmt(calc(first,Double.parseDouble(input),op));
                    history.add(full+" = "+input);
                    expression=full+" = ";op="";fresh=true;finished=true;
                }
            }else{
                if(finished){expression="";op="";finished=false;fresh=false;}
                if(fresh&&!op.isEmpty()){
                    expression=expression.substring(0,expression.length()-3)+" "+k+" ";
                }else{
                    double n=Double.parseDouble(input);
                    first=op.isEmpty()?n:calc(first,n,op);
                    expression+=input+" "+k+" ";
                }
                op=k;fresh=true;
            }
        }catch(Exception ignored){}
        update();
    }

    // پنجره‌های هماهنگ با تم
    void showHistory(){
        themedDialog(false);
    }
    void showSettings(){
        themedDialog(true);
    }
    void themedDialog(boolean settings){
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(1);
        box.setPadding(dp(20),dp(18),dp(20),dp(12));
        box.setBackground(rounded(BUTTON,24));
        TextView title=new TextView(this);
        title.setText(settings?"تنظیمات":"تاریخچه");
        title.setTextColor(DARK);title.setTextSize(23);
        title.setGravity(Gravity.CENTER);
        box.addView(title);
        TextView content=new TextView(this);
        content.setTextColor(DARK);content.setTextSize(16);
        content.setGravity(Gravity.RIGHT);
        content.setPadding(0,dp(14),0,dp(14));
        if(settings)content.setText("ماشین‌حساب • نسخه ۱");
        else content.setText(history.isEmpty()?"هنوز محاسبه‌ای ثبت نشده":
            android.text.TextUtils.join("\n\n",history));
        box.addView(content);
        AlertDialog d=new AlertDialog.Builder(this).setView(box).create();
        if(settings){
            Button clear=smallButton("پاک کردن تاریخچه");
            clear.setTextSize(15);
            clear.setOnClickListener(v->{history.clear();d.dismiss();});
            box.addView(clear);
        }
        Button close=smallButton("بستن");
        close.setTextSize(15);
        close.setOnClickListener(v->d.dismiss());
        box.addView(close);
        d.show();
        if(d.getWindow()!=null)
            d.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
    }

    void switchPage(boolean next){
        if(ai==next)return;
        ai=next;
        View from=next?calculator:ink;
        View to=next?ink:calculator;
        float sign=next?1:-1;
        to.setVisibility(View.VISIBLE);
        to.setPivotX(next?0:pages.getWidth());
        to.setPivotY(pages.getHeight()/2f);
        to.setRotationY(-sign*90);
        from.animate().cancel();to.animate().cancel();
        from.setPivotX(next?pages.getWidth():0);
        from.animate().rotationY(sign*90).setDuration(200)
            .withEndAction(()->{
                from.setVisibility(View.GONE);
                to.animate().rotationY(0).setDuration(240)
                    .setInterpolator(new DecelerateInterpolator()).start();
            }).start();
    }

    class SwitchBar extends View{
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        float pos=0,stretch=0,lastX;
        ValueAnimator anim;
        SwitchBar(){super(MainActivity.this);}
        protected void onDraw(Canvas c){
            float w=getWidth(),h=getHeight(),half=w/2f;
            p.setColor(Color.rgb(239,230,215));
            c.drawRoundRect(new RectF(0,0,w,h),h/2,h/2,p);
            float extra=dp(10)*stretch;
            RectF bubble=new RectF(pos*half+dp(4)-extra,dp(4),
                (pos+1)*half-dp(4)+extra,h-dp(4));
            p.setShader(new LinearGradient(bubble.left,0,bubble.right,h,
                Color.rgb(255,232,204),Color.rgb(255,196,142),
                Shader.TileMode.CLAMP));
            c.drawRoundRect(bubble,h/2,h/2,p);
            p.setShader(null);p.setColor(DARK);
            p.setTextAlign(Paint.Align.CENTER);p.setTextSize(dp(14));
            c.drawText("Calculator",half/2,h*.79f,p);
            c.drawText("AI",half*1.5f,h*.79f,p);
            p.setTextSize(dp(20));
            c.drawText("▦",half/2,h*.40f,p);
            c.drawText("✦",half*1.5f,h*.40f,p);
        }
        public boolean onTouchEvent(MotionEvent e){
            int a=e.getActionMasked();
            if(a==0){
                if(anim!=null)anim.cancel();
                lastX=e.getX();stretch=0;
            }else if(a==2){
                stretch=Math.min(1,Math.abs(e.getX()-lastX)/dp(35));
                pos=Math.max(0,Math.min(1,e.getX()/getWidth()*2-.5f));
                lastX=e.getX();invalidate();
            }else if(a==1||a==3){
                boolean next=e.getX()>getWidth()/2f;
                switchPage(next);
                anim=ValueAnimator.ofFloat(pos,next?1:0);
                anim.setDuration(220);
                anim.setInterpolator(new DecelerateInterpolator());
                anim.addUpdateListener(v->{
                    pos=(float)v.getAnimatedValue();
                    stretch=1-v.getAnimatedFraction();invalidate();
                });
                anim.start();
            }
            return true;
        }
    }

    // صفحه دست‌خط و تشخیص
    class InkPage extends LinearLayout{
        ArrayList<Path> strokes=new ArrayList<>();
        ArrayList<Boolean> erased=new ArrayList<>();
        Path current;
        boolean erase=false;
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        View paper;

        InkPage(){
            super(MainActivity.this);
            setOrientation(1);setBackgroundColor(Color.WHITE);
            TextView title=new TextView(MainActivity.this);
            title.setText("✦  AI");
            title.setTextColor(DARK);title.setTextSize(23);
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
                    for(int i=0;i<strokes.size();i++)
                        drawStroke(c,strokes.get(i),erased.get(i));
                    if(current!=null)drawStroke(c,current,erase);
                    c.restoreToCount(layer);
                }
                public boolean onTouchEvent(MotionEvent e){
                    int a=e.getActionMasked();
                    if(a==0){
                        current=new Path();current.moveTo(e.getX(),e.getY());
                    }else if(a==2&&current!=null){
                        current.lineTo(e.getX(),e.getY());
                    }else if(a==1&&current!=null){
                        current.lineTo(e.getX(),e.getY());
                        strokes.add(current);erased.add(erase);current=null;
                    }else if(a==3)current=null;
                    invalidate();return true;
                }
            };
            addView(paper,new LayoutParams(-1,0,1));
            LinearLayout tools=new LinearLayout(MainActivity.this);
            tools.setGravity(Gravity.CENTER);
            Button pencil=smallButton("✎");
            Button rubber=smallButton("▰");
            Button equal=smallButton("=");
            pencil.setOnClickListener(v->erase=false);
            rubber.setOnClickListener(v->erase=true);
            equal.setOnClickListener(v->recognize());
            tools.addView(pencil,new LayoutParams(dp(82),dp(60)));
            tools.addView(rubber,new LayoutParams(dp(82),dp(60)));
            tools.addView(equal,new LayoutParams(dp(82),dp(60)));
            addView(tools,new LayoutParams(-1,dp(72)));
        }
        void drawStroke(Canvas c,Path path,boolean rub){
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
            p.setStrokeWidth(dp(rub?24:2.5f));
            p.setColor(DARK);
            p.setXfermode(rub?new PorterDuffXfermode(PorterDuff.Mode.CLEAR):null);
            c.drawPath(path,p);p.setXfermode(null);
        }

        // تشخیص با مقایسه شکل نوشته با الگوهای تصویری
        void recognize(){
            if(strokes.isEmpty())return;
            Bitmap bmp=Bitmap.createBitmap(320,100,Bitmap.Config.ARGB_8888);
            Canvas c=new Canvas(bmp);
            RectF bounds=new RectF();
            boolean has=false;
            for(int i=0;i<strokes.size();i++){
                if(erased.get(i)){
                    Paint ep=new Paint(Paint.ANTI_ALIAS_FLAG);
                    ep.setStyle(Paint.Style.STROKE);
                    ep.setStrokeWidth(24*getResources().getDisplayMetrics().density);
                    ep.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
                    c.drawPath(strokes.get(i),ep);
                }else{
                    RectF b=new RectF();strokes.get(i).computeBounds(b,true);
                    if(!has){bounds.set(b);has=true;}else bounds.union(b);
                }
            }
            if(!has||bounds.width()<1||bounds.height()<1)return;
            Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
            pen.setStyle(Paint.Style.STROKE);pen.setColor(Color.BLACK);
            pen.setStrokeCap(Paint.Cap.ROUND);
            pen.setStrokeWidth(3);
            float sx=300/bounds.width(),sy=80/bounds.height();
            c.translate(10-bounds.left*sx,10-bounds.top*sy);
            c.scale(sx,sy);
            for(int i=0;i<strokes.size();i++)
                if(!erased.get(i))c.drawPath(strokes.get(i),pen);

            // تشخیص نویسه‌ها با تقسیم‌بندی افقی
            int[] pixels=new int[320*100];
            bmp.getPixels(pixels,0,320,0,0,320,100);
            ArrayList<int[]> segments=new ArrayList<>();
            int start=-1;
            for(int x=0;x<=319;x++){
                boolean ink=false;
                for(int y=0;y<100;y++)
                    if((pixels[y*320+x]>>>24)>40){ink=true;break;}
                if(ink&&start<0)start=x;
                if(!ink&&start>=0){segments.add(new int[]{start,x});start=-1;}
            }
            StringBuilder result=new StringBuilder();
            String chars="0123456789+−×÷.";
            for(int[] seg:segments){
                float best=Float.MAX_VALUE;char chosen='?';
                for(char ch:chars.toCharArray()){
                    float score=match(pixels,seg,ch);
                    if(score<best){best=score;chosen=ch;}
                }
                result.append(chosen);
            }
            try{
                double answer=evaluate(result.toString());
                String out=fmt(answer);
                if(out.equals("خطا"))throw new Exception();
                Toast.makeText(MainActivity.this,
                    result+" = "+out,Toast.LENGTH_LONG).show();
                strokes.clear();erased.clear();
                Paint text=new Paint(Paint.ANTI_ALIAS_FLAG);
                text.setStyle(Paint.Style.FILL);text.setColor(DARK);
                text.setTextSize(dp(36));
                // تبدیل نتیجه به مسیر قابل نمایش
                Path path=new Path();
                text.getTextPath(result+" = "+out,0,
                    (result+" = "+out).length(),dp(12),dp(65),path);
                strokes.add(path);erased.add(false);
                paper.invalidate();
            }catch(Exception ex){
                Toast.makeText(MainActivity.this,
                    "عدد یا عملگر را واضح‌تر بنویسید",Toast.LENGTH_SHORT).show();
            }
        }
        float match(int[] pixels,int[] seg,char ch){
            Bitmap b=Bitmap.createBitmap(48,64,Bitmap.Config.ARGB_8888);
            Canvas c=new Canvas(b);
            Paint q=new Paint(Paint.ANTI_ALIAS_FLAG);
            q.setColor(Color.BLACK);q.setTextSize(55);
            q.setTextAlign(Paint.Align.CENTER);
            c.drawText(String.valueOf(ch),24,55,q);
            float error=0;
            for(int y=0;y<64;y++)for(int x=0;x<48;x++){
                int xx=seg[0]+x*(seg[1]-seg[0])/48;
                int yy=y*100/64;
                boolean a=(pixels[yy*320+Math.min(319,xx)]>>>24)>40;
                boolean z=(b.getPixel(x,y)>>>24)>40;
                if(a!=z)error++;
            }
            b.recycle();return error;
        }
        double evaluate(String s){
            // محاسبه با اولویت ضرب و تقسیم
            ArrayList<Double> nums=new ArrayList<>();
            ArrayList<Character> ops=new ArrayList<>();
            StringBuilder n=new StringBuilder();
            for(char ch:s.toCharArray()){
                if(Character.isDigit(ch)||ch=='.')n.append(ch);
                else{
                    if(n.length()==0)throw new RuntimeException();
                    nums.add(Double.parseDouble(n.toString()));
                    n.setLength(0);ops.add(ch);
                }
            }
            if(n.length()==0)throw new RuntimeException();
            nums.add(Double.parseDouble(n.toString()));
            for(int i=0;i<ops.size();){
                char o=ops.get(i);
                if(o=='×'||o=='÷'){
                    double v=calc(nums.get(i),nums.get(i+1),String.valueOf(o));
                    nums.set(i,v);nums.remove(i+1);ops.remove(i);
                }else i++;
            }
            double v=nums.get(0);
            for(int i=0;i<ops.size();i++)
                v=calc(v,nums.get(i+1),String.valueOf(ops.get(i)));
            return v;
        }
    }
}
