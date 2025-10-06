package Server;

import Objects.DBHelper;
import Objects.FileAction;
import org.json.JSONObject;

import javax.xml.crypto.Data;
import java.io.*;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FileHandler implements Runnable{

    private int id;
    private int chunkSize;
    private int chunkCount;
    private int totalChunkCount;

    private String filePath;
    private FileAction f;
    private boolean isInAction;
    private int receiveCount;

    private boolean isConnected;
    private ServerToClient serverToClient;

    private Socket socket;
    private DataInputStream dataInputStream;
    private DataOutputStream dataOutputStream;

    private static DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd-MM-yy-hh:mm");

    public FileHandler(Socket s){
        this.socket = s;
        isConnected = false;
        serverToClient = null;

        id = -1;
        chunkSize = -1;
        f = null;
        isInAction = false;
        receiveCount = 0;
    }

    @Override
    public void run() {
        tryToConnect();
        if(isConnected) receive();
    }






    //=========================================================================================================
    //
    //          CONNECTION RELATED FUNCTIONS
    //
    //=========================================================================================================

    private void tryToConnect(){
        try{
            dataOutputStream = new DataOutputStream(socket.getOutputStream());
            dataOutputStream.flush();
            dataInputStream = new DataInputStream(socket.getInputStream());

            isConnected = true;
        }catch (Exception e){
            System.out.println("Error in tryToConnect function in fileHandler " + e + "\n");
            isConnected = false;
            close();
        }
    }

    private void send(byte[] b){
        try{
            dataOutputStream.write(b, 0, b.length);
            dataOutputStream.flush();
        }catch (Exception e){
            System.out.println("Error in connection while sending in fileHandler " + e);
            close();
        }
    }

    private void receive(){
        while(true) {
            try {
                int l = chunkSize;
                if(chunkSize == -1) l = 8192;
                byte[] b = new byte[l];

                dataInputStream.read(b, 0, l);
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
//        try{
//            socket.close();
//            dataOutputStream.close();
//            dataInputStream.close();
//        }catch (Exception e){
//            System.out.println("Error in closing connection in filehandler " + e);
//        }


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

    private void sendFileData(){
        JSONObject jsonObject = new JSONObject();
        jsonObject.put ("request", "FileDetails");
        jsonObject.put("name", f.getName());

        send(jsonObject.toString().getBytes(StandardCharsets.UTF_8));
    }

    private void sendFileReceiveDone(){
        JSONObject jsonObject = new JSONObject();
        jsonObject.put ("request", "FileUploaded");
        send(jsonObject.toString().getBytes(StandardCharsets.UTF_8));
    }

    private void sendChunkConfirmation(){
        JSONObject jsonObject = new JSONObject();
        jsonObject.put ("request", "NextChunk");
        jsonObject.put ("count", chunkCount);
        send(jsonObject.toString().getBytes(StandardCharsets.UTF_8));
    }




    //=========================================================================================================
    //
    //          RECEIVE FUNCTIONS
    //
    //=========================================================================================================

    private void receiveChunk(byte[] b){

        System.out.println("Receive korbe! " + chunkCount);
        System.out.println("Receive korbe! " + b.length);
//        System.out.println("Receive korbe! " + b);

        try{
            FileOutputStream fos;
            if(chunkCount > 0) fos = new FileOutputStream(new File(filePath), true);
            else fos = new FileOutputStream(new File(filePath));

//            for(int i=0; i<b.length; i++) {
//                fos.write(b[i]);
//                System.out.println(b[i]);
//            }
            fos.write(b);
            fos.flush();
            fos.close();
        }catch (Exception e){
            System.out.println("Error in merging file! " + e);
            e.printStackTrace();
            close();
        }

        chunkCount++;
        if(chunkCount == totalChunkCount) {
            sendFileReceiveDone();

            //  edits in server
            //  close this thread!
        }
        else sendChunkConfirmation();
    }



    //=========================================================================================================
    //
    //          OTHER FUNCTIONS
    //
    //=========================================================================================================









    //=========================================================================================================
    //
    //          MESSAGE HANDLER FUNCTIONS
    //
    //=========================================================================================================

    private void handleMessage(byte[] b){

        //  downloading

        if(receiveCount == 0){
            receiveCount++;
            String s = new String(b, StandardCharsets.UTF_8);
            System.out.println("Message ashchhe! " + s);

            JSONObject j = new JSONObject();
            try{
                j = new JSONObject(s);
            }catch (Exception e){
                System.out.println("Error in converting to json in file Handler " + e);
            }

            if(j.getString("request").equals("FileActionId")){
                id = j.getInt("id");
                chunkSize = j.getInt("chunkSize");
                f = Server.serverInstance.getFileAction(id);
                isInAction = true;
                chunkCount = 0;
                totalChunkCount = (int) Math.ceil( (double) (f.getSize() / 1024) / chunkSize);

                System.out.println("total chunk count: " + totalChunkCount);
                System.out.println("chunk size: " + chunkSize);
                System.out.println("file size: " + f.getSize());

                String path = Server.serverInstance.getDBPath() + "/" + f.getOwner() + "/";
                path += f.getOwner() + "_" + f.getTypeString() + "_" + f.getName();
                filePath = path;

                sendFileData();
            }
        }
        else{
            if(f.getAction() == 0){         //  CLIENT UPLOADING
                receiveChunk(b);
            }
            else {

            }
        }

        //  confirm
        //  divide
        //  send

    }
}
