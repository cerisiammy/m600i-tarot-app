import java.util.*;
import java.util.jar.*;
import java.io.*;

class Test {
    static void audio(boolean wav)throws Exception{
        byte[] source=java.nio.file.Files.readAllBytes(new File("art/wasteland."+(wav?"wav":"mp3")).toPath());
        Track t=new Track(wav);
        byte[] buf=new byte[23119];
        for(int pass=0;pass<2;pass++){
            t.reset();
            int pos=0,n;
            while((n=t.read(buf,3,buf.length-3))!=-1){
                for(int j=0;j<n;j++)check(buf[j+3]==source[pos++]);
            }
            check(pos==source.length && t.available()==0);
        }
        t.reset();
        check(t.skip(16383)==16383);
        t.mark(100);
        check(t.read()==(source[16383]&255) && t.read()==(source[16384]&255));
        t.reset();
        check(t.read()==(source[16383]&255));
        t.close();
        System.out.println("OK two byte-identical passes and seek: "+source.length+" bytes");
    }
    static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }
    public static void main(String[] args) throws Exception {
        Set<String> names = new HashSet<String>();
        Set<String> texts = new HashSet<String>();
        check(Cards.meaning.length == 156);
        for(int code=0;code<156;code++)check(Cards.description(code).startsWith("Sens de la carte\n"+Cards.meaning[code]) && Cards.description(code).contains("\nPour réfléchir\n• ") && Cards.description(code).length()>90);
        for (int i=0; i<78; i++) check(names.add(Cards.name(i)));
        for (String s : Cards.meaning) check(s.length()>0 && texts.add(s));
        check(!Deck.valid(new byte[]{1,2,3,6}));
        check(!Deck.valid(new byte[]{2,0}));
        check(!Deck.valid(new byte[]{1,-100}));
        for (int n=1; n<=5; n+=2) {
            boolean[] seen = new boolean[156];
            for (int i=0; i<10000; i++) {
                byte[] d = Deck.draw(n);
                check(d.length==n+1 && Deck.valid(d));
                boolean[] used = new boolean[78];
                for (int j=1; j<=n; j++) {
                    int code=d[j]&255;
                    check(!used[code/2]);
                    used[code/2]=true;
                    seen[code]=true;
                }
                int pos=1+i%n;
                byte[] original=d.clone();
                Deck.replace(d,pos);
                check(Deck.valid(d));
                for (int j=1;j<=n;j++) {
                    if (j==pos) check((original[j]&255)/2!=(d[j]&255)/2);
                    else check(original[j]==d[j]);
                }
            }
            for (boolean b : seen) check(b);
        }
        File f = new File("dist/Tarot.jar");
        try (JarFile jar = new JarFile(f); InputStream in = new FileInputStream("dist/Tarot.jad")) {
            check(jar.getEntry("art/moon.bin").getSize()==10000);
            check(jar.getEntry("Music.class")!=null);
            check(jar.getEntry("Track.class")!=null && jar.getEntry("Pack.class")==null);
            audio(true);
            audio(false);
            check(jar.getEntry("Moon.class")!=null && jar.getEntry("Moon$Pulse.class")!=null);
            check(jar.getEntry("Boot.class")!=null);
            for (int i=0;i<156;i++) {
                String path="art/"+(i<78?"face":"mini")+(i%78)+".png";
                try (DataInputStream png=new DataInputStream(jar.getInputStream(jar.getEntry(path)))) {
                    check(png.readLong()==0x89504E470D0A1A0AL);
                    png.readLong();
                    check(png.readInt()>=(i<78?110:52));
                    check(png.readInt()==(i<78?254:116));
                }
            }
            check(jar.getEntry("icon.png") != null); Attributes jad = new Manifest(in).getMainAttributes();
            check(f.getName().equals(jad.getValue("MIDlet-Jar-URL")));
            check(f.length()==Long.parseLong(jad.getValue("MIDlet-Jar-Size")));
            for (String k : new String[]{"MIDlet-Name","MIDlet-Version","MIDlet-Vendor",
                    "MIDlet-Icon","MIDlet-1","MicroEdition-Configuration","MicroEdition-Profile"})
                check(jad.getValue(k).equals(jar.getManifest().getMainAttributes().getValue(k)));
        }
        System.out.println("OK 30000 draws and replacements, 156 PNGs, 78 cards, 156 meanings, JAR/JAD");
    }
}
