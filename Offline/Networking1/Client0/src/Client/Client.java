package Client;

//import Objects.FileRequestUserEnd;
import Objects.FileRequestUserEnd;
import Objects.Message;
import Objects.User;
import org.json.JSONArray;
import org.json.JSONObject;

import javax.swing.*;
import java.io.File;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;

public class Client extends JFrame implements Runnable {

    private String tempIp;
    private String tempPort;
    private ClientGUI gui;

    private int roll;
    private User user;

    private boolean isConnected;
    private boolean isLoggedIn;
    private boolean isShowingUnreadMessages;

    private ArrayList registeredUsers;
    private ArrayList connectedUsers;

    private ArrayList filePath;
    private FileHandler fileHandler;

//    private ArrayList publicFiles;
//    private ArrayList myPublicFiles;
//    private ArrayList myPrivateFiles;
//    private ArrayList downloadedFiles;
//    private ArrayList queueFiles;
//    private ArrayList requestedFiles;

    private String ip;
    private int port;
    private Socket connection;
    private ObjectOutputStream objectOutputStream;
    private ObjectInputStream objectInputStream;





    public Client(String tempIp, String tempPort){

        this.tempIp = tempIp;
        this.tempPort = tempPort;

        isConnected = false;
        isLoggedIn = false;
        isShowingUnreadMessages = false;

        registeredUsers = new ArrayList<String>();
        connectedUsers = new ArrayList<String>();

        filePath = new ArrayList<String>();
        fileHandler = null;




//        publicFiles = new ArrayList<FileType>();
//        myPublicFiles = new ArrayList<FileType>();
//        myPrivateFiles = new ArrayList<FileType>();
//        downloadedFiles = new ArrayList<FileType>();
//        queueFiles = new ArrayList<FileType>();
//        requestedFiles = new ArrayList<FileType>();

        gui = new ClientGUI(this);

        ip = "";
        port = -1;
        connection = null;
        objectOutputStream = null;
        objectInputStream = null;
        user = null;
    }

    @Override
    public void run() {
        new Thread(() -> receive()).start();
    }




    //=========================================================================================================
    //
    //          CONNECTION RELATED FUNCTIONS
    //
    //=========================================================================================================

    private void tryToConnect(String ip, int port){
        try{
            connection = new Socket(ip, port);
            objectOutputStream = new ObjectOutputStream(connection.getOutputStream());
            objectOutputStream.flush();
            objectInputStream = new ObjectInputStream(connection.getInputStream());

            isConnected = true;
            this.ip = ip;
            this.port = port;
        }catch (Exception e){
            System.out.println("Error in tryToConnect function " + e + "\n");
            isConnected = false;
        }
    }

    private void send(JSONObject s){
        try{
            objectOutputStream.writeObject(s.toString());
            objectOutputStream.flush();
        }catch (Exception e){
            System.out.println("Error in connection while sending " + e);
        }
    }

    private void receive(){
        while(true) {
            try {
                String s = "";
                s = objectInputStream.readObject().toString();
                handleMessage(s);
            } catch (Exception e) {
                System.out.println("Error in connection while receiving " + e);
                e.printStackTrace();
                if(isConnected){
                    gui.showStatus("Server got disconnected.");
                    initiateValues(1);
                    closeConnection();
                    gui.connectRequestGUIAction();
                }
                break;
            }
        }
    }

    private void closeConnection(){

        ip = "";
        port = -1;

        try{
            if(connection != null) connection.close();
            if(objectOutputStream != null) objectOutputStream.close();
            if(objectInputStream != null) objectInputStream.close();
        }catch (Exception e){
            System.out.println("Error in closing connection " + e + "\n");
        }

        connection = null;
        objectOutputStream = null;
        objectInputStream = null;
        user = null;

        if(fileHandler != null) fileHandler.close();
        fileHandler = null;
    }










    //=========================================================================================================
    //
    //          SENDING FUNCTIONS
    //
    //=========================================================================================================

