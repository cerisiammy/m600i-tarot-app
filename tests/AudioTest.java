import java.io.InputStream;
import javax.microedition.media.control.VolumeControl;

class MockVolume implements VolumeControl {
    int level;
    public void setMute(boolean b){}
    public boolean isMuted(){return false;}
    public int setLevel(int value){return level=value;}
    public int getLevel(){return level;}
}

interface PlayerListener {
    String END_OF_MEDIA="end", STARTED="started", STOPPED="stopped", ERROR="error", DEVICE_UNAVAILABLE="lost";
    void playerUpdate(Player p,String name,Object data);
}
class Manager {
    static volatile String accepted;
    static volatile Player last;
    static boolean failDuringStart;
    static Player createPlayer(InputStream in,String type) throws Exception {
        if(!type.equals(accepted))throw new Exception("unsupported");
        int head=in.read(); if(type.endsWith("wav")?head!=82:head!=255 && head!=73)throw new AssertionError();
        return last=new Player();
    }
}
class Player {
    static int STARTED=400;
    int loops,closes;
    volatile int starts;
    PlayerListener listener;
    void realize(){}
    void prefetch(){}
    void setLoopCount(int n){loops=n;}
    void addPlayerListener(PlayerListener l){listener=l;}
    void start(){
        if(Manager.failDuringStart){
            Manager.failDuringStart=false;
            Manager.accepted="audio/mpeg";
            listener.playerUpdate(this,"error","during start");
        }
        starts++;
    }
    void close(){closes++;}
    MockVolume volume=new MockVolume();
    Object getControl(String name){return volume;}
    long getMediaTime(){return 4000000L;}
    int getState(){return STARTED;}
}
class AudioTest {
    static Thread launch(Music m,String type){
        Manager.accepted=type;
        Manager.last=null;
        Thread t=new Thread(m);
        t.setDaemon(true);
        t.start();
        return t;
    }
    static Player started(Player previous)throws Exception{
        for(int i=0;i<500;i++){
            Player p=Manager.last;
            if(p!=null && p!=previous && p.starts==1)return p;
            Thread.sleep(5);
        }
        throw new AssertionError("no playback");
    }
    static void finished(Thread t)throws Exception{
        t.join(2500);
        if(t.isAlive())throw new AssertionError("worker still active");
    }
    public static void main(String[] args)throws Exception{
        final int[] calls={0};
        Music seq=new Music(true,0);
        seq.onEnd=()->calls[0]++;
        Thread worker=launch(seq,"audio/mpeg");
        Player one=started(null);
        one.listener.playerUpdate(one,"end",null);
        finished(worker);
        if(calls[0]!=1 || one.loops!=1 || one.closes!=1)throw new AssertionError();
        System.out.println("Fin de piste et liberation du lecteur OK");
        for(String type:new String[]{"audio/x-wav","audio/wav","audio/mpeg","audio/mp3","audio/x-mp3","none"}){
            Music m=new Music(false);
            Thread t=launch(m,type);
            if(type.equals("none")){
                finished(t);
                if(m.busy() || !m.report().contains("unsupported"))throw new AssertionError();
            }else{
                Player p=started(null);
                if(!m.busy() || !m.report().contains("4 s") || Manager.last.loops!=-1 ||
                   Manager.last.starts!=1)throw new AssertionError();
                m.close();
                finished(t);
                p.listener.playerUpdate(p,"error","after close");
                if(p.closes!=1 || m.busy() || Manager.last!=p)throw new AssertionError();
            }
        }
        System.out.println("OK simulated WAV, MP3 fallback, loop, diagnostics, close");
        Music m=new Music(false);
        m.volume(25);
        Thread t=launch(m,"audio/x-wav");
        Player wav=started(null);
        if(wav.volume.level!=25)throw new AssertionError();
        m.volume(80);
        if(wav.volume.level!=80)throw new AssertionError();
        Manager.accepted="audio/mpeg";
        wav.listener.playerUpdate(wav,"error","late WAV failure");
        Player mp3=started(wav);
        if(mp3.volume.level!=80)throw new AssertionError();
        wav.listener.playerUpdate(wav,"error","stale event");
        if(wav.closes!=1 || mp3.loops!=-1 || !m.report().contains("late WAV failure")
           || !m.report().contains("audio/mpeg") || !m.busy())throw new AssertionError();
        mp3.listener.playerUpdate(mp3,"error","late MP3 failure");
        finished(t);
        if(m.busy() || Manager.last!=mp3 || mp3.closes!=1 ||
           !m.report().contains("late MP3 failure"))throw new AssertionError();
        Manager.failDuringStart=true;
        m=new Music(false);
        t=launch(m,"audio/x-wav");
        for(int i=0;i<500 && !m.report().contains("audio/mpeg");i++)Thread.sleep(5);
        started(null);
        if(!m.report().contains("during start"))throw new AssertionError();
        m.close();
        finished(t);
        m=new Music(true);
        m.close();
        finished(launch(m,"audio/mpeg"));
        if(Manager.last!=null)throw new AssertionError();
        System.out.println("OK late WAV -> looping MP3, stale event, terminal failure, start error and cancellation");
    }
}
