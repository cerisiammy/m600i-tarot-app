import javax.microedition.lcdui.*;

final class Themes extends Canvas {
    private final Tarot app;
    private final Desk desk;
    private final Font font=Font.getFont(0,Font.STYLE_PLAIN,Font.SIZE_SMALL);
    private final boolean[] flags=new boolean[3];
    private static final String[] labels={"22 majeurs uniquement","Cartes à l’envers","Économie d’énergie"};
    private int theme,back,focus;
    private Image image;
    Themes(Tarot app,Desk desk){
        this.app=app;this.desk=desk;
        Book b=app.book;theme=b.theme;back=b.back;
        flags[0]=b.major;flags[1]=b.reverse;flags[2]=b.eco;
        setTitle("Thèmes et tirages");load();
    }
    private void load(){
        try{image=Ornament.back(back);}
        catch(java.io.IOException missing){image=null;}
    }
    private int row(){return Math.max(22,Math.min(38,(getHeight()-86)/6));}
    private void text(Graphics g,String s,int x,int y){
        g.drawString(s,x,y-font.getHeight()/2,Graphics.HCENTER|Graphics.TOP);
    }
    protected void paint(Graphics g){
        int w=getWidth(),r=row(),mid=getHeight()-6*r,cy=2*r+mid/2;
        int bg=Spread.sky[theme],fg=Spread.ink[theme],accent=Spread.accents[theme],tile=Spread.tile[theme];
        g.setFont(font);g.setColor(bg);g.fillRect(0,0,w,getHeight());
        for(int i=0;i<6;i++){
            int y=i*r+(i>=2?mid:0);
            g.setColor(i==5?accent:tile);g.fillRoundRect(4,y+1,w-8,r-3,8,8);
            if(i==focus){g.setColor(i==5?bg:accent);g.drawRoundRect(6,y+2,w-13,r-6,7,7);}
            g.setColor(i==5?bg:fg);
            if(i<2){
                text(g,"<",18,y+r/2);text(g,">",w-18,y+r/2);
                String name=i==0?Spread.themes[theme]:Ornament.names[back];
                String title=(i==0?"Palette · ":"Dos · ")+name;
                text(g,font.stringWidth(title)>w-52?name:title,w/2,y+r/2);
            }else if(i==5)text(g,"Enregistrer",w/2,y+r/2);
            else{
                g.drawRoundRect(14,y+r/2-6,12,12,3,3);
                if(flags[i-2])g.fillRect(17,y+r/2-3,7,7);
                g.drawString(labels[i-2],34,y+(r-font.getHeight())/2,Graphics.LEFT|Graphics.TOP);
            }
        }
        int cx=(w-76)/2;
        g.setColor(accent);text(g,"T A R O T",cx,cy-29);
        for(int i=0;i<2;i++){
            g.setColor(i==0?accent:tile);g.fillRoundRect(10,cy-16+i*29,w-96,26,8,8);
            g.setColor(i==0?bg:fg);text(g,i==0?"Nouveau tirage":"Journal",cx,cy-3+i*29);
        }
        if(image!=null)g.drawImage(image,w-41,cy-40,Graphics.TOP|Graphics.HCENTER);
    }
    private void change(int d){
        if(focus==0)theme=(theme+d+Spread.themes.length)%Spread.themes.length;
        else if(focus==1){back=(back+d+Ornament.names.length)%Ornament.names.length;load();}
        else if(focus<5)flags[focus-2]=!flags[focus-2];
        else {save();return;}
        repaint();
    }
    void save(){
        Book b=app.book;boolean eco=b.eco;
        b.theme=theme;b.back=back;b.major=flags[0];b.reverse=flags[1];b.eco=flags[2];
        if(eco!=b.eco)app.audioChanged();
        desk.persist(app.menu);
    }
    protected void pointerReleased(int x,int y){
        int r=row(),bottom=getHeight()-4*r;
        if(y<0||y>=getHeight())return;
        if(y<2*r)focus=y/r;
        else if(y>=bottom)focus=2+(y-bottom)/r;
        else focus=x<getWidth()-78?0:1;
        change(x<getWidth()/3?-1:1);
    }
    protected void keyPressed(int k){
        if(k==-11||k==-7){app.home();return;}
        int a=getGameAction(k);
        if(a==UP||a==DOWN){focus=(focus+(a==UP?5:1))%6;repaint();}
        else if(a==FIRE||k=='5')change(1);
        else if((a==LEFT||a==RIGHT)&&focus<5)change(a==LEFT?-1:1);
    }
}
