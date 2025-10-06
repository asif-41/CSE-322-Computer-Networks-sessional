package Client;

import org.json.JSONObject;

import java.io.*;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

public class FileHandler implements Runnable{

    private String ip;
    private int port;
    private Client client;

    private int id;
    private int chunkSize;
    private int chunkCount;
    private int totalChunkCount;

    private File f;
    private int action;
    private boolean isInAction;
    private int receiveCount;

    private Socket socket;
    private ObjectOutputStream objectOutputStream;
    private ObjectInputStream objectInputStream;

    private FileInputStream fis;

    //  action 0 means uploading
    //  action 1 means downloading

    private boolean isConnected;

    public FileHandler(int port, Client client, int id, int chunkSize, int action) {
        ip = client.getIp();
        this.port = port;
        this.client = client;
        this.id = id;
        this.chunkSize = chunkSize;
        this.action = action;
        isConnected = false;
        isInAction = false;
        f = null;
        receiveCount = 0;
        fis = null;
    }

    @Override
    public void run() {
        tryToConnect();
        if(! isConnected) return;

        new Thread(() -> receive()).start();
        sendFileId();
    }






    //=========================================================================================================
    //
    //          CONNECTION RELATED FUNCTIONS
    //
    //=========================================================================================================

    private void tryToConnect(){
        try{
            socket = new Socket(ip, port);
            objectOutputStream = new ObjectOutputStream(socket.getOutputStream());
            objectOutputStream.flush();
            objectInputStream = new ObjectInputStream(socket.getInputStream());

            isConnected = true;
        }catch (Exception e){
            System.out.println("Error in tryToConnect function in fileHandler " + e + "\n");
            isConnected = false;
            close();
        }
    }

    private void send(byte[] b){
        try{
            System.out.println("length pathai " + b.length);

//            objectOutputStream.writeInt(b.length);
            objectOutputStream.writeInt(b.length);
            objectOutputStream.write(b);
            objectOutputStream.flush();

//            dataOutputStream.writeInt(b.length);
//            dataOutputStream.write(b, 0, b.length);
//            dataOutputStream.flush();
        }catch (Exception e){
            System.out.println("Error in connection while sending in fileHandler " + e);
            close();
        }
    }

    private void receive(){
        while(true) {
            try {
//                String s = objectInputStream.readObject().toString();
//                byte[] b = s.getBytes(StandardCharsets.UTF_8);
//                System.out.println("buffer length pai " + b.length);

//                int k = objectInputStream.readInt();
//                System.out.println("buffer length pai " + k);

                int len;

                len = objectInputStream.readInt();
                byte[] b = new byte[len];
                objectInputStream.read(b);
                System.out.println("buffer length pai " + b.length);
//
//                int k = dataInputStream.readInt();
//                if(k < 0) continue;
//
//                byte[] b = new byte[k];
//                dataInputStream.read(b);
                handleMessage(b);
            } catch (Exception e) {
                System.out.println("Error in connection while receiving in fileHandler " + e);
                e.printStackTrace();
                if(isConnected) close();
                break;
            }
        }
    }

    public void close(){

        //  FILE COMMUNICATION INTERRUPT/LOGOUT/DISCONNECT HOLE EKHANE ASHBE

        //  discard variables
        //  isInAction == true hole file discard
        //  close connection
        //  discard partial files
        //  queue change
        try{
            socket.close();
            objectInputStream.close();
            objectOutputStream.close();
        }catch (Exception e){
            System.out.println("Error in closing connection in filehandler " + e);
        }


//        ip = "";
//        port = -1;
//
//        try{
//            if(connection != null) connection.close();
//            if(objectOutputStream != null) objectOutputStream.close();
//            if(objectInputStream != null) objectInputStream.close();
//        }catch (Exception e){
//            System.out.println("Error in closing connection " + e + "\n");
//        }
//
//        connection = null;
//        objectOutputStream = null;
//        objectInputStream = null;
//        user = null;
//
//        if(fileHandler != null) fileHandler.close();
//        fileHandler = null;

    }









    //=========================================================================================================
    //
    //          SEND FUNCTIONS
    //
    //=========================================================================================================

    private void sendFileId(){
        JSONObject jsonObject = new JSONObject();
        jsonObject.put ("request", "FileActionId");
        jsonObject.put("id", id);
        jsonObject.put("chunkSize", chunkSize);

        send(jsonObject.toString().getBytes(StandardCharsets.UTF_8));
    }

    private void sendChunk(int chunkCount){

        try{
            FileInputStream fis = new FileInputStream(f);
            long done = chunkCount * chunkSize * 1024;
            int len = chunkSize*1024;

            if(done + len > f.length()) len = (int) (f.length()-done);

            ByteBuffer bb = ByteBuffer.allocate(len);
            fis.getChannel().position(done).read(bb);
            fis.close();

//            byte[] ar = bb.array();
//            for(int i=0; i<len; i++) System.out.print(bb.get(i));
//            System.out.println();
//            for(int i=0; i<len; i++) System.out.print(ar[i]);
//            System.out.println();
//
//            System.out.println(new String(ar, StandardCharsets.UTF_8));
            System.out.println("Chunk " + chunkCount + " size " + bb.array().length);
            String s = new String(bb.array(), StandardCharsets.UTF_8);
            System.out.println("string lenght: " + s.length());

            send(bb.array());
        }catch (Exception e){
            System.out.println("Error in sending partial file! " + e);
            e.printStackTrace();
            close();
        }
    }







    //=========================================================================================================
    //
    //          MESSAGE HANDLER FUNCTIONS
    //
    //=========================================================================================================

    private void handleMessage(byte[] b){

        if(receiveCount == 0){
            receiveCount++;
            String s = new String(b, StandardCharsets.UTF_8);
            System.out.println("msg ashchhe " + s);

            JSONObject j = new JSONObject();
            try{
                j = new JSONObject(s);
            }catch (Exception e){
                System.out.println("Error in converting to json in file Handler " + e);
            }

            if(j.getString("request").equals("FileDetails")){
                String name = j.getString("name");
                f = client.getFile(name);

                if(f == null) {
                    close();
                    return ;
                }

                chunkCount = 0;
                totalChunkCount = (int) Math.ceil( (double) (f.length() / 1024) / chunkSize);
                isInAction = true;

                sendChunk(0);
            }
        }
        else{
            if(action == 0){            //  CLIENT UPLOADING
                String s = new String(b, StandardCharsets.UTF_8);
                System.out.println("msg ashchhe " + s);

                JSONObject j = new JSONObject();
                try{
                    j = new JSONObject(s);
                }catch (Exception e){
                    System.out.println("Error in converting to json in file Handler " + e);
                }

                if(j.getString("request").equals("NextChunk")){
                    System.out.println("next chunk pathai");

                    sendChunk(j.getInt("count"));
                }
                else if(j.getString("request").equals("FileUploaded")){
                    System.out.println("pathano shesh! close koro!");

                    //  edit in client side.
                    close();
                }
            }
            else{

            }
        }

        //  confirm
        //  divide
        //  send

    }








    private void divideFiles(){

//        byte[] buffer = new byte[(int) f.length()]
//
//        nt partCounter = 1;//I like to name parts from 001, 002, 003, ...
//        //you can change it to 0 if you want 000, 001, ...
//
//        int sizeOfFiles = 1024 * 1024;// 1MB
//        byte[] buffer = new byte[sizeOfFiles];
//
//        String fileName = f.getName();
//
//        //try-with-resources to ensure closing stream
//        try (FileInputStream fis = new FileInputStream(f);
//             BufferedInputStream bis = new BufferedInputStream(fis)) {
//
//            int bytesAmount = 0;
//            while ((bytesAmount = bis.read(buffer)) > 0) {
//                //write each chunk of data into separate file with different number in name
//                String filePartName = String.format("%s.%03d", fileName, partCounter++);
//                File newFile = new File(f.getParent(), filePartName);
//                try (FileOutputStream out = new FileOutputStream(newFile)) {
//                    out.write(buffer, 0, bytesAmount);
//                }
//            }
    }
}