    private void fillLoginData(JSONObject data){

        roll = data.getInt("roll");

        JSONObject j;
        JSONArray jj;

        jj = data.getJSONArray("registeredUsers");
        registeredUsers.clear();
        for(int i=0; i<jj.length(); i++) registeredUsers.add(String.valueOf(jj.getInt(i)));

        jj = data.getJSONArray("connectedUsers");
        connectedUsers.clear();
        for(int i=0; i<jj.length(); i++) connectedUsers.add(String.valueOf(jj.getInt(i)));

        user = User.jsonToUser(data.getJSONObject("user"));

        if(user.getUnreadMessages().size() != 0) gui.addUnreadMessage(user.getUnreadMessages().size());

        System.out.println(User.userToJson(user));

//        unreadMessages = user.getUnreadMessages();
//        allMessages = user.getAllMessages();

//        jj = data.getJSONArray("publicFiles");
//        publicFiles.clear();
//        for(int i=0; i<jj.length(); i++) publicFiles.add(FileType.jsonToFileType(jj.getJSONObject(i)));
//
//        ArrayList temp = user.getFiles();
//        for(int i=0; i<temp.size(); i++){
//            FileType f = (FileType) temp.get(i);
//
//            if(f.getFileType() == 1 || f.getFileType() == 2) myPublicFiles.add(f);
//            else if(f.getFileType() == 3 || f.getFileType() == 4) myPrivateFiles.add(f);
//            else if(f.getFileType() == 5) requestedFiles.add(f);
//        }
//        queueFiles = user.getQueuedFiles();
//
//        File f = new File("././Downloads");
//        String[] names = f.list();
//
//        FileType ff;
//        for(int i=0; i<names.length; i++){
//            ff = FileType.isFile(names[i]);
//            if(ff == null) continue;
//            else downloadedFiles.add(ff);
//        }

//        unreadMessages.add(new Message(123, LocalDateTime.now(), "baal",0));
//        publicFiles.add(new FileType(1, "haha", "haha", LocalDateTime.now()));
//        myPublicFiles.add(new FileType(1, "haha", "haha", LocalDateTime.now()));
//        myPrivateFiles.add(new FileType(1, "haha", "haha", LocalDateTime.now()));
//        requestedFiles.add(new FileType(1, "haha", "haha", LocalDateTime.now()));
//        downloadedFiles.add(new FileType(1, "haha", "haha", LocalDateTime.now()));
//        queueFiles.add(new FileType(1, "haha", "haha", LocalDateTime.now()));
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
            gui.showStatus("Error, invalid msg format!");
            return;
        }

