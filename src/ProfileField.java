import javax.microedition.lcdui.*;

// Les modifications restent locales jusqu’à Valider, puis Enregistrer sur le profil.
final class ProfileField extends Canvas {
    static final String[] titles={"Prénom","Date de naissance","Heure de naissance","Lieu de naissance","Note du tirage"};
    private static final String letters="abcdefghijklmnopqrstuvwxyz-' .";
    private static final String accents="àâäæçéèêëîïôöœùûüÿñáíóúãõøß,()";
    private final Tarot app;
    private final Desk owner;
    private final int kind,cols,rows,limit;
    private final boolean numeric;
    private final Font font=Font.getFont(0,0,Font.SIZE_SMALL);
    private final Font bold=Font.getFont(0,Font.STYLE_BOLD,Font.SIZE_MEDIUM);
    private final StringBuffer value=new StringBuffer();
    private int cursor,focus,down=-1;
    private boolean upper,special,symbols;
    private String error="";
    ProfileField(Tarot app,Desk owner,int kind,String initial){
        this.app=app;this.owner=owner;this.kind=kind;
        numeric=kind==1||kind==2;cols=numeric?3:6;rows=numeric?4:5;
        limit=kind==4?768:kind==1?8:kind==2?4:kind==0?32:64;
        for(int i=0;i<initial.length();i++){
            char ch=initial.charAt(i);
            if(!numeric||ch>='0'&&ch<='9')value.append(ch);
        }
        cursor=value.length();upper=cursor==0;
        setFullScreenMode(true);
    }
    private int base(){return cols*rows;}
    private int actions(){return base()+(numeric?0:4);}
    private int top(){return kind==4?Math.min(125,getHeight()*2/5):Math.min(96,getHeight()/3);}
    private int bottom(){return getHeight()-36;}
    private int gridEnd(){return bottom()-(numeric?0:32);}
    private String formatted(int length){
        StringBuffer result=new StringBuffer();
        for(int i=0;i<length;i++){
            if(numeric&&(i==2||i==4))result.append(kind==1?'/':':');
            result.append(value.charAt(i));
        }
        return result.toString();
    }
    private String keyLabel(int i){
        if(i==actions())return "Retour";
        if(i==actions()+1)return kind==4?"Enregistrer":"Valider";
        if(numeric)return i==9?"Vider":i==10?"0":i==11?"Effacer":""+(i+1);
        if(i>=base())return i==30?(upper?"abc":"ABC"):i==31?(special?(kind==4?"123":"A–Z"):symbols?"A–Z":"Éà"):i==32?"Espace":"Effacer";
        if(symbols)return i==29?"NL":""+"1234567890.,?!:;+-/()@#%&*=_'".charAt(i);
        char ch=(special?accents:letters).charAt(i);
        if(ch==' ')return "_";
        return ""+(upper?Character.toUpperCase(ch):ch);
    }
    private void drawKey(Graphics g,int i,int col,int count,int y,int height){
        int x=col*getWidth()/count,w=(col+1)*getWidth()/count-x,t=app.book.theme;
        boolean on=i==focus||i==down;
        g.setColor(on?Spread.accents[t]:Spread.tile[t]);
        g.fillRoundRect(x+2,y+2,w-4,height-4,9,9);
        g.setColor(on?Spread.sky[t]:Spread.ink[t]);
        g.drawString(keyLabel(i),x+w/2,y+(height-font.getHeight())/2,Graphics.TOP|Graphics.HCENTER);
    }
    String content(){return value.toString();}
    private void drawNote(Graphics g,int w,int t){
        int fh=font.getHeight(),n=Math.max(1,(top()-32)/fh);
        int[] starts=new int[n],ends=new int[n];
        String s=content();
        int p=0,row=0,current=0;
        do{
            int end=p,width=font.stringWidth("|");
            while(end<s.length()&&s.charAt(end)!='\n'){
                width+=font.substringWidth(s,end,1);
                if(width>w-50)break;
                end++;
            }
            int next=end;
            if(end==s.length()||s.charAt(end)=='\n')next++;
            else if(end==p)next=++end;
            if(cursor>=p)current=row;
            starts[row%n]=p;ends[row%n]=end;
            row++;p=next;
        }while(p<=s.length()&&(p<=cursor||row<n));
        g.setColor(Spread.tile[t]);g.fillRoundRect(2,30,w-4,top()-31,8,8);
        g.setColor(Spread.ink[t]);
        for(int i=Math.max(0,row-n);i<row;i++){
            int a=starts[i%n],b=ends[i%n];
            String line=i==current?s.substring(a,cursor)+"|"+s.substring(cursor,b):s.substring(a,b);
            g.drawString(line,24,31+(i-Math.max(0,row-n))*fh,Graphics.TOP|Graphics.LEFT);
        }
        g.drawString("<",5,top()/2,Graphics.TOP|Graphics.LEFT);
        g.drawString(">",w-16,top()/2,Graphics.TOP|Graphics.LEFT);
    }
    protected void showNotify(){repaint();}
    protected void paint(Graphics g){
        int w=getWidth(),t=app.book.theme,anchor=Graphics.HCENTER|Graphics.TOP;
        g.setColor(Spread.sky[t]);g.fillRect(0,0,w,getHeight());
        g.setColor(Spread.accents[t]);g.setFont(bold);
        g.drawString(kind==4?"Note · "+value.length()+"/768":titles[kind],w/2,4,anchor);
        g.setFont(font);
        if(kind==4)drawNote(g,w,t);
        else{
        int y=top()-54;
        g.setColor(Spread.tile[t]);g.fillRoundRect(5,y,w-10,29,8,8);
        g.setColor(Spread.ink[t]);
        String text=formatted(cursor)+"|"+formatted(value.length()).substring(formatted(cursor).length());
        while(font.stringWidth(text)>w-26){
            if(text.indexOf('|')>text.length()/2)text=text.substring(1);
            else text=text.substring(0,text.length()-1);
        }
        g.drawString(text,w/2,y+(29-font.getHeight())/2,anchor);
        g.setColor(Spread.accents[t]);
        g.drawString(error.length()>0?error:kind==1?"JJ / MM / AAAA":kind==2?"HH : MM":kind==0?"Facultatif":"Ville de naissance",w/2,y+31,anchor);
        }
        for(int r=0;r<rows;r++){
            int a=top()+r*(gridEnd()-top())/rows,b=top()+(r+1)*(gridEnd()-top())/rows;
            for(int c=0;c<cols;c++)drawKey(g,r*cols+c,c,cols,a,b-a);
        }
        if(!numeric)for(int c=0;c<4;c++)drawKey(g,base()+c,c,4,gridEnd(),32);
        for(int c=0;c<2;c++)drawKey(g,actions()+c,c,2,bottom(),36);
    }
    private int hit(int x,int y){
        if(x<0||x>=getWidth()||y<top()||y>=getHeight())return -1;
        if(y>=bottom())return actions()+x*2/getWidth();
        if(y>=gridEnd())return base()+x*4/getWidth();
        return (y-top())*rows/(gridEnd()-top())*cols+x*cols/getWidth();
    }
    private void insert(char ch){
        if(value.length()>=limit)return;
        if(numeric&&(ch<'0'||ch>'9'))return;
        value.insert(cursor++,ch);upper=kind==4?ch=='\n':ch==' '||ch=='-'||ch==39;
        special=symbols=false;error="";repaint();
    }
    private void erase(){
        if(cursor>0)value.deleteCharAt(--cursor);
        upper=cursor==0;error="";repaint();
    }
    private void submit(){
        String s=kind==4?content():formatted(value.length()).trim();
        if(kind==1&&!Almanac.valid(s,"00:00","x"))error="Date invalide";
        else if(kind==2&&!Almanac.valid("01/01/2000",s,"x"))error="Heure invalide";
        else if(kind==3&&s.length()==0)error="Indique un lieu";
        else{owner.finishField(this,s);return;}
        repaint();
    }
    private void choose(int i){
        if(i==actions()){owner.finishField(this,null);return;}
        if(i==actions()+1){submit();return;}
        if(numeric&&i==9){value.setLength(0);cursor=0;error="";}
        else if(numeric&&i==11||!numeric&&i==33)erase();
        else if(!numeric&&i==30)upper=!upper;
        else if(!numeric&&i==31){
            if(symbols)symbols=false;
            else if(special){special=false;symbols=kind==4;}
            else special=true;
        }
        else if(symbols&&i==29)insert('\n');
        else if(!numeric&&(i==32||!special&&!symbols&&i==28))insert(' ');
        else insert(keyLabel(i).charAt(0));
        repaint();
    }
    protected void pointerPressed(int x,int y){down=hit(x,y);repaint();}
    protected void pointerReleased(int x,int y){
        int i=down;down=-1;
        if(kind==4&&i<0&&y>=30&&y<top())cursor=Math.max(0,Math.min(value.length(),cursor+(x<getWidth()/2?-1:1)));
        if(i>=0&&i==hit(x,y)){focus=i;app.sparkle();choose(i);}
        repaint();
    }
    protected void keyPressed(int k){
        if(k==-11||k==-7){owner.finishField(this,null);return;}
        if(k==8||k==-8||k==127){erase();return;}
        if(k==10||k==13){if(kind==4)insert('\n');else submit();return;}
        if(k>=32&&k<=65535){insert((char)k);return;}
        int a=getGameAction(k);
        if(a==LEFT||a==RIGHT)cursor=Math.min(value.length(),Math.max(0,cursor+(a==LEFT?-1:1)));
        else if(a==UP||a==DOWN)focus=(focus+actions()+2+(a==UP?-1:1))%(actions()+2);
        else if(a==FIRE){if(focus<actions())submit();else choose(focus);}
        repaint();
    }
    protected void keyRepeated(int k){if(k==8||k==-8||k==127)erase();else if(kind==4&&(getGameAction(k)==LEFT||getGameAction(k)==RIGHT))keyPressed(k);}
}
