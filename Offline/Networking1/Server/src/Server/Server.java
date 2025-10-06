package Server;

import Objects.*;
//import Objects.FileType;

import java.io.File;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

public class Server {

    public static Server serverInstance = null;
    private ServerGUI gui;

    private String ip;
    private int port;
    private int filePort;

    private ArrayList registeredUsers;                  //  ALL REGISTERED
    private ArrayList connections;                      //  ALL CONNECTED
    private ArrayList connectedUsers;                   //  ALL LOGGED IN

//    private ArrayList filesList;
    private ArrayList requestList;

    private static Random r;
    private int bufferSize;
    private int minChunkSize;
    private int maxChunkSize;
    private int curBuffer;

    private static DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yy hh:mm a");

    private ServerSocket listener;
    private Thread listenerThread;
    private ServerSocket fileListener;
    private Thread fileListenerThread;

    private boolean isActive;

    private DBHelper db;
    private HashMap fileMap;
    private ArrayList fileQueue;





    public Server(String ip){
        this.ip = ip;

        isActive = false;
        port = 0;
        filePort = 0;
        minChunkSize = 0;
        maxChunkSize = 0;
        bufferSize = 0;
        curBuffer = 0;

        r = null;

        registeredUsers = new ArrayList<User>();
        connections = new ArrayList<ServerToClient>();
        connectedUsers = new ArrayList<ServerToClient>();

        requestList = new ArrayList<FileRequests>();
//        filesList = new ArrayList<FileType>();
//        requestList = new ArrayList<String>();

        fileMap = new HashMap<Integer, FileAction>();
        fileQueue = new ArrayList<FileAction>();

        listener = null;
        fileListener = null;
        listenerThread = null;
        fileListenerThread = null;
        db = null;

        gui = new ServerGUI(this);
    }

    public boolean startServer(int p, int fp, int minC, int maxC, int b){

        port = p;
        filePort = fp;
        minChunkSize = minC;
        maxChunkSize = maxC;
        bufferSize = b;
        curBuffer = 0;

        r = new Random(LocalDateTime.now().getSecond());

        try{
            listener = new ServerSocket(p);
            fileListener = new ServerSocket(fp);

            listenerThread = new Thread(() -> serverListen());
            listenerThread.start();
            fileListenerThread = new Thread(() -> fileServerListen());
            fileListenerThread.start();

            db = new DBHelper("././Database/");
            db.initiate();

            isActive = true;
            return true;
        }catch (Exception e){
            gui.showStatus("Cannot make listeners in serverside");
            return false;
        }
    }

    public void closeServer(){

        db.save();

        port = 0;
        filePort = 0;
        minChunkSize = 0;
        maxChunkSize = 0;
        bufferSize = 0;
        curBuffer = 0;

        r = null;

        for(int i=0; i<connections.size(); i++) {
            ServerToClient s = (ServerToClient) connections.get(i);
            s.closeConnection();
        }

        registeredUsers.clear();
        connections.clear();
        connectedUsers.clear();
//        filesList.clear();
        requestList.clear();

        fileMap.clear();
        fileQueue.clear();

        try{
            listener.close();
            fileListener.close();
            listenerThread.stop();
            fileListenerThread.stop();
        }catch (Exception e){
            System.out.println("Error in close server. " + e);
        }

        listener = null;
        fileListener = null;
        listenerThread = null;
        fileListenerThread = null;
        db = null;

        isActive = false;
    }

    private void serverListen(){
        try{
            while(true){
                Socket s = listener.accept();
                ServerToClient bleh = new ServerToClient(getAvailableId(), s);
                connections.add(bleh);

                new Thread(bleh).start();
            }
        }catch (Exception e){
            gui.showStatus("Error in server listener");
        }
    }

    private void fileServerListen(){
        try{
            while(true){
                Socket s = fileListener.accept();
                FileHandler f = new FileHandler(s);
                new Thread(f).start();
            }
        }catch (Exception e){
            gui.showStatus("Error in file server listener");
        }
    }






    //=========================================================================================================
    //
    //          FILE RELATED FUNCTIONS
    //
    //=========================================================================================================

    private int getFileId(){
        int ret = 0;
//
//        Object[] temp = fileMap.keySet().toArray();
//        Arrays.sort(temp);
//
//        for(int i=0; i<temp.length; i++){
//            if(i != (Integer) temp[i]){
//                ret = i;
//                break;
//            }
//        }
        return ret;
    }

    public void processFileRequest(ServerToClient s, String fileName){
        User user = s.getUser();

        FileRequestUserEnd ff = new FileRequestUserEnd(fileName, String.valueOf(user.getRoll()));
        user.addFileRequest(ff);

        FileRequests f = new FileRequests(fileName);
        f.addRequester(String.valueOf(user.getRoll()), LocalDateTime.now());

        boolean ase = false;
        for(Object r : requestList){
            FileRequests rr = (FileRequests) r;
            if(rr.getFileName().equals(fileName)){
                ase = true;
                rr.addRequester(String.valueOf(user.getRoll()), LocalDateTime.now());
                break;
            }
        }
        if(! ase) requestList.add(f);

        s.sendFileRequestAccept(ff);

        Message m = new Message(user.getRoll(), ff.getRequestTime(), ff.getFileName(), 0);

        for(Object u : registeredUsers){
            User x = (User) u;
            if(x != user) x.addUnreadMessage(m);
        }

        for(Object ss : connectedUsers){
            ServerToClient sss = (ServerToClient) ss;
            if(s != sss) sss.sendUnreadMessage(m);
        }
    }

