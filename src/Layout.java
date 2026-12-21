import javax.microedition.lcdui.*;

final class Layout extends Canvas {
    private final Tarot app;
    private final int[] spots;
    private final int[][] axes;
    private final Font font=Font.getFont(Font.FACE_SYSTEM,Font.STYLE_PLAIN,Font.SIZE_SMALL);
    private int focus,start=-1,axis=-1;
    private boolean all;
    Layout(Tarot a){
        app=a;focus=a.pos-1;spots=Spread.layouts[a.kind];axes=Spread.paths(a.kind);
        setFullScreenMode(true);
    }
    private int footer(){return getHeight()-2*font.getHeight()-45;}
    int x(int i){return (spots[i]%10*2+1)*getWidth()/(app.kind==2||app.kind==4?10:6);}
    int y(int i){
        if(app.kind==2)return footer()/2;
        return (spots[i]/10*2+1)*footer()/(app.kind==4?8:6);
    }
    private int half(){return Math.min(20,footer()/(app.kind==4?8:6)-3);}
    private boolean selected(int i){
        if(all)return true;
        if(axis<0)return focus==i;
        for(int j=0;j<axes[axis].length;j++)if(axes[axis][j]==i+1)return true;
        return false;
    }
    private void line(Graphics g,int[] path){
        for(int j=1;j<path.length;j++){
            int a=path[j-1]-1,b=path[j]-1;
            for(int d=-1;d<=1;d++){
                g.drawLine(x(a)+d,y(a),x(b)+d,y(b));
                g.drawLine(x(a),y(a)+d,x(b),y(b)+d);
            }
        }
    }
    private String label(){
        if(all)return "Ensemble";
        if(axis<0)return Spread.roles[app.kind][focus]+" · "+Cards.name((app.last[focus+1]&255)/2);
        String s=(app.kind==3&&axis>=2 || app.kind==4&&axis>=3)?"Diagonale":"Ligne";
        for(int j=0;j<axes[axis].length;j++)s+=(j==0?" ":"-")+axes[axis][j];
        return s;
    }
    protected void showNotify(){repaint();}
    protected void paint(Graphics g){
        int w=getWidth(),h=getHeight(),anchor=Graphics.HCENTER|Graphics.TOP,t=app.book.theme;
        int bg=Spread.sky[t],accent=Spread.accents[t],ink=Spread.ink[t];
        g.setColor(bg);g.fillRect(0,0,w,h);g.setFont(font);
        g.setColor(Spread.line[t]);
        for(int p=0;p<axes.length;p++)line(g,axes[p]);
        if(axis>=0){g.setColor(accent);line(g,axes[axis]);}
        int rh=half(),rw=Math.min(17,rh);
        for(int i=0;i<spots.length;i++){
            boolean on=selected(i);
            g.setColor(on?accent:Spread.tile[t]);
            g.fillRoundRect(x(i)-rw,y(i)-rh,2*rw,2*rh,6,6);
            g.setColor(on?bg:ink);
            g.drawString(""+(i+1),x(i),y(i)-font.getHeight()/2,anchor);
            int k=(app.last[i+1]&1)==0?3-rh:rh-3;
            g.drawLine(x(i)-6,y(i)+k,x(i)+6,y(i)+k);
        }
        g.setColor(ink);
        String s=label();
        if(font.stringWidth(s)>w-4 && axis<0 && !all){
            g.drawString(Spread.roles[app.kind][focus],w/2,footer()+1,anchor);
            s=Cards.name((app.last[focus+1]&255)/2);
        }
        g.drawString(s,w/2,footer()+font.getHeight()+1,anchor);
        for(int i=0;i<3;i++){
            int left=i==0?4:i==1?49:w-45;
            int width=i==1?w/2-49:41;
            g.setColor(i==1?accent:Spread.tile[t]);g.fillRoundRect(left,h-37,width,34,8,8);
            g.setColor(i==1?bg:ink);
            g.drawString(i==0?"<":i==2?">":"Lire",left+width/2,h-20-font.getHeight()/2,anchor);
        }
        g.drawString("Retour",3*w/4-22,h-20-font.getHeight()/2,anchor);
    }
    private int hit(int px,int py){
        for(int i=0;i<spots.length;i++)if(Math.abs(x(i)-px)<=19 && Math.abs(y(i)-py)<=half()+1)return i;
        return -1;
    }
    int between(int a,int b){
        if(a<0||b<0||a==b)return -1;
        for(int k=0;k<axes.length;k++){
            boolean first=false,second=false;
            for(int j=0;j<axes[k].length;j++){
                if(axes[k][j]==a+1)first=true;
                if(axes[k][j]==b+1)second=true;
            }
            if(first&&second)return k;
        }
        return -1;
    }
    private int near(int px,int py){
        int best=101,found=-1;
        for(int k=0;k<axes.length;k++)for(int j=1;j<axes[k].length;j++){
            int a=axes[k][j-1]-1,b=axes[k][j]-1,dx=x(b)-x(a),dy=y(b)-y(a);
            int len=dx*dx+dy*dy,dot=(px-x(a))*dx+(py-y(a))*dy;
            if(dot<0||dot>len||len==0)continue;
            int u=px-x(a)-dx*dot/len,v=py-y(a)-dy*dot/len;
            if(u*u+v*v<best){best=u*u+v*v;found=k;}
        }
        return found;
    }
    private void cycle(int d){
        int n=axes.length+1;
        int p=((all?axes.length:axis)+d+n)%n;
        if(axis<0&&!all&&d<0)p=axes.length;
        all=p==axes.length;axis=all?-1:p;repaint();
    }
    private void open(){
        app.sparkle();app.pos=focus+1;app.card();app.overview=this;
        app.page.open(all?1:axis<0?0:axis+2);

    }
    protected void pointerPressed(int px,int py){start=hit(px,py);}
    protected void pointerDragged(int px,int py){
        int a=between(start,hit(px,py));
        if(a>=0){all=false;axis=a;repaint();}
    }
    protected void pointerReleased(int px,int py){
        int from=start;start=-1;
        if(py>=getHeight()-40){
            if(from>=0)return;
            if(px<48)cycle(-1);else if(px>=getWidth()-48)cycle(1);else if(px>=getWidth()/2)app.screen.setCurrent(app.page);else open();
            return;
        }
        int card=hit(px,py);
        int a=card<0?near(px,py):between(from,card);
        if(a>=0){
            boolean again=axis==a && from<0;
            axis=a;all=false;repaint();if(again)open();
        }else if(card>=0 && (from<0 || from==card)){
            focus=card;axis=-1;all=false;open();
        }
    }
    protected void keyPressed(int key){
        if(key==-11||key==-7){app.screen.setCurrent(app.page);return;}
        int a=getGameAction(key);
        if(a==FIRE||key=='5'){open();return;}
        if(a==LEFT||a==RIGHT){cycle(a==LEFT?-1:1);return;}
        if(a==UP||a==DOWN){
            focus=(focus+spots.length+(a==UP?-1:1))%spots.length;
            axis=-1;all=false;repaint();
        }
    }
}
