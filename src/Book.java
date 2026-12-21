import java.io.*;
import java.util.Vector;
import javax.microedition.rms.*;

final class Book {
    boolean major,reverse=true,eco;
    int theme=4,back,frame;
    boolean grimoire,cleared;
    int paper;
    static final String[] papers={"Selon le thème","Ivoire","Rose pâle","Sauge","Bleu brume","Nuit"};
    static final int[] colors={0,0xfff5dc,0xf5dfdc,0xdbe7cc,0xdce9ef,0x1d2541};
    int faceColor(){return paper==0?Spread.sky[theme]:colors[paper];}
    boolean sequence;
    String name="",birth="",hour="",place="",song="";
    final boolean[] stars=new boolean[78];
    final Vector history=new Vector();
    boolean safe=true;
    boolean hasMusic;
    String[] songs=new String[0];

    static final class Entry {
        int key,kind;
        long at;
        byte[] cards,extra;
        int detail(int pos){return extra==null?-1:(extra[pos]&255)-1;}
        int clarify(int pos,boolean major,boolean reverse){
            if(detail(pos)>=0)return detail(pos);
            if(extra==null)extra=new byte[cards.length];
            byte[] used=new byte[cards.length*2];
            System.arraycopy(cards,0,used,0,cards.length);
            int n=cards.length;
            for(int i=1;i<cards.length;i++)if(detail(i)>=0)used[n++]=(byte)detail(i);
            used[n]=(byte)255;
            for(int i=n+1;i<used.length;i++)used[i]=(byte)255;
            Deck.replace(used,n,major,reverse);
            extra[pos]=(byte)((used[n]&255)+1);
            return detail(pos);
        }
        String note="";
        Entry(int k,byte[] data){
            kind=k;at=System.currentTimeMillis();cards=data;
        }
        byte[] encode()throws IOException{
            ByteArrayOutputStream buf=new ByteArrayOutputStream();
            DataOutputStream d=new DataOutputStream(buf);
            d.writeByte(1);d.writeByte(kind);d.writeLong(at);d.write(cards);d.writeUTF(note);
            if(extra!=null)d.write(extra);
            d.close();return buf.toByteArray();
        }
        static Entry decode(int key,byte[] raw)throws IOException{
            DataInputStream d=new DataInputStream(new ByteArrayInputStream(raw));
            if(d.readUnsignedByte()!=1)throw new IOException();
            int k=d.readUnsignedByte();
            if(k>=Spread.names.length)throw new IOException();
            Entry e=new Entry(k,new byte[1+Spread.roles[k].length]);
            e.at=d.readLong();e.key=key;d.readFully(e.cards);e.note=d.readUTF();
            if(!Deck.valid(e.cards))throw new IOException();
            if(d.available()>0){
                e.extra=new byte[e.cards.length];d.readFully(e.extra);
                for(int i=1;i<e.cards.length;i++)if(e.detail(i)>=156)throw new IOException();
            }
            return e;
        }
    }

