import javax.microedition.midlet.MIDlet;
import javax.microedition.lcdui.*;
import javax.microedition.rms.*;

public final class Tarot extends MIDlet implements Runnable,CommandListener {
    final Home menu = new Home(this);
    private final Command quit = new Command("Quitter", Command.EXIT, 1);
    private final Command back = new Command("Retour", Command.BACK, 1);
    private final Command next = new Command("Suivante", Command.OK, 1);
    private final Command prev = new Command("Précédente", Command.SCREEN, 2);
    final Book book=new Book();
    private Desk desk;
    Book.Entry entry;
    int kind,pos;
    boolean browsing,archived,fromLast;
    byte[] last;
    Display screen;
    private Deal deal;
    private final Command read=new Command("Lire",Command.SCREEN,4);
    private final Command clarify=new Command("Clarifier",Command.SCREEN,3);
    void clarify(){
        if(readOnly()||entry==null||page.configuring())return;
        boolean fresh=entry.detail(pos)<0;
        entry.clarify(pos,book.major,book.reverse);
        page.open(0);
        if(fresh)try{book.save(entry);}catch(Exception e){warn("Clarification non enregistrée.",page);}
    }
    private final Command favorite=new Command("Favori +/-",Command.SCREEN,5);
    private final Command annotate=new Command("Notes",Command.SCREEN,6);
    private final Command map=new Command("Vue d’ensemble",Command.SCREEN,7);
    private final Command overall=new Command("Ensemble",Command.SCREEN,8);
    private final Command invert=new Command("Retourner",Command.SCREEN,6);
    private Picker playerMenu, modes,exitMenu;
    private Displayable drawOrigin;
    private Sheet diagnostic;

    Reading page;
    private Moon moon;
    private Sparkle sound;
    private Music music;
    private final Command refresh=new Command("Actualiser",Command.OK,1);
    private final Command retry=new Command("Relancer WAV",Command.SCREEN,2);
    private final Command mp3=new Command("Essayer MP3",Command.SCREEN,3);
    private final Command stop=new Command("Couper",Command.SCREEN,4);
    private boolean muted,preferMp3;
    private final Levels levels=new Levels();
    private final Command apply=new Command("Enregistrer",Command.OK,1);
    private final Command preview=new Command("Écouter",Command.SCREEN,2);
    private Picker settings;
    private int bg,fx,effect;
    private boolean mix;
    private boolean readError;

    void sparkle() {
        if(!book.eco && sound!=null && (levels.mix || music==null || !music.busy()))sound.play();
    }
    private void resetSound(int value,int id){
        if(sound!=null)sound.close();
        sound=new Sparkle(value,id);
    }
    private boolean fromPlayer;
    void settings(){
        fromPlayer=playerMenu!=null && screen.getCurrent()==playerMenu;
        settings=new Picker(this,"Volumes et sons",false,this,back);
        settings.adjust=true;
        bg=levels.music;fx=levels.effect;effect=levels.choice;mix=levels.mix;
        for(int i=0;i<4;i++)settings.append("",null);
        settings.append("Écouter le son",null);
        settings.append("Enregistrer",null);
        soundLabels();
        settings.addCommand(back);settings.setCommandListener(this);
        screen.setCurrent(settings);
    }
    private void soundLabels(){
        settings.replace(0,"Musique · "+bg+" %");
        settings.replace(1,"Effets · "+fx+" %");
        settings.replace(2,Levels.names[effect]);
        settings.replace(3,mix?"Superposition · oui":"Superposition · non");
    }
    private void changeSound(Command c){
        if(c==Picker.select){
            int n=settings.getSelectedIndex(),d=settings.direction;
            if(n==0)bg=Math.min(100,Math.max(0,bg+d*5));
            if(n==1)fx=Math.min(100,Math.max(0,fx+d*5));
            if(n==2)effect=(effect+Levels.names.length+d)%Levels.names.length;
            if(n==3)mix=!mix;
            if(n<4){soundLabels();return;}
            c=n==4?preview:apply;
        }
        if(c==preview){
            if(fx==0){warn("Effets à 0 %.",settings);return;}
            if(!mix && music!=null){music.close();music=null;}
            resetSound(fx,effect);
            sound.play();
            return;
        }
        boolean saved=true;
        if(c==apply){
            levels.music=bg;
            levels.effect=fx;
            levels.choice=effect;
            levels.mix=mix;
            muted=false;
            try {levels.store(true);readError=false;}
            catch(RecordStoreException e){saved=false;}
        }
        settings=null;
        resetSound(levels.effect,levels.choice);
        if(book.eco || !book.hasMusic || muted || levels.music==0){
            if(music!=null)music.close();
            music=null;
        }else if(music==null || !music.busy())startMusic();
        else music.volume(levels.music);
        if(saved && fromPlayer)audioMenu();
        else if(saved)desk.parameters();
        else warn("Réglages actifs pour cette session seulement.",menu);
    }
    private void startMusic(){
        if(levels.music==0 || book.eco || !book.hasMusic)return;
        resetSound(levels.effect,levels.choice);
        if(music!=null) music.close();
        music=new Music(preferMp3,book.track());
        if(book.sequence && book.songs.length>1)music.onEnd=this;
        music.volume(levels.music);
        new Thread(music).start();
    }

