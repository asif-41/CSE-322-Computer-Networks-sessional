import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

public class ServerToClient implements Runnable {

    private Server server;
    private Socket s;
    private DataInputStream dataInputStream;
    private DataOutputStream dataOutputStream;

    private String ip;
    private String roll;

    private ArrayList unreadMessages;
    private ArrayList myPrivateFiles;
    private ArrayList myPublicFiles;

    private static long curBuffer = 0;
    private static ArrayList connections = new ArrayList<ServerToClient>();
    private static HashMap savedUnreadMessages = new HashMap<String, ArrayList<String>>();
    private static HashMap savedUserPublicFiles = new HashMap<String, ArrayList<FileDetails>>();
    private static HashMap savedUserPrivateFiles = new HashMap<String, ArrayList<FileDetails>>();
    private static ArrayList connectedUsers = new ArrayList<String>();
    private static ArrayList registeredUsers = new ArrayList<String>();
    private static ArrayList requests = new ArrayList<Request>();

    private static String options = "r - registered users       c - connected users\n" +
                                    "p - public files           rf - request\n" +
                                    "mf - my files              ps - public files of a specific student\n" +
                                    "sm - show message          u - upload\n" +
                                    "d - download               l - logout\n" +
                                    "e - exit";

    public ServerToClient(Socket s, Server ss) {
        this.s = s;
        server = ss;
        roll = "";
        unreadMessages = new ArrayList<String>();
        myPrivateFiles = new ArrayList<FileDetails>();
        myPublicFiles = new ArrayList<FileDetails>();

        connections.add(this);
        setupStream();
    }



    @Override
    public void run() {
        ip = s.getRemoteSocketAddress().toString();
        System.out.println("Server: " + ip + " got connected successfully!");

        waitTillLogin();
    }



    private  void setupStream(){
        try{
            dataOutputStream = new DataOutputStream(s.getOutputStream());
            dataOutputStream.flush();
            dataInputStream = new DataInputStream(s.getInputStream());
        }catch (Exception e){
            System.out.println("Error in setting up server\n");
            closeConnection();
        }
    }

    private void closeConnection(){
        if(! roll.equals("")) {
            if(myPublicFiles == null || myPublicFiles.size() > 0) savedUserPublicFiles.put(roll, myPublicFiles);
            if(myPrivateFiles == null || myPrivateFiles.size() > 0) savedUserPrivateFiles.put(roll, myPrivateFiles);
            if(unreadMessages == null || unreadMessages.size() > 0) savedUnreadMessages.put(roll, unreadMessages);
            connectedUsers.remove(roll);
            System.out.println(roll + " got disconnected!");
        }
        else System.out.println("Server: A connection with " + ip + " got disconnected!");
        try{
            dataOutputStream.close();
            dataInputStream.close();
            s.close();
        }catch (Exception e){
            System.out.println("Error in closing connection!\n");
            e.printStackTrace();
        }
        connections.remove(this);
    }

    public void sendMessage(String s){
        try{
            dataOutputStream.writeUTF(s);
            dataOutputStream.flush();
        }catch (Exception e){
            System.out.println("Error in sending message!\n");
            closeConnection();
        }
    }

    private String receiveMessage(){
        try{
            return dataInputStream.readUTF();
        }catch (Exception e){
            System.out.println("Error in receiving message!\n");
            closeConnection();
            return "";
        }
    }






