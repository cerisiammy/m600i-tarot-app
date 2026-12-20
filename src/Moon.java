import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Random;
import javax.microedition.lcdui.*;

final class Moon extends Canvas implements Runnable {
    private final int SKY,GOLD,IVORY,outline;
    private static final int[] COS={256,255,252,247,241,232,222,210,196,181,165,147,128,108,88,66,44,22,0,-22,-44,-66,-88,-108,-128,-147,-165,-181,-196,-210,-222,-232,-241,-247,-252,-255,-256,-255,-252,-247,-241,-232,-222,-210,-196,-181,-165,-147,-128,-108,-88,-66,-44,-22,0,22,44,66,88,108,128,147,165,181,196,210,222,232,241,247,252,255};
    private static final int[] WAVE={0,24,48,69,90,108,124,138,150,159,166,171,173,173,171,167,163,159,155,151,148,144,140,136,132,129,125,121,118,114,111,107,104,100,97,93,90,86,83,80,77,73,70,67,64,61,58,55,52,49,46,43,41,38,35,33,30,28,25,23,20,18,16,14,12,10,8,6,5,3,2,1};
    private final Tarot app;
    private final Glitter glitter=new Glitter();
    private final Display display;
    private final int count;
    private final Font small=Font.getFont(Font.FACE_SYSTEM,Font.STYLE_PLAIN,Font.SIZE_SMALL);
    private final Font title=Font.getFont(Font.FACE_SYSTEM,Font.STYLE_PLAIN,Font.SIZE_MEDIUM);
    private final byte[] texture=new byte[10000];
    private final int[] pixels=new int[10000];
    private final int[] half=new int[100];
    private final Random stars=new Random(600);
    private boolean held,closed,queued;
    private Thread clock;
    private long previous,elapsed;

    Moon(Tarot app,Display display,int count) {
        this.app=app; int t=app.book.theme; SKY=Spread.sky[t]; GOLD=Spread.accents[t]; IVORY=Spread.ink[t]; outline=Spread.line[t];
        this.display=display;
        this.count=count;
        for(int y=0;y<100;y++){
            int v=2*y-99;
            half[y]=(int)Math.sqrt(10000-v*v);
        }
        try {
            InputStream in=getClass().getResourceAsStream("/art/moon.bin");
            if(in==null) throw new IOException();
            try { new DataInputStream(in).readFully(texture); }
            finally { in.close(); }
        } catch(IOException missing) {
            for(int i=0;i<texture.length;i++) texture[i]=(byte)205;
        }
    }

    protected void showNotify(){ resume(); }
    protected void hideNotify(){ suspend(); }

    synchronized void resume(){
        if(closed || clock!=null) return;
        previous=System.currentTimeMillis();
        clock=new Pulse(this);
        clock.start();
    }

    synchronized void suspend(){
        clock=null;
        held=false;
    }

    synchronized void cancel(){
        closed=true;
        suspend();
    }

    // Un seul rappel en attente, même si le rendu prend plus de 83 ms.
    private static final class Pulse extends Thread {
        private final Moon moon;
        Pulse(Moon m){moon=m;}
        public void run(){
            while(true){
                try { Thread.sleep(83); } catch(InterruptedException e){return;}
                synchronized(moon){
                    if(moon.clock!=this) return;
                    if(moon.queued) continue;
                    moon.queued=true;
                }
                moon.display.callSerially(moon);
            }
        }
    }

    public void run(){
        synchronized(this){
            queued=false;
            if(clock==null || closed) return;
        }
        advance(System.currentTimeMillis());
    }

    void advance(long now){
        if(closed) return;
        elapsed+=Math.max(0L,now-previous);
        previous=now;
        if(elapsed>=6000 && !held){
            cancel();
            app.reveal(this,count);
        } else repaint();
    }

    private int centerY(){return getHeight()*149/320;}
    protected void pointerPressed(int x,int y){
        glitter.touch(this,x,y);
        app.sparkle();
        int dx=x-getWidth()/2,dy=y-centerY();
        held=dx*dx+dy*dy<=53*53;
    }
    protected void pointerReleased(int x,int y){held=false;}
    protected void keyPressed(int key){
        if(key==-11){app.backKey(this);return;}
        app.sparkle();}

