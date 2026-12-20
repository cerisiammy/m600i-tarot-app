import javax.microedition.midlet.MIDlet;
import javax.microedition.lcdui.*;
import javax.microedition.rms.*;

public final class Tarot extends MIDlet implements Runnable,CommandListener,ItemStateListener {
    final Home menu = new Home(this);
    private final Command quit = new Command("Quitter", Command.EXIT, 1);
    private final Command back = new Command("Retour", Command.BACK, 1);
    private final Command next = new Command("Suivante", Command.OK, 1);
    private final Command prev = new Command("Précédente", Command.SCREEN, 2);
    final Book book=new Book();
    private Desk desk;
    Book.Entry entry;
    int kind,pos;
    boolean browsing,archived;
    byte[] last;
    Display screen;
    private Deal deal;
    private final Command read=new Command("Lire",Command.SCREEN,4);
    private final Command favorite=new Command("Favori +/-",Command.SCREEN,5);
    private final Command annotate=new Command("Notes",Command.SCREEN,6);
    private final Command map=new Command("Disposition",Command.SCREEN,7);
    private final Command overall=new Command("Ensemble",Command.SCREEN,8);
    private final Command invert=new Command("Retourner",Command.SCREEN,6);
    private List playerMenu, modes;
    private Form diagnostic;

    private final Command again = new Command("Retirer", Command.SCREEN, 3);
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
    private Form settings;
    private Gauge bg,fx;
    private ChoiceGroup effect,mix;
    private boolean readError;

