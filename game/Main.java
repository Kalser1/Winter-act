package io.github.kalser1.winteract;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.content.SharedPreferences;

public class Main extends Activity {
    Slope slope;
    public void onCreate(Bundle b) {
        super.onCreate(b);
        slope=new Slope();
        setContentView(slope);
    }
    protected void onPause() {
        slope.pause();
        super.onPause();
    }
    class Slope extends View {
        static final int MENU=0, RUN=1, PAUSE=2, END=3;
        static final int INK=0xff112440, WHITE=0xfff6fcff, GOLD=0xffffb934, MINT=0xff54eed0;
        final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        final Path path=new Path();
        final SharedPreferences prefs=getSharedPreferences("ski",0);
        final Typeface bold=Typeface.create("sans-serif-black",Typeface.BOLD);
        Race race=new Race();
        int state=MENU, best=prefs.getInt("best",0);
        float scale=1,h=640,base,clock,drag;
        long last;
        Shader sky;
        Slope() { super(Main.this); }
        protected void onSizeChanged(int w,int height,int oldW,int oldH) {
            scale=Math.min(w/360f,height/620f);
            h=height/scale;
            base=h-122;
            sky=new LinearGradient(0,0,0,base-320,
                new int[]{INK,0xff265881,0xff69dfd1},null,Shader.TileMode.CLAMP);
        }
        void box(Canvas c,float x,float y,float w,float ht,float r,int color) {
            p.setColor(color); c.drawRoundRect(x,y,x+w,y+ht,r,r,p);
        }
        void dot(Canvas c,float x,float y,float r,int color) {
            p.setColor(color); c.drawCircle(x,y,r,p);
        }
        void label(Canvas c,String s,float x,float y,float size,int color) {
            p.setTextSize(size); p.setTypeface(bold); p.setTextAlign(Paint.Align.CENTER);
            p.setColor(color); c.drawText(s,x,y,p);
        }
        void tri(Canvas c,float x,float y,float w,float ht,int color) {
            path.rewind(); path.moveTo(x,y); path.lineTo(x-w,y+ht);
            path.lineTo(x+w,y+ht); path.close(); p.setColor(color); c.drawPath(path,p);
        }
        void pine(Canvas c,float x,float y,float size) {
            c.save(); c.translate(x,y); c.scale(size,size);
            box(c,-20,-4,44,9,5,0x30326297);
            box(c,-4,-14,8,15,2,INK);
            for(int i=0;i<3;i++) {
                tri(c,0,-40-i*11,24-i*4,33-i*3,0xff125067);
                tri(c,-1,-41-i*11,18-i*3,22-i*2,0xff249690);
                tri(c,-1,-42-i*11,12-i*2,14-i,WHITE);
            }
            c.restore();
        }
        void star(Canvas c,float x,float y) {
            dot(c,x,y,19,0x55ffbe35);
            path.rewind();
            for(int i=0;i<10;i++) {
                double angle=i*Math.PI/5;
                int rad=i%2==0?15:8;
                float a=x+rad*(float)Math.sin(angle),b=y-rad*(float)Math.cos(angle);
                if(i==0) path.moveTo(a,b); else path.lineTo(a,b);
            }
            path.close(); p.setColor(0xffed810c); c.drawPath(path,p);
            c.save(); c.translate(0,-2); p.setColor(GOLD); c.drawPath(path,p); c.restore();
            dot(c,x-3,y-4,2,WHITE);
        }
        void skier(Canvas c) {
            c.save(); c.translate(race.x,base);
            if(race.shield) {
                dot(c,0,-13,33,0xff20c0b4); dot(c,0,-13,30,0xffb2fff3);
            }
            if(race.grace>0 && (int)(clock*12)%2==0) { c.restore(); return; }
            c.rotate(Math.max(-19,Math.min(19,(race.target-race.x)*.6f)));
            for(int side=-1;side<=1;side+=2) {
                box(c,side*7-3,-18,6,40,3,INK);
                box(c,side*7-3,10,6,8,3,0xffff5639);
                box(c,side*16-1,-12,2,25,1,INK);
                dot(c,side*15,-13,5,INK);
            }
            box(c,-12,-26,24,27,9,0xffef4038);
            box(c,-11,-11,22,4,1,GOLD);
            dot(c,0,-28,13,INK);
            box(c,-11,-31,22,8,4,MINT);
            box(c,-13,-39,26,9,4,0xffff643b);
            dot(c,0,-41,5,WHITE); c.restore();
        }
        void landscape(Canvas c) {
            p.setShader(sky); c.drawPaint(p); p.setShader(null);
            float horizon=base-350;
            dot(c,268,horizon-79,35,0x25ffffff);
            dot(c,268,horizon-79,25,0xffffedbc);
            for(int i=0;i<5;i++) {
                float x=i*96-10,y=horizon-65-(i*37%56);
                tri(c,x,y,120,140,0xff4d83a5);
                tri(c,x,y,34,40,0xffc8eeff);
            }
            box(c,-500,horizon,1360,700,0,0xffd8effc);
            for(int i=0;i<20;i++) pine(c,i*20-10,horizon+6,.38f);
            for(int i=0;i<36;i++) {
                float y=horizon+((i*79+race.meters*10)%540);
                box(c,i*137%360,y,3,11,2,0xffbfdff6);
            }
            for(int i=0;i<8;i++) {
                float y=horizon+35+(i*74+race.meters*10)%592;
                pine(c,0,y,.85f); pine(c,360,y+20,.85f);
            }
            for(int i=race.items.size()-1;i>=0;i--) {
                Race.Item a=race.items.get(i);
                if(a.y < -350 || (a.used && a.star)) continue;
                float y=base+a.y;
                if(a.star) star(c,a.x,y); else pine(c,a.x,y,1);
            }
            skier(c);
            for(int i=0;i<65;i++)
                dot(c,(i*71+clock*9)%360,(i*113+clock*(23+i%27))%h,i%3*.55f+.6f,0xbbffffff);
        }
        void pause() { if(state==RUN) state=PAUSE; }
        protected void onDraw(Canvas c) {
            long now=System.nanoTime();
            float dt=Math.min(.033f,(now-last)/1e9f);
            last=now; clock+=dt;
            if(state==RUN) {
                race.step(dt);
                if(race.done()) {
                    state=END;
                    best=Math.max(best,race.score());
                    prefs.edit().putInt("best",best).apply();
                }
            }
            c.drawColor(INK); c.save();
            c.translate((getWidth()-360*scale)/2,0); c.scale(scale,scale);
            c.clipRect(0,0,360,h);
            landscape(c);
            if(state==RUN) {
                box(c,12,38,336,58,18,INK);
                label(c,race.score()+"",63,74,23,WHITE);
                star(c,124,67); label(c,""+race.stars,155,74,18,GOLD);
                for(int i=0;i<3;i++) dot(c,204+i*21,67,7,i<race.lives?0xffff6452:0xff455473);
                box(c,299,57,6,20,2,WHITE); box(c,310,57,6,20,2,WHITE);
                box(c,22,103,316,5,2,0x99344762);
                box(c,22,103,316*race.meters/Race.FINISH,5,2,MINT);
                label(c,(int)race.meters+" / 1500 м",180,130,14,WHITE);
                if(race.meters<70 || race.shield)
                    label(c,race.shield?"ЩИТ АКТИВЕН":"←   ВЕДИ ПАЛЬЦЕМ   →",180,h-60,16,INK);
            } else {
                float y=h*.5f-196;
                box(c,22,y,316,376,32,0xf9112440);
                star(c,180,y+38);
                if(state==MENU) {
                    label(c,"ВИНТЕР",180,y+100,50,WHITE);
                    label(c,"А К Т",180,y+145,42,MINT);
                    label(c,"Пройди 1500 м между елями",180,y+185,16,WHITE);
                    label(c,"5 звёзд дают щит",180,y+212,16,GOLD);
                } else {
                    label(c,state==PAUSE?"ПАУЗА":race.lives>0?"ФИНИШ!":"СХОД",180,y+102,38,MINT);
                    label(c,race.score()+" очк.",180,y+158,34,WHITE);
                    label(c,(int)race.meters+" м    •    "+race.stars+" ★",180,y+209,19,GOLD);
                }
                label(c,"РЕКОРД   "+best,180,y+252,15,WHITE);
                box(c,48,y+280,264,66,22,MINT);
                label(c,state==PAUSE?"ПРОДОЛЖИТЬ":state==END?"ЕЩЁ РАЗ":"НА СТАРТ",180,y+321,21,INK);
            }
            c.restore(); postInvalidateOnAnimation();
        }
        public boolean onTouchEvent(MotionEvent e) {
            float x=(e.getX()-getWidth()/2f)/scale+180,y=e.getY()/scale;
            if(e.getActionMasked()==MotionEvent.ACTION_DOWN) {
                if(state!=RUN) {
                    if(x<48 || x>312 || y<h*.5f+84 || y>h*.5f+150) return true;
                    if(state!=PAUSE) race=new Race();
                    state=RUN;
                } else if(x>275 && y<106) { pause(); return true; }
                drag=race.x-x;
            } else if(state==RUN && e.getActionMasked()==MotionEvent.ACTION_MOVE)
                race.target=Math.max(24,Math.min(336,x+drag));
            return true;
        }
    }
}