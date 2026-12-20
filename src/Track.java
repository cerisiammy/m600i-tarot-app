import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

// Chaque bloc est lu séparément pour limiter la mémoire occupée par les ressources.
final class Track extends InputStream {
    static final int SIZE=16384;
    private final String prefix;
    private final byte[] buffer=new byte[SIZE];
    private int length,position,marked;
    private int loaded=-1;
    private boolean closed;
    private volatile String problem="";

    Track(boolean wav) throws IOException {
        this(wav,0);
    }

    Track(boolean wav,int song) throws IOException {
        prefix=song>0?"s"+song+"_":wav?"w":"m";
        load(0);
    }

    private void load(int index) throws IOException {
        if(loaded==index)return;
        String name="/"+prefix+index+".bin";
        InputStream raw=getClass().getResourceAsStream(name);
        if(raw==null)raw=getClass().getResourceAsStream(name.substring(1));
        if(raw==null){
            problem="Bloc absent : "+name;
            throw new IOException(problem);
        }
        loaded=-1;
        DataInputStream in=new DataInputStream(raw);
        try {
            if(index==0){
                length=in.readInt();
                if(length<=0)throw new IOException("Longueur invalide");
            }
            in.readFully(buffer,0,Math.min(SIZE,length-index*SIZE));
            loaded=index;
        }catch(IOException e){
            problem="Lecture "+name+" : "+e;
            throw new IOException(problem);
        }finally{in.close();}
    }

    String diagnostic(){return problem.length()>0?problem:prefix+" : "+position+"/"+length+" octets";}

    public synchronized int read() throws IOException {
        if(closed)throw new IOException("Flux fermé");
        if(position==length)return -1;
        load(position/SIZE);
        return buffer[position++%SIZE]&255;
    }

    public synchronized int read(byte[] b,int off,int len) throws IOException {
        if(closed)throw new IOException("Flux fermé");
        if(off<0 || len<0 || off>b.length-len)throw new IndexOutOfBoundsException();
        if(len==0)return 0;
        if(position==length)return -1;
        int n=Math.min(len,length-position);
        int copied=0;
        while(copied<n){
            load(position/SIZE);
            int k=Math.min(n-copied,SIZE-position%SIZE);
            System.arraycopy(buffer,position%SIZE,b,off+copied,k);
            position+=k;
            copied+=k;
        }
        return n;
    }
    public synchronized int available(){return closed?0:length-position;}
    public synchronized long skip(long n){
        if(n<=0 || closed)return 0;
        int k=(int)Math.min(n,(long)(length-position));
        position+=k;
        return k;
    }
    public boolean markSupported(){return true;}
    public synchronized void mark(int limit){marked=position;}
    public synchronized void reset() throws IOException {
        if(closed)throw new IOException("Flux fermé");
        position=marked;
    }
    public synchronized void close(){closed=true;}
}
