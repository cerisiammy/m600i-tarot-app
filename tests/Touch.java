import java.io.IOException;
class Font {
 static int FACE_SYSTEM,STYLE_PLAIN,SIZE_SMALL,STYLE_BOLD,SIZE_MEDIUM;
 static Font getFont(int a,int b,int c){return new Font();}
 int getHeight(){return 16;}
 int stringWidth(String s){return s.length()*8;}
 static int measures;
 int substringWidth(String s,int a,int b){measures++;return b*8;}
}
class Image {
 static int decodes;
 static Image createRGBImage(int[] data,int w,int h,boolean alpha){return new Image();}
 int getWidth(){return 146;}
 int getHeight(){return 254;}
 static Image createImage(Image source,int x,int y,int w,int h,int rotation){return new Image();}
 void getRGB(int[] data,int offset,int stride,int x,int y,int w,int h){}
 static Image createImage(int a,int b){return new Image();}
 static Image createImage(String s)throws IOException{
   decodes++;
   if(Image.class.getResource(s)==null)throw new AssertionError(s);
   return new Image();
 }
 Graphics getGraphics(){return new Graphics();}
}
class Canvas {
 boolean isShown(){return false;}
 void setFullScreenMode(boolean b){}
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
 void setCurrent(Canvas c){}
 void callSerially(Runnable task){task.run();}
}
class Desk {String result; int saves; void persist(Canvas c){} void finishField(ProfileField f,String s){saves++;result=s;}}
class Tarot {
 int choices; void readings(){choices++;}
 Canvas menu;
 void audioChanged(){}
 void home(){}
 Book.Entry entry;
 Display screen=new Display();
 int returns,pos=1;
 Layout overview;
 void closeOverviewPanel(){overview=null;}
 void card(){page.showCard("Carte",last[pos]&255);}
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
 int extras;
 void clarify(){extras++;}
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
   Deal fan=new Deal(t,new Display(),1);
   fan.pointerPressed(35,130);fan.pointerDragged(205,130);fan.pointerReleased(205,130);
   if(!Deck.valid(t.dealt))throw new AssertionError();
   for(int key='1';key<='7';key++){
       t.dealt=null;new Deal(t,new Display(),1).keyPressed(key);
       if(!Deck.valid(t.dealt))throw new AssertionError();
   }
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
 {
   Tarot profileApp=new Tarot();Desk owner=new Desk();
   String[] input={"Adèle","29022000","2359","Île-de-France"};
   String[] output={"Adèle","29/02/2000","23:59","Île-de-France"};
   for(int i=0;i<4;i++){
      ProfileField field=new ProfileField(profileApp,owner,i,"");
      for(int j=0;j<input[i].length();j++)field.keyPressed(input[i].charAt(j));
      for(int t=0;t<8;t++){profileApp.book.theme=t;field.paint(new Graphics());}
      field.keyPressed(13);if(!output[i].equals(owner.result))throw new Error(output[i]);
   }
   ProfileField note=new ProfileField(profileApp,owner,4,"Été\n");
   for(int j=0;j<800;j++)note.keyPressed('a');
   if(note.content().length()!=768)throw new Error("note limit");
   note.keyPressed(8);note.keyPressed('!');
   if(!note.content().endsWith("!"))throw new Error("note edit");
   if(Spread.wordBreak("une transition ? ici",0,15)!=3)throw new Error("punctuation");
   ProfileField invalid=new ProfileField(profileApp,owner,1,"29/02/1900");invalid.keyPressed(13);
   ProfileField time=new ProfileField(profileApp,owner,2,"24:00");time.keyPressed(13);
   if(owner.saves!=4)throw new Error("validation");
   invalid.keyPressed(-11);if(owner.saves!=5||owner.result!=null)throw new Error("cancel");
   ProfileField touch=new ProfileField(profileApp,owner,0,"");
   touch.pointerPressed(18,96);touch.pointerReleased(18,96);
   touch.pointerPressed(180,240);touch.pointerReleased(180,240);
   if(!"A".equals(owner.result))throw new Error("touch");
   System.out.println("OK profile fields, 8 palettes, accents, leap year, time, cancel and stylus");
 }
 {
    Tarot lib=new Tarot();lib.browsing=true;lib.last[1]=(byte)136;lib.card();
    Graphics g=new Graphics();lib.page.paint(g);
    lib.page.pointerPressed(120,210);lib.page.pointerReleased(120,210);lib.page.paint(g);
    if((lib.last[1]&255)!=137||g.transform!=3)throw new Error("verso");
    lib.page.open(0);lib.page.paint(g);if(!g.heading.equals("< À l’envers >")||!g.text.equals(Cards.description(137)))throw new Error();
    lib.page.pointerPressed(120,16);lib.page.pointerReleased(120,16);lib.page.paint(g);
    if(!g.heading.equals("< À l’endroit >")||!g.text.equals(Cards.description(136))||(lib.last[1]&255)!=136)throw new Error();
    lib.page.dismiss();lib.page.pointerPressed(20,209);lib.page.pointerReleased(20,209);
    if(lib.returns!=1)throw new Error("retour bas");
    System.out.println("OK orientation et retour bibliothèque");
 }
 {
   Tarot demo=new Tarot();
   Themes theme=new Themes(demo,new Desk());
   Graphics ink=new Graphics();
   for(int f=0;f<4;f++){
       theme.paint(ink);theme.pointerReleased(200,55);theme.save();
       if(demo.book.frame!=(f+1)%4)throw new Error();
   }
   theme.pointerReleased(160,226);theme.save();
   if(!demo.book.grimoire)throw new Error();
   demo.entry=new Book.Entry(0,demo.last);demo.entry.clarify(1,false,true);
   demo.card();demo.page.open(0);demo.page.paint(ink);
   if(!ink.footer.startsWith("Retour · 1/")||!ink.text.startsWith("Éclairage"))throw new Error();
   demo.page.pointerPressed(215,240);demo.page.pointerReleased(215,240);demo.page.paint(ink);
   if(!ink.footer.startsWith("Retour · 2/"))throw new Error(ink.footer);
   System.out.println("OK frames, grimoire pages and clarification");
 }
 Graphics effect=new Graphics();
 Glitter.draw(effect,120,100,0);
 if(effect.lines!=12)throw new Error();
 Glitter.draw(effect,0,0,419);
 if(effect.lines!=24)throw new Error();
 Glitter.draw(effect,120,100,420);
 if(effect.lines!=24)throw new Error();
 System.out.println("OK glitter start, edge and expiry");
 lunar();
 for(int mode:new int[]{1,2,3,4,5,6}){
   Tarot game=new Tarot();game.kind=mode;
   game.last=new byte[1+Spread.layouts[mode].length];game.last[0]=1;
   Layout view=new Layout(game);
   for(int[] path:Spread.paths(mode)){
     int a=path[0]-1,b=path[path.length-1]-1;
     view.pointerPressed(view.x(a),view.y(a));
     view.pointerDragged(view.x(b),view.y(b));
     view.pointerReleased(view.x(b),view.y(b));
     view.paint(new Graphics());view.keyPressed(view.FIRE);
     Graphics result=new Graphics();game.page.paint(result);
     if(!Spread.axis(game.last,path).equals(result.text)||game.overview!=view)throw new Error("axis "+mode);
     game.page.dismiss();if(game.overview!=null)throw new Error();
   }
   view.keyPressed(view.RIGHT);view.keyPressed(view.FIRE);
   Graphics global=new Graphics();game.page.paint(global);
   if(!Spread.global(game.last,mode).equals(global.text))throw new Error("global");
 }
 System.out.println("OK overview gestures, reading and return for six multi-card layouts");
 Tarot t=new Tarot(); Reading r=new Reading(t);
 r.keyPressed(-11);
 new Deal(t,new Display(),1).keyPressed(-11);
 new Moon(t,new Display(),1).keyPressed(-11);
 if(t.returns!=3)throw new Error();
 System.out.println("OK Back -11 on reading, selection and moon");
 for(int code=0;code<156;code++){
   r.showCard("Test",code);
   Graphics g=new Graphics();
   r.paint(g);r.open(0);
   r.paint(g);
   if(g.transform!=(code%2==0?0:3) || !Cards.description(code).equals(g.text) || g.faceHeight<=116)
     throw new AssertionError("card "+code);
 }
 System.out.println("OK 156 simulated rotation and interpretation checks");
 r.showCard("Test",0);
 Graphics checkCache=new Graphics();r.paint(checkCache);
 int loaded=Image.decodes;
 for(int k=0;k<20;k++)r.paint(checkCache);
 if(Image.decodes!=loaded||checkCache.lines<10)throw new Error("face cache or ivy");
 Font.measures=0;r.open(0);r.paint(checkCache);
 int measured=Font.measures;
 for(int k=0;k<20;k++){r.keyPressed(r.DOWN);r.paint(checkCache);}
 if(measured==0||Font.measures!=measured)throw new Error("wrap cache");
 System.out.println("OK 20 redraws without PNG decode, "+measured+" initial width checks then 0 on 20 scrolls");
 t.sounds=0;
 r.dismiss();
 r.pointerPressed(60,240);r.pointerReleased(60,240);
 r.pointerPressed(190,240);r.pointerReleased(190,240);
 if(t.full!=1||t.single!=0||t.extras!=1)throw new Error();
 r.pointerPressed(60,140);r.pointerDragged(60,240);r.pointerReleased(60,240);
 r.pointerPressed(60,240);r.pointerReleased(190,240);
 r.pointerPressed(60,240);r.pointerDragged(60,210);r.pointerReleased(60,240);
 if(t.sounds!=5||t.full!=1||t.extras!=1)throw new Error("drag on redraw");
 int[] keys={'0',' ','+',-50};
 for(int key:keys){
   int before=t.single;
   r.keyPressed(key); r.keyRepeated(key);
   if(t.single!=before+1 || t.full!=1)throw new Error();
 }
 r.keyPressed('8');
 if(t.sounds!=10)throw new Error();
 if(t.single!=4)throw new Error();
 System.out.println("OK 0, space, +, Space name, repeat, unrelated key");
 int returnsBefore=t.returns;
 r.configure();r.pointerPressed(60,240);r.pointerReleased(60,240);
 if(t.returns!=returnsBefore+1||t.full!=1||t.single!=4)throw new Error();
 r.keyPressed(-77);
 r.keyRepeated(-77);
 if(t.shortcut!=0) throw new Error();
 r.keyPressed(-77);
 r.showCard("Test",0);
 r.keyPressed(-77);
 if(t.shortcut!=-77 || t.single!=5)throw new Error();
 System.out.println("OK custom shortcut");
 System.out.println("OK 6 simulated gestures");
 r.showCard("Test",0);
 r.paint(new Graphics());
 for(int i=0;i<2;i++){
    r.pointerPressed(15,12);r.pointerReleased(15,12);
    if(t.book.stars[0]!=(i==0))throw new Error();
 }
 r.pointerPressed(120,80);r.pointerReleased(120,80);
 if(!r.dismiss())throw new Error();
 t.kind=4;t.last=Deck.draw(10);
 r.pointerPressed(225,65);r.pointerDragged(140,65);r.pointerReleased(120,65);
 if(t.choices!=1)throw new Error("drawer");r.open(1);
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
   if(h==1)return;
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
 int faceHeight;
 int transform=-1;
 String text;
 static int TOP,HCENTER,LEFT;
 void setColor(int c){}
 void setFont(Font f){}
 Font getFont(){return new Font();}
 String footer="",heading="";
 void drawString(Object... a){if(a[0].toString().startsWith("< À"))heading=a[0].toString();if(a[0].toString().startsWith("Retour"))footer=a[0].toString();}
 void drawSubstring(Object... a){text=(String)a[0];}
 void fillRect(int... a){}
 void fillRoundRect(int... a){}
 void drawRoundRect(int... a){}
 void drawImage(Object... a){}
 void drawRegion(Object... a){transform=(Integer)a[5];faceHeight=(Integer)a[4];}
}