    // Frontière de l'ombre sur chaque ligne du disque, en virgule fixe.
    private void disk(Graphics g,int x,int y,int frame){
        int k=0;
        for(int row=0;row<100;row++){
            int h=half[row];
            int edge=h*COS[frame];
            for(int u=-99;u<=99;u+=2){
                int m=texture[k]&255;
                if(u < -h || u > h) pixels[k++]=SKY;
                else {
                    int d=edge+(frame<36 ? -u : u)*256;
                    int light=d>=512?256:d<=-512?0:(d+512)>>2;
                    int tone=(m*(28+((190*light)>>8)))>>8;
                    int r=13+tone+((19*light)>>8);
                    int green=18+tone+((11*light)>>8);
                    pixels[k++]=(r<<16)|(green<<8)|(43+((tone*235)>>8));
                }
            }
        }
        g.drawRGB(pixels,0,100,x-50,y-50,100,100,false);
    }

    private void star(Graphics g,int x,int y,int r,int color){
        g.setColor(color);
        g.drawLine(x-r,y,x+r,y);
        g.drawLine(x,y-r,x,y+r);
        g.fillRect(x-1,y-1,3,3);
    }

    protected void paint(Graphics g){
        int w=getWidth(),h=getHeight(),x=w/2,y=centerY();
        int f=(int)((elapsed%6000)*72/6000);
        int anchor=Graphics.TOP|Graphics.HCENTER;
        g.setColor(SKY);
        g.fillRect(0,0,w,h);
        stars.setSeed(600);
        for(int i=0;i<65;i++){
            int sx=stars.nextInt(w),sy=stars.nextInt(h);
            if(sy<h/5 || sy>h*3/4) continue;
            int c=110+COS[(f+i*17)%72]/5;
            if(i%11==0)star(g,sx,sy,4,Spread.blend(SKY,GOLD,c));
            else {g.setColor(Spread.blend(SKY,GOLD,c));g.fillRect(sx,sy,1,1);}
        }
        disk(g,x,y,f);
        g.setColor(GOLD);
        g.drawArc(x-50,y-50,100,100,0,360);
        g.setColor(outline);
        g.drawArc(x-55,y-55,110,110,0,360);
        int textY=Math.max(1,Math.min(h/10,y-61-title.getHeight()));
        int bottom=Math.min(h-small.getHeight()*2-15,Math.max(y+64,h*248/320));
        g.clipRect(0,textY+title.getHeight(),w,Math.max(0,bottom-textY-title.getHeight()));
        for(int j=0;j<3;j++){
            int p=(f+24*j)%72,r=p*132/72;
            if(r==0) continue;
            int c=WAVE[p];
            g.setColor(r<=50 ? (80+c)*0x010101 : Spread.blend(SKY,0xffffff,c));
            g.drawArc(x-r,y-r,2*r,2*r,0,360);
        }
        g.setClip(0,0,w,h);
        star(g,x,y-60,4,GOLD);
        star(g,x,y+60,4,GOLD);
        if(textY>=17){
            g.setColor(outline);
            g.drawLine(x-55,textY-10,x-14,textY-10);
            g.drawLine(x+14,textY-10,x+55,textY-10);
            star(g,x,textY-10,6,GOLD);
        }
        g.setColor(IVORY);
        String prompt="Pense à ta question";
        g.setFont(title.stringWidth(prompt)<w ? title : small);
        g.drawString(prompt,x,textY,anchor);
        g.setFont(small);
        g.drawString("Maintiens la lune",x,bottom,anchor);
        g.setColor(IVORY);
        g.drawString("pour prendre ton temps",x,bottom+small.getHeight(),anchor);
        for(int j=0;j<7;j++) star(g,x-48+j*16,h-10,3,j*72<=f*7?GOLD:outline);
        glitter.paint(g,this);
    }
}