    private void waitTillLogin(){

        String s = "";
        s += "Request-Login\n";
        s += "ShowMessage-Enter your student id:\n";
        sendMessage(s);

        String msg = receiveMessage();
        if(msg.equals("")) {
            closeConnection();
            return;
        }

        String request;
        String[] data = msg.split("\n");
        request = data[0].split("-")[1];

        if(request.equals("Login")){
            String id = data[1].split("-")[1];

            for(Object x : connectedUsers){
                String ss = (String) x;
                if(ss.equals(id)){
                    sendMessage("Request-LoginResponse\nSuccess-false\nRoll-" + id + "\nMessage-Id already logged in from different instance!\n");
                    closeConnection();
                    return;
                }
            }
            connectedUsers.add(id);
            roll = id;
            myPublicFiles = (ArrayList) savedUserPublicFiles.get(roll);
            if(myPublicFiles == null) myPublicFiles = new ArrayList<FileDetails>();
            myPrivateFiles = (ArrayList) savedUserPrivateFiles.get(roll);
            if(myPrivateFiles == null) myPrivateFiles = new ArrayList<FileDetails>();
            unreadMessages = (ArrayList) savedUnreadMessages.get(roll);
            if(unreadMessages == null) unreadMessages = new ArrayList<String>();

            savedUserPublicFiles.remove(roll);
            savedUserPrivateFiles.remove(roll);
            savedUnreadMessages.remove(roll);
            System.out.println("Server: " + id + " logged into the server!");
            sendMessage("Request-LoginResponse\nSuccess-true\nRoll-" + id + "\nMessage-Welcome to the server!\n");
            if(myPublicFiles.size() > 0) sendMessage("Request-Show\nMessage-You have " + myPublicFiles.size() + " public files!");
            if(myPrivateFiles.size() > 0) sendMessage("Request-Show\nMessage-You have " + myPrivateFiles.size() + " private files!");
            if(unreadMessages.size() > 0) sendMessage("Request-Show\nMessage-You have " + unreadMessages.size() + " unread messages!");
            sendMessage("Request-Options\n" + options);

            boolean ase = false;
            for(Object x : registeredUsers){
                String ss = (String) x;
                if(ss.equals(id)){
                    ase = true;
                    break;
                }
            }
            if(! ase){
                registeredUsers.add(id);
                File f = new File(id + "/");
                f.mkdir();

                f = new File(id + "/Public/");
                f.mkdir();
                f = new File(id + "/Private/");
                f.mkdir();
            }
            receiver();
        }

    }

