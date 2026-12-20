import java.io.*;
class RecordStoreException extends Exception {}
class RecordStore {
    static byte[] record;
    static RecordStore openRecordStore(String name,boolean create){return new RecordStore();}
    int getNumRecords(){return record==null?0:1;}
    int getRecordSize(int i){return record.length;}
    byte[] getRecord(int i){return record.clone();}
    void addRecord(byte[] b,int start,int n){record=b.clone();}
    void setRecord(int i,byte[] b,int start,int n){record=b.clone();}
    void closeRecordStore(){}
}
class LevelsTest {
    public static void main(String[] args)throws Exception{
        for(int i=0;i<4;i++){
            Levels a=new Levels();
            a.music=i*25;a.effect=100-i*25;a.choice=i;a.mix=i%2==0;
            a.store(true);
            Levels b=new Levels();b.store(false);
            if(a.music!=b.music||a.effect!=b.effect||a.mix!=b.mix||a.choice!=b.choice)throw new AssertionError();
            try(InputStream in=Levels.class.getResourceAsStream("/art/"+Levels.files[i]+".wav")){
                if(in.read()!='R')throw new AssertionError();
            }
        }
        RecordStore.record[3]=9;
        try{new Levels().store(false);throw new AssertionError();}catch(RecordStoreException ok){}
        System.out.println("OK simulated RMS volume, effects, mixing, invalid data and 4 WAV resources");
    }
}
