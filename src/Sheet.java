import javax.microedition.lcdui.*;
import java.util.Vector;

final class Sheet extends Canvas {
    final Tarot app;
    final CommandListener owner;
    final Command back;
    final String title;
    final Command[] buttons=new Command[5];
    final Vector lines=new Vector();
    final Font small=Font.getFont(0,0,Font.SIZE_SMALL);
    final Font bold=Font.getFont(0,Font.STYLE_BOLD,Font.SIZE_MEDIUM);
    int count,focus,scroll,start,last;
    Sheet(Tarot app,String title,CommandListener owner,Command back){
        this.app=app;this.title=title;this.owner=owner;this.back=back;setFullScreenMode(true);
    }
    void action(Command c){buttons[count++]=c;}
    void append(String s){
        int p=0;
        while(p<s.length()){
            int end=p;
            while(end<s.length()&&s.charAt(end)!='\n'&&small.substringWidth(s,p,end-p+1)<=getWidth()-26)end++;
            if(end<s.length()&&s.charAt(end)!='\n'){
                end=Spread.wordBreak(s,p,end);
            }
            lines.addElement(s.substring(p,end));
            p=end==p||end<s.length()&&(s.charAt(end)==' '||s.charAt(end)=='\n')?end+1:end;
        }
    }
    int top(){return getHeight()-32*(1+(count+1)/2);}
    int max(){return Math.max(0,lines.size()*small.getHeight()-top()+42);}
    void move(int delta){scroll=Math.max(0,Math.min(max(),scroll+delta));repaint();}
    protected void showNotify(){repaint();}
    protected void paint(Graphics g){
        int t=app.book.theme,w=getWidth(),anchor=Graphics.HCENTER|Graphics.TOP;
        g.setColor(Spread.sky[t]);g.fillRect(0,0,w,getHeight());
        g.setFont(title.indexOf('’')>=0||bold.stringWidth(title)>w-10?small:bold);g.setColor(Spread.accents[t]);g.drawString(title,w/2,6,anchor);
        g.drawLine(12,31,w-13,31);
        g.setFont(small);g.setColor(Spread.ink[t]);g.setClip(0,36,w,top()-37);
        for(int i=scroll/small.getHeight();i<lines.size();i++){
            int y=38+i*small.getHeight()-scroll;if(y>=top())break;
            g.drawString((String)lines.elementAt(i),10,y,Graphics.LEFT|Graphics.TOP);
        }
        g.setClip(0,0,w,getHeight());
        if(max()>0)g.fillRect(w-6,36+(top()-52)*scroll/max(),2,14);
        for(int i=0;i<=count;i++){
            int x=i==count?0:i%2*w/2,y=i==count?getHeight()-32:top()+32*(i/2);
            int width=i==count||i==count-1&&count%2==1?w:w/2;
            g.setColor(i==focus?Spread.accents[t]:Spread.tile[t]);g.fillRoundRect(x+3,y,width-6,29,8,8);
            g.setColor(i==focus?Spread.sky[t]:Spread.ink[t]);
            g.drawString(i==count?"Retour":buttons[i].getLabel(),x+width/2,y+(29-small.getHeight())/2,anchor);
        }
    }
    void fire(int i){owner.commandAction(i==count?back:buttons[i],this);}
    protected void pointerPressed(int x,int y){start=last=y;}
    protected void pointerDragged(int x,int y){if(start<top())move(last-y);last=y;}
    protected void pointerReleased(int x,int y){
        if(y<top()||Math.abs(y-start)>10)return;
        if(y>=getHeight()-32){fire(count);return;}
        int i=2*((y-top())/32);fire(Math.min(count-1,i+(x>=getWidth()/2?1:0)));
    }
    protected void keyPressed(int k){
        if(k==-7||k==-11){fire(count);return;}
        int a=getGameAction(k);
        if(a==UP||a==DOWN){
            int d=a==UP?-1:1;
            if(d<0?scroll>0:scroll<max())move(d*small.getHeight());
            else{focus=(focus+count+1+d)%(count+1);repaint();}
        }else if(a==LEFT||a==RIGHT){focus=(focus+count+1+(a==LEFT?-1:1))%(count+1);repaint();}
        else if(a==FIRE)fire(focus);
    }
    protected void keyRepeated(int k){if(k!=-7&&k!=-11&&(getGameAction(k)==UP||getGameAction(k)==DOWN))keyPressed(k);}
}