    private void receiver(){
        while(!roll.equals("")){

            String s = "";

            try{
                s = dataInputStream.readUTF();
            }catch (Exception e){
                System.out.println("Error in receiving message!\n");
                closeConnection();
            }

            String request;
            String[] data = s.split("\n");
            if(data[0].split("-").length < 2) closeConnection();

            request = data[0].split("-")[1];

            if(request.equals("Logout")){
                System.out.println("Server: " + roll + " has logged out!");
                if(myPublicFiles.size() > 0) savedUserPublicFiles.put(roll, myPublicFiles);
                if(myPrivateFiles.size() > 0) savedUserPrivateFiles.put(roll, myPrivateFiles);
                if(unreadMessages.size() > 0) savedUnreadMessages.put(roll, unreadMessages);

                connectedUsers.remove(roll);
                roll = "";
                new Thread(() -> waitTillLogin()).start();
                break;
            }
            else if(request.equals("RegisteredUsers")){
                String ss = "Request-RegisteredUsers\n";
                for(int i=0; i<registeredUsers.size(); i++){
                    ss += (String) registeredUsers.get(i);
                    if(i < registeredUsers.size()-1) ss +=  ",";
                }
                sendMessage(ss);
                sendMessage("Request-Options\n" + options);
            }
            else if(request.equals("ActiveUsers")){
                String ss = "Request-ActiveUsers\n";
                for(int i=0; i<connectedUsers.size(); i++) {
                    ss += (String) connectedUsers.get(i);
                    if(i < connectedUsers.size()-1) ss +=  ",";
                }
                sendMessage(ss);
                sendMessage("Request-Options\n" + options);
            }
            else if(request.equals("FileRequest")){
                sendMessage("Request-FileRequest\ntype-Ask");
                String ss = receiveMessage();
                sendMessage("Request-FileRequest\ntype-Desc");
                String sss = receiveMessage();

                int id = requests.size();
                Request r = new Request(id, ss, sss, roll);
                requests.add(r);
                notifyAboutRequest(r);

                sendMessage("Request-FileRequest\ntype-Acknowledged");
                sendMessage("Request-Options\n" + options);
            }
            else if(request.equals("ShowMessage")){
                String ss = "Request-ShowMessage\n";
                for(int i=0; i<unreadMessages.size(); i++) ss += (String) unreadMessages.get(i);
                sendMessage(ss);
                sendMessage("Request-Options\n" + options);
                unreadMessages.clear();
            }
            else if(request.equals("Upload")){

                String ss = "";
                sendMessage("Request-Upload\ntype-Location\nMessage-Enter file absolute path\n");
                ss = receiveMessage();

                String[] d = ss.split("\n");
                String loc = d[2].split("-")[1];
                String name = d[0].split("-")[1];
                long size = Long.parseLong(d[1].split("-")[1]);

                if(curBuffer + size > server.getMaxBuffer()){
                    sendMessage("Request-Upload\ntype-Confirm\nSuccess-false\nMessage-Buffer full, try again later!\n");
                    sendMessage("Request-Options\n" + options);
                    continue;
                }

                curBuffer += size;
                sendMessage("Request-Upload\ntype-Access\nMessage-Enter file access type\n\t1. Public\t\t2. Private\n");
                int accessType = Integer.parseInt(receiveMessage());
                int requestId = -1;

                if(accessType == 1) {
                    sendMessage("Request-Upload\ntype-RequestId\nMessage-Enter id of the request\nEnter -1 if otherwise!\n");
                    requestId = Integer.parseInt(receiveMessage());

                    boolean paisi = false;
                    for(Object o : requests){
                        Request r = (Request) o;
                        if(r.getRequestId() == requestId){
                            paisi = true;
                            break;
                        }
                    }
                    if(!paisi && requestId != -1) {
                        sendMessage("Request-Upload\ntype-Abort\nMessage-Invalid request id. File upload request aborted\n");
                        sendMessage("Request-Options\n" + options);
                        continue;
                    }
                }
                FileDetails f = new FileDetails(roll, name, size, accessType, requestId);
                fileReceiver(f, loc);
            }
            else if(request.equals("MyFiles")){
                String ret = "Request-MyFiles\nPublic-" + myPublicFiles.size() + "\nPrivate-" + myPrivateFiles.size() + "\n";
                for(Object o : myPublicFiles){
                    FileDetails f = (FileDetails) o;
                    ret += "FileName: " + f.getFileName() + " FileId: " + f.getFileId() + " FileSize(Bytes): " + f.getFileSize();
                    if(f.getReqId() != -1) ret += " RequestId: " + f.getReqId();

                    ret += "\n";
                }
                for(Object o : myPrivateFiles){
                    FileDetails f = (FileDetails) o;
                    ret += "FileName: " + f.getFileName() + " FileId: " + f.getFileId() + " FileSize(Bytes): " + f.getFileSize();
                    if(f.getReqId() != -1) ret += " RequestId: " + f.getReqId();

                    ret += "\n";
                }
                sendMessage(ret);
                sendMessage("Request-Options\n" + options);
            }
            else if(request.equals("PublicFiles")){
                String ret = "Request-PublicFiles\n";

                int k = 0;
                String ss = "";
                for(Object o : connections){
                    ServerToClient sc = (ServerToClient) o;
                    if(sc.roll.equals("")) continue;

                    for(Object oo : sc.myPublicFiles){
                        FileDetails f = (FileDetails) oo;
                        ss += "Owner: " + f.getOwner() + " FileName: " + f.getFileName() + " FileId: " + f.getFileId() + " FileSize(Bytes): " + f.getFileSize();
                        if(f.getReqId() != -1) ss += " RequestId: " + f.getReqId();

                        ss += "\n";
                        k++;
                    }
                }
                for (Object roll: savedUserPublicFiles.keySet()) {
                    ArrayList temp = (ArrayList<FileDetails>) savedUserPublicFiles.get((String) roll);

                    for(Object oo : temp){
                        FileDetails f = (FileDetails) oo;
                        ss += "Owner: " + f.getOwner() + " FileName: " + f.getFileName() + " FileId: " + f.getFileId() + " FileSize(Bytes): " + f.getFileSize();
                        if(f.getReqId() != -1) ss += " RequestId: " + f.getReqId();

                        ss += "\n";
                        k++;
                    }
                }
                sendMessage(ret + "Public-" + k + "\n" + ss);
                sendMessage("Request-Options\n" + options);
            }
            else if(request.equals("SpecificUserFiles")){
                sendMessage("Request-SpecificUserFiles\ntype-Ask\nMessage-Enter student id\n");
                String id = receiveMessage();

                int index = registeredUsers.indexOf(id);
                if(index == -1) {
                    sendMessage("Request-SpecificUserFiles\ntype-Data\nSuccess-false\nid-"+id);
                    sendMessage("Request-Options\n" + options);
                    continue;
                }

                boolean paisi = false;
                int k = 0;
                String ss = "";
                for(Object o : connections){
                    ServerToClient sc = (ServerToClient) o;
                    if(! sc.roll.equals(id)) continue;

                    for(Object oo : sc.myPublicFiles){
                        FileDetails f = (FileDetails) oo;
                        ss += "FileName: " + f.getFileName() + " FileId: " + f.getFileId() + " FileSize(Bytes): " + f.getFileSize();
                        if(f.getReqId() != -1) ss += " RequestId: " + f.getReqId();

                        ss += "\n";
                        k++;
                    }
                    paisi = true;
                    break;
                }

                if(! paisi){
                    for (Object roll: savedUserPublicFiles.keySet()) {

                        if( ! ((String) roll).equals(id) ) continue;
                        ArrayList temp = (ArrayList<FileDetails>) savedUserPublicFiles.get((String) roll);

                        for (Object oo : temp) {
                            FileDetails f = (FileDetails) oo;
                            ss += "FileName: " + f.getFileName() + " FileId: " + f.getFileId() + " FileSize(Bytes): " + f.getFileSize();
                            if (f.getReqId() != -1) ss += " RequestId: " + f.getReqId();

                            ss += "\n";
                            k++;
                        }
                        break;
                    }
                }

                sendMessage("Request-SpecificUserFiles\ntype-Data\nSuccess-true\nid-"+id + "\nPublic-" + k + "\n" + ss);
                sendMessage("Request-Options\n" + options);
            }
            else if(request.equals("Download")){

                String ss = "";
                sendMessage("Request-Download\ntype-Ask\nMessage-Enter file id\n");
                ss = receiveMessage();

                int fileId = Integer.parseInt(ss);
                FileDetails f = getFileDetails(fileId);

                if(f == null) {
                    sendMessage("Request-Download\ntype-Confirm\nSucces-false\nMessage-Invalid file id!\n");
                    sendMessage("Request-Options\n" + options);
                    continue;
                }
                else if(f.getFileSize() + curBuffer > server.getMaxBuffer()){
                    sendMessage("Request-Download\ntype-Confirm\nSucces-false\nMessage-Server Buffer is full, try again later!!\n");
                    sendMessage("Request-Options\n" + options);
                    continue;
                }
                sendMessage("Request-Download\ntype-Confirm\nSucces-true\nMessage-Downloading file...\n");
                fileSender(f);
            }

        }
    }