    public void run(){
        final Music current=music;
        if(current!=null && current.ended && book.sequence){
            screen.callSerially(new Runnable(){
                public void run(){
                    if(music!=current || muted || book.eco)return;
                    book.song=book.songs[book.nextTrack()];
                    audioChanged();
                    if(playerMenu!=null && screen.getCurrent()==playerMenu)audioMenu();
                }
            });
        }
    }

    void audioMenu(){
        if(!book.hasMusic){warn("Édition légère, sans musique.",menu);return;}
        int index=book.track();
        String state=book.eco?"Économie active":levels.music==0?"Volume à zéro":
            music==null?"Arrêt":music.busy()?levels.music+" %":"Erreur";
        playerMenu=new Picker(this,"Musique · "+state,false,this,back);
        playerMenu.append("Titre "+(index+1)+"/"+book.songs.length+" · "+book.songs[index],null);
        playerMenu.append(book.sequence?"Mode · Tous les titres":"Mode · Un titre en boucle",null);
        playerMenu.append(book.eco?"Économie active":levels.music==0?"Régler le volume":
            music!=null && music.busy()?"Arrêter":"Lire",null);
        playerMenu.append("Titre suivant",null);
        playerMenu.append("Volumes et sons",null);
        playerMenu.append("Diagnostic",null);
        playerMenu.addCommand(back);
        playerMenu.setCommandListener(this);
        screen.setCurrent(playerMenu);
    }

    void selectSong(int index){
        book.song=book.songs[index];
        muted=false;
        audioChanged();
        audioMenu();
        desk.persist(playerMenu);
    }

    private void details(){
        Sheet info=new Sheet(this,"Musique",this,back);
        diagnostic=info;
        if(book.hasMusic)info.append(book.songs[book.track()]+"\n");
        info.append(!book.hasMusic?"Édition légère, sans musique.":book.eco?"Économie d’énergie active.":levels.music==0?"Musique à 0 %. Ouvre Volumes et sons.":music==null?"Musique coupée":music.report());
        info.action(refresh);
        info.action(retry);
        info.action(mp3);
        info.action(stop);
        info.addCommand(back);
        info.setCommandListener(this);
        screen.setCurrent(info);
    }
    int shortcut;

