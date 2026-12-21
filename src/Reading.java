import javax.microedition.lcdui.*;
import javax.microedition.lcdui.game.Sprite;
import java.io.IOException;

final class Reading extends Canvas {
    private final Tarot app;
    private final Glitter glitter=new Glitter();
    private final Font font = Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL);
    private final Font bold = Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_MEDIUM);
    private Image face;
    private int targetW,targetH,faceW,faceH,lastId=-1,lastTheme=-1,lastPaper=-1;
    private String panelText,panelTitle;
    private static final int[] DX={0,2,9,4,5,0,-5,-4,-9,-2},DY={-9,-3,-3,1,8,4,8,1,-3,-3};
    boolean configuring(){return setup;}
    private int code, scroll, limit, startY;
    private boolean setup,panel;
    private int tab,fromX,fromY,cardTop,drawer;
    private int candidate;
    private int pressed;
    private boolean scrolling;

    Reading(Tarot app) { this.app = app;setFullScreenMode(true); }

    void configure() {
        setup = true;
        panel=false;
        candidate = 0;

        repaint();
    }

    void showCard(String title, int value) {
        setup = false;
        panel=false;tab=drawer=0;
        pressed = 0;
        scrolling = false;

        code = value;
        scroll = limit = 0;
        if(lastPaper!=app.book.paper||lastId!=code/2 || lastTheme!=app.book.theme)face=null;
        repaint();
    }

    Image illustrate(int id) throws IOException {
        Image out = Image.createImage(92, 116);
        Graphics g = out.getGraphics();
        g.setColor(app.book.faceColor());
        g.fillRect(0,0,92,116);
        g.setColor(Spread.accents[app.book.theme]);
        g.drawRoundRect(1,1,89,113,8,8);
        int rank = (id-22)%14;
        int suit = 22+(id-22)/14;
        int top = Graphics.TOP | Graphics.HCENTER;
        if (id < 22 || rank == 0 || rank >= 10) {
            int pic = id < 22 ? id : rank == 0 ? suit : 26+rank-10;
            g.drawImage(Image.createImage("/art/"+pic+".png"),46,6,top);
            if (id >= 22 && rank >= 10)
                g.drawImage(Image.createImage("/art/s"+suit+".png"),46,91,top);
        } else {
            medallions(g,suit,rank+1,92,90);
        }
        if (id<22 || rank<10) {
            g.setFont(font);
            g.drawString("- "+(id<22 ? id : rank+1)+" -",46,91,top);
        }
        return out;
    }

    // Une ligne à la fois pour éviter un second tampon de la taille de l’écran.
    private void medallions(Graphics g,int suit,int count,int w,int h)throws IOException{
        Image im=Image.createImage("/art/s"+suit+".png");
        int rows=(count+1)/2,step=(h-8)/rows;
        int d=Math.min(w/2-9,step-4),size=Math.max(6,d*4/5);
        int color=app.book.paper==0?Spread.accents[app.book.theme]:app.book.paper==5?0xefd498:0x714b32;
        g.setColor(color);
        g.drawLine(w/2,7,w/2,h-8);
        int sw=im.getWidth(),sh=im.getHeight();
        int[] src=new int[sw*sh],pixels=new int[size*size];
        im.getRGB(src,0,sw,0,0,sw,sh);
        for(int y=0;y<size;y++)for(int x=0;x<size;x++){
            int dx=x*2+1-size,dy=y*2+1-size;
            if(suit!=25||dx*dx+dy*dy<=size*size)
                pixels[y*size+x]=src[y*sh/size*sw+x*sw/size];
        }
        Image stamp=Image.createRGBImage(pixels,size,size,true);
        for(int r=0;r<rows;r++){
            int y=4+r*step+step/2,n=count%2==1&&r==rows/2?1:2;
            if(n==2){
                g.setColor(color);g.drawLine(w/4,y,w*3/4,y);
                g.drawArc(w/4,y-step/3,w/2,step*2/3,0,360);
            }
            for(int i=0;i<n;i++){
                int x=n==1?w/2:(1+2*i)*w/4;
                g.setColor(app.book.faceColor());g.fillArc(x-d/2,y-d/2,d,d,0,360);
                g.setColor(color);g.drawArc(x-d/2,y-d/2,d,d,0,360);
                g.drawImage(stamp,x,y-size/2,Graphics.HCENTER|Graphics.TOP);
            }
        }
    }
    private void prepare(int w,int h){
        if(face!=null && targetW==w && targetH==h)return;
        lastPaper=app.book.paper;face=null;targetW=faceW=w;targetH=faceH=h;
        int id=code/2,rank=(id-22)%14,suit=22+(id-22)/14;
        try{
            Image out=Image.createImage(w,h);
            Graphics g=out.getGraphics();
            g.setColor(app.book.faceColor());g.fillRect(0,0,w,h);
            if(id<22||rank==0||rank>=10){
                int pic=id<22?id:rank==0?suit:26+rank-10;
                Image src=Image.createImage("/art/"+pic+".png");
                int sw=src.getWidth(),sh=src.getHeight();
                int[] raw=new int[sw],line=new int[w],sourceX=new int[w];
                for(int x=0;x<w;x++)sourceX[x]=x*sw/w;
                int previous=-1;
                for(int y=0;y<h;y++){
                    int sy=y*sh/h;
                    if(sy!=previous){
                        src.getRGB(raw,0,sw,0,sy,sw,1);
                        for(int x=0;x<w;x++)line[x]=raw[sourceX[x]];
                        previous=sy;
                    }
                    g.drawRGB(line,0,w,0,y,w,1,true);
                }
                if(id>=22 && rank>=10)g.drawImage(Image.createImage("/art/s"+suit+".png"),w-16,4,Graphics.TOP|Graphics.HCENTER);
            }else{
                medallions(g,suit,rank+1,w,h);
            }
            g.setColor(Spread.accents[app.book.theme]);g.drawRoundRect(0,0,w-1,h-1,8,8);
            face=out;lastId=id;lastTheme=app.book.theme;
        }catch(IOException ignored){}
        catch(OutOfMemoryError low){
            try{face=illustrate(id);faceW=92;faceH=116;lastId=id;lastTheme=app.book.theme;}catch(IOException ignored){}catch(OutOfMemoryError ignored){}
        }
    }

    private final int[] breaks=new int[96];
    private int lines,cachedWidth;
    private String cachedText;
    private void line(Graphics g,String s,int p,int end,int y){
        if(p==end)return;
        g.drawSubstring(s,p,end-p,9,y,Graphics.TOP|Graphics.LEFT);
        if((p==0||s.charAt(p-1)=='\n')&&(s.startsWith("Sens de la carte",p)||s.startsWith("Pour réfléchir",p)||s.startsWith("À l’endroit",p)||s.startsWith("À l’envers",p))){
            int underline=y+font.getHeight()-1;
            g.drawLine(9,underline,9+font.stringWidth(s.substring(p,end)),underline);
        }
    }
    private int wrap(Graphics g, String s, int y) {
        int p = 0;
        int line=0;
        if(cachedText!=s||cachedWidth!=getWidth()){
            cachedText=s;cachedWidth=getWidth();lines=0;
        }
        while (p<s.length()) {
            if(line<lines){
                int stop=breaks[line++];
                if(y+font.getHeight()>=0 && y<getHeight())line(g,s,p,stop,y);
                y+=font.getHeight();p=stop;
                if(p<s.length()&&s.charAt(p)=='\n')p++;
                while(p<s.length()&&s.charAt(p)==' ')p++;
                continue;
            }
            int end = p;
            while (end<s.length() && s.charAt(end)!='\n' && font.substringWidth(s,p,end+1-p)<=getWidth()-20) end++;
            if(end==p && s.charAt(p)!='\n')end++;
            if (end<s.length() && s.charAt(end)!='\n') {
                int space = s.lastIndexOf(' ',end);
                if (space>p) end=space;
            }
            if(line<breaks.length){breaks[line++]=end;lines=line;}
            if(y+font.getHeight()>=0 && y<getHeight())line(g,s,p,end,y);
            y+=font.getHeight();
            p=end;
            if(p<s.length()&&s.charAt(p)=='\n')p++;
            while (p<s.length() && s.charAt(p)==' ') p++;
        }
        return y;
    }

    protected void paint(Graphics g) {
        int x=getWidth()/2, top=Graphics.TOP|Graphics.HCENTER;
        g.setColor(Spread.sky[app.book.theme]);
        g.fillRect(0,0,getWidth(),getHeight());
        g.setFont(font);
        g.setColor(Spread.ink[app.book.theme]);
        if(!panel){
            g.setFont(font);g.setColor(Spread.accents[app.book.theme]);
            g.drawString("Retour",getWidth()-52,5,Graphics.LEFT|Graphics.TOP);
        }
        if (setup) {
            wrap(g,candidate==0 ? "Appuie deux fois sur une touche libre pour remplacer une carte. Si rien ne change, essaie une autre touche." :
                 "Code "+candidate+" reçu. Appuie encore sur la même touche pour confirmer.",36);
            glitter.paint(g,this);
            return;
        }
        if(panel){drawPanel(g);glitter.paint(g,this);return;}
        int y=3;
        g.setFont(bold);
        String name=Cards.name(code/2);
        if (bold.stringWidth(name)>getWidth()-100) g.setFont(font);
        int titleX=x-13;
        g.drawString(name,titleX,y,top);
        y+=g.getFont().getHeight()+2;
        cardTop=y;
        boolean reversed=(code&1)!=0;
        int bottom=barTop();
        int fh=Math.max(50,bottom-y-font.getHeight()-4);
        int fw=Math.min(getWidth()-(app.multi()?56:32),fh*80/84);
        prepare(fw,fh);
        Ornament.frame(g,getWidth(),(getWidth()-faceW)/2,y,fh,app.book.theme,app.book.frame);
        if(face!=null)g.drawRegion(face,0,0,faceW,faceH,reversed?Sprite.TRANS_ROT180:Sprite.TRANS_NONE,x,y,top);
        y+=fh+2;
        g.setColor(Spread.accents[app.book.theme]);g.setFont(font);
        g.drawString(reversed?"À l’envers":"À l’endroit",x,y,top);
        if(!app.readOnly())g.drawString("Notes",getWidth()-28,y,top);
        star(g,15,12,app.book.stars[code/2]);
        if(app.multi()){
            g.setColor(Spread.accents[app.book.theme]);
            g.fillRoundRect(getWidth()-28-drawer,cardTop+16,35+drawer,70,12,12);
            g.setColor(Spread.sky[app.book.theme]);
            g.drawString("<",getWidth()-14-drawer,cardTop+42,top);
        }
        if(app.browsing){
            button(g,1,3,x-5,"Précédente");
            button(g,2,x+2,x-5,"Suivante");
        }else if(app.readOnly()){
            button(g,1,3,getWidth()-6,"Notes");
        }else{
            button(g,1,3,getWidth()-94,"Nouveau tirage");
            button(g,2,getWidth()-88,85,app.entry!=null&&app.entry.detail(app.pos)>=0?"Éclairage":"Clarifier");
        }

        glitter.paint(g,this);
    }

    private void star(Graphics g,int x,int y,boolean active){
        int[] dx=DX,dy=DY;
        for(int i=0;i<10;i++){
            int j=(i+1)%10;
            g.setColor(active?Spread.accents[app.book.theme]:Spread.ink[app.book.theme]);
            if(active)g.fillTriangle(x,y,x+dx[i],y+dy[i],x+dx[j],y+dy[j]);
            g.drawLine(x+dx[i],y+dy[i],x+dx[j],y+dy[j]);

        }
    }

    private int tabs(){return app.multi()?2+Spread.paths(app.kind).length:1;}
    void open(int n){panelText=null;panel=true;tab=(n+tabs())%tabs();scroll=limit=drawer=0;repaint();}
    boolean dismiss(){if(!panel)return false;panel=false;scroll=limit=0;repaint();app.closeOverviewPanel();return true;}
    private int leafHeight=1;
    private void turn(int dir){
        if(app.book.grimoire && (dir>0?scroll<limit:scroll>0))move(dir*leafHeight);
        else if(tabs()>1)open(tab+dir);
    }
    private void drawPanel(Graphics g){
        int w=getWidth(),h=getHeight(),top=Graphics.TOP|Graphics.HCENTER;
        int fh=font.getHeight(),bottom=h-40;
        g.setColor(Spread.tile[app.book.theme]);g.fillRoundRect(3,5,w-6,h-10,15,15);
        g.setColor(Spread.accents[app.book.theme]);g.drawRoundRect(3,5,w-7,h-11,15,15);
        boolean book=app.book.grimoire;
        if(book){
            g.setColor(Spread.tile[app.book.theme]);g.fillRoundRect(4,6,w-8,h-12,12,12);
            g.setColor(Spread.blend(Spread.tile[app.book.theme],Spread.line[app.book.theme],24));
            for(int i=10;i<h-12;i+=5){
                int a=12+(i*37)%(w-44);
                g.drawLine(a,i,a+9,i);
            }
            g.drawLine(6,12,6,h-12);
            g.setColor(Spread.accents[app.book.theme]);
            g.drawLine(16,15+fh,w-16,15+fh);
            g.fillRect(w-27,5,11,15);
            g.fillTriangle(w-27,19,w-22,19,w-27,26);
            g.fillTriangle(w-17,19,w-22,19,w-17,26);
        }
        if(panelText==null){
        String label="Carte",body=Cards.description(code);
        if(app.browsing)body="À l’endroit\n"+Cards.description(code&~1)+"\n\nÀ l’envers\n"+Cards.description(code|1);
        if(app.kind==7)body=Spread.answer(code)+body;
        if(tab==0&&!app.browsing&&app.entry!=null){
            int extra=app.entry.detail(app.pos);
            if(extra>=0)body="Éclairage · "+Cards.name(extra/2)+((extra&1)==0?" (endroit)":" (envers)")+"\n"+Cards.description(extra)+"\n\n"+Cards.name(code/2)+" · carte initiale\n"+body;
        }
        if(tab==1){label="Ensemble";body=Spread.global(app.last,app.kind);}
        if(tab>=2){
            int[] path=Spread.paths(app.kind)[tab-2];
            label=Spread.pathName(app.kind,tab-2);
            body=Spread.axis(app.last,path);
        }
        panelText=body;panelTitle=label;
        }
        String label=panelTitle,body=panelText;
        if(tab==0)label=Cards.name(code/2);
        if(tabs()==1&&font.stringWidth(label)<w-96)Ornament.corners(g,10,w-11,9,Spread.accents[app.book.theme]);
        if(book)g.setColor(Spread.ink[app.book.theme]);
        if(tabs()>1&&tab==0)label=Spread.roles[app.kind][app.pos-1];
        if(tabs()>1)label=(tab+1)+"/"+tabs()+" · "+label;
        if(bold.stringWidth(label)<w-90)g.setFont(bold);
        g.drawString(label,w/2,9,top);g.setFont(font);
        int start=20+Math.max(fh,bold.getHeight());
        leafHeight=Math.max(1,(bottom-start)/fh)*fh;
        g.clipRect(6,start,w-12,book?leafHeight:bottom-start);
        g.setColor(book?Spread.ink[app.book.theme]:Spread.ink[app.book.theme]);
        int end=wrap(g,body,start-scroll);
        limit=Math.max(0,end+scroll-bottom+3);
        g.setClip(0,0,w,h);
        if(book)limit=Math.max(0,(end+scroll-start-1)/leafHeight)*leafHeight;
        else if(limit>0)g.fillRect(w-9,start+(bottom-start-14)*scroll/limit,2,14);
        g.setColor(Spread.sky[app.book.theme]);g.fillRoundRect(8,bottom,w-16,32,8,8);
        g.setColor(Spread.accents[app.book.theme]);
        if(tabs()>1||book&&scroll>0)g.drawString("<",27,bottom+5,top);
        if(tabs()>1||book&&scroll<limit)g.drawString(">",w-27,bottom+5,top);
        g.drawString(book&&limit>0?"Retour · "+(1+scroll/leafHeight)+"/"+(1+limit/leafHeight):"Retour",w/2,bottom+5,top);
    }

    private int barTop() { return getHeight()-Math.max(36,font.getHeight()+16); }


    private void button(Graphics g,int id,int left,int width,String label) {
        int y=barTop()+3, h=getHeight()-y-3;
        g.setColor(pressed==id ? Spread.ink[app.book.theme] : id==1 ? Spread.accents[app.book.theme] : Spread.tile[app.book.theme]);
        g.fillRoundRect(left,y,width,h,9,9);
        g.setColor(id==1 || pressed==id ? Spread.sky[app.book.theme] : Spread.ink[app.book.theme]);
        g.drawString(label,left+width/2,y+(h-font.getHeight())/2,Graphics.TOP|Graphics.HCENTER);
    }

    private int hit(int x,int y) {
        if (setup || y<barTop()+3 || y>=getHeight()-3 || x<3 || x>=getWidth()-3) return 0;
        if(app.browsing)return x<getWidth()/2?1:2;
        if(!app.readOnly()&&x>=getWidth()-88)return 2;
        return 1;
    }

    private void move(int delta) {
        scroll=Math.min(limit,Math.max(0,scroll+delta));
        repaint();
    }

    protected void pointerPressed(int x,int y) {
        if(!app.book.eco)glitter.touch(this,x,y);
        fromX=x;fromY=y;
        app.sparkle();
        pressed=panel?0:hit(x,y);
        scrolling=!setup && (panel || y<barTop());
        startY=y;
        if (pressed!=0) repaint();
    }

    protected void pointerDragged(int x,int y) {
        if(scrolling && panel){if(!app.book.grimoire)move(startY-y);startY=y;}
        else if(scrolling && app.multi() && fromX>=getWidth()-32){
            drawer=Math.min(80,Math.max(0,fromX-x));repaint();
        }
        else if (pressed!=0 && pressed!=hit(x,y)) { pressed=0; repaint(); }
    }

    protected void pointerReleased(int x,int y) {
        if(!panel&&fromX>=getWidth()-56&&fromY<30&&y<30){app.backKey(this);return;}
        if(setup)return;
        int dx=x-fromX,dy=y-fromY;
        boolean tap=Math.abs(dx)<10 && Math.abs(dy)<10;
        if(panel){
            if(Math.abs(dx)>40 && Math.abs(dx)>Math.abs(dy))turn(dx<0?1:-1);
            else if(app.book.grimoire&&Math.abs(dy)>40)turn(dy<0?1:-1);
            else if(tap && y>=getHeight()-40){
                if((tabs()>1||app.book.grimoire) && (x<60 || x>getWidth()-60))turn(x<60?-1:1);
                else dismiss();
            }
            return;
        }
        drawer=0;
        if(scrolling){
            scrolling=false;repaint();
            if(tap&&!app.readOnly()&&x>=getWidth()-57&&y>=barTop()-font.getHeight()-6){app.note();return;}
            if(tap && x<33 && y<32){app.favorite();return;}
            if(app.multi() && fromX>=getWidth()-32 && (dx< -15 || tap)){app.readings();return;}
            if(tap && Math.abs(x-getWidth()/2)<=Math.max(52,faceW/2) && y>=cardTop && y<barTop()){open(0);return;}
            if(Math.abs(dx)>50 && Math.abs(dy)<30)app.step(dx<0?1:-1);
            return;
        }
        int action=pressed;
        pressed=0;
        scrolling=false;
        if (action==0) return;
        repaint();
        if (!tap || action!=hit(x,y)) return;
        if(app.browsing)app.step(action==1?-1:1);
        else if(app.readOnly())app.note();
        else if(action==2)app.clarify();
        else app.restartReading();
    }

    protected void keyPressed(int key){
        if(key==-11||key==-7){app.backKey(this);return;}
        
        app.sparkle();
        if (setup) {
            if (candidate==key && key!=0) app.bind(key);
            else { candidate=key; repaint(); }
            return;
        }
        if(key=='#'&&app.multi()&&!panel){app.readings();return;}
        if(key=='*'){app.favorite();return;}
        if(panel){navigate(key,false);return;}
        if (!app.readOnly() && isShortcut(key)) {
            app.redraw();
            return;
        }
        navigate(key,false);
    }

    private boolean isShortcut(int key) {
        if (app.shortcut!=0 && key==app.shortcut) return true;
        if (key=='0' || key==' ' || key=='+') return true;
        try {
            String name=getKeyName(key);
            return "0".equals(name) || " ".equals(name) || "+".equals(name)
                || "SPACE".equalsIgnoreCase(name) || "ESPACE".equalsIgnoreCase(name)
                || "PLUS".equalsIgnoreCase(name) || "ALT".equalsIgnoreCase(name);
        }
        catch (IllegalArgumentException unknown) { return false; }
    }

    protected void keyRepeated(int key) {
        if (key!=-11 && key!=-7 && !setup && !isShortcut(key)) navigate(key,true);
    }

    private void navigate(int key, boolean repeat) {
        int action=getGameAction(key);
        if(!repeat && action==FIRE){if(!dismiss())open(0);return;}
        if(panel && (action==LEFT||action==RIGHT)){if(!repeat)turn(action==LEFT?-1:1);return;}
        if(panel && app.book.grimoire && (action==UP||action==DOWN)){turn(action==UP?-1:1);return;}
        if (action==UP) move(-font.getHeight());
        if (action==DOWN) move(font.getHeight());
        if (!repeat && action==LEFT) app.step(-1);
        if (!repeat && action==RIGHT) app.step(1);
    }
}