    private void fileSender(FileDetails f){

        Random r = new Random();
        String s;
        File ff = new File(f.getPath());
        String name = f.getFileName();
        long size = f.getFileSize();
        long chunkSize = r.nextInt((int) (server.getMaxChunk()-server.getMinChunk()+1)) + server.getMinChunk();
        long chunkCount = size / chunkSize;
        if(size % chunkSize != 0) chunkCount ++;

        long done = 0;
        long sendLength = 0;
        byte[] bytes;
        int cnt = 0;

        sendMessage("Name-" + name + "\nSize-" + size + "\nChunkSize-" + chunkSize + "\nChunkCount-" + chunkCount);
        s = receiveMessage();

        if(s.equals("Start")){
            try{
                curBuffer += ff.length();
                FileInputStream fileInputStream = new FileInputStream(ff);
                BufferedInputStream bufferedInputStream = new BufferedInputStream(fileInputStream);

                while(true){
                    if(done == size || cnt > chunkCount) break;

                    if(size-done > chunkSize) sendLength = chunkSize;
                    else sendLength = size-done;
                    bytes = new byte[(int)sendLength];

                    bufferedInputStream.read(bytes, 0, (int) sendLength);
                    dataOutputStream.write(bytes);
                    dataOutputStream.flush();

                    done += sendLength;
                    System.out.println("Server: sent data to roll: " + roll + " data size: " + sendLength + " chunk count: " + ++cnt);
                }

            }catch (Exception e){
                e.printStackTrace();
            }
            curBuffer -= ff.length();
            System.out.println("Server: completed sending file " + name + " to roll " + roll);
            sendMessage("Request-Options\n" + options);
        }
        else sendMessage("Request-Options\n" + options);
    }

