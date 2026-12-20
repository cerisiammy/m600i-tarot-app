import javax.microedition.lcdui.*;
import java.io.IOException;

// Le choix d’un dos prélève réellement cette carte dans le paquet mélangé.
final class Deal extends Canvas implements Runnable {
    private final Tarot app;
    private final byte[] pool,cards;
    private final Display display;
    private int pos=1,index=3,pressed=-1;
    private int center(int i){return 35+(getWidth()-70)*i/6;}
    private int rise(int i){return (i-3)*(i-3)*3-(i==index?15:0);}
    private void leaf(Graphics g,int i,int y){
        int x=center(i),t=y+rise(i);
        g.setColor(Spread.tile[app.book.theme]);g.fillRoundRect(x-34,t-2,68,84,6,6);
        if(back!=null)g.drawImage(back,x,t,Graphics.HCENTER|Graphics.TOP);
        g.setColor(i==index?Spread.accents[app.book.theme]:Spread.line[app.book.theme]);
        g.drawRoundRect(x-34,t-2,67,83,6,6);
    }
    private Image back,front;
    private int[] src,scaled;
    private Image cached;
    private final Font font=Font.getFont(Font.FACE_SYSTEM,Font.STYLE_PLAIN,Font.SIZE_SMALL);
    private int frame;
    private volatile boolean closed;
    private volatile Thread timer;
    private boolean waiting;

    Deal(Tarot app,Display display,int count){
        this.app=app;this.display=display;
        pool=Deck.shuffle(app.book.major,app.book.reverse);
        cards=new byte[count+1];cards[0]=1;
        try{back=Ornament.back(app.book.back);}catch(IOException ignored){}
        setTitle(Spread.names[app.kind]);
        frame=app.book.eco?10:0;
    }
    protected void showNotify(){animate();}
    protected void hideNotify(){stop();}
    synchronized void stop(){timer=null;}
    void cancel(){closed=true;stop();src=scaled=null;cached=front=back=null;}
    synchronized void animate(){
        if(timer!=null || closed || frame==10)return;
        timer=new Thread(new Runnable(){
            public void run(){tick();}
        });
        timer.start();
    }
    private void tick(){
            while(!closed){
                try{Thread.sleep(42);}catch(InterruptedException e){return;}
                synchronized(this){
                    if(Thread.currentThread()!=timer)return;
                    if(waiting)continue;
                    waiting=true;
                }
                display.callSerially(this);
            }
    }
    public void run(){
        synchronized(this){
            waiting=false;
            if(timer==null||closed)return;
            frame++;
            if(frame==10)stop();
            if(frame>=24){stop();advance();}
            repaint();
        }
    }
    private void advance(){
        if(pos==cards.length-1){
            cancel();app.dealt(this,cards);
        }else{pos++;frame=10;front=cached=null;index=3;repaint();}
    }
    private void pick(int which){
        if(closed || frame!=10 || which<0 || which>6)return;
        index=which;
        int offset=pos-1+which;
        cards[pos]=pool[offset];pool[offset]=pool[pos-1];
        app.sparkle();
        if(app.book.eco){advance();return;}
        int code=cards[pos]&255;
        try{
            Image face=app.page.illustrate(code/2);
            front=Image.createImage(face,0,0,92,116,(code&1)==0?0:3);
        }catch(IOException ignored){}
        frame=11;animate();repaint();
    }
    private void flip(Graphics g,Image image,int cx,int y,int width){
        if(image==null || width<2)return;
        if(src==null){src=new int[64*80];scaled=new int[64*80];}
        if(cached!=image){
          if(image==back)image.getRGB(src,0,64,0,0,64,80);
          else{
            int[] line=new int[92];
            for(int j=0;j<80;j++){
                image.getRGB(line,0,92,0,j*116/80,92,1);
                for(int i=0;i<64;i++)src[j*64+i]=line[i*92/64];
            }
          }
          cached=image;
        }
        for(int j=0;j<80;j++)for(int i=0;i<width;i++)
            scaled[j*width+i]=src[j*64+i*64/width];
        g.drawRGB(scaled,0,width,cx-width/2,y,width,80,false);
    }
    protected void paint(Graphics g){
        int w=getWidth(),x=w/2,y=getHeight()/2-40,center=Graphics.HCENTER|Graphics.TOP;
        g.setColor(Spread.sky[app.book.theme]);g.fillRect(0,0,w,getHeight());
        g.setFont(font);g.setColor(Spread.accents[app.book.theme]);
        g.drawString(pos+" / "+(cards.length-1)+"   "+Spread.roles[app.kind][pos-1],x,8,center);
        Ornament.corners(g,5,w-6,4,Spread.line[app.book.theme]);
        if(frame<10){
            for(int i=0;i<3;i++){
                int dx=(i-1)*(frame%5)*15;
                if(back!=null)g.drawImage(back,x+dx,y-i*3,center);
            }
        }else if(frame==10){
            for(int i=0;i<index;i++)leaf(g,i,y);
            for(int i=6;i>=index;i--)leaf(g,i,y);
            int baseline=Math.min(y+112,getHeight()-font.getHeight()*2-12);
            for(int i=0;i<7;i++){
                g.setColor(i==index?Spread.accents[app.book.theme]:Spread.ink[app.book.theme]);
                g.drawString(""+(i+1),center(i),baseline,center);
                if(i==index)g.drawLine(center(i)-5,baseline+font.getHeight(),center(i)+5,baseline+font.getHeight());
            }
        }else{
            int width=Math.min(64,Math.max(2,Math.abs(15-frame)*16));
            int offset=(center(index)-x)*Math.max(0,15-frame)/4;
            y+=rise(index)*Math.max(0,15-frame)/4;
            flip(g,frame<15?back:front,x+offset,y,width);
        }
        g.setColor(Spread.ink[app.book.theme]);
        g.drawString(frame<10?"Mélange…":frame==10?"Choisis une carte":Cards.name((cards[pos]&255)/2),x,getHeight()-font.getHeight()-8,center);
    }
    private int hit(int x,int y){
        if(x<1||x>=getWidth()-1)return -1;
        int i=0;
        while(i<6 && x>(center(i)+center(i+1))/2)i++;
        int dy=y-getHeight()/2-rise(i);
        return dy>=-44 && dy<=59?i:-1;
    }
    protected void pointerPressed(int x,int y){
        pressed=frame==10?hit(x,y):-1;
        if(pressed>=0){index=pressed;repaint();}
    }
    protected void pointerDragged(int x,int y){
        if(pressed<0)return;
        int i=hit(x,y);
        if(i>=0 && i!=index){index=pressed=i;repaint();}
    }
    protected void pointerReleased(int x,int y){
        if(pressed>=0 && hit(x,y)==pressed)pick(pressed);
        pressed=-1;
    }
    protected void keyPressed(int key){
        if(key==-11||key==-7){app.backKey(this);return;}
        
        if(frame!=10)return;
        if(key>='1'&&key<='7'){pick(key-'1');return;}
        int a=getGameAction(key);
        if(a==LEFT||a==UP)index=(index+6)%7;
        if(a==RIGHT||a==DOWN)index=(index+1)%7;
        if(a==FIRE)pick(index);
        repaint();
    }
}

