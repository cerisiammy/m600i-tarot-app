import javax.microedition.lcdui.*;

final class Themes extends Canvas {
    private final Tarot app;
    private final Desk desk;
    private final Font font=Font.getFont(0,Font.STYLE_PLAIN,Font.SIZE_SMALL);
    private final boolean[] flags=new boolean[4];
    private static final String[] labels={"22 majeurs uniquement","Cartes à l’envers","Économie d’énergie","Lecture grimoire"};
    private int theme,back,focus,frame,paper;
    private Image image;
    Themes(Tarot app,Desk desk){
        this.app=app;this.desk=desk;
        Book b=app.book;paper=b.paper;theme=b.theme;back=b.back;frame=b.frame;flags[3]=b.grimoire;
        flags[0]=b.major;flags[1]=b.reverse;flags[2]=b.eco;
        setFullScreenMode(true);load();
    }
    private void load(){
        try{image=Ornament.back(back);}
        catch(java.io.IOException missing){image=null;}
    }
    private int row(){return Math.max(14,Math.min(34,(getHeight()-88)/8));}
    private void text(Graphics g,String s,int x,int y){
        g.drawString(s,x,y-font.getHeight()/2,Graphics.HCENTER|Graphics.TOP);
    }
    protected void paint(Graphics g){
        int w=getWidth(),r=row(),mid=getHeight()-8*r,cy=3*r+mid/2;
        int bg=Spread.sky[theme],fg=Spread.ink[theme],accent=Spread.accents[theme],tile=Spread.tile[theme];
        g.setFont(font);g.setColor(bg);g.fillRect(0,0,w,getHeight());
        for(int i=0;i<8;i++){
            int y=i*r+(i>=3?mid:0);
            g.setColor(i==7?accent:tile);g.fillRoundRect(4,y+1,w-8,r-3,8,8);
            if(i==focus){g.setColor(i==7?bg:accent);g.drawRoundRect(6,y+2,w-13,r-6,7,7);}
            g.setColor(i==7?bg:fg);
            if(i<3){
                text(g,"<",18,y+r/2);text(g,">",w-18,y+r/2);
                String name=i==0?Spread.themes[theme]:i==1?Ornament.names[back]:Ornament.frames[frame];
                String title=(i==0?"Palette · ":i==1?"Dos · ":"Cadre · ")+name;
                text(g,font.stringWidth(title)>w-52?name:title,w/2,y+r/2);
            }else if(i==7){text(g,"Retour",w/4,y+r/2);text(g,"Enregistrer",3*w/4,y+r/2);}
            else{
                g.drawRoundRect(14,y+r/2-6,12,12,3,3);
                if(flags[i-3])g.fillRect(17,y+r/2-3,7,7);
                g.drawString(labels[i-3],34,y+(r-font.getHeight())/2,Graphics.LEFT|Graphics.TOP);
            }
        }
        Ornament.frame(g,w,28,cy-40,80,theme,frame);
        int cx=(w-76)/2;
        g.setColor(accent);text(g,"Fond des cartes",cx,cy-29);
        for(int i=0;i<2;i++){
            g.setColor(i==0?(paper==0?bg:Book.colors[paper]):tile);g.fillRoundRect(26,cy-16+i*29,w-122,26,8,8);
            g.setColor(i==0?(paper==0?fg:paper==5?0xffffff:0x392519):fg);text(g,i==0?Book.papers[paper]:"<  Couleur  >",cx,cy-3+i*29);
        }
        if(image!=null)g.drawImage(image,w-58,cy-image.getHeight()/2,Graphics.TOP|Graphics.HCENTER);
    }
    private void change(int d){
        if(focus==0)theme=(theme+d+Spread.themes.length)%Spread.themes.length;
        else if(focus==1){back=(back+d+Ornament.names.length)%Ornament.names.length;load();}
        else if(focus==2)frame=(frame+d+4)%4;
        else if(focus<7)flags[focus-3]=!flags[focus-3];
        else {save();return;}
        repaint();
    }
    void save(){
        Book b=app.book;boolean eco=b.eco;
        b.paper=paper;b.frame=frame;b.grimoire=flags[3];b.theme=theme;b.back=back;b.major=flags[0];b.reverse=flags[1];b.eco=flags[2];
        if(eco!=b.eco)app.audioChanged();
        desk.persist(app.menu);
    }
    protected void pointerReleased(int x,int y){
        int r=row(),bottom=getHeight()-5*r;
        if(y<0||y>=getHeight())return;
        if(y<3*r)focus=y/r;
        else if(y>=bottom)focus=3+(y-bottom)/r;
        else if(x<getWidth()-90){paper=(paper+(x<getWidth()/3?5:1))%6;repaint();return;}else focus=1;
        if(focus==7&&x<getWidth()/2){app.home();return;}
        change(x<getWidth()/3?-1:1);
    }
    protected void keyPressed(int k){
        if(k==-11||k==-7){app.home();return;}
        if(k=='#'){paper=(paper+1)%6;repaint();return;}
        int a=getGameAction(k);
        if(a==UP||a==DOWN){focus=(focus+(a==UP?7:1))%8;repaint();}
        else if(a==FIRE||k=='5')change(1);
        else if((a==LEFT||a==RIGHT)&&focus<7)change(a==LEFT?-1:1);
    }
}
