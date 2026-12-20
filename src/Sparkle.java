import java.io.InputStream;
import javax.microedition.media.*;
import javax.microedition.media.control.VolumeControl;

// Le lecteur reste sur son propre fil pour ne pas bloquer les événements LCDUI.
final class Sparkle implements Runnable {
    private Thread worker;
    private boolean pending, closed;
    private Player player;
    private InputStream stream;
    private boolean tones;
    private final int level,choice;
    private static final int[] pitch={86,69,81,79};
    private static final int[] end={93,76,0,91};
    Sparkle(int level,int choice){this.level=level;this.choice=choice;}

    synchronized void play() {
        if (closed || level==0) return;
        pending=true;
        if (worker==null) {
            worker=new Thread(this);
            worker.start();
        }
        notifyAll();
    }

    synchronized void close() {
        closed=true;
        pending=false;
        notifyAll();
    }

    private synchronized boolean awaitPress() throws InterruptedException {
        while (!pending && !closed) wait();
        pending=false;
        return !closed;
    }

    private void release() {
        try { if (player!=null) player.close(); } catch (Exception ignored) {}
        try { if (stream!=null) stream.close(); } catch (Exception ignored) {}
        player=null;
        stream=null;
    }

    private void chime() throws Exception {
        if (player==null) {
            String[] types=Manager.getSupportedContentTypes(null);
            String type=null;
            for (int i=0;i<types.length;i++) {
                if ("audio/x-wav".equalsIgnoreCase(types[i]) ||
                    "audio/wav".equalsIgnoreCase(types[i])) type=types[i];
            }
            if (type==null) { tones=true; return; }
            stream=getClass().getResourceAsStream("/art/"+Levels.files[choice]+".wav");
            player=Manager.createPlayer(stream,type);
            player.prefetch();
            VolumeControl control=(VolumeControl)player.getControl("VolumeControl");
            if(control==null){release();tones=true;return;}
            control.setLevel(level);
        } else {
            if (player.getState()==Player.STARTED) player.stop();
            player.setMediaTime(0);
        }
        synchronized(this){if(closed)return;}
        player.start();
    }

    public void run() {
        try {
            while (awaitPress()) {
                if (!tones) {
                    try { chime(); }
                    catch (Exception unsupported) { release(); tones=true; }
                }
                if (tones) {
                    Manager.playTone(pitch[choice],choice==3?110:45,level);
                    if(end[choice]==0)continue;
                    synchronized(this) {
                        if (!closed && !pending) wait(48);
                        if (closed || pending) continue;
                    }
                    Manager.playTone(end[choice],80,Math.max(1,level*3/4));
                }
            }
        } catch (Exception unavailable) {
            // Le tirage reste utilisable même sans sortie audio.
        } finally {
            close();
            release();
        }
    }
}
