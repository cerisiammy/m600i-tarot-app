import javax.microedition.lcdui.*;
import java.io.IOException;

final class Ornament {
    static final String[] names={"Lune et pavots","Soleil et roses","Papillon et lis","Ombelles et feuilles",
        "Iris et volutes","Girolles et mousse","Lierre et abeille","Étoiles et rosace"};

    static final String[] frames={"Lierre","Astres","Losanges","Sans cadre"};
    static void frame(Graphics g,int w,int margin,int y,int h,int theme,int style){
        if(style==0){ivy(g,w,margin,y,h,theme);return;}
        if(style==3||margin<10)return;
        for(int side=0;side<2;side++){
            int x=side==0?margin/2:w-1-margin/2;
            g.setColor(Spread.line[theme]);
            g.drawLine(x,y+3,x,y+h-4);
            for(int j=13;j<h-7;j+=26){
                int a=y+j;
                g.setColor(Spread.accents[theme]);
                if(style==1){
                    g.drawArc(x-4,a-4,8,8,0,360);
                    g.drawLine(x-3,a+9,x+3,a+9);
                    g.drawLine(x,a+5,x,a+13);
                }else{
                    g.drawLine(x,a-8,x+4,a);g.drawLine(x+4,a,x,a+8);
                    g.drawLine(x,a+8,x-4,a);g.drawLine(x-4,a,x,a-8);
                }
            }
        }
    }
    private static void leaf(Graphics g,int x,int y,int dx,int dy){
        int mx=x+dx/2,my=y+dy/2,u=dy/4,v=-dx/4;
        g.fillTriangle(x,y,mx+u,my+v,x+dx,y+dy);
        g.fillTriangle(x,y,mx-u,my-v,x+dx,y+dy);
    }
    static void corners(Graphics g,int left,int right,int y,int color){
        g.setColor(color);
        for(int s=-1;s<=1;s+=2){
            int x=s==1?left:right;
            g.drawLine(x,y+21,x,y+5);g.drawLine(x,y+5,x+s*5,y);
            g.drawLine(x+s*5,y,x+s*30,y);
            g.drawArc(s==1?x:x-39,y,39,39,s==1?90:0,90);
            g.drawArc(s==1?x+4:x-14,y+3,10,10,0,295);
            leaf(g,x+s*4,y+12,7*s,4);
            leaf(g,x+s*4,y+12,-2*s,8);
            leaf(g,x+s*17,y+2,8*s,5);
            g.fillArc(x+s*33-1,y-1,3,3,0,360);
        }
    }
    // Deux tiges de lierre, contenues dans les marges de la carte.
    static void ivy(Graphics g,int width,int margin,int y,int height,int theme){
        if(margin<12 || height<64)return;
        int span=Math.min(10,(margin-5)/2);
        int count=Math.max(2,height/35);
        for(int side=-1;side<=1;side+=2){
            int x=side<0?margin/2:width-1-margin/2;
            g.setColor(Spread.line[theme]);
            g.drawLine(x,y+3,x,y+height-4);
            for(int j=0;j<count;j++){
                int a=y+3+(height-6)*j/count,b=y+3+(height-6)*(j+1)/count;
                int mid=(a+b)/2,d=j%2==0?side:-side;
                g.setColor(Spread.line[theme]);
                g.drawArc(x-span/2,a,span,b-a,d>0?-90:90,180);
                g.setColor(Spread.accents[theme]);
                leaf(g,x,mid+4,d*span,-12);
                leaf(g,x,mid+5,-d*span,-6);
                g.fillArc(x-1,a-1,3,3,0,360);
            }
            g.fillArc(x-1,y+height-5,3,3,0,360);
        }
    }
    private static void flower(Graphics g,int x,int y,int c,int center){
        g.setColor(c);
        for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++)
            if(i*i+j*j==1)g.fillArc(x+i*3-2,y+j*3-2,5,5,0,360);
        g.setColor(center);g.fillArc(x-2,y-2,5,5,0,360);
    }
    static Image back(int n)throws IOException{
        if(n<4)return Image.createImage("/art/back"+n+".png");
        Image image=Image.createImage(64,80);
        Graphics g=image.getGraphics();
        int bg=Spread.sky[n],ink=Spread.accents[n],gold=n==4?0xb67831:n==5?0xf0af61:n==6?0x936018:0xe9b569;
        g.setColor(bg);g.fillRect(0,0,64,80);
        g.setColor(ink);g.drawRoundRect(0,0,63,79,8,8);
        g.setColor(gold);g.drawRoundRect(3,3,57,73,9,9);
        g.drawArc(6,7,51,65,0,360);
        corners(g,5,58,5,ink);
        for(int s=-1;s<=1;s+=2){
            g.setColor(ink);g.drawArc(s<0?6:34,47,23,26,0,360);
            for(int j=0;j<3;j++)leaf(g,32+s*(10+j*4),68-j*5,s*6,-8);
            flower(g,32+s*21,66,gold,ink);
        }
        g.setColor(ink);
        if(n==4){
            g.drawLine(32,32,32,67);
            for(int s=-1;s<=1;s+=2){
                leaf(g,32,63,s*15,-22);leaf(g,32,35,s*14,-12);
                g.fillArc(26+s*10,33,12,10,0,230);
            }
            leaf(g,32,38,0,-23);g.setColor(gold);leaf(g,32,44,0,-15);
        }else if(n==5){
            for(int j=0;j<2;j++){
                int x=25+j*17,y=26+j*15,r=14-j*5;
                g.setColor(ink);g.fillTriangle(x-2,y,x+2,y,x+5-j*9,61);
                g.setColor(gold);g.fillArc(x-r,y-7,r*2,15,0,360);
                g.setColor(bg);g.drawArc(x-r+2,y-5,r*2-4,9,0,360);
                g.setColor(ink);for(int k=-2;k<=2;k++)g.drawLine(x,y+12,x+k*(r/3),y+5);
            }
        }else if(n==6){
            for(int s=-1;s<=1;s+=2){
                g.drawArc(24+s*10,23,16,19,0,360);g.drawArc(26+s*10,38,12,11,0,360);
                g.drawLine(32,35,32+s*12,27);g.drawLine(32,34,32+s*5,21);
                leaf(g,32+s*10,58,6*s,-10);
            }
            g.fillArc(26,31,12,21,0,360);g.fillArc(28,26,8,8,0,360);
            g.setColor(gold);g.fillRect(27,36,10,3);g.fillRect(27,43,10,3);
        }else{
            for(int k=0;k<8;k++){
                double a=k*Math.PI/4;
                int dx=(int)(18*Math.cos(a)),dy=(int)(18*Math.sin(a));
                g.setColor(k%2==0?gold:ink);leaf(g,32,39,dx,dy);
                g.fillArc(31+dx,38+dy,3,3,0,360);
            }
            g.setColor(ink);g.drawArc(12,19,40,40,0,360);
            flower(g,32,39,bg,gold);
        }
        return image;
    }
}