        if(msg.getString("response").equals("Login")){
            boolean response = msg.getBoolean("success");

            if(! response) {
                gui.showStatus("Login failed");
                gui.showStatus(msg.getString("message"));
                gui.clearLogin();
                initiateValues(3);
            }
            else{
                fillLoginData(msg.getJSONObject("data"));
                gui.showStatus("Successfully logged in.");
                gui.showStatus("Welcome!");

                initiateValues(2);
                gui.loginRequestGUIAction();
            }
        }
        else if(msg.getString("response").equals("AddRegisteredUser")){
            registeredUsers.add(String.valueOf(msg.getInt("roll")));
            gui.addRegisteredUser(String.valueOf(msg.getInt("roll")));
        }
        else if(msg.getString("response").equals("AddLoggedUser")){
            connectedUsers.add(String.valueOf(msg.getInt("roll")));
            gui.addLoggedUser(String.valueOf(msg.getInt("roll")));
        }
        else if(msg.getString("response").equals("removeConnectedUser")){
            int k = msg.getInt("index");
            connectedUsers.remove(k);
            gui.removeConnectedUser(k);
        }
        else if(msg.getString("response").equals("FileRequestAccept")){
            FileRequestUserEnd f = FileRequestUserEnd.jsonToFileRequestEnd(msg.getJSONObject("fileRequest"));
            user.addFileRequest(f);
            gui.showStatus("You requested for file: " + f.getFileName());
        }
        else if(msg.getString("response").equals("NewMessage")){
            Message m = Message.jsonToMessage(msg.getJSONObject("message"));
            if(! isShowingUnreadMessages){
                user.addUnreadMessage(m);
                gui.addUnreadMessage(user.getUnreadMessages().size());
            }
            else{
                user.addMessage(m);
                gui.appendUnreadMessage(m);
                sendClearUnreadMessage();
            }
            gui.showStatus("You have a new message.");
        }
        else if(msg.getString("response").equals("FileUploadResponse")){
            boolean success = msg.getBoolean("success");
            if(! success){
                boolean queued = msg.getBoolean("queued");
                if(queued) {
                    //  update queue here!
                    gui.showStatus(msg.getString("message"));
                }
                else gui.showStatus(msg.getString("message"));
            }
            else{
                fileHandler = new FileHandler(msg.getInt("filePort"), this,
                                            msg.getInt("fileId"), msg.getInt("chunkSize"), 0);
                gui.showStatus(msg.getString("message"));
                new Thread(fileHandler).start();
            }
        }

    }





    //=========================================================================================================
    //
    //          SENDING FUNCTIONS
    //
    //=========================================================================================================

    private void requestLogin(int roll){
        JSONObject jsonObject = new JSONObject();
        jsonObject.put ("request", "Login");
        jsonObject.put("roll", roll);

        send(jsonObject);
    }

    private void requestLogout(){
        JSONObject jsonObject = new JSONObject();
        jsonObject.put ("request", "Logout");
        jsonObject.put("roll", roll);

        send(jsonObject);
    }

    public void sendFileRequest(String s){
        JSONObject jsonObject = new JSONObject();
        jsonObject.put ("request", "FileRequest");
        jsonObject.put("roll", roll);
        jsonObject.put("fileName", s);

        send(jsonObject);
    }

    private void sendClearUnreadMessage(){
        JSONObject jsonObject = new JSONObject();
        jsonObject.put ("request", "clearMessage");

        send(jsonObject);
    }

    public void showUnreadMessages(){
        gui.unreadClickGUIAction();
        user.clearUnreadMessage();
        sendClearUnreadMessage();
    }






    //=========================================================================================================
    //
    //          FILE FUNCTIONS
    //
    //=========================================================================================================

    public void tryToUpload(String path, int type){

//        if(fileHandler != null){
//            gui.uploadClickGUIAction();
//            gui.showStatus("Already uploading/downloading a file!");
//            return ;
//        }

        // type = 0 for private
        // type = 1 for public

        File f = new File(path);
        filePath.add(f.getPath());

        sendUploadRequest(f.getName(), type, f.length());
        gui.uploadClickGUIAction();
    }

    private void sendUploadRequest(String name, int type, long size){
        JSONObject jsonObject = new JSONObject();
        jsonObject.put ("request", "FileUpload");
        jsonObject.put("name", name);
        jsonObject.put("type", type);
        jsonObject.put("size", size);

        send(jsonObject);
    }






    //=========================================================================================================
    //
    //          GUI RELATED FUNCTIONS
    //
    //=========================================================================================================

    private void initiateValues(int k){

        //  k = 0, connected
        //  k = 1, disconnected
        //  k = 2, logged in
        //  k = 3, logged out

        if(k == 1) isConnected = false;
        else isConnected = true;

        if(k == 2) isLoggedIn = true;
        else isLoggedIn = false;

        if(fileHandler != null) fileHandler.close();
        fileHandler = null;

        isShowingUnreadMessages = false;
        if(k != 2){
            registeredUsers.clear();
            connectedUsers.clear();
            filePath.clear();

//            publicFiles.clear();
//            myPublicFiles.clear();
//            myPrivateFiles.clear();
//            downloadedFiles.clear();
//            queueFiles.clear();
//            requestedFiles.clear();
        }
    }

    public void connectButtonClick(String ip, int port){

        if(!isConnected){

            gui.showStatus("Trying to connect...");
            tryToConnect(ip, port);

            if(isConnected) {
                gui.showStatus("Connecting...");
                initiateValues(0);
                gui.connectRequestGUIAction();
                gui.showStatus("Connection established.");

                run();
            }
            else{
                gui.showStatus("Failed to connect");
                closeConnection();
                initiateValues(1);
            }
        }
        else{
            gui.showStatus("Disconnecting....");
            initiateValues(1);
            closeConnection();
            gui.connectRequestGUIAction();
            gui.showStatus("Disconnected.");
        }
    }

    public void loginButtonClick(int roll){

        if(!isLoggedIn) requestLogin(roll);
        else{
            requestLogout();
            initiateValues(3);
            gui.loginRequestGUIAction();
        }
    }









    //=========================================================================================================
    //
    //          GETTERS AND SETTERS
    //
    //=========================================================================================================



    public boolean isConnected() {
        return isConnected;
    }

    public void setConnected(boolean connected) {
        isConnected = connected;
    }

    public boolean isLoggedIn() {
        return isLoggedIn;
    }

    public void setLoggedIn(boolean loggedIn) {
        isLoggedIn = loggedIn;
    }

    public boolean isShowingUnreadMessages() {
        return isShowingUnreadMessages;
    }

    public void setShowingUnreadMessages(boolean showingUnreadMessages) {
        isShowingUnreadMessages = showingUnreadMessages;
    }

    public ArrayList getRegisteredUsers() {
        return registeredUsers;
    }

    public ArrayList getConnectedUsers() {
        return connectedUsers;
    }

//    public ArrayList getUnreadMessages() {
//        return unreadMessages;
//    }
//
//    public ArrayList getAllMessages() {
//        return allMessages;
//    }

//    public ArrayList getPublicFiles() {
//        return publicFiles;
//    }
//
//    public ArrayList getMyPublicFiles() {
//        return myPublicFiles;
//    }
//
//    public ArrayList getMyPrivateFiles() {
//        return myPrivateFiles;
//    }
//
//    public ArrayList getDownloadedFiles() {
//        return downloadedFiles;
//    }
//
//    public ArrayList getQueueFiles() {
//        return queueFiles;
//    }
//
//    public ArrayList getRequestedFiles() {
//        return requestedFiles;
//    }

    public User getUser() {
        return user;
    }

    public String getIp() {
        return ip;
    }

    public int getPort() {
        return port;
    }

    public ClientGUI getGui() {
        return gui;
    }

    public String getTempIp() {
        return tempIp;
    }

    public String getTempPort() {
        return tempPort;
    }

    public File getFile(String name){

        File ret = null;

        for(Object x : filePath){
            String s = (String) x;
            File f = new File(s);

            if(! f.exists()) filePath.remove(s);
            else if(f.getName().equals(name)) {
                ret = f;
                return ret;
            }
        }
        return ret;
    }
}
