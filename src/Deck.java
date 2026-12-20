import java.util.Random;

final class Deck {
    static final int SIZE = 78;
    private static final Random random = new Random();

    // Premier octet = version. Chaque carte encode 2 * indice + sens.
    static byte[] draw(int count) {
        byte[] result = new byte[count + 1];
        result[0] = 1;
        for (int i = 1; i <= count; i++) {
            int id;
            do {
                id = random.nextInt(SIZE);
            } while (contains(result, i, id));
            result[i] = (byte)(2 * id + random.nextInt(2));
        }
        return result;
    }

    static void replace(byte[] data, int pos) {
        replace(data,pos,false,true);
    }

    static void replace(byte[] data,int pos,boolean major,boolean reverse){
        int id;
        do {
            id = random.nextInt(major?22:SIZE);
        } while (contains(data, data.length, id));
        data[pos] = (byte)(id * 2 + (reverse?random.nextInt(2):0));
    }

    static byte[] shuffle(boolean major,boolean reverse){
        int n=major?22:SIZE;
        byte[] pool=new byte[n];
        for(int i=0;i<n;i++){
            int j=random.nextInt(i+1);
            pool[i]=pool[j];
            pool[j]=(byte)(2*i+(reverse?random.nextInt(2):0));
        }
        return pool;
    }

    private static boolean contains(byte[] data, int end, int id) {
        for (int i = 1; i < end; i++)
            if ((data[i] & 255) / 2 == id) return true;
        return false;
    }

    static boolean valid(byte[] data) {
        if (data == null || (data.length != 2 && data.length != 4 && data.length != 6 && data.length!=11)
                || data[0] != 1) return false;
        for (int i = 1; i < data.length; i++) {
            int id = (data[i] & 255) / 2;
            if (id >= SIZE || contains(data, i, id)) return false;
        }
        return true;
    }
}
