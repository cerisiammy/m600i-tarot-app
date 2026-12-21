import java.io.*;
import java.util.*;
import java.util.jar.*;
import java.nio.file.Files;

// Outil Windows Java 8 uniquement, jamais inclus dans la MIDlet.
class Pack {
    static Manifest manifest(InputStream in)throws IOException{
        Manifest mf=new Manifest(in);
        mf.getMainAttributes().putValue("Manifest-Version","1.0");
        return mf;
    }
    static void put(JarOutputStream out,String name,byte[] data)throws IOException {
        out.putNextEntry(new JarEntry(name));
        out.write(data);
        out.closeEntry();
    }
    static void split(JarOutputStream out,File source,String prefix)throws IOException{
        byte[] bytes=Files.readAllBytes(source.toPath());
        if(bytes.length==0)throw new IOException(source.toString());
        for(int p=0;p<bytes.length;p+=Track.SIZE){
            ByteArrayOutputStream buf=new ByteArrayOutputStream();
            if(p==0)new DataOutputStream(buf).writeInt(bytes.length);
            buf.write(bytes,p,Math.min(Track.SIZE,bytes.length-p));
            put(out,prefix+(p/Track.SIZE)+".bin",buf.toByteArray());
        }
    }
    public static void main(String[] args)throws Exception{
        pack(false);
        pack(true);
    }
    static void pack(boolean lite)throws Exception{
        try(InputStream mf=new FileInputStream("manifest.txt");
            JarFile classes=new JarFile("build/checked.jar");
            JarOutputStream out=new JarOutputStream(new FileOutputStream(lite?"build/lite.jar":"build/package.jar"),manifest(mf))){
            Enumeration<JarEntry> entries=classes.entries();
            while(entries.hasMoreElements()){
                JarEntry e=entries.nextElement();
                if(!e.getName().endsWith(".class"))continue;
                try(DataInputStream in=new DataInputStream(classes.getInputStream(e))){
                    byte[] data=new byte[(int)e.getSize()];
                    in.readFully(data);
                    put(out,e.getName(),data);
                }
            }
            put(out,"icon.png",Files.readAllBytes(new File("icon.png").toPath()));
            for(File f:new File("art").listFiles()){
                if(!f.isFile() || f.getName().startsWith("wasteland."))continue;
                if(f.getName().matches("s?[0-9]+[.]png"))continue;
                put(out,"art/"+f.getName(),Files.readAllBytes(f.toPath()));
            }
            ByteArrayOutputStream data=new ByteArrayOutputStream();
            DataOutputStream d=new DataOutputStream(data);
            File[] extra=new File("music").listFiles((dir,n)->n.toLowerCase(Locale.ROOT).endsWith(".mp3"));
            if(extra==null)extra=new File[0];
            Arrays.sort(extra);
            if(extra.length>254)throw new IOException("Trop de pistes");
            d.writeByte(lite?0:extra.length+1);
            if(!lite){
                d.writeUTF("Empty Dream");
                split(out,new File("art/wasteland.wav"),"w");
                split(out,new File("art/wasteland.mp3"),"m");
                for(int i=0;i<extra.length;i++){
                    String name=extra[i].getName();
                    d.writeUTF(name.substring(0,name.length()-4));
                    split(out,extra[i],"s"+(i+1)+"_");
                }
            }
            put(out,"songs.bin",data.toByteArray());
        }
    }
}
