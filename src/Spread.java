final class Spread {
    static final String[] names={"Une carte","Trois cartes","Cinq cartes","Croix • 5","Croix celtique • 10","Sentimental • 3","Professionnel • 3","Oui ou non","Carte du jour"};
    static final String[][] roles={
        {"Conseil"},{"Passé","Présent","Avenir possible"},
        {"Situation","Obstacle","Ressource","Conseil","Issue possible"},
        {"Atout","Frein","Conseil","Évolution","Synthèse"},
        {"Situation","Défi","Racines","Passé","Objectif","Prochaine étape","Toi","Entourage","Espoirs et peurs","Issue possible"},
        {"Ton besoin","Le lien","Un pas vers l’autre"},
        {"Compétence","Défi","Action concrète"},{"Réponse"},{"Aujourd’hui"}
    };
    static final String[] themes={"Minuit et or","Grenat et pêche","Sapin et miel","Cacao et ambre",
        "Crème et sépia","Sépia et crème","Sauge et olive","Indigo et ivoire"};
    static final int[] sky={0x10182d,0x331923,0x092e2c,0x352923,0xffefd3,0x503223,0xe6e7d4,0x222954};
    static final int[] accents={0xf2ce92,0xffc7aa,0xe8ce92,0xf0cd91,0x66391e,0xffefd3,0x374923,0xffe6bc};
    static final int[] ink={0xfff3db,0xffebe0,0xf4f0d7,0xffefd5,0x40291c,0xfff5e1,0x223523,0xfff5de};
    static final int[] tile={0x202c44,0x4c2633,0x17433b,0x49392e,0xf4dfbc,0x664332,0xd1d8ba,0x353e70};
    static final int[] line={0x59607a,0x855460,0x547462,0x83684b,0xb98955,0xad815a,0x889269,0x727ba7};
    static int wordBreak(String s,int start,int end){
        int space=s.lastIndexOf(' ',end);
        if(space>start&&space+1<s.length()&&"?!:;»".indexOf(s.charAt(space+1))>=0)
            space=s.lastIndexOf(' ',space-1);
        return space>start?space:end;
    }
    static int blend(int base,int target,int amount){
        int result=0;
        for(int shift=0;shift<=16;shift+=8){
            int a=(base>>shift)&255,b=(target>>shift)&255;
            result|=(a+(b-a)*amount/255)<<shift;
        }
        return result;
    }
    static final String[] topics={"un nouveau départ","l’initiative","l’intuition","la créativité","les limites","les repères","le choix","la volonté","l’équilibre","le recul","le changement","la patience","le lâcher-prise","la transition","la mesure","les attachements","la rupture","l’espoir","le doute","la joie","la prise de conscience","l’accomplissement","l’action","les sentiments","les idées","les ressources"};
    static int family(int id){return id<22?id:22+(id-22)/14;}
    static String topic(int code){return topics[family(code/2)];}
    static String answer(int code){
        int id=code/2;
        boolean hard=id==12||id==13||id==15||id==16||id==18||
            (id>=22 && ((id-22)%14==4 || (id>=50 && id<=59 && id!=50 && id!=55)));
        boolean yes=!hard && (code&1)==0;
        return (yes?"Plutôt oui. ":"Plutôt non, pour le moment. ")+
            (hard?"La carte invite à examiner ":(code&1)!=0?"L’envers invite à revoir ":"Le tirage soutient ")+topic(code)+". ";
    }
    static String pathName(int kind,int index){
        String label=kind==3&&index>=2||kind==4&&index>=3?"Diagonale":"Ligne";
        int[] p=paths(kind)[index];
        for(int i=0;i<p.length;i++)label+=(i==0?" ":"–")+p[i];
        return label;
    }
    static String axis(byte[] cards,int[] path){
        StringBuffer b=new StringBuffer();
        int reversed=0;
        for(int i=0;i<path.length;i++){
            int c=cards[path[i]]&255;
            if((c&1)!=0)reversed++;
            if(i==0)b.append("• Au départ, observe ");
            else if(i==path.length-1)b.append("\n• Pour avancer, explore ");
            else b.append("\n• Prends aussi en compte ");
            b.append(topic(c)).append(" (").append(Cards.name(c/2)).append("). ");
        }
        b.append("\n\n");b.append(reversed==0?"Les cartes vont dans le même sens. Par quoi veux-tu commencer ?":
            reversed*2>=path.length?"Une réserve apparaît. Que peux-tu clarifier avant d’agir ?":
            "Un obstacle reste à lever. Qui pourrait t’aider ?");
        return b.toString();
    }
    static String global(byte[] a,int kind){
        int[] counts=new int[5];
        int rev=0,most=0;
        for(int i=1;i<a.length;i++){
            int id=(a[i]&255)/2;
            int k=id<22?0:1+(id-22)/14;
            counts[k]++;
            if((a[i]&1)!=0)rev++;
        }
        for(int i=1;i<5;i++)if(counts[i]>counts[most])most=i;
        String[] ideas={"Une question de fond se dessine.","L’action et la motivation dominent.","Les liens affectifs sont au premier plan.","La situation appelle une décision claire.","Les moyens concrets méritent ton attention."};
        String lead=ideas[most];
        for(int i=0;i<5;i++)if(i!=most && counts[i]==counts[most])lead="Plusieurs aspects de la situation se répondent.";
        int end=a[a.length-1]&255;
        return lead+"\n• Au départ, observe "+topic(a[1]&255)+".\n• Pour la suite, examine "+topic(end)+".\n"+
            (rev==0?"Toutes les cartes sont à l’endroit. ":rev+" sur "+(a.length-1)+" à l’envers. ")+
            roles[kind][a.length-2]+" : "+Cards.meaning[end]+
            (kind==5?" Quelle demande peux-tu exprimer à l’autre ?":kind==6?" Quelle action peux-tu planifier cette semaine ?":"");
    }

    // Positions sur une grille, les indices commencent à 1.
    static final int[][] layouts={{11},{10,11,12},{0,1,2,3,4},{10,12,1,21,11},
        {21,22,31,20,11,23,34,24,14,4},{10,11,12},{10,11,12},{11},{11}};
    static final int[][] cross={{1,5,2},{3,5,4},{1,3},{3,2},{1,4},{4,2}};
    static final int[][] celtic={{4,1,2,6,8},{5,1,3},{10,9,8,7},{4,5},{3,2},{5,2},{4,3},{6,9},{6,7}};
    static final int[][] trio={{1,2,3}};
    static final int[][] five={{1,2,3,4,5}};
    static int[][] paths(int kind){return kind==4?celtic:kind==3?cross:kind==2?five:trio;}
}

