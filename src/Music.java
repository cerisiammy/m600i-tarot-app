import java.io.InputStream;
import javax.microedition.media.*;
import javax.microedition.media.control.VolumeControl;

final class Music implements Runnable, PlayerListener {
    private static final String[] types={"audio/x-wav","audio/wav","audio/mpeg","audio/mp3","audio/x-mp3"};
    private volatile boolean closed,failed;
    private volatile Player player;
    private volatile Track stream;
    private volatile String status="Ouverture...";
    private volatile String errors="";
    private volatile String format="";
    private volatile String event="";
    private String playbackError;
    Runnable onEnd;
    volatile boolean ended;
    String state(){return failed?"Lecture impossible":STARTED.equals(event)?"En lecture":status;}

    boolean busy(){return !closed && !failed;}
    private final int first;
    private volatile int level=60;
    void volume(int value){
        level=value;
        Player p=player;
        if(p!=null)try{
            VolumeControl v=(VolumeControl)p.getControl("VolumeControl");
            if(v!=null)v.setLevel(level);
        }catch(Exception ignored){}
    }
    private final int track;
    Music(boolean mp3){this(mp3,0);}
    Music(boolean mp3,int index){track=index;first=(mp3||index>0)?2:0;}

    public void run(){
        for(int i=first;i<types.length && !closed;i++){
            String type=types[i];
            Track in=null;
            Player p=null;
            boolean published=false;
            String step="fichier";
            try {
                status="Essai "+type;
                in=new Track(i<2,track);
                step="création";
                p=Manager.createPlayer(in,type);
                step="préparation";
                p.realize();
                step="boucle";
                p.setLoopCount(onEnd==null?-1:1);
                step="chargement";
                p.prefetch();
                synchronized(this){
                    if(closed)return;
                    player=p;
                    stream=in;
                    published=true;
                    playbackError=null;
                    format=type;
                    event="";
                }
                step="démarrage";
                p.addPlayerListener(this);
                volume(level);
                if(closed)return;
                p.start();
                // Ne jamais fermer ni ouvrir un lecteur dans le rappel multimédia.
                synchronized(this){
                    status="Lecture demandée";
                    while(!closed && playbackError==null && !ended) wait();
                    if(closed)return;
                    if(ended)break;
                    errors+=type+" / lecture : "+playbackError+" "+in.diagnostic()+"\n";
                    status="Changement de format";
                }
                // Après un échec en lecture, ne pas rejouer le même fichier
                // sous un autre nom MIME. Le MP3 est le dernier recours.
                if(i<2)i=1;
                else break;
            } catch(Exception e){
                String reason=e.toString();
                if(reason.length()>90) reason=reason.substring(0,90);
                errors+=type+" / "+step+" : "+reason+"\n";
            } catch(OutOfMemoryError low){
                errors+=type+" : mémoire insuffisante\n";
            } finally {
                boolean dispose=!published;
                synchronized(this){
                    if(published && player==p){
                        player=null;
                        stream=null;
                        dispose=true;
                    }
                }
                if(dispose)release(p,in);
            }
        }
        if(ended && !closed){onEnd.run();return;}
        failed=true;
        status="Lecture impossible";
    }

    public synchronized void playerUpdate(Player p,String name,Object data){
        if(p!=player || closed || playbackError!=null)return;
        if(END_OF_MEDIA.equals(name) && onEnd!=null){
            ended=true;
            notifyAll();
        }else if(ERROR.equals(name)){
            playbackError=String.valueOf(data);
            event=name+" : "+playbackError;
            notifyAll();
        }else if(DEVICE_UNAVAILABLE.equals(name))
            event=name+" : "+data;
        else if(STARTED.equals(name) || STOPPED.equals(name)) event=name;
    }

    String report(){
        String s=status+" "+format+"\n"+event;
        Track track=stream;
        if(track!=null)s+="\n"+track.diagnostic();
        Player p=player;
        if(p!=null)try{
            long time=p.getMediaTime();
            s+="\n"+(p.getState()==Player.STARTED?"En lecture":"État "+p.getState());
            if(time>=0)s+=" à "+time/1000000+" s";
            VolumeControl v=(VolumeControl)p.getControl("VolumeControl");
            if(v!=null)s+="\nVolume : "+v.getLevel()+(v.isMuted()?" (muet)":"");
            else s+="\nVolume du lecteur indisponible";
        }catch(Exception e){s+="\n"+e;}
        return s+"\n"+errors;
    }

    private static void release(Player p,InputStream in){
        try{if(p!=null)p.close();}catch(Exception ignored){}
        try{if(in!=null)in.close();}catch(Exception ignored){}
    }

    void close(){
        Player old;
        InputStream input;
        synchronized(this){
            closed=true;
            old=player;
            input=stream;
            player=null;
            stream=null;
            notifyAll();
        }
        release(old,input);
    }
}