    public void fileUploadRequest(FileAction f){

        long s = f.getSize()/1024;

        if(s > bufferSize) f.getServerToClient().sendCannotUpload();
        else if(s + curBuffer > bufferSize){
            //update queue related stuffs here!
            fileQueue.add(f);
            f.getServerToClient().sendFileSendingBufferFull();
        }
        else{
            int k = r.nextInt(maxChunkSize-minChunkSize+1)+minChunkSize;
            int id = getFileId();
            f.setId(id);
            fileMap.put(id, f);
            f.getServerToClient().sendFileSendingConfirmation(id, k, filePort);
        }
    }





    //=========================================================================================================
    //
    //          LOGIN RELATED FUNCTIONS
    //
    //=========================================================================================================

    private void editRegisteredUsers(int roll){
        for(Object x : connectedUsers){
            ServerToClient s = (ServerToClient) x;
            s.sendAddRegisteredUser(roll);
        }
        gui.addRegisteredUser(String.valueOf(roll));
    }

    private void addLoggedUsers(int roll){
        for(Object x : connectedUsers){
            ServerToClient s = (ServerToClient) x;
            s.sendAddLoggedUser(roll);
        }
        gui.addLoggedUser(String.valueOf(roll));
    }

    public void addConnectedUser(ServerToClient s){
        int roll = s.getRoll();
        User user = null;

        for(Object x : registeredUsers){
            User u = (User) x;
            if(u.getRoll() == roll){
                user = u;
                break;
            }
        }

        if(user == null){
            File f = new File(db.getDbPath() + roll + "/");
            f.mkdir();
            user = new User(roll);
            editRegisteredUsers(user.getRoll());
            registeredUsers.add(user);
            db.add(user);
            gui.showStatus("Roll: " + user.getRoll() + " has just registered.");
        }
        s.setUser(user);
        addLoggedUsers(user.getRoll());
        connectedUsers.add(s);
        gui.showStatus("Roll: " + user.getRoll() + " logged in.");
    }

    public void removeConnectedUser(ServerToClient s, boolean showStatus){
        int k = connectedUsers.indexOf(s);

        for(Object x : connectedUsers){
            ServerToClient ss = (ServerToClient) x;
            if(ss == s) continue;
            ss.sendRemoveConnectedUserAt(k);
        }
        gui.removeConnectedUser(k);
        connectedUsers.remove(s);
        if(showStatus) gui.showStatus("Roll: " + s.getRoll() + " logged out!");
    }

    public void removeConnection(ServerToClient s){

        System.out.println("ekhane ashe!");

        if(s.getUser() != null) removeConnectedUser(s, true);
        s.setUser(null);
        s.setRoll(-1);

        connections.remove(s);
        gui.showStatus("id: " + s.getId() + " got disconnected.");
    }










    //=========================================================================================================
    //
    //          CONNECTION RELATED FUNCTIONS
    //
    //=========================================================================================================

//    public JSONArray getAllPublicFiles(){
//        JSONArray ret = new JSONArray();
//        for(Object x : registeredUsers){
//            User u = (User) x;
//            ArrayList temp = u.getFiles();
//
////            for(Object g : temp){
////                FileType f = (FileType) g;
////                f.setFileType(0);
////                ret.put(FileType.fileTypeToJson(f));
////            }
//        }
//        return ret;
//    }

    public boolean checkAlreadyLoggedIn(int roll){
        for(Object s : connectedUsers){
            ServerToClient x = (ServerToClient) s;
            User u = x.getUser();
            if(roll == u.getRoll()) return true;
        }
        return false;
    }

    private int getAvailableId(){
        int ret = -1;
        for(int i=0; i<connections.size(); i++){
            ServerToClient s = (ServerToClient) connections.get(i);
            if(i != s.getId()) {
                ret = i;
                break;
            }
        }
        if(ret == -1) ret = connections.size();
        return ret;
    }



    //=========================================================================================================
    //
    //          GETTERS AND SETTERS
    //
    //=========================================================================================================

    public void showStatus(String s) { gui.showStatus(s); }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public int getFilePort() {
        return filePort;
    }

    public void setFilePort(int filePort) {
        this.filePort = filePort;
    }

    public ArrayList getRegisteredUsers() {
        return registeredUsers;
    }

    public void setRegisteredUsers(ArrayList registeredUsers) {
        this.registeredUsers = registeredUsers;
    }

    public ArrayList getConnectedUsers() {
        return connectedUsers;
    }

    public void setConnectedUsers(ArrayList connectedUsers) {
        this.connectedUsers = connectedUsers;
    }

//    public ArrayList getFilesList() {
//        return filesList;
//    }
//
//    public void setFilesList(ArrayList filesList) {
//        this.filesList = filesList;
//    }

    public int getBufferSize() {
        return bufferSize;
    }

    public void setBufferSize(int bufferSize) {
        this.bufferSize = bufferSize;
    }

    public int getMinChunkSize() {
        return minChunkSize;
    }

    public void setMinChunkSize(int minChunkSize) {
        this.minChunkSize = minChunkSize;
    }

    public int getMaxChunkSize() {
        return maxChunkSize;
    }

    public void setMaxChunkSize(int maxChunkSize) {
        this.maxChunkSize = maxChunkSize;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public ArrayList getRequestList() {
        return requestList;
    }

    public FileAction getFileAction(int id){
        return (FileAction) fileMap.get(id);
    }

    public String getDBPath(){
        return db.getDbPath();
    }
}
