import java.util.Vector;
import javax.microedition.lcdui.*;

final class Picker extends Canvas {
    private final Tarot app;
    private final String title;
    private final CommandListener owner;
    private final Command back;
    private final boolean grid;
    private final Vector rows=new Vector(),images=new Vector();
    private final Font font=Font.getFont(0,Font.STYLE_PLAIN,Font.SIZE_SMALL);
    private final Font bold=Font.getFont(0,Font.STYLE_BOLD,Font.SIZE_MEDIUM);
    private int index,down=-1,from;
    int direction;
    boolean catalogue,adjust,calendar,journal,remove,statistics;
    private Image[] thumbnails;
    private int cachedBase=-1;
    private Image miniature(int i){
        int base=index/capacity()*capacity();
        if(cachedBase!=base){cachedBase=base;thumbnails=new Image[capacity()];}
        int k=i-base;
        if(thumbnails[k]!=null)return thumbnails[k];
        byte[] data=app.book.at(i-1).cards;
        Image strip=Image.createImage((data.length-1)*17,21);
        Graphics g=strip.getGraphics();
        g.setColor(Spread.line[app.book.theme]);g.fillRect(0,0,strip.getWidth(),21);
        int[] line=new int[16];
        for(int j=1;j<data.length;j++){
            int code=data[j]&255;
            try{
                Image src=app.page.illustrate(code/2);
                int sw=src.getWidth();int[] row=new int[sw];
                for(int y=0;y<21;y++){
                    src.getRGB(row,0,sw,0,((code&1)==0?y:20-y)*src.getHeight()/21,sw,1);
                    for(int x=0;x<16;x++)line[x]=row[((code&1)==0?x:15-x)*sw/16];
                    g.drawRGB(line,0,16,(j-1)*17,y,16,1,false);
                }
            }catch(java.io.IOException missing){}
        }
        thumbnails[k]=strip;return strip;
    }
    static final Command select=new Command("Choisir",Command.OK,1);
    Picker(Tarot app,String title,boolean grid,CommandListener owner,Command back){
        setFullScreenMode(true);this.app=app;this.title=title;this.grid=grid;this.owner=owner;this.back=back;
    }
    void append(String s,Image image){rows.addElement(s);images.addElement(image);}
    void replace(int i,String s){rows.setElementAt(s,i);repaint();}
    void setSelectedIndex(int i,boolean selected){if(i>=0 && i<rows.size())index=i;}
    int getSelectedIndex(){return index;}
    private int capacity(){return adjust&&getHeight()-70>=6*(font.getHeight()+9)?6:statistics?Math.max(1,(getHeight()-70)/55):grid?8:Math.max(1,(getHeight()-70)/Math.max(32,font.getHeight()*2+3));}
    private int end(){return getHeight()-34;}
    private void label(Graphics g,String s,int x,int y,int width){
        int n=s.length();
        if(font.stringWidth(s)<=width){g.drawString(s,x,y-font.getHeight()/2,Graphics.HCENTER|Graphics.TOP);return;}
        while(n>1&&font.substringWidth(s,0,n)>width)n--;
        int split=s.lastIndexOf(' ',n);
        if(split<1)split=n;
        g.drawSubstring(s,0,split,x,y-font.getHeight(),Graphics.HCENTER|Graphics.TOP);
        String rest=s.substring(split).trim();
        if(font.stringWidth(rest)>width){
            int len=rest.length();
            while(len>0&&font.substringWidth(rest,0,len)+font.stringWidth("...")>width)len--;
            rest=rest.substring(0,len)+"...";
        }
        g.drawString(rest,x,y,Graphics.HCENTER|Graphics.TOP);
    }
    protected void showNotify(){repaint();}
    protected void paint(Graphics g){
        int t=app.book.theme,w=getWidth(),h=getHeight(),cap=capacity(),base=index/cap*cap;
        int n=grid?4:Math.min(cap,Math.max(1,rows.size())),height=Math.min(grid?65:53,(end()-34)/n);
        int bg=Spread.sky[t],accent=Spread.accents[t],ink=Spread.ink[t];
        g.setColor(bg);g.fillRect(0,0,w,h);g.setColor(accent);
        if(!calendar&&bold.stringWidth(title)<w-86)Ornament.corners(g,6,w-7,4,accent);
        g.setFont(bold.stringWidth(title)<w-(calendar?48:6)?bold:font);
        g.drawString(title,w/2,6,Graphics.TOP|Graphics.HCENTER);g.setFont(font);
        if(calendar){label(g,"<",15,15,20);label(g,">",w-15,15,20);}
        for(int i=base;i<rows.size()&&i<base+cap;i++){
            int k=i-base,x=grid?5+k%2*(w/2):6,y=34+(grid?k/2:k)*height;
            int width=grid?w/2-10:w-12,cy=y+(height-4)/2;
            boolean on=i==index;
            g.setColor(on?accent:Spread.tile[t]);g.fillRoundRect(x,y,width,height-4,10,10);
            g.setColor(on?bg:ink);
            Image im=(Image)images.elementAt(i);
            if(im!=null){
                if(on){g.setColor(bg);g.fillRoundRect(x+3,cy-11,22,22,8,8);}
                g.drawImage(im,x+5,cy-9,Graphics.TOP|Graphics.LEFT);
            }
            String text=(String)rows.elementAt(i);
            if(catalogue&&text.startsWith("* ")){
                Reading.drawStar(g,x+15,cy,true,on?bg:ink);
                text=text.substring(2);
            }
            if(grid && height>=48 && font.stringWidth(text)<=width-8){
                int[] layout=Spread.layouts[i];
                for(int j=0;j<layout.length;j++){
                    int col=layout[j]%10,row=layout[j]/10;
                    int px=x+width/2+(col-(i==2||i==4?2:1))*8;
                    g.fillRoundRect(px-2,y+5+(i==2?4:row*4),5,7,2,2);
                }
                cy+=9;
            }
            if(statistics&&i>0){
                String title=(String)rows.elementAt(i);
                if(font.stringWidth(title)>width-8)title=title.substring(0,10)+title.substring(16);
                if(font.stringWidth(title)>width-8)title=title.substring(13);
                g.drawString(title,w/2,y+2,Graphics.HCENTER|Graphics.TOP);
                try{g.drawImage(miniature(i),w/2,y+height-27,Graphics.HCENTER|Graphics.TOP);}
                catch(OutOfMemoryError low){thumbnails=null;cachedBase=-1;}
                continue;
            }
            if(journal){
                label(g,(String)rows.elementAt(i),x+(width-60)/2,cy,width-64);
                g.drawLine(w-67,y+5,w-67,y+height-9);label(g,"Effacer",w-36,cy,57);continue;
            }
            boolean arrows=adjust&&i<4;
            if(arrows){g.drawString("<",x+8,cy-font.getHeight()/2,Graphics.TOP|Graphics.LEFT);g.drawString(">",x+width-16,cy-font.getHeight()/2,Graphics.TOP|Graphics.LEFT);}
            label(g,text,x+width/2+(im!=null?10:0),cy,width-(arrows?40:im!=null?32:8));
        }
        g.setColor(Spread.tile[t]);g.fillRoundRect(6,end(),w-12,31,9,9);
        g.setColor(accent);label(g,rows.size()>cap?"Retour · "+(base/cap+1)+"/"+((rows.size()+cap-1)/cap):"Retour",w/2,end()+15,w-120);
        if(rows.size()>cap){
            label(g,"<",32,end()+15,50);
            label(g,">",w-32,end()+15,50);
        }
    }
    private int hit(int x,int y){
        int cap=capacity(),n=grid?4:Math.min(cap,Math.max(1,rows.size()));
        if(y>=end())return rows.size()>cap&&x<60?-2:rows.size()>cap&&x>=getWidth()-60?-3:-4;
        if(y<34)return calendar?-5:-1;
        int height=Math.min(grid?65:53,(end()-34)/n);
        int r=(y-34)/height;
        if(r>=n)return -1;
        int i=index/cap*cap+(grid?r*2+(x>=getWidth()/2?1:0):r);
        return i<rows.size()?i:-1;
    }
    private void page(int d){
        int c=capacity(),pages=(rows.size()+c-1)/c;
        if(pages>1)index=((index/c+d+pages)%pages)*c;
        repaint();
    }
    private void choose(int d){direction=d;app.sparkle();owner.commandAction(select,this);}
    protected void pointerPressed(int x,int y){from=y;down=hit(x,y);if(down>=0)index=down;repaint();}
    protected void pointerReleased(int x,int y){
        int i=down;down=-1;remove=journal&&x>=getWidth()-68;
        if(Math.abs(y-from)>35){page(y<from?1:-1);return;}
        if(i!=hit(x,y))return;
        if(i==-5){direction=x<50?-1:x>getWidth()-50?1:0;owner.commandAction(null,this);}
        else if(i==-4)owner.commandAction(back,this);
        else if(i==-2||i==-3)page(i==-2?-1:1);
        else if(i>=0)choose(x<getWidth()/3?-1:1);
    }
    protected void keyPressed(int key){
        if(key==-11||key==-7){owner.commandAction(back,this);return;}
        remove=journal&&key=='*';if(remove){choose(1);return;}
        int a=getGameAction(key);
        if(a==FIRE||key=='5'){choose(1);return;}
        if(a==LEFT||a==RIGHT){
            if(adjust&&index<4)choose(a==LEFT?-1:1);
            else if(grid){index^=1;repaint();}
            else page(a==LEFT?-1:1);
        }else if(a==UP||a==DOWN){index=(index+rows.size()+(a==UP?-1:1))%rows.size();repaint();}
    }
    protected void keyRepeated(int key){
        if(key==-11||key==-7)return;
        int a=getGameAction(key);
        if(a==UP||a==DOWN||adjust&&index<2&&(a==LEFT||a==RIGHT))keyPressed(key);
    }
}
