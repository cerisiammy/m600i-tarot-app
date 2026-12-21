import javax.microedition.midlet.MIDlet;
import javax.microedition.lcdui.*;
import javax.microedition.rms.RecordStore;
public final class Repere extends MIDlet implements CommandListener {
    private Form view;
    protected void startApp(){
        if(view!=null)return;
        view=new Form("Repere M600");
        RecordStore store=null;
        try{
            store=RecordStore.openRecordStore("Probe1",true);
            byte[] count={1};
            if(store.getNumRecords()==0)store.addRecord(count,0,1);
            else{count=store.getRecord(1);count[0]++;store.setRecord(1,count,0,1);}
            view.append("Lancement "+(count[0]&255)+"\n");
        }catch(Exception e){view.append("Compteur indisponible.\n");}
        finally{if(store!=null)try{store.closeRecordStore();}catch(Exception ignored){}}
        view.append("Quitte ce test puis cherche Repere M600 sous Outils. Rouvre-le depuis le menu. Le compteur doit augmenter.");
        view.addCommand(new Command("Quitter",Command.EXIT,1));
        view.setCommandListener(this);
        Display.getDisplay(this).setCurrent(view);
    }
    public void commandAction(Command c,Displayable d){notifyDestroyed();}
    protected void pauseApp(){}
    protected void destroyApp(boolean b){}
}
