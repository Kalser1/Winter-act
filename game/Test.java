package io.github.kalser1.winteract;
class Test {
    static void check(boolean ok) { if(!ok) throw new AssertionError(); }
    public static void main(String[] args) {
        Race r=new Race();
        for(int i=0;i<5;i++) r.items.add(new Race.Item(180,0,true));
        r.step(.01f);
        check(r.shield && r.score()==125);
        r.items.add(new Race.Item(180,0,false));
        r.step(.01f);
        check(!r.shield && r.lives==3);
        for(int i=0;i<3;i++) {
            r.grace=0;
            r.items.add(new Race.Item(180,0,false));
            r.step(.01f);
        }
        check(r.done() && r.lives==0);
        r=new Race();
        r.rng.setSeed(11);
        for(int i=0;i<6000 && !r.done();i++) {
            for(Race.Item a:r.items) if(a.star && a.y < -30) { r.target=a.x; break; }
            r.step(1f/60);
        }
        check(r.meters==1500 && r.lives==3 && r.stars>75);
    }
}