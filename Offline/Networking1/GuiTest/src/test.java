import java.io.*;
import java.nio.ByteBuffer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;

public class test {

    private static boolean divide(String source, String dest, int chunk){

        File f = new File(source);
        if(! f.exists()) return false;

        File d = new File(dest);
        if(! d.exists()) d.mkdir();

        chunk *= 1024;

        long done = 0;
        int cnt = 0;

        try{
            FileInputStream fis = new FileInputStream(f);

            while(done < f.length()){
                int len = chunk;
                if(done + len > f.length()) len = (int) (f.length()-done);

                ByteBuffer bb = ByteBuffer.allocate(len);
                fis.getChannel().position((int) done).read(bb);
                File df = new File(dest + "xd." + cnt);
                FileOutputStream fos = new FileOutputStream(df);
                fos.write(bb.array());
                fos.close();

                done += len;
                cnt++;
            }
            fis.close();
            return true;
        }catch (Exception e){
            System.out.println("Error in dividing file! " + e);
            e.printStackTrace();
            return false;
        }
    }

    private static boolean merge(String source, String dest){

        File f = new File(source);
        if(! f.exists()) return false;

        String[] str = f.list();
        Arrays.sort(str, new Comparator<String>() {
            @Override
            public int compare(String o1, String o2) {

                int a=0,b=0;

                String[] t;
                t = o1.split("\\.");
                a = Integer.valueOf(t[t.length-1]);
                t = o2.split("\\.");
                b = Integer.parseInt(t[t.length-1]);

                if(a == b) return 0;
                else if(a > b) return 1;
                else return -1;
            }
        });

        try{
            FileOutputStream fos = new FileOutputStream(dest, true);
            for(int i=0; i<str.length; i++) {
                File iF = new File(source + str[i]);
                FileInputStream fis = new FileInputStream(iF);
                BufferedInputStream bis = new BufferedInputStream(fis);

                byte[] temp = new byte[(int) iF.length()];
                bis.read(temp);

                fos.write(temp);
                fos.flush();

                fis.close();
                bis.close();
            }
            fos.close();
            return true;
        }catch (Exception e){
            System.out.println("Error in merging file! " + e);
            e.printStackTrace();
            return false;
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println(divide("./images/xd2.mkv", "./images/temp/", 25));
        System.out.println(merge("./images/temp/", "./images/merged.mkv"));
    }
}
