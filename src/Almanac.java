import java.util.*;

final class Almanac {
    static final String[] phases={"Nouvelle lune","Premier croissant","Premier quartier","Gibbeuse croissante","Pleine lune","Gibbeuse décroissante","Dernier quartier","Dernier croissant"};
    static final String[] meanings={
        "Un nouveau cycle commence. Choisis une seule intention et note ce qui te donnerait envie de la suivre.",
        "Les premières pousses sont fragiles. Quel petit geste peux-tu faire aujourd’hui pour nourrir ton projet ?",
        "Un choix se présente. Nomme l’obstacle, puis décide ce que tu peux faire sans attendre de tout savoir.",
        "Le moment se prête aux ajustements. Observe ce qui fonctionne déjà et améliore un détail.",
        "La lumière révèle le chemin parcouru. Célèbre un progrès et reconnais ce qui demande encore ton attention.",
        "Il est temps de partager ce que tu as appris. Quel apprentissage aimerais-tu transmettre à quelqu’un ?",
        "Fais le tri. Choisis une habitude ou une obligation que tu pourrais alléger pour retrouver du temps.",
        "Le cycle touche à sa fin. Accorde-toi une pause et laisse les décisions non urgentes pour plus tard."
    };
    static final String[] months={"Janvier","Février","Mars","Avril","Mai","Juin","Juillet","Août","Septembre","Octobre","Novembre","Décembre"};
    static int days(int y,int m){
        if(m==2)return y%4==0 && (y%100!=0 || y%400==0)?29:28;
        return m==4||m==6||m==9||m==11?30:31;
    }
    static int phase(long time){
        long cycle=2551442880L;
        long age=((time-947182440000L)%cycle+cycle)%cycle;
        return (int)((age*8+cycle/2)/cycle)%8;
    }
    static String two(int n){return (n<10?"0":"")+n;}
    static String date(long at,boolean hour){
        Calendar c=Calendar.getInstance();
        c.setTime(new Date(at));
        return two(c.get(Calendar.DAY_OF_MONTH))+"/"+two(c.get(Calendar.MONTH)+1)+"/"+c.get(Calendar.YEAR)+
         (hour?" "+two(c.get(Calendar.HOUR_OF_DAY))+":"+two(c.get(Calendar.MINUTE)):"");
    }
    static boolean valid(String date,String time,String place){
        try {
            if(date.length()!=10||date.charAt(2)!='/'||date.charAt(5)!='/'||
               time.length()!=5||time.charAt(2)!=':'||place.trim().length()==0)return false;
            String digits=date.substring(0,2)+date.substring(3,5)+date.substring(6)+time.substring(0,2)+time.substring(3);
            for(int i=0;i<digits.length();i++)if(digits.charAt(i)<'0'||digits.charAt(i)>'9')return false;
            int d=Integer.parseInt(date.substring(0,2)),m=Integer.parseInt(date.substring(3,5)),y=Integer.parseInt(date.substring(6));
            return y>=1&&m>=1&&m<=12&&d>=1&&d<=days(y,m)&&Integer.parseInt(time.substring(0,2))<24&&Integer.parseInt(time.substring(3))<60;
        }catch(Exception e){return false;}
    }
    static String message(String name,String date,String time,String place,long today){
        String[] ask={"Que peux-tu simplifier aujourd’hui ?","Qu’aimerais-tu oser avant ce soir ?","À qui pourrais-tu écrire ?","Quelle habitude mérite une pause ?","Qu’as-tu envie de créer ?","Quelle petite victoire peux-tu célébrer ?","Quel détail te fait du bien ?"};
        String seed=date+time+place.toLowerCase()+date(today,false);
        Random r=new Random(seed.hashCode());
        int code=r.nextInt(156);
        Calendar c=Calendar.getInstance();c.setTime(new Date(today));
        c.set(Calendar.HOUR_OF_DAY,12);c.set(Calendar.MINUTE,0);c.set(Calendar.SECOND,0);
        return (name.length()==0?"":name+", ")+phases[phase(c.getTime().getTime())].toLowerCase()+" • "+Cards.name(code/2)+
            ((code&1)==0?" à l’endroit":" à l’envers")+"\n\n"+Cards.meaning[code]+"\n\n"+ask[r.nextInt(ask.length)];
    }
}
