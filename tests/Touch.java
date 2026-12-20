import java.io.IOException;
class Font {
 static int FACE_SYSTEM,STYLE_PLAIN,SIZE_SMALL,STYLE_BOLD,SIZE_MEDIUM;
 static Font getFont(int a,int b,int c){return new Font();}
 int getHeight(){return 16;}
 int stringWidth(String s){return s.length()*8;}
 int substringWidth(String s,int a,int b){return b*8;}
}
class Image {
 static Image createImage(Image source,int x,int y,int w,int h,int rotation){return new Image();}
 void getRGB(int[] data,int offset,int stride,int x,int y,int w,int h){}
 static Image createImage(int a,int b){return new Image();}
 static Image createImage(String s)throws IOException{
   if(Image.class.getResource(s)==null)throw new AssertionError(s);
   return new Image();
 }
 Graphics getGraphics(){return new Graphics();}
}
class Canvas {
 int height=260;
 int UP=1,DOWN=2,LEFT=3,RIGHT=4,FIRE=5;
 int getWidth(){return 240;}
 int getHeight(){return height;}
 int getGameAction(int k){return k;}
 String getKeyName(int k){return k==-50 ? "Space" : "";}
 void repaint(){}
 void repaint(int x,int y,int w,int h){}
 void setTitle(String s){}
}
class Display {
 void callSerially(Runnable task){task.run();}
}
class Tarot {
 int returns;
 void backKey(Canvas source){returns++;}
 Reading page=new Reading(this);
 volatile byte[] dealt;
 void dealt(Deal source,byte[] cards){dealt=cards;}
 Book book=new Book();
 int kind;
 boolean browsing;
 byte[] last={1,0};
 boolean multi(){return last.length>2;}
 boolean readOnly(){return browsing;}
 void favorite(){book.stars[0]=!book.stars[0];}
 void note(){}
 int sounds;
 void sparkle(){sounds++;}
 int revealed, count;
 void reveal(Moon source,int n){revealed++;count=n;}
 int shortcut,full,single;
 void restartReading(){full++;}
 void redraw(){single++;}
 void bind(int k){shortcut=k;}
 void step(int d){}
}
class Touch {
 static void lunar(){
   for(int n=1;n<=5;n+=2){
     Tarot app=new Tarot();
     Moon m=new Moon(app,new Display(),n);
     m.height=230+18*n;
     Graphics g=new Graphics();
     long[] light=new long[72];
     for(int i=0;i<72;i++){
       m.advance((i*6000+71)/72);
       m.paint(g);
       light[i]=g.light;
     }
     if(light[0]<=light[18] || light[18]<=light[36] || light[54]<=light[36]
        || light[71]<=light[54] || g.disks!=72)throw new AssertionError("phases");
     m.pointerPressed(120,m.height*149/320);
     if(app.sounds!=1)throw new Error();
     if(n==1)m.pointerReleased(120,100);
     if(n==3)m.pointerPressed(8,10);
     m.advance(5999);
     if(app.revealed!=0)throw new Error();
     m.advance(6000);
     if(n==5){
       m.advance(15000);
       if(app.revealed!=0)throw new Error();
       m.pointerReleased(5,5);
       m.advance(15083);
     }
     m.advance(20000);
     if(app.revealed!=1 || app.count!=n)throw new Error();
     Moon cancelled=new Moon(app,new Display(),n);
     cancelled.advance(2000);
     cancelled.cancel();
     cancelled.advance(8000);
     if(app.revealed!=1)throw new Error();
   }
   System.out.println("OK 72 phases, 1/3/5 cards, 6 s, hold, release, off-target, cancel");
 }
 static void selection()throws Exception{
   Tarot t=new Tarot(); t.book.eco=true;
   for(int k=0;k<9;k++){
     t.kind=k;t.dealt=null;
     int count=Spread.roles[k].length;
     Deal d=new Deal(t,new Display(),count);
     d.paint(new Graphics());
     d.pointerPressed(40,130);d.pointerReleased(200,130);
     if(t.dealt!=null)throw new AssertionError();
     for(int i=0;i<count;i++){
        if(i%2==0){int x=40+80*(i%3);d.pointerPressed(x,130);d.pointerReleased(x,130);}
        else d.keyPressed('2');
     }
     if(!Deck.valid(t.dealt)||t.dealt.length!=count+1)throw new AssertionError();
   }
   t.book.eco=false;t.kind=0;t.dealt=null;
   Deal d=new Deal(t,new Display(),1);
   d.showNotify();
   Graphics g=new Graphics();
   for(int i=0;i<200 && t.dealt==null;i++){
     Thread.sleep(15);d.paint(g);d.keyPressed('1');
   }
   d.cancel();
   if(t.dealt==null||g.flips==0)throw new AssertionError();
   System.out.println("OK stylus, keys, all deal sizes, animated selection and flip");
 }
 public static void main(String[] args)throws Exception{
 selection();
 Graphics effect=new Graphics();
 Glitter.draw(effect,120,100,0);
 if(effect.lines!=12)throw new Error();
 Glitter.draw(effect,0,0,419);
 if(effect.lines!=24)throw new Error();
 Glitter.draw(effect,120,100,420);
 if(effect.lines!=24)throw new Error();
 System.out.println("OK glitter start, edge and expiry");
 lunar();
 Tarot t=new Tarot(); Reading r=new Reading(t);
 r.keyPressed(-11);
 new Deal(t,new Display(),1).keyPressed(-11);
 new Moon(t,new Display(),1).keyPressed(-11);
 if(t.returns!=3)throw new Error();
 System.out.println("OK Back -11 on reading, selection and moon");
 for(int code=0;code<156;code++){
   r.showCard("Test",code);
   Graphics g=new Graphics();
   r.open(0);
   r.paint(g);
   if(g.transform!=(code%2==0?0:3) || !Cards.meaning[code].equals(g.text))
     throw new AssertionError("card "+code);
 }
 System.out.println("OK 156 simulated rotation and interpretation checks");
 r.dismiss();
 r.pointerPressed(60,240);r.pointerReleased(60,240);
 r.pointerPressed(190,240);r.pointerReleased(190,240);
 if(t.full!=1||t.single!=1)throw new Error();
 r.pointerPressed(60,140);r.pointerDragged(60,240);r.pointerReleased(60,240);
 r.pointerPressed(60,240);r.pointerReleased(190,240);
 r.pointerPressed(60,240);r.pointerDragged(60,210);r.pointerReleased(60,240);
 if(t.sounds!=5)throw new Error();
 int[] keys={'0',' ','+',-50};
 for(int key:keys){
   int before=t.single;
   r.keyPressed(key); r.keyRepeated(key);
   if(t.single!=before+1 || t.full!=1)throw new Error();
 }
 r.keyPressed('8');
 if(t.sounds!=10)throw new Error();
 if(t.single!=5)throw new Error();
 System.out.println("OK 0, space, +, Space name, repeat, unrelated key");
 r.configure();r.pointerPressed(60,240);r.pointerReleased(60,240);
 if(t.full!=1||t.single!=5)throw new Error();
 r.keyPressed(-77);
 r.keyRepeated(-77);
 if(t.shortcut!=0) throw new Error();
 r.keyPressed(-77);
 r.showCard("Test",0);
 r.keyPressed(-77);
 if(t.shortcut!=-77 || t.single!=6)throw new Error();
 System.out.println("OK custom shortcut");
 System.out.println("OK 6 simulated gestures");
 r.showCard("Test",0);
 r.paint(new Graphics());
 for(int i=0;i<2;i++){
    r.pointerPressed(25,49);r.pointerReleased(25,49);
    if(t.book.stars[0]!=(i==0))throw new Error();
 }
 r.pointerPressed(120,80);r.pointerReleased(120,80);
 if(!r.dismiss())throw new Error();
 t.kind=4;t.last=Deck.draw(10);
 r.pointerPressed(225,65);r.pointerDragged(140,65);r.pointerReleased(120,65);
 Graphics axis=new Graphics();r.paint(axis);
 if(!Spread.global(t.last,4).equals(axis.text))throw new Error();
 for(int[] path:Spread.celtic){
    r.pointerPressed(215,240);r.pointerReleased(215,240);
    r.paint(axis);
    if(!Spread.axis(t.last,path).equals(axis.text))throw new Error();
 }
 System.out.println("OK star toggle, tap, drag, global and all Celtic axes");
 }
}
class Graphics {
 long light;
 int disks;
 int flips;
 void drawRGB(int[] data,int offset,int stride,int x,int y,int w,int h,boolean alpha){
   if(h==80 && w>0 && w<=64){flips++;return;}
   if(x!=70 || w!=100 || h!=100) throw new Error();
   light=0;
   for(int p:data)light+=p&255;
   disks++;
 }
 int lines;
 void drawLine(int... a){lines++;}
 void drawArc(int... a){}
 void fillArc(int... a){}
 void fillTriangle(int... a){}
 void clipRect(int... a){}
 void setClip(int... a){}
 int transform=-1;
 String text;
 static int TOP,HCENTER,LEFT;
 void setColor(int c){}
 void setFont(Font f){}
 Font getFont(){return new Font();}
 void drawString(Object... a){}
 void drawSubstring(Object... a){text=(String)a[0];}
 void fillRect(int... a){}
 void fillRoundRect(int... a){}
 void drawRoundRect(int... a){}
 void drawImage(Object... a){}
 void drawRegion(Object... a){transform=(Integer)a[5];}
}


