import javax.microedition.lcdui.*;

final class Glitter implements Runnable {
    private static final int[] DX={-6,9,16,6,-11,-16};
    private static final int[] DY={-16,-11,2,15,12,-3};
    private int x,y;
    private long start;
    private Canvas target;
    private boolean running;

    synchronized void touch(Canvas screen,int px,int py) {
        x=px;
        y=py;
        start=System.currentTimeMillis();
        target=screen;
        screen.repaint();
        // La lune dispose déjà de sa propre boucle de rendu.
        if (!(screen instanceof Moon) && !running) {
            running=true;
            new Thread(this).start();
        }
    }

    public void run() {
        while(true) {
            try { Thread.sleep(42); } catch(InterruptedException ignored) {}
            Canvas screen;
            int left,top;
            boolean done;
            synchronized(this) {
                screen=target;
                left=x-32;
                top=y-32;
                done=System.currentTimeMillis()-start>=420 || screen instanceof Moon;
                if(done) running=false;
            }
            screen.repaint(Math.max(0,left),Math.max(0,top),64,64);
            if(done) return;
        }
    }

    void paint(Graphics g,Canvas screen) {
        if(screen==target) draw(g,x,y,System.currentTimeMillis()-start);
    }

    static void draw(Graphics g,int x,int y,long age) {
        if(age<0 || age>=420) return;
        int f=(int)age/42;
        for(int i=0;i<6;i++) {
            int size=4-((f+i%3)/3);
            if(size<=0) continue;
            int d=5+2*f;
            int px=x+DX[i]*d/16, py=y+DY[i]*d/16-f/2;
            g.setColor((i&1)==0 ? 0xffffff : 0xffd57a);
            g.drawLine(px-size,py,px+size,py);
            g.drawLine(px,py-size,px,py+size);
            if(size>=3) g.fillRect(px-1,py-1,3,3);
        }
    }
}