    void sparkle() {
        if(!book.eco && sound!=null && (levels.mix || music==null || !music.busy()))sound.play();
    }
    private void resetSound(int value,int id){
        if(sound!=null)sound.close();
        sound=new Sparkle(value,id);
    }
    private boolean fromPlayer;
    private void settings(){
        fromPlayer=playerMenu!=null && screen.getCurrent()==playerMenu;
        settings=new Form("Volumes et sons");
        bg=new Gauge("Musique",true,20,levels.music/5);
        fx=new Gauge("Effets",true,20,levels.effect/5);
        effect=new ChoiceGroup("Son au toucher",Choice.POPUP,Levels.names,null);
        effect.setSelectedIndex(levels.choice,true);
        mix=new ChoiceGroup(null,Choice.MULTIPLE);
        mix.append("Superposer les sons",null);
        mix.setSelectedIndex(0,levels.mix);
        settings.append(bg);
        settings.append(fx);
        settings.append(effect);
        settings.append(mix);
        settings.append("0 % coupe le son. Sans superposition, la musique a priorité. Écouter peut interrompre la musique.");
        settings.setItemStateListener(this);
        itemStateChanged(bg);
        settings.addCommand(apply);
        settings.addCommand(preview);
        settings.addCommand(back);
        settings.setCommandListener(this);
        screen.setCurrent(settings);
    }
    public void itemStateChanged(Item item){
        bg.setLabel("Musique : "+bg.getValue()*5+" %");
        fx.setLabel("Effets : "+fx.getValue()*5+" %");
    }
    private void changeSound(Command c){
        if(c==preview){
            if(fx.getValue()==0){warn("Effets à 0 %.",settings);return;}
            if(!mix.isSelected(0) && music!=null){music.close();music=null;}
            resetSound(fx.getValue()*5,effect.getSelectedIndex());
            sound.play();
            return;
        }
        boolean saved=true;
        if(c==apply){
            levels.music=bg.getValue()*5;
            levels.effect=fx.getValue()*5;
            levels.choice=effect.getSelectedIndex();
            levels.mix=mix.isSelected(0);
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
        else if(saved)screen.setCurrent(menu);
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
        playerMenu=new List("Musique · "+state,List.IMPLICIT);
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
        Form info=new Form("Musique");
        diagnostic=info;
        if(book.hasMusic)info.append(book.songs[book.track()]+"\n");
        info.append(!book.hasMusic?"Édition légère, sans musique.":book.eco?"Économie d’énergie active.":levels.music==0?"Musique à 0 %. Ouvre Volumes et sons.":music==null?"Musique coupée":music.report());
        info.addCommand(refresh);
        info.addCommand(retry);
        info.addCommand(mp3);
        info.addCommand(stop);
        info.addCommand(back);
        info.setCommandListener(this);
        screen.setCurrent(info);
    }
    int shortcut;

    protected void startApp() {
        if(screen==null){
            book.tracks();
            try{book.preferences(false);}catch(Exception e){book.safe=false;readError=true;}
        }
        if(screen==null)try{levels.store(false);}
        catch(RecordStoreException e){readError=true;}
        if (music==null && !muted && settings==null) startMusic();
        if (sound==null) resetSound(levels.effect,levels.choice);
        if (screen != null) {
            if (moon!=null && moon.isShown()) moon.resume();
            if(deal!=null && deal.isShown())deal.animate();
            return;
        }
        screen = Display.getDisplay(this);
        menu.addCommand(back);menu.setCommandListener(this);
        desk=new Desk(this);
        page = new Reading(this);
        page.addCommand(back);
        page.setCommandListener(this);
        try { keyStore(false); }
        catch (RecordStoreException e) { shortcut = 0; }
        try {
            book.load();
            if(book.history.size()==0)importLegacy();
            if(readError)warn("Réglages illisibles. Valeurs par défaut.",menu);
            else screen.setCurrent(menu);
        } catch (Exception e) {

            warn("Erreur de lecture du journal RMS.", menu);
        }
    }

    private void importLegacy() throws Exception {
        RecordStore rs=RecordStore.openRecordStore("Tarot",true);
        try{
            if(rs.getNumRecords()==0 || rs.getRecordSize(1)>6)return;
            byte[] data=rs.getRecord(1);
            if(Deck.valid(data))book.save(new Book.Entry((data.length-2)/2,data));
        }finally{rs.closeRecordStore();}
    }

    void warn(String message, Displayable target) {
        screen.setCurrent(new Alert("Tarot", message, null, AlertType.INFO), target);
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
        deal=null;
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
        Command[] cmds={prev,next,again,read,favorite,annotate,map,overall,invert};
        for(int i=0;i<cmds.length;i++)page.removeCommand(cmds[i]);
    }
    void card(){
        clearActions();
        String caption=browsing?"Bibliothèque":pos+"/"+(last.length-1)+"  "+Spread.roles[kind][pos-1];
        page.showCard(caption,last[pos]&255);
        page.addCommand(read);page.addCommand(favorite);
        if(browsing)page.addCommand(invert);
        else page.addCommand(annotate);
        if(!readOnly())page.addCommand(again);
        if(multi()){page.addCommand(map);page.addCommand(overall);}
        if(browsing || pos<last.length-1)page.addCommand(next);
        if(browsing || pos>1)page.addCommand(prev);
        screen.setCurrent(page);
    }

    void backKey(Displayable source){
        if(screen.getCurrent()==source)commandAction(back,source);
    }
    void openMenu(int choice){
        if(choice==14){destroyApp(true);notifyDestroyed();return;}
        sparkle();
        if(choice==10)settings();
        else if(choice==11)audioMenu();
        else if(choice==12){
            clearActions();browsing=archived=false;page.configure();screen.setCurrent(page);
        }else desk.main(choice);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == quit) { destroyApp(true); notifyDestroyed(); return; }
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
                modes=new List("Mode de lecture",List.IMPLICIT);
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
            if(moon!=null){moon.cancel();moon=null;}
            if(deal!=null){deal.cancel();deal=null;}
            if(d==page && browsing){desk.catalogue(desk.onlyStars);return;}
            if(d==page && archived){desk.history();return;}
            home();return;
        }
        if(c==again)redraw();
        else if(c==next)step(1);
        else if(c==prev)step(-1);
        else if(c==read)page.open(0);
        else if(c==overall)page.open(1);
        else if(c==favorite)favorite();
        else if(c==annotate)note();
        else if(c==map)desk.map();
        else if(c==invert){last[1]^=1;card();}
    }

    protected void pauseApp() {
        if (music!=null) { music.close(); music=null; }
        if (sound!=null) { sound.close(); sound=null; }
        if (moon!=null) moon.suspend();
        if(deal!=null)deal.stop();
    }
    protected void destroyApp(boolean unconditional) {
        if(deal!=null)deal.cancel();
        if (music!=null) { music.close(); music=null; }
        if (sound!=null) { sound.close(); sound=null; }
        if (moon!=null) { moon.cancel(); moon=null; }
    }
}