    private volatile boolean active;
    private Boot boot;
    private boolean loaded,logError;
    protected void startApp() {
        active=true;
        if(screen==null){
            screen=Display.getDisplay(this);
            boot=new Boot(this);screen.setCurrent(boot);return;
        }
        if(boot!=null){if(loaded)finishBoot();return;}
        if(music==null&&!muted&&settings==null)startMusic();
        if(sound==null)resetSound(levels.effect,levels.choice);
        if(moon!=null&&moon.isShown())moon.resume();
        if(deal!=null&&deal.isShown())deal.animate();
    }
    void loadData(Boot source){
        try{book.tracks();}catch(Exception e){book.hasMusic=false;readError=true;}
        source.progress(1);
        try{book.preferences(false);}catch(Exception e){book.safe=false;readError=true;}
        try{levels.store(false);}catch(RecordStoreException e){readError=true;}
        try{keyStore(false);}catch(RecordStoreException e){shortcut=0;}
        source.progress(2);
        try{
            book.load();
            if(!book.cleared&&book.history.size()==0)importLegacy();
        }catch(Exception e){logError=true;}
    }
    void ready(){
        screen.callSerially(new Runnable(){
            public void run(){loaded=true;if(active)finishBoot();}
        });
    }
    private synchronized void finishBoot(){
        if(boot==null||!active)return;
        boot=null;
        menu.setCommandListener(this);
        desk=new Desk(this);
        page=new Reading(this);page.addCommand(back);page.setCommandListener(this);
        if(!muted)startMusic();
        if(sound==null)resetSound(levels.effect,levels.choice);
        if(logError)warn("Erreur de lecture du journal RMS.",menu);
        else if(readError)warn("Réglages illisibles. Valeurs par défaut.",menu);
        else home();
    }

    private void importLegacy() throws Exception {
        RecordStore rs=RecordStore.openRecordStore("Tarot",true);
        try{
            if(rs.getNumRecords()==0 || rs.getRecordSize(1)>6)return;
            byte[] data=rs.getRecord(1);
            if(Deck.valid(data))book.save(new Book.Entry((data.length-2)/2,data));
        }finally{rs.closeRecordStore();}
    }

    private Sheet notice;
    private Displayable resumeTarget;
    void warn(String message, Displayable target) {
        warn("Tarot",message,target);
    }
    void warn(String title,String message,Displayable target){
        notice=new Sheet(this,title,this,back);notice.append(message);
        notice.addCommand(back);notice.setCommandListener(this);resumeTarget=target;screen.setCurrent(notice);
    }

    private void keyStore(boolean save) throws RecordStoreException {
        RecordStore rs = RecordStore.openRecordStore("TarotKey1", save);
        try {
            if (save) {
                byte[] b = new byte[4];
                for (int i=0;i<4;i++) b[i]=(byte)(shortcut >>> (8*i));
                if (rs.getNumRecords()==0) rs.addRecord(b,0,4);
                else rs.setRecord(1,b,0,4);
            } else if (rs.getRecordSize(1)==4) {
                byte[] b=rs.getRecord(1);
                for (int i=0;i<4;i++) shortcut |= (b[i]&255) << (8*i);
            }
        } finally { rs.closeRecordStore(); }
    }

    void bind(int key) {
        shortcut=key;
        try { keyStore(true); warn("Raccourci enregistré.",menu); }
        catch (RecordStoreException e) { warn("Raccourci actif pour cette session seulement.",menu); }
    }

