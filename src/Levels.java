import javax.microedition.rms.*;

final class Levels {
    static final String[] names={"Scintillement","Bulles","Goutte","Carillon"};
    static final String[] files={"sparkle","bubbles","drop","bell"};
    int music=60,effect=40,choice;
    boolean mix="true".equalsIgnoreCase(System.getProperty("supports.mixing"));

    void store(boolean save) throws RecordStoreException {
        RecordStore rs=RecordStore.openRecordStore("TarotAudio",true);
        try {
            if(save){
                byte[] b={1,(byte)music,(byte)effect,(byte)choice,(byte)(mix?1:0)};
                if(rs.getNumRecords()==0)rs.addRecord(b,0,b.length);
                else rs.setRecord(1,b,0,b.length);
            }else if(rs.getNumRecords()>0){
                if(rs.getRecordSize(1)!=5)throw new RecordStoreException();
                byte[] b=rs.getRecord(1);
                if(b[0]!=1 || b[1]<0 || b[1]>100 || b[2]<0 || b[2]>100 ||
                    b[3]<0 || b[3]>=files.length || b[4]<0 || b[4]>1)throw new RecordStoreException();
                music=b[1];effect=b[2];choice=b[3];mix=b[4]==1;
            }
        }finally{rs.closeRecordStore();}
    }
}
