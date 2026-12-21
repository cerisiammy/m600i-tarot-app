import javax.microedition.lcdui.*;

final class Boot extends Canvas implements Runnable {
    private final Tarot app;
    private volatile int stage;
    private boolean started;
    private static final String[] steps={"Ouverture de Tarot","Préférences","Journal","Préparation du son"};
    Boot(Tarot app){this.app=app;setFullScreenMode(true);}
    protected void showNotify(){
        repaint();
        if(!started){started=true;new Thread(this).start();}
    }
    void progress(int value){stage=value;repaint();}
    public void run(){
        long start=System.currentTimeMillis();
        app.loadData(this);
        progress(3);
        long rest=850-(System.currentTimeMillis()-start);
        if(rest>0)try{Thread.sleep(rest);}catch(InterruptedException ignored){}
        app.ready();
    }
    protected void paint(Graphics g){
        int w=getWidth(),h=getHeight(),cx=w/2,cy=h/2,t=4,anchor=Graphics.HCENTER|Graphics.TOP;
        int n=stage;
        g.setColor(Spread.sky[t]);g.fillRect(0,0,w,h);
        Ornament.corners(g,8,w-9,8,Spread.accents[t]);
        g.setColor(Spread.accents[t]);
        g.fillArc(cx-25,cy-80,50,50,0,360);
        g.setColor(Spread.sky[t]);g.fillArc(cx-11,cy-84,43,43,0,360);
        g.setColor(Spread.accents[t]);
        g.drawLine(cx+9,cy-61,cx+19,cy-61);g.drawLine(cx+14,cy-67,cx+14,cy-55);
        g.setFont(Font.getFont(0,Font.STYLE_BOLD,Font.SIZE_LARGE));
        g.drawString("T A R O T",cx,cy-14,anchor);
        for(int i=0;i<4;i++){
            g.setColor(i<=n?Spread.accents[t]:Spread.line[t]);
            g.fillRoundRect(cx-66+i*34,cy+24,30,4,4,4);
        }
        g.setFont(Font.getFont(0,0,Font.SIZE_SMALL));g.setColor(Spread.ink[t]);
        g.drawString(steps[n]+"…",cx,cy+44,anchor);
    }
}