    void home(){browsing=false;archived=false;screen.setCurrent(menu);}
    void audioChanged(){
        if(music!=null){music.close();music=null;}
        if(!book.eco&&!muted)startMusic();
    }
    boolean multi(){return !browsing && last!=null && last.length>2;}
    boolean readOnly(){return browsing || archived || kind==8;}
    void note(){if(!browsing)desk.note();}
    void favorite(){
        int id=(last[pos]&255)/2;
        book.stars[id]=!book.stars[id];
        page.repaint();
        desk.persist(page);
    }
    void step(int delta){
        if(browsing){desk.browse(delta);return;}
        if(pos+delta>0 && pos+delta<last.length){pos+=delta;card();}
    }
    void draw(int mode){
        if(moon!=null||deal!=null)return;
        drawOrigin=screen.getCurrent();
        kind=mode;browsing=archived=false;
        int n=Spread.roles[kind].length;
        if(book.eco){choose(n);return;}
        moon=new Moon(this,screen,n);
        moon.addCommand(back);moon.setCommandListener(this);
        screen.setCurrent(moon);
    }
    void reveal(Moon source,int count){
        if(moon!=source)return;
        moon=null;choose(count);
    }
    private void choose(int count){
        deal=new Deal(this,screen,count);
        deal.addCommand(back);deal.setCommandListener(this);
        screen.setCurrent(deal);
    }
    void dealt(Deal source,byte[] cards){
        if(source!=deal)return;
        deal=null;drawOrigin=null;
        saveAndShow(new Book.Entry(kind,cards));
    }
    void restartReading(){if(!readOnly())draw(kind);}
    void redraw(){
        if(readOnly())return;
        byte[] copy=new byte[last.length];
        System.arraycopy(last,0,copy,0,last.length);
        Deck.replace(copy,pos,book.major,book.reverse);
        Book.Entry changed=new Book.Entry(kind,copy);
        changed.note=entry.note;
        int old=pos;
        saveAndShow(changed);
        if(old!=1 && screen.getCurrent()==page){pos=old;card();}
    }
    private void saveAndShow(Book.Entry e){
        boolean saved=true;
        try{book.save(e);}catch(Exception error){
            saved=false;
            if(!book.history.contains(e))book.history.insertElementAt(e,0);
        }
        open(e,false);
        if(!saved)warn("Tirage en mémoire seulement.",page);
    }
    void open(Book.Entry e,boolean archive){
        entry=e;browsing=false;archived=archive;kind=e.kind;last=e.cards;pos=1;card();
    }
    void library(int id){
        browsing=true;archived=false;pos=1;kind=0;last=new byte[]{1,(byte)(id*2)};
        card();
    }
    private void clearActions(){
        Command[] cmds={prev,next,read,favorite,annotate,map,overall,invert,clarify};
        for(int i=0;i<cmds.length;i++)page.removeCommand(cmds[i]);
    }
    Layout overview;
    void closeOverviewPanel(){
        if(overview!=null){screen.setCurrent(overview);overview=null;}
    }
    void card(){
        overview=null;
        clearActions();
        String caption=browsing?"Bibliothèque":pos+"/"+(last.length-1)+"  "+Spread.roles[kind][pos-1];
        page.showCard(caption,last[pos]&255);
        page.addCommand(read);page.addCommand(favorite);
        if(!readOnly())page.addCommand(clarify);
        if(browsing)page.addCommand(invert);
        else page.addCommand(annotate);

        if(multi()){page.addCommand(map);page.addCommand(overall);}
        if(browsing || pos<last.length-1)page.addCommand(next);
        if(browsing || pos>1)page.addCommand(prev);
        screen.setCurrent(page);
    }

    private Picker choices;
    void readings(){
        choices=new Picker(this,"Choisir la lecture",false,this,back);
        choices.append("Carte · "+Cards.name((last[pos]&255)/2),null);
        choices.append("Lecture globale",null);
        int[][] paths=Spread.paths(kind);
        for(int i=0;i<paths.length;i++)choices.append(Spread.pathName(kind,i),null);
        choices.append("Vue d’ensemble",null);
        choices.append("Notes du tirage",null);
        choices.addCommand(back);choices.setCommandListener(this);screen.setCurrent(choices);
    }
    void backKey(Displayable source){
        if(screen.getCurrent()==source)commandAction(back,source);
    }
    void openMenu(int choice){
        if(choice==14){
            exitMenu=new Picker(this,"Quitter Tarot ?",false,this,back);
            exitMenu.append("Rester dans Tarot",null);
            exitMenu.append("Quitter",null);
            exitMenu.append("Où retrouver Tarot ?",null);
            exitMenu.addCommand(back);exitMenu.setCommandListener(this);
            screen.setCurrent(exitMenu);return;
        }
        sparkle();
        fromLast=choice==1;
        if(choice==10)desk.parameters();
        else if(choice==11)audioMenu();
        else if(choice==12){
            clearActions();browsing=archived=false;kind=0;page.configure();screen.setCurrent(page);
        }else desk.main(choice);
    }

