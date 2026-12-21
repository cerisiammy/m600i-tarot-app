import java.io.*;
import java.util.*;
import java.util.jar.*;
class RecordEnumeration {
    int pos;
    int count;
    RecordEnumeration(int n){count=n;}
    boolean hasNextElement(){return pos<count;}
    int nextRecordId(){return ++pos;}
    void destroy(){}
}
class RecordStore {
    static HashMap<String,RecordStore> stores=new HashMap<>();
    static RecordStore openRecordStore(String key,boolean create){
        if(!stores.containsKey(key))stores.put(key,new RecordStore());
        return stores.get(key);
    }
    ArrayList<byte[]> items=new ArrayList<>();
    RecordEnumeration enumerateRecords(Object f,Object c,boolean k){return new RecordEnumeration(items.size());}
    int getNumRecords(){return items.size();}
    byte[] getRecord(int i){return items.get(i-1).clone();}
    int addRecord(byte[] b,int off,int n){items.add(b.clone());return items.size();}
    void setRecord(int i,byte[] b,int off,int n){items.set(i-1,b.clone());}
    void deleteRecord(int id){items.set(id-1,null);if(!items.stream().anyMatch(x->x!=null))items.clear();}
    void closeRecordStore(){}
}
class JournalTest {
    static void check(boolean value){if(!value)throw new AssertionError();}
    public static void main(String[] args)throws Exception{
        Book b=new Book();
        check(Spread.global(new byte[]{1,38,10,102},1).indexOf("à les")==-1);
        {
        Book.Entry e8=new Book.Entry(4,Deck.draw(10));
        check(Book.Entry.decode(1,e8.encode()).detail(1)==-1);
        boolean[] seen=new boolean[78];
        for(int i=1;i<=10;i++)seen[(e8.cards[i]&255)/2]=true;
        for(int i=1;i<=10;i++){
            int c=e8.clarify(i,true,false);
            check(c<44&&c%2==0&&!seen[c/2]&&e8.clarify(i,true,false)==c);
            seen[c/2]=true;
            check(Book.Entry.decode(1,e8.encode()).detail(i)==c);
        }
        }
        b.tracks();
        boolean lite=args[0].contains("Lite");
        check(lite!=b.hasMusic);
        if(!lite){
            File[] files=new File("music").listFiles((dir,n)->n.toLowerCase(Locale.ROOT).endsWith(".mp3"));
            Arrays.sort(files);
            check(b.songs.length==files.length+1);
            for(int j=0;j<files.length;j++){
                check(files[j].getName().equals(b.songs[j+1]+".mp3"));
                byte[] original=java.nio.file.Files.readAllBytes(files[j].toPath());
                byte[] copy=new byte[original.length];
                try(DataInputStream audio=new DataInputStream(new Track(false,j+1))){
                    audio.readFully(copy);
                    check(audio.read()==-1 && Arrays.equals(original,copy));
                }
                System.out.println(b.songs[j+1]+" OK");
            }
        }
        try(JarFile jar=new JarFile("dist/"+args[0]+".jar");
            InputStream jad=new FileInputStream("dist/"+args[0]+".jad")){
            Attributes a=new Manifest(jad).getMainAttributes();
            check(a.getValue("MIDlet-Jar-URL").equals(args[0]+".jar"));
            check(Integer.parseInt(a.getValue("MIDlet-Jar-Size"))==new File(jar.getName()).length());
            for(Object k:a.keySet())if(!k.toString().startsWith("MIDlet-Jar-"))
                check(a.get(k).equals(jar.getManifest().getMainAttributes().get(k)));
            check((jar.getEntry("m0.bin")==null)==lite);
            for(int i=0;i<4;i++)check(jar.getEntry("art/back"+i+".png")!=null);
            check(jar.getEntry("Deal$1.class")!=null);
        }
        for(int p=0;p<Spread.themes.length;p++){
            for(int k=0;k<Ornament.names.length;k++){
            b.paper=(p+k)%6;b.frame=k%4;b.grimoire=p%2==0;b.theme=p;b.back=k;b.preferences(true);
            Book other=new Book();other.preferences(false);
            check(other.theme==p && other.back==k && other.paper==b.paper&&other.frame==b.frame && other.grimoire==b.grimoire);
            }
        }
        System.out.println("OK "+(Spread.themes.length*Ornament.names.length)+" combinaisons RMS");
        b.major=true;b.reverse=false;b.back=2;b.theme=3;b.stars[77]=true;b.eco=true;
        b.name="Élodie";b.birth="29/02/2000";b.hour="23:59";b.place="Liège";
        if(!lite){
            b.sequence=true;
            for(int j=0;j<b.songs.length;j++){
                b.song=b.songs[j];
                check(b.nextTrack()==(j+1==b.songs.length?0:j+1));
            }
        }
        b.preferences(true);
        for(int mode=0;mode<9;mode++){
            int n=Spread.roles[mode].length;
            check(n==Spread.layouts[mode].length);
            for(int j=0;j<1000;j++){
                boolean major=j%2==0,reverse=j%3==0;
                byte[] pool=Deck.shuffle(major,reverse);
                boolean[] seen=new boolean[major?22:78];
                for(byte x:pool){check(!seen[(x&255)/2]);seen[(x&255)/2]=true;if(!reverse)check((x&1)==0);}
                byte[] data=new byte[n+1];data[0]=1;
                System.arraycopy(pool,0,data,1,n);
                check(Deck.valid(data));
                Deck.replace(data,1,major,reverse);
                check(Deck.valid(data));
                if(!reverse)check((data[1]&1)==0);
                if(major)check((data[1]&255)<44);
                if(j==0){
                    Book.Entry e=new Book.Entry(mode,data);
                    b.save(e);e.note="Été • lune "+mode;b.save(e);
                    if(n>1){
                        check(Spread.global(data,mode).length()>10);
                        for(int[] path:Spread.paths(mode))check(Spread.axis(data,path).length()>10);
                    }
                }
            }
        }
        Book read=new Book();read.preferences(false);read.load();
        check(read.sequence==!lite && read.song.equals(b.song));
        check(read.history.size()==9 && read.today().kind==8 && read.at(0).note.equals("Été • lune 8"));
        check(read.stats().contains("32 cartes")&&read.stars[77]&&read.major&&!read.reverse&&read.eco&&read.back==2&&read.theme==3);
        check(Almanac.valid(read.birth,read.hour,read.place)&&!Almanac.valid("29/02/1900","12:00","Paris"));
        check(!Almanac.valid("31/04/1990","16:00","Paris")&&!Almanac.valid("30/04/1990","24:00","Paris"));
        for(int p=0;p<8;p++)check(Almanac.meanings[p].length()>60);
        long noon=947182440000L;
        check(Almanac.phase(noon)==0 && Almanac.phase(noon+15*86400000L)==4);
        String msg=Almanac.message(read.name,read.birth,read.hour,read.place,noon);
        check(msg.startsWith("Élodie")&&msg.equals(Almanac.message(read.name,read.birth,read.hour,read.place,noon)));
        read.erase(read.at(0));check(read.history.size()==8);
        read.erase(null);Book empty=new Book();empty.preferences(false);empty.load();
        check(empty.history.size()==0&&empty.cleared&&empty.stars[77]&&empty.name.equals(read.name));
        System.out.println("OK "+args[0]+": 9000 shuffles, 9 layouts, RMS simulation, notes, stars, profile, lunar dates, stats");
    }
}


