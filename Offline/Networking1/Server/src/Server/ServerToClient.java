package Server;

import Objects.FileAction;
import Objects.FileRequestUserEnd;
import Objects.Message;
import Objects.User;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ServerToClient implements Runnable{

    private int id;
    private int roll;
    private User user;

    private Socket connection;
    private ObjectInputStream objectInputStream;
    private ObjectOutputStream objectOutputStream;

    private FileHandler fileHandler;

    public ServerToClient(int id, Socket connection) {
        this.connection = connection;
        this.id = id;
        roll = -1;
        user = null;
        fileHandler = null;

        try{
            objectOutputStream = new ObjectOutputStream(connection.getOutputStream());
            objectOutputStream.flush();
            objectInputStream = new ObjectInputStream(connection.getInputStream());
        }catch (Exception e){
            System.out.println("Error in ServerToClient cons. id: " + id + " " + e + "\n");
        }
    }

    @Override
    public void run() {
        Server.serverInstance.showStatus("A connection with id: " + id + " has been started.");
        new Thread(() -> receive()).start();
    }








    //=========================================================================================================
    //
    //          CONNECTION RELATED FUNCTIONS
    //
    //=========================================================================================================

    private void send(JSONObject s){
        try{
            objectOutputStream.writeObject(s.toString());
            objectOutputStream.flush();
        }catch (Exception e){
            System.out.println("Error in id: " + id + " while sending " + e);
        }
    }

    private void receive(){
        while(true){
            try{
                String s = "";
                s = objectInputStream.readObject().toString();
                handleMessage(s);
            }catch (Exception e){
                System.out.println("Error in id: " + id + " while receiving " + e);
                e.printStackTrace();
                closeConnection();
                break;
            }
        }
    }

    public void closeConnection(){

        try{
            if(connection != null) connection.close();
            if(objectOutputStream != null) objectOutputStream.close();
            if(objectInputStream != null) objectInputStream.close();
        }catch (Exception e){
            System.out.println("Error in closing connection " + e + "\n");
        }
        if(fileHandler != null) fileHandler.close();
        fileHandler = null;

        connection = null;
        objectOutputStream = null;
        objectInputStream = null;
        Server.serverInstance.removeConnection(this);
    }









    //=========================================================================================================
    //
    //          MESSAGE related
    //
    //=========================================================================================================

    public void sendFileRequestAccept(FileRequestUserEnd f){
        JSONObject send = new JSONObject();
        send.put("response", "FileRequestAccept");
        send.put("fileRequest", FileRequestUserEnd.fileRequestUserToJson(f));

        send(send);
    }

    public void sendUnreadMessage(Message m){
        JSONObject send = new JSONObject();
        send.put("response", "NewMessage");
        send.put("message", Message.msgToJson(m));

        send(send);
    }










    //=========================================================================================================
    //
    //          FILE RELATED FUNCTIONS
    //
    //=========================================================================================================

    public void sendCannotUpload(){
        JSONObject send = new JSONObject();
        send.put("response", "FileUploadResponse");
        send.put("success", "false");
        send.put("queued", "false");
        send.put("message", "File size too large!");

        send(send);
    }

    public void sendFileSendingBufferFull(){
        JSONObject send = new JSONObject();
        send.put("response", "FileUploadResponse");
        send.put("success", "false");
        send.put("queued", "true");
        send.put("message", "Buffer full, added to queue");

        send(send);
    }

    public void sendFileSendingConfirmation(int id, int chunk, int port){
        JSONObject send = new JSONObject();
        send.put("response", "FileUploadResponse");
        send.put("success", "true");
        send.put("message", "File uploading...");
        send.put("fileId", id);
        send.put("chunkSize", chunk);
        send.put("filePort", port);

        send(send);
    }





    //=========================================================================================================
    //
    //          Login-Logout
    //
    //=========================================================================================================

    private int validateLogin(int k){

        //  0 = invalid roll
        //  1 = success
        // -1 = already logged in somewhere else

        String t = String.valueOf(k);
        if(t.length() != 7) return 0;

        if(Server.serverInstance.checkAlreadyLoggedIn(k)) return -1;
        else return 1;
    }

    private void loginUser(int k){

        roll = k;
        Server.serverInstance.addConnectedUser(this);

        JSONObject data = new JSONObject();
        JSONArray array;

        array = new JSONArray();
        for(Object x : Server.serverInstance.getRegisteredUsers()){
            User u = (User) x;
            array.put(u.getRoll());
        }
        data.put("registeredUsers", array);

        array = new JSONArray();
        for(Object x : Server.serverInstance.getConnectedUsers()){
            User u = ((ServerToClient) x).getUser();
            array.put(u.getRoll());
        }
        data.put("connectedUsers", array);

//        data.put("publicFiles", Server.serverInstance.getAllPublicFiles());
        data.put("user", User.userToJson(user));
        data.put("roll", roll);
        responseLoginUser(true, data, "");
    }

    private void responseLoginUser(boolean success, JSONObject data, String msg){
        JSONObject send = new JSONObject();
        send.put("response", "Login");

        if(!success) {
            send.put("success", false);
            send.put("message", msg);
        }
        else{
            send.put("success", true);
            send.put("data", data);
            send.put("message", msg);
        }
        send(send);
    }

    public void sendAddRegisteredUser(int k){
        JSONObject send = new JSONObject();
        send.put("response", "AddRegisteredUser");
        send.put("roll", k);

        send(send);
    }

    public void sendAddLoggedUser(int k){
        JSONObject send = new JSONObject();
        send.put("response", "AddLoggedUser");
        send.put("roll", k);

        send(send);
    }

    private void logoutUser(){
        if(fileHandler != null) fileHandler.close();
        fileHandler = null;

        Server.serverInstance.removeConnectedUser(this, true);
        user = null;
        roll = -1;
    }

    public void sendRemoveConnectedUserAt(int k){
        JSONObject send = new JSONObject();
        send.put("response", "removeConnectedUser");
        send.put("index", k);

        send(send);
    }






    //=========================================================================================================
    //
    //          MESSAGE HANDLER
    //
    //=========================================================================================================

    private void handleMessage(String s){

        JSONObject msg = null;
        try{
            msg = new JSONObject(s);
        }catch (Exception e){
            System.out.println("Error, invalid msg format in id: " + id + "!");
            return;
        }

        if(msg.getString("request").equals("Login")){
            int valid = validateLogin(msg.getInt("roll"));

            if(valid == 1) loginUser(msg.getInt("roll"));
            else if(valid == 0) responseLoginUser(false, null, "Invalid roll");
            else if(valid == -1) responseLoginUser(false, null, "Already logged in from different ip");
        }
        else if(msg.getString("request").equals("Logout")){
            if(user != null) logoutUser();
        }
        else if(msg.getString("request").equals("FileRequest")){
            Server.serverInstance.processFileRequest(this, msg.getString("fileName"));
        }
        else if(msg.getString("request").equals("clearMessage")){
            user.clearUnreadMessage();
        }
        else if(msg.getString("request").equals("FileUpload")){
            FileAction f = new FileAction(msg.getString("name"), msg.getInt("type"),
                    msg.getLong("size"), user.getRoll(), 0, this);
            Server.serverInstance.fileUploadRequest(f);
        }
    }













    //=========================================================================================================
    //
    //          GETTERS AND SETTERS
    //
    //=========================================================================================================


    public int getId() {
        return id;
    }

    public int getRoll() {
        return roll;
    }

    public void setRoll(int roll) {
        this.roll = roll;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
