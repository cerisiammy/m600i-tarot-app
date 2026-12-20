import javax.microedition.lcdui.*;

final class Home extends Canvas {
    private static final int MORE=13, EXIT=14, HOME=15;
    private static final int[][] pages={{0,6,1,2,3,4,7,11,MORE},{0,5,8,9,10,12,11,HOME,EXIT}};
    private static final String[] titles={"Nouveau tirage","Dernier tirage","Journal","Bibliothèque","Favoris","Statistiques","Aujourd’hui","Lune","Mon profil","Thèmes","Sons","Musique","Raccourci","Plus","Quitter","Accueil"};
    private final Tarot app;
    private final Glitter dust=new Glitter();
    private final Font normal=Font.getFont(0,Font.STYLE_PLAIN,Font.SIZE_MEDIUM);
    private final Font small=Font.getFont(0,Font.STYLE_PLAIN,Font.SIZE_SMALL);
    private final Font bold=Font.getFont(0,Font.STYLE_BOLD,Font.SIZE_LARGE);
    private int page,focus,down=-1,sky,gold;
    Home(Tarot app){this.app=app;setFullScreenMode(true);}
    private int top(){return getHeight()/7;}
    private int grid(){return getHeight()/3;}
    private int end(){return getHeight()-Math.max(30,getHeight()/9);}
    private int row(int n){return grid()+(end()-grid())*n/3;}
    private void label(Graphics g,String s,Font font,int x,int y,int width){
        if(font.stringWidth(s)>width)font=small;
        if(font.stringWidth(s)>width){
            while(s.length()>0 && font.stringWidth(s+"...")>width)s=s.substring(0,s.length()-1);
            s+="...";
        }
        g.setFont(font);
        g.drawString(s,x,y-font.getHeight()/2,Graphics.HCENTER|Graphics.TOP);
    }
    private void star(Graphics g,int x,int y,int r){
        g.fillTriangle(x-r,y,x,y-2,x+r,y);
        g.fillTriangle(x-r,y,x,y+2,x+r,y);
        g.fillTriangle(x,y-r-2,x-2,y,x+2,y);
        g.fillTriangle(x,y+r+2,x-2,y,x+2,y);
    }
    private void moon(Graphics g,int x,int y,int bg){
        int ink=g.getColor();
        g.fillArc(x-9,y-9,19,19,0,360);
        g.setColor(bg);g.fillArc(x-3,y-12,16,16,0,360);
        g.setColor(ink);star(g,x+6,y-4,2);
    }
    private void icon(Graphics g,int id,int x,int y,int bg){
        switch(id){
        case 0:
            g.drawRoundRect(x-14,y-7,12,18,3,3);
            g.drawRoundRect(x+2,y-7,12,18,3,3);
            int ink=g.getColor();g.setColor(bg);g.fillRect(x-7,y-12,15,22);g.setColor(ink);
            g.drawRoundRect(x-7,y-12,14,21,4,4);star(g,x,y-2,4);break;
        case 1:
            g.drawArc(x-9,y-9,18,18,135,315);g.fillTriangle(x-9,y-9,x-9,y-3,x-3,y-3);
            g.drawLine(x,y-5,x,y);g.drawLine(x,y,x+4,y+2);break;
        case 2:
            g.drawRoundRect(x-7,y-9,15,18,3,3);g.drawLine(x-4,y-8,x-4,y+8);
            for(int i=-4;i<=4;i+=4)g.drawLine(x-1,y+i,x+5,y+i);break;
        case 3:
            g.drawRoundRect(x-10,y-7,10,15,4,4);g.drawRoundRect(x,y-7,10,15,4,4);
            for(int j=-3;j<=3;j+=3){g.drawLine(x-7,y+j,x-3,y+j);g.drawLine(x+3,y+j,x+7,y+j);}break;
        case 4:
            g.fillTriangle(x,y-10,x-6,y+8,x+9,y-3);g.fillTriangle(x,y-10,x+6,y+8,x-9,y-3);
            g.fillTriangle(x-9,y-3,x+9,y-3,x,y+4);break;
        case 5:for(int k=0;k<3;k++)g.fillRoundRect(x-8+k*7,y+1-5*k,4,8+5*k,2,2);break;
        case 6:
            g.drawArc(x-5,y-5,10,10,0,360);
            for(int a=-1;a<=1;a++)for(int b=-1;b<=1;b++)if(a!=0||b!=0){
                int r=a*b==0?10:7;g.drawLine(x+a*r,y+b*r,x+a*(r-2),y+b*(r-2));
            }break;
        case 7:moon(g,x,y,bg);break;
        case 8:g.drawArc(x-4,y-9,8,8,0,360);g.drawArc(x-9,y+1,18,14,0,180);break;
        case 9:g.drawRoundRect(x-9,y-7,18,14,4,4);star(g,x,y,5);break;
        case 10:for(int n=-2;n<=2;n++){int h=9-Math.abs(n)*3;g.fillRoundRect(x+4*n-1,y-h,3,2*h,2,2);}break;
        case 11:g.fillArc(x-7,y+2,8,7,0,360);g.fillRect(x-1,y-8,2,14);g.fillTriangle(x,y-8,x+8,y-5,x,y-2);break;
        case 12:g.drawRoundRect(x-11,y-7,22,14,3,3);for(int u=-7;u<=7;u+=4)g.fillRect(x+u,y-3,2,2);g.drawLine(x-5,y+3,x+5,y+3);break;
        case MORE:for(int z=-1;z<=1;z++)g.fillArc(x+z*6-1,y-1,3,3,0,360);break;
        case HOME:g.drawLine(x-7,y,x+7,y);g.drawLine(x-7,y,x,y-6);g.drawLine(x-7,y,x,y+6);break;
        case EXIT:g.drawArc(x-7,y-7,14,14,125,290);g.drawLine(x,y-9,x,y);break;
        }
    }
    protected void paint(Graphics g){
        int w=getWidth(),h=getHeight(),half=w/2;
        int t=app.book.theme;sky=Spread.sky[t];gold=Spread.accents[t];
        g.setColor(sky);g.fillRect(0,0,w,h);
        g.setColor(Spread.line[t]);
        for(int i=1;i<30;i++)g.fillRect((i*71)%w,(i*i*13)%top(),1,1);
        g.setColor(gold);
        Ornament.corners(g,8,w-9,6,gold);
        moon(g,half-52,top()/2,sky);star(g,half+56,top()/2,4);
        label(g,page==0?"T A R O T":"Options",bold,half+3,top()/2,84);
        for(int i=0;i<9;i++){
            int id=pages[page][i],r=(i-1)/2;
            int x=i==0?8:8+(i-1)%2*(half-5), y=i==0?top():i>=7?end():row(r);
            int width=i==0?w-16:half-11,height=(i==0?grid():i>=7?h:row(r+1))-y-5;
            boolean selected=i==focus;
            int bg=down==i?Spread.ink[t]:selected?gold:i>=7?sky:Spread.tile[t];
            g.setColor(bg);g.fillRoundRect(x,y,width,height,12,12);
            g.setColor(selected?gold:Spread.line[t]);g.drawRoundRect(x,y,width-1,height-1,12,12);
            int cy=y+height/2,cx=x+width/2;
            g.setColor(selected?sky:gold);
            if(i==0){
                icon(g,id,x+24,cy,bg);
                label(g,titles[id],bold,cx+7,cy,width-64);
                g.drawLine(x+width-17,cy-4,x+width-13,cy);g.drawLine(x+width-17,cy+4,x+width-13,cy);
            }else if(i>=7){
                icon(g,id,x+17,cy,bg);label(g,titles[id],small,cx+9,cy,width-32);
            }else{
                boolean tall=height>=normal.getHeight()+28;
                if(tall)icon(g,id,cx,y+(height-normal.getHeight())/2,bg);
                g.setColor(selected?sky:Spread.ink[t]);
                label(g,titles[id],normal,cx,tall?y+height-normal.getHeight()/2-5:cy,width-6);
            }
        }
        dust.paint(g,this);
    }
    private int hit(int x,int y){
        if(x<0||x>=getWidth()||y<top()||y>=getHeight())return -1;
        if(y<grid())return 0;
        int col=x<getWidth()/2?0:1;
        return col+(y>=end()?7:y>=row(2)?5:y>=row(1)?3:1);
    }
    protected void pointerPressed(int x,int y){
        down=hit(x,y);if(down>=0)focus=down;
        if(!app.book.eco)dust.touch(this,x,y);
        repaint();
    }
    protected void pointerReleased(int x,int y){
        int old=down;down=-1;repaint();
        if(old>=0 && old==hit(x,y))open();
    }
    protected void hideNotify(){down=-1;}
    void returnHome(){page=0;focus=0;down=-1;repaint();}
    protected void keyPressed(int key){
        if(key==-11 || key==-7){returnHome();return;}
        int a=getGameAction(key);
        if(key==KEY_NUM5||a==FIRE){open();return;}
        if(key==KEY_POUND){page=1-page;focus=0;}
        else if(a==LEFT||a==RIGHT){if(focus>0)focus+=focus%2==1?1:-1;}
        else if(a==UP)focus=focus==0?8:focus-1;
        else if(a==DOWN)focus=focus==8?0:focus+1;
        repaint();
    }
    private void open(){
        int id=pages[page][focus];
        if(id==MORE||id==HOME){app.sparkle();page=id==MORE?1:0;focus=0;repaint();}
        else app.openMenu(id);
    }
}