    void tracks(){
        try{
            InputStream raw=getClass().getResourceAsStream("/songs.bin");
            if(raw==null)return;
            DataInputStream d=new DataInputStream(raw);
            try {
                String[] list=new String[d.readUnsignedByte()];
                for(int i=0;i<list.length;i++)list[i]=d.readUTF();
                songs=list;hasMusic=list.length>0;
            }finally{d.close();}
        }catch(IOException ignored){}
    }
    int nextTrack(){return songs.length==0?0:(track()+1)%songs.length;}
    int track(){
        for(int i=0;i<songs.length;i++)if(song.equals(songs[i]))return i;
        return 0;
    }
    void preferences(boolean write)throws Exception{
        RecordStore rs=RecordStore.openRecordStore("TarotPrefs1",true);
        try {
            if(write){
                if(!safe)throw new IOException();
                ByteArrayOutputStream buf=new ByteArrayOutputStream();
                DataOutputStream d=new DataOutputStream(buf);
                d.writeByte(1);d.writeBoolean(major);d.writeBoolean(reverse);d.writeBoolean(eco);
                d.writeByte(theme);d.writeByte(back);
                d.writeUTF(name);d.writeUTF(birth);d.writeUTF(hour);d.writeUTF(place);d.writeUTF(song);
                for(int i=0;i<78;i++)d.writeBoolean(stars[i]);
                d.writeBoolean(sequence);
                d.writeByte(frame);d.writeBoolean(grimoire);d.writeByte(paper);d.writeBoolean(cleared);
                d.close();byte[] raw=buf.toByteArray();
                if(rs.getNumRecords()==0)rs.addRecord(raw,0,raw.length);
                else rs.setRecord(1,raw,0,raw.length);
            }else if(rs.getNumRecords()>0){
                DataInputStream d=new DataInputStream(new ByteArrayInputStream(rs.getRecord(1)));
                if(d.readUnsignedByte()!=1)throw new IOException();
                major=d.readBoolean();reverse=d.readBoolean();eco=d.readBoolean();
                theme=d.readUnsignedByte()%Spread.themes.length;back=d.readUnsignedByte()%Ornament.names.length;
                name=d.readUTF();birth=d.readUTF();hour=d.readUTF();place=d.readUTF();song=d.readUTF();
                for(int i=0;i<78;i++)stars[i]=d.readBoolean();
                sequence=d.available()>0 && d.readBoolean();
                frame=d.available()>0?d.readUnsignedByte()%4:0;
                grimoire=d.available()>0 && d.readBoolean();
                paper=d.available()>0?d.readUnsignedByte()%papers.length:0;
                cleared=d.available()>0&&d.readBoolean();
            }
        }finally{rs.closeRecordStore();}
    }
    Entry at(int index){return (Entry)history.elementAt(index);}
    Entry today(){
        String day=Almanac.date(System.currentTimeMillis(),false);
        for(int i=0;i<history.size();i++){
            Entry e=at(i);
            if(e.kind==8 && day.equals(Almanac.date(e.at,false)))return e;
        }
        return null;
    }
    void load()throws Exception{
        RecordStore rs=RecordStore.openRecordStore("TarotLog1",true);
        try{
            RecordEnumeration en=rs.enumerateRecords(null,null,false);
            try{
                while(en.hasNextElement()){
                    int id=en.nextRecordId();
                    Entry e=Entry.decode(id,rs.getRecord(id));
                    int lo=0,hi=history.size();
                    while(lo<hi){
                        int mid=(lo+hi)>>>1;
                        if(at(mid).key>id)lo=mid+1;else hi=mid;
                    }
                    history.insertElementAt(e,lo);
                }
            }finally{en.destroy();}
        }finally{rs.closeRecordStore();}
    }
    void save(Entry e)throws Exception{
        byte[] raw=e.encode();
        RecordStore rs=RecordStore.openRecordStore("TarotLog1",true);
        try{
            if(e.key==0){
                e.key=rs.addRecord(raw,0,raw.length);
                if(!history.contains(e))history.insertElementAt(e,0);
            }else rs.setRecord(e.key,raw,0,raw.length);
        }finally{rs.closeRecordStore();}
    }
    // Le marqueur empêche une nouvelle importation du journal historique au démarrage.
    void erase(Entry one)throws Exception{
        if(one!=null&&!history.contains(one))throw new IOException();
        cleared=true;preferences(true);
        RecordStore rs=RecordStore.openRecordStore("TarotLog1",true);
        try{
            for(int i=history.size()-1;i>=0;i--){
                Entry e=at(i);
                if(one!=null&&e!=one)continue;
                if(e.key>0)rs.deleteRecord(e.key);
                history.removeElementAt(i);
            }
        }finally{rs.closeRecordStore();}
    }
    String stats(){
        int[] counts=new int[78];
        int total=0,rev=0;
        for(int i=0;i<history.size();i++){
            byte[] cards=at(i).cards;
            for(int j=1;j<cards.length;j++){
                counts[(cards[j]&255)/2]++;total++;rev+=cards[j]&1;
            }
        }
        StringBuffer s=new StringBuffer();
        s.append(history.size()).append(" tirages • ").append(total).append(" cartes\nÀ l’endroit : ").append(total-rev).append("\nÀ l’envers : ").append(rev).append("\n");
        for(int n=0;n<78;n++){
            int best=0;
            for(int i=1;i<78;i++)if(counts[i]>counts[best])best=i;
            if(counts[best]==0)break;
            s.append("\n").append(Cards.name(best)).append(" : ").append(counts[best]);
            counts[best]=0;
        }
        return s.toString();
    }
}