    public void commandAction(Command c, Displayable d) {
        if(d==choices){
            int n=choices.getSelectedIndex(),tabs=2+Spread.paths(kind).length;
            choices=null;screen.setCurrent(page);
            if(c==back)return;
            if(n<tabs)page.open(n);else if(n==tabs)desk.map();else note();
            return;
        }
        if(d==notice){screen.setCurrent(resumeTarget);notice=null;resumeTarget=null;return;}
        if (c == quit) { destroyApp(true); notifyDestroyed(); return; }
        if(d==exitMenu){
            if(c==back||exitMenu.getSelectedIndex()==0)home();
            else if(exitMenu.getSelectedIndex()==1){destroyApp(true);notifyDestroyed();}
            else warn("Menu principal > Outils. Si tu as déplacé Tarot, vérifie Applications. Tu peux aussi modifier un raccourci du menu Activité.",exitMenu);
            return;
        }
        if(d==settings){changeSound(c);return;}
        if(d==diagnostic && c==back || d==modes && c==back){audioMenu();return;}
        if(d==modes){
            boolean sequence=modes.getSelectedIndex()==1;
            if(book.sequence!=sequence){
                book.sequence=sequence;
                audioChanged();
            }
            audioMenu();
            desk.persist(playerMenu);
            return;
        }
        if(d==playerMenu && c!=back){
            int n=playerMenu.getSelectedIndex();
            if(n==0)desk.tracks();
            else if(n==1){
                modes=new Picker(this,"Mode de lecture",false,this,back);
                modes.append("Répéter ce titre",null);
                modes.append("Enchaîner tous les titres",null);
                modes.setSelectedIndex(book.sequence?1:0,true);
                modes.addCommand(back);
                modes.setCommandListener(this);
                screen.setCurrent(modes);
            }else if(n==2){
                if(book.eco){warn("Désactive l’économie d’énergie pour écouter la musique.",playerMenu);return;}
                if(levels.music==0){settings();return;}
                muted=music!=null && music.busy();
                audioChanged();
                audioMenu();
            }else if(n==3)selectSong(book.nextTrack());
            else if(n==4)settings();
            else details();
            return;
        }
        if(c==stop || c==retry || c==mp3 || c==refresh){
            if(c==stop){
                muted=true;
                if(music!=null)music.close();
                music=null;
            }else if(c!=refresh){
                muted=false;
                preferMp3=c==mp3;
                startMusic();
            }
            details();
            return;
        }
        sparkle();
        if(c==back){
            if(d==menu){menu.returnHome();return;}
            if(d==page && page.dismiss())return;
            if(d==page&&page.configuring()){desk.parameters();return;}
            if(moon!=null){moon.cancel();moon=null;}
            if(deal!=null){deal.cancel();deal=null;}
            if(drawOrigin!=null && (d instanceof Moon || d instanceof Deal)){
                Displayable target=drawOrigin;drawOrigin=null;screen.setCurrent(target);return;
            }
            if(d==page && kind==8 && !archived){desk.reopenDay();return;}
            if(d==page && browsing){desk.catalogue(desk.onlyStars);return;}
            if(d==page && archived){desk.archiveBack();return;}
            if(d==page && entry!=null && !page.configuring() && !fromLast){desk.main(0);return;}
            home();return;
        }
        if(c==next)step(1);
        else if(c==prev)step(-1);
        else if(c==read)page.open(0);
        else if(c==clarify)clarify();
        else if(c==overall)page.open(1);
        else if(c==favorite)favorite();
        else if(c==annotate)note();
        else if(c==map)desk.map();
        else if(c==invert){last[1]^=1;card();}
    }

    protected void pauseApp() {
        active=false;
        if (music!=null) { music.close(); music=null; }
        if (sound!=null) { sound.close(); sound=null; }
        if (moon!=null) moon.suspend();
        if(deal!=null)deal.stop();
    }
    protected void destroyApp(boolean unconditional) {
        active=false;
        if(deal!=null)deal.cancel();
        if (music!=null) { music.close(); music=null; }
        if (sound!=null) { sound.close(); sound=null; }
        if (moon!=null) { moon.cancel(); moon=null; }
    }
}


