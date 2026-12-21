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
    private Picker list;
    private boolean profileFromDay;
    private Sheet form;
    private TextBox field;
    private int fieldIndex;
    private TextField name,birth,hour,place;
    private TextBox note;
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
    private void startList(String title,int m){mode=m;list=new Picker(app,title,m==0,this,back);}
    private void startForm(String title,int m){mode=m;form=new Sheet(app,title,this,back);}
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
            case 2:archiveIndex=0;history();break;
            case 3:case 4:catalogue(choice==4);break;
            case 5:archiveIndex=0;statistics();break;
            case 6:daily();break;
            case 7:
                Calendar c=Calendar.getInstance();
                year=c.get(Calendar.YEAR);month=c.get(Calendar.MONTH)+1;
                calendar();break;
            case 8:profileFromDay=false;profile();break;
            case 9:options();break;
        }
    }
    private void empty(String s){startForm("Tarot",99);form.append(s);show(form);}
    private boolean statsOrigin;
    private Book.Entry pending;
    private int archiveIndex;
    void parameters(){
        startList("Paramètres",14);
        list.append("Sons et volumes",null);list.append("Raccourci clavier",null);
        list.append("Effacer tous les tirages",null);show(list);
    }
    void archiveBack(){if(statsOrigin)statistics();else history();}
    private void statistics(){
        statsOrigin=true;
        startList("Statistiques",5);
        list.statistics=true;
        list.append("Bilan · "+b.history.size()+(b.history.size()==1?" tirage":" tirages"),null);
        for(int i=0;i<b.history.size();i++)list.append(Almanac.date(b.at(i).at,true)+" · "+Spread.names[b.at(i).kind],null);
        list.setSelectedIndex(archiveIndex,true);show(list);
    }
    private void askDelete(Book.Entry e){
        pending=e;startForm(e==null?"Tout effacer ?":"Effacer ce tirage ?",15);
        form.append(e==null?"Supprimer les "+b.history.size()+" tirages et leurs notes ? Tes favoris et ton profil seront conservés.":Almanac.date(e.at,true)+" · "+Spread.names[e.kind]+"\nSupprimer cette lecture et sa note ?");
        form.append("Cette action est définitive.");
        form.action(confirm);form.focus=1;show(form);
    }
    void history(){
        statsOrigin=false;
        if(b.history.size()==0){empty("Tes tirages seront enregistrés ici.");return;}
        startList("Journal et notes",2);list.journal=true;
        for(int i=0;i<b.history.size();i++){
            Book.Entry e=b.at(i);
            list.append((e.note.length()>0?"* ":"")+Almanac.date(e.at,true)+" • "+Spread.names[e.kind],null);
        }
        list.setSelectedIndex(archiveIndex,true);show(list);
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
        form.action(day);form.action(edit);show(form);
    }
    private void profile(){
        name=new TextField("Prénom facultatif",b.name,32,TextField.ANY);
        birth=new TextField("Naissance JJ/MM/AAAA",b.birth,10,TextField.ANY);
        hour=new TextField("Heure HH:MM",b.hour,5,TextField.ANY);
        place=new TextField("Lieu de naissance",b.place,64,TextField.ANY);
        profileList();
    }
    private TextField fieldAt(int n){return n==0?name:n==1?birth:n==2?hour:place;}
    private void profileList(){
        startList("Profil de naissance",8);
        for(int i=0;i<4;i++){
            TextField f=fieldAt(i);
            list.append(f.getLabel()+(f.getString().length()==0?"":" · "+f.getString()),null);
        }
        list.append("Enregistrer",null);
        if(b.birth.length()>0)list.append("Effacer le profil",null);
        list.setSelectedIndex(fieldIndex,true);show(list);
    }
    private void options(){
        mode=9;
        Themes themes=new Themes(app,this);
        themes.addCommand(save);
        show(themes);
    }
    private Image[] icons;
    private int iconTheme=-1;
    private final int[] phaseIds=new int[31];
    private void calendar(){
        startList(Almanac.months[month-1]+" "+year+" • estimé",7);
        list.calendar=true;
        Calendar c=Calendar.getInstance();
        int today=c.get(Calendar.YEAR)==year&&c.get(Calendar.MONTH)+1==month?c.get(Calendar.DAY_OF_MONTH):0;
        int selected=0;
        c.set(Calendar.DAY_OF_MONTH,1);c.set(Calendar.YEAR,year);c.set(Calendar.MONTH,month-1);
        c.set(Calendar.HOUR_OF_DAY,12);c.set(Calendar.MINUTE,0);c.set(Calendar.SECOND,0);
        long first=c.getTime().getTime();
        if(icons==null||iconTheme!=b.theme){icons=new Image[8];iconTheme=b.theme;}
        for(int i=1;i<=Almanac.days(year,month);i++){
            long date=first+(i-1)*86400000L;
            boolean current=today==i;
            if(current)selected=i-1;
            int phase=Almanac.phase(date);
            if(icons[phase]==null)icons[phase]=moonIcon(phase);
            phaseIds[i-1]=phase;
            list.append((current?"• ":"")+Almanac.two(i)+"  "+Almanac.phases[phase],icons[phase]);
        }
        list.setSelectedIndex(selected,true);
        list.addCommand(before);list.addCommand(after);list.addCommand(now);show(list);
    }
    private Image moonIcon(int phase){
        int[] rgb=new int[18*18];
        int[] sin={0,1,1,1,0,-1,-1,-1},cos={1,1,0,-1,-1,-1,0,1};
        for(int i=0;i<rgb.length;i++){
            int x=2*(i%18)-17,y=2*(i/18)-17,z=289-x*x-y*y;
            int a=x*sin[phase],b=cos[phase];
            if(z>=0){
                boolean light=b==0?a>0:b>0?a>0&&a*a>z:a>=0||a*a<z;
                rgb[i]=light?Spread.accents[this.b.theme]:Spread.line[this.b.theme];
                rgb[i]|=0xff000000;
            }
        }
        return Image.createRGBImage(rgb,18,18,true);
    }
    void reopenDay(){daily();}
    void map(){
        mode=12;show(new Layout(app));
    }
    public void commandAction(Command c,Displayable d){
        if(d==field){
            if(c==save)fieldAt(fieldIndex).setString(field.getString());
            field=null;profileList();return;
        }
        if(mode==8&&d==list&&c==Picker.select){
            int i=list.getSelectedIndex();
            if(i<4){
                fieldIndex=i;TextField f=fieldAt(i);
                field=new TextBox(f.getLabel(),f.getString(),f.getMaxSize(),TextField.ANY);
                field.addCommand(save);show(field);return;
            }
            c=i==4?save:forget;
        }
        if(mode==15){
            boolean all=pending==null;
            boolean failed=false;
            if(c==confirm){
                try{b.erase(pending);}catch(Exception ex){failed=true;}
                archiveIndex=0;
            }
            pending=null;
            if(all)parameters();else history();
            if(failed)app.warn("Suppression interrompue. Vérifie le journal.",app.screen.getCurrent());
            return;
        }
        if(mode==16){statistics();return;}
        if(c==back){
            if(mode==10||mode==12)app.screen.setCurrent(app.page);
            else if(mode==13)profile();
            else if(mode==8&&profileFromDay)daily();
            else if(mode==11)app.audioMenu();
            else app.home();
            return;
        }
        if(c==save && d instanceof Themes){((Themes)d).save();return;}
        if(c==edit){profileFromDay=true;profile();return;}
        if(c==forget){startForm("Effacer le profil ?",13);form.append("Les tirages et notes seront conservés.");form.action(confirm);form.focus=1;show(form);return;}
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
            if(c==null)c=list.direction==0?now:list.direction<0?before:after;
            if(c==now){main(7);return;}
            if(c==Picker.select){app.warn(Almanac.two(list.getSelectedIndex()+1)+" "+Almanac.months[month-1]+" "+year+"\n"+Almanac.phases[phaseIds[list.getSelectedIndex()]]+"\n\nLecture symbolique\n"+Almanac.meanings[phaseIds[list.getSelectedIndex()]],list);return;}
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
                    app.warn("Vérifie la date JJ/MM/AAAA, l’heure HH:MM et le lieu.",list);return;
                }
                b.name=name.getString().trim();b.birth=birth.getString();
                b.hour=hour.getString();b.place=place.getString().trim();
                daily();persist(form);return;
            }
        }
        if(d!=list)return;
        int n=list.getSelectedIndex();
        if(mode==0)app.draw(n);
        else if(mode==14){
            if(n==0)app.settings();else if(n==1)app.openMenu(12);
            else if(b.history.size()==0)app.warn("Ton journal est déjà vide.",list);
            else askDelete(null);
        }
        else if(mode==5){
            archiveIndex=n;
            if(n==0){startForm("Bilan",16);form.append(b.stats());show(form);}
            else app.open(b.at(n-1),true);
        }
        else if(mode==2){
            archiveIndex=n;
            if(list.remove)askDelete(b.at(n));else app.open(b.at(n),true);
        }
        else if(mode==3){index=n;app.library(ids[n]);}
        else if(mode==11){app.selectSong(n);}
    }
}


