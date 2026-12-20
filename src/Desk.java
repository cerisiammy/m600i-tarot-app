import java.util.*;
import javax.microedition.lcdui.*;

final class Desk implements CommandListener {
    private final Tarot app;
    private final Book b;
    private final Command back=new Command("Retour",Command.BACK,1);
    private final Command save=new Command("Enregistrer",Command.OK,1);
    private final Command day=new Command("Carte du jour",Command.OK,1);
    private final Command edit=new Command("Profil",Command.SCREEN,2);
    private final Command before=new Command("Mois précédent",Command.SCREEN,2);
    private final Command after=new Command("Mois suivant",Command.SCREEN,1);
    private final Command forget=new Command("Effacer le profil",Command.SCREEN,4);
    private final Command confirm=new Command("Confirmer",Command.OK,1);
    private final Command now=new Command("Aujourd’hui",Command.OK,1);
    private int mode,index,year,month;
    private List list;
    private Form form;
    private TextField name,birth,hour,place;
    private TextBox note;
    private ChoiceGroup theme,backStyle,flags;
    private int[] ids=new int[78];
    private int size;
    boolean onlyStars;

    Desk(Tarot app){this.app=app;b=app.book;}
    private void show(Displayable d){
        d.addCommand(back);d.setCommandListener(this);app.screen.setCurrent(d);
    }
    void persist(Displayable destination){
        try{b.preferences(true);app.screen.setCurrent(destination);}
        catch(Exception e){app.warn("Réglages en mémoire seulement.",destination);}
    }
    private void startList(String title,int m){mode=m;list=new List(title,List.IMPLICIT);}
    private void startForm(String title,int m){mode=m;form=new Form(title);}
    void main(int choice){
        switch(choice){
            case 0:
                startList("Choisir un tirage",0);
                for(int i=0;i<8;i++)list.append(Spread.names[i],null);
                show(list);break;
            case 1:
                if(b.history.size()==0)empty("Pas encore de tirage.");
                else app.open(b.at(0),false);
                break;
            case 2:history();break;
            case 3:case 4:catalogue(choice==4);break;
            case 5:startForm("Statistiques",5);form.append(b.stats());show(form);break;
            case 6:daily();break;
            case 7:
                Calendar c=Calendar.getInstance();
                year=c.get(Calendar.YEAR);month=c.get(Calendar.MONTH)+1;
                calendar();break;
            case 8:profile();break;
            case 9:options();break;
        }
    }
    private void empty(String s){startForm("Tarot",99);form.append(s);show(form);}
    void history(){
        if(b.history.size()==0){empty("Tes tirages seront enregistrés ici.");return;}
        startList("Journal et notes",2);
        for(int i=0;i<b.history.size();i++){
            Book.Entry e=b.at(i);
            list.append((e.note.length()>0?"* ":"")+Almanac.date(e.at,true)+" • "+Spread.names[e.kind],null);
        }
        show(list);
    }
    void catalogue(boolean starred){
        onlyStars=starred;size=0;
        startList(starred?"Favoris":"Bibliothèque • 78",3);
        for(int i=0;i<78;i++)if(!starred||b.stars[i]){
            ids[size++]=i;
            list.append((b.stars[i]?"* ":"")+Cards.name(i),null);
        }
        if(size==0){empty("Touche l’étoile d’une carte pour la retrouver ici.");return;}
        if(index>=size)index=0;
        list.setSelectedIndex(index,true);
        show(list);
    }
    void browse(int delta){
        for(int i=0;i<size;i++){
            index=(index+size+delta)%size;
            if(!onlyStars||b.stars[ids[index]]){app.library(ids[index]);return;}
        }
        catalogue(true);
    }
    void note(){
        mode=10;note=new TextBox("Note du tirage",app.entry.note,768,TextField.ANY);
        note.addCommand(save);show(note);
    }
    void tracks(){
        startList("Musique de fond",11);
        for(int i=0;i<b.songs.length;i++)list.append(b.songs[i],null);
        if(b.hasMusic)list.setSelectedIndex(b.track(),true);
        show(list);
    }
    private void daily(){
        startForm("Aujourd’hui",6);
        long now=System.currentTimeMillis();
        form.append(Almanac.date(now,false)+"\n");
        if(Almanac.valid(b.birth,b.hour,b.place))
            form.append(Almanac.message(b.name,b.birth,b.hour,b.place,now));
        else form.append("Renseigne ta date, ton heure et ton lieu de naissance dans Profil pour recevoir ton message.");
        Book.Entry e=b.today();
        if(e!=null)form.append("\nCarte du jour : "+Cards.name((e.cards[1]&255)/2));
        form.addCommand(day);form.addCommand(edit);show(form);
    }
    private void profile(){
        startForm("Profil de naissance",8);
        form.append("Message symbolique calculé sur ce téléphone. Données locales non chiffrées.");
        name=new TextField("Prénom facultatif",b.name,32,TextField.ANY);
        birth=new TextField("Naissance JJ/MM/AAAA",b.birth,10,TextField.ANY);
        hour=new TextField("Heure HH:MM",b.hour,5,TextField.ANY);
        place=new TextField("Lieu de naissance",b.place,64,TextField.ANY);
        form.append(name);form.append(birth);form.append(hour);form.append(place);
        form.addCommand(save);if(b.birth.length()>0)form.addCommand(forget);
        show(form);
    }
    private void options(){
        startForm("Thèmes et tirages",9);
        flags=new ChoiceGroup(null,Choice.MULTIPLE);
        flags.append("22 majeurs uniquement",null);flags.append("Cartes à l’envers",null);
        flags.append("Économie d’énergie",null);
        flags.setSelectedIndex(0,b.major);flags.setSelectedIndex(1,b.reverse);flags.setSelectedIndex(2,b.eco);

        theme=new ChoiceGroup("Couleurs",Choice.POPUP);
        int[] pixels=new int[36*14];
        for(int i=0;i<Spread.themes.length;i++){
            for(int p=0;p<pixels.length;p++){
                int x=p%36;
                pixels[p]=x<14?Spread.sky[i]:x<24?Spread.tile[i]:Spread.accents[i];
            }
            theme.append(Spread.themes[i],Image.createRGBImage(pixels,36,14,false));
        }
        theme.setSelectedIndex(b.theme,true);form.append(theme);
        backStyle=new ChoiceGroup("Dos des cartes",Choice.EXCLUSIVE);
        for(int i=0;i<4;i++){
            Image pic=null;
            try{pic=Image.createImage("/art/back"+i+".png");}catch(Exception ignored){}
            backStyle.append(Spread.themes[i],pic);
        }
        backStyle.setSelectedIndex(b.back,true);
        form.append(backStyle);form.append(flags);
        form.append("Économie : coupe l’audio et les animations. Les nouveaux tirages suivent les options choisies.");
        form.addCommand(save);show(form);
    }
    private void calendar(){
        startList(Almanac.months[month-1]+" "+year+" • estimé",7);
        Calendar c=Calendar.getInstance();
        String today=Almanac.date(System.currentTimeMillis(),false);
        int selected=0;
        c.set(Calendar.DAY_OF_MONTH,1);c.set(Calendar.YEAR,year);c.set(Calendar.MONTH,month-1);
        c.set(Calendar.HOUR_OF_DAY,12);c.set(Calendar.MINUTE,0);c.set(Calendar.SECOND,0);
        Image[] icons=new Image[8];
        for(int p=0;p<8;p++)icons[p]=moonIcon(p);
        for(int i=1;i<=Almanac.days(year,month);i++){
            c.set(Calendar.DAY_OF_MONTH,i);
            long date=c.getTime().getTime();
            boolean current=today.equals(Almanac.date(date,false));
            if(current)selected=i-1;
            int phase=Almanac.phase(date);
            list.append((current?"• ":"")+Almanac.two(i)+"  "+Almanac.phases[phase],icons[phase]);
        }
        list.setSelectedIndex(selected,true);
        list.addCommand(before);list.addCommand(after);list.addCommand(now);show(list);
    }
    private Image moonIcon(int phase){
        int[] rgb=new int[18*18];
        double angle=phase*Math.PI/4;
        double sun=Math.sin(angle),shade=Math.cos(angle);
        for(int i=0;i<rgb.length;i++){
            double x=i%18-8.5,y=i/18-8.5;
            double z=72.25-x*x-y*y;
            if(z>=0)rgb[i]=x*sun-Math.sqrt(z)*shade>0?0xffffdc94:0xff272846;
        }
        return Image.createRGBImage(rgb,18,18,true);
    }
    void map(){
        mode=12;show(new Layout(app));
    }
    public void commandAction(Command c,Displayable d){
        if(c==back){
            if(mode==10||mode==12)app.screen.setCurrent(app.page);
            else if(mode==13)profile();
            else if(mode==11)app.audioMenu();
            else app.home();
            return;
        }
        if(c==edit){profile();return;}
        if(c==forget){startForm("Effacer le profil ?",13);form.append("Les tirages et notes seront conservés.");form.addCommand(confirm);show(form);return;}
        if(c==confirm){
            b.name=b.hour=b.birth=b.place="";
            app.home();persist(app.menu);return;
        }
        if(c==day){
            Book.Entry e=b.today();
            if(e==null)app.draw(8);else app.open(e,false);
            return;
        }
        if(mode==7){
            if(c==now){main(7);return;}
            if(c!=before&&c!=after)return;
            month+=c==before?-1:1;
            if(month==0){month=12;year--;}
            if(month==13){month=1;year++;}
            calendar();return;
        }
        if(c==save){
            if(mode==10){
                String old=app.entry.note;
                app.entry.note=note.getString();
                try{b.save(app.entry);app.screen.setCurrent(app.page);}
                catch(Exception e){app.entry.note=old;app.warn("Note non enregistrée. Réessaie.",note);}
                return;
            }
            if(mode==8){
                if(!Almanac.valid(birth.getString(),hour.getString(),place.getString())){
                    app.warn("Vérifie la date JJ/MM/AAAA, l’heure HH:MM et le lieu.",form);return;
                }
                b.name=name.getString().trim();b.birth=birth.getString();
                b.hour=hour.getString();b.place=place.getString().trim();
                daily();persist(form);return;
            }
            if(mode==9){
                boolean eco=b.eco;
                b.major=flags.isSelected(0);b.reverse=flags.isSelected(1);b.eco=flags.isSelected(2);
                b.theme=theme.getSelectedIndex();b.back=backStyle.getSelectedIndex();
                if(eco!=b.eco)app.audioChanged();
                persist(app.menu);return;
            }
        }
        if(d!=list)return;
        int n=list.getSelectedIndex();
        if(mode==0)app.draw(n);
        else if(mode==2)app.open(b.at(n),true);
        else if(mode==3){index=n;app.library(ids[n]);}
        else if(mode==11){app.selectSong(n);}
    }
}

