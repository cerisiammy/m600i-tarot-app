import javax.microedition.lcdui.*;
final class Layout extends Canvas {
    private final Tarot app;
    private final int[] spots;
    private int focus;
    private final Font font=Font.getFont(Font.FACE_SYSTEM,Font.STYLE_PLAIN,Font.SIZE_SMALL);
    Layout(Tarot a){app=a;focus=a.pos-1;spots=Spread.layouts[a.kind];setTitle("Disposition");}
    private int x(int i){return (spots[i]%10*2+1)*getWidth()/(app.kind==2||app.kind==4?10:6);}
    private int y(int i){
        int area=getHeight()-font.getHeight()*2-10;
        if(app.kind==2)return area/2;
        return (spots[i]/10*2+1)*area/(app.kind==4?8:6);
    }
    protected void paint(Graphics g){
        int w=getWidth(),h=getHeight(),anchor=Graphics.HCENTER|Graphics.TOP;
        g.setColor(Spread.sky[app.book.theme]);g.fillRect(0,0,w,h);g.setFont(font);
        for(int i=0;i<spots.length;i++){
            g.setColor(i==focus?Spread.accents[app.book.theme]:Spread.tile[app.book.theme]);
            g.fillRoundRect(x(i)-17,y(i)-20,34,40,6,6);
            g.setColor(i==focus?Spread.sky[app.book.theme]:Spread.ink[app.book.theme]);
            g.drawString(""+(i+1),x(i),y(i)-font.getHeight()/2,anchor);
            int k=(app.last[i+1]&1)==0?-15:15;
            g.drawLine(x(i)-7,y(i)+k,x(i)+7,y(i)+k);
        }
        g.setColor(Spread.ink[app.book.theme]);
        g.drawString(Spread.roles[app.kind][focus],w/2,h-2*font.getHeight()-5,anchor);
        g.drawString(Cards.name((app.last[focus+1]&255)/2),w/2,h-font.getHeight()-2,anchor);
    }
    private void open(){app.pos=focus+1;app.card();app.page.open(0);}
    protected void pointerReleased(int px,int py){
        for(int i=0;i<spots.length;i++)if(Math.abs(x(i)-px)<20 && Math.abs(y(i)-py)<22){focus=i;open();return;}
    }
    protected void keyPressed(int key){
        if(key==-11){app.backKey(this);return;}
        
        int a=getGameAction(key);
        if(a==FIRE){open();return;}
        focus=(focus+spots.length+((a==UP||a==LEFT)?-1:1))%spots.length;repaint();
    }
}