    private void fileReceiver(FileDetails f, String clientPath){
        Random r = new Random();
        long chunkSize = r.nextInt( (int) (server.getMaxChunk()-server.getMinChunk()+1))+server.getMinChunk();
        long chunkCount = f.getFileSize() / chunkSize;
        if(f.getFileSize() % chunkSize != 0) chunkCount++;

        sendMessage("Request-Upload\ntype-Confirm\nSuccess-true\nMessage-Uploading file...\nfileId-"+f.getFileId()+"\nloc-"+clientPath+"\nchunkSize-"+chunkSize);

        File ff = new File(f.getPath());
        if(ff.exists()){
            try{
                ff.delete();
                ff.createNewFile();
            }catch (Exception e){
            }
        }

        long done = 0;
        long size = f.getFileSize();
        long receivedSize = 0;
        byte[] bytes;
        boolean completed = false;

        try{
            FileOutputStream fileOutputStream = new FileOutputStream(ff);
            BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(fileOutputStream);

            for(int i=0; i<chunkCount; i++){

                bytes = new byte[(int) chunkSize];
                receivedSize = dataInputStream.read(bytes);
                done += receivedSize;

                bufferedOutputStream.write(bytes, 0, (int) receivedSize);
                System.out.println("Server: received data from roll: " + roll + " data size: " + receivedSize + " chunk count: " + chunkCount);

                if(done < size) sendMessage("Request-NextChunk");
                else {
                    completed = true;
                    sendMessage("Request-Completed");
                    String s = receiveMessage();
                    break;
                }
                String s = receiveMessage();
                if(s.equals("Timeout")) {
                    System.out.println("Server caused a timeout!");
                    sendMessage("Request-Options\n" + options);
                    bufferedOutputStream.flush();
                    bufferedOutputStream.close();
                    fileOutputStream.close();
                    curBuffer -= f.getFileSize();
                    f.discardFile();
                    break;
                }

            }
            bufferedOutputStream.flush();
            bufferedOutputStream.close();
            fileOutputStream.close();
            curBuffer -= f.getFileSize();

            if(completed){
                System.out.println("Server: received file from " + roll + " with id " + f.getFileId());
                sendMessage("Request-Options\n" + options);

                if(f.getAccessType() == 1) {
                    myPublicFiles.add(f);
                    if(f.getReqId() != -1) notifyAboutRequestAccepts(f);
                }
                else myPrivateFiles.add(f);
            }else{
                f.discardFile();
                System.out.println("Server: received corrupted file from " + roll + "! File removed!");
                sendMessage("Request-Options\n" + options);
            }
        }catch (Exception e){
        }

    }

    private void notifyAboutRequestAccepts(FileDetails f){

        for(Object o : requests){
            Request r = (Request) o;
            if(r.getRequestId() != f.getReqId()) continue;

            r.setFileId(f.getFileId());
            r.setAccepter(f.getOwner());

            String requester = r.getRequester();

            boolean paisi = false;
            for(Object oo : connections){
                ServerToClient s = (ServerToClient) oo;
                if(s == this || s.roll.equals("") || (! s.roll.equals(requester)) ) continue;

                s.unreadMessages.add(r.getAccepter() + " accepted for your file request. File name: " + r.getFileName()
                                    + " fileId: " + r.getFileId() + "\n" + "Time: " + LocalDateTime.now());
                paisi = true;
                break;
            }
            if(! paisi){
                ArrayList temp;
                temp = (ArrayList) savedUnreadMessages.get(requester);
                if(temp == null) {
                    temp = new ArrayList<String>();
                    savedUnreadMessages.put(requester, temp);
                }
                temp.add(r.getAccepter() + " accepted for your file request. File name: " + r.getFileName()
                        + " fileId: " + r.getFileId() + "\nTime: " + LocalDateTime.now());
            }
        }
    }

    private void notifyAboutRequest(Request r){

        for(Object o : connections){
            ServerToClient s = (ServerToClient) o;
            if(s == this || s.roll.equals("")) continue;

            s.unreadMessages.add(r.getRequester() + " requested for file: " + r.getFileName() + " requestId: " + r.getRequestId()
                    +   "\nDescription: " + r.getFileDesc() + "\n");
        }
    }

    private FileDetails getFileDetails(int fileId){

        for(Object oo : myPublicFiles){
            FileDetails f = (FileDetails) oo;
            if(f.getFileId() == fileId) {
                return f;
            }
        }

        for(Object oo : myPrivateFiles){
            FileDetails f = (FileDetails) oo;
            if(f.getFileId() == fileId) {
                return f;
            }
        }

        for(Object o : connections){
            ServerToClient sc = (ServerToClient) o;
            if(sc.roll.equals("") || sc == this) continue;

            for(Object oo : sc.myPublicFiles){
                FileDetails f = (FileDetails) oo;
                if(f.getFileId() == fileId){
                    return f;
                }
            }
        }

        for (Object roll: savedUserPublicFiles.keySet()) {
            ArrayList temp = (ArrayList<FileDetails>) savedUserPublicFiles.get((String) roll);

            for(Object oo : temp){
                FileDetails f = (FileDetails) oo;
                if(f.getFileId() == fileId){
                    return f;
                }
            }
        }

        return null;
    }

    public ArrayList getUnreadMessages() {
        return unreadMessages;
    }
}
