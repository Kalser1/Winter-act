package io.github.kalser1.winteract;

import java.util.*;

class Race {
    static final int FINISH = 1500;
    static class Item {
        float x, y;
        boolean star, used;
        Item(float x, float y, boolean star) {
            this.x=x; this.y=y; this.star=star;
        }
    }
    final ArrayList<Item> items = new ArrayList<>();
    final Random rng = new Random();
    float x=180, target=x, meters, gap=90, grace;
    int lives=3, stars, lane=2;
    boolean shield;
    int score() { return (int)meters + stars*25 + (meters>=FINISH ? lives*100 : 0); }
    boolean done() { return lives==0 || meters>=FINISH; }

    void row() {
        // The next safe lane is at most one lane away.
        lane=Math.max(0,Math.min(4,lane+rng.nextInt(3)-1));
        int open=(lane+1+rng.nextInt(4))%5;
        for(int i=0;i<5;i++)
            if(i==lane || (i!=open && (meters>600 || rng.nextBoolean())))
                items.add(new Item(44+68*i,-500,i==lane));
    }
    void step(float dt) {
        if(done()) return;
        float travel=(180+meters*.15f)*dt;
        meters=Math.min(FINISH,meters+travel/10);
        x+=Math.max(-520*dt,Math.min(520*dt,target-x));
        grace=Math.max(0,grace-dt);
        gap-=travel;
        if(gap<=0) { row(); gap+=175; }
        for(int i=items.size()-1;i>=0;i--) {
            Item a=items.get(i);
            a.y+=travel;
            if(a.y>400) { items.remove(i); continue; }
            if(a.used || Math.abs(a.y)>16 || Math.abs(a.x-x)>(a.star?29:22)) continue;
            a.used=true;
            if(a.star) {
                stars++;
                if(stars%5==0) shield=true;
            } else if(grace<=0) {
                if(shield) shield=false; else lives--;
                grace=1.2f;
            }
        }
    }
}