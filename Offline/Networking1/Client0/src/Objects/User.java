package Objects;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class User {

    private int roll;
    private LocalDateTime lastLogin;
    private LocalDateTime currentLogin;

    private ArrayList myRequests;
    private ArrayList unreadMessages;
    private ArrayList allMessages;

//    private ArrayList files;
//    private ArrayList queuedFiles;

    public User(int roll){
        this.roll = roll;
        lastLogin = null;
        currentLogin = LocalDateTime.now();

        myRequests = new ArrayList<FileRequestUserEnd>();
        unreadMessages = new ArrayList<Message>();
        allMessages = new ArrayList<Message>();

//        queuedFiles = new ArrayList<FileType>();
//        files = new ArrayList<FileType>();

    }

    public User(User u){
        this.roll = u.roll;
        this.lastLogin = u.currentLogin;
        this.currentLogin = LocalDateTime.now();

        myRequests = u.myRequests;
        this.allMessages = u.allMessages;
        this.unreadMessages = u.unreadMessages;

//        this.files = u.files;
//        this.queuedFiles = u.queuedFiles;
    }

//    public void removeFile(FileType F){
//        files.remove(F);
//    }

    public static JSONObject userToJson(User u){
        JSONObject ret = new JSONObject();

        ret.put("roll", u.roll);
        if(u.lastLogin != null) ret.put("lastLoginTime", u.lastLogin);
        else ret.put("lastLoginTime", "");
        if(u.currentLogin != null) ret.put("currentLoginTime", u.currentLogin);
        else ret.put("currentLoginTime", "");

        JSONArray jj;

        jj = new JSONArray();
        for(int i=0; i<u.myRequests.size(); i++)
            jj.put(FileRequestUserEnd.fileRequestUserToJson((FileRequestUserEnd) u.myRequests.get(i)));
        ret.put("myRequests", jj);

        jj = new JSONArray();
        for(int i=0; i<u.unreadMessages.size(); i++)
            jj.put(Message.msgToJson((Message) u.unreadMessages.get(i)));
        ret.put("unreadMessages", jj);

        jj = new JSONArray();
        for(int i=0; i<u.allMessages.size(); i++)
            jj.put(Message.msgToJson((Message) u.allMessages.get(i)));
        ret.put("allMessages", jj);

//        JSONArray jj;
//
//        jj= new JSONArray();
//        for(Object o : u.files){
//            FileType f = (FileType) o;
//            jj.put(FileType.fileTypeToJson(f));
//        }
//        ret.put("files", jj);
//
//        jj = new JSONArray();
//        for(Object o : u.unreadMessages){
//            Message f = (Message) o;
//            jj.put(Message.msgToJson(f));
//        }
//        ret.put("unreadMessages", jj);
//
//        jj = new JSONArray();
//        for(Object o : u.allMessages){
//            Message f = (Message) o;
//            jj.put(Message.msgToJson(f));
//        }
//        ret.put("allMessages", jj);
//
//        jj= new JSONArray();
//        for(Object o : u.queuedFiles){
//            FileType f = (FileType) o;
//            jj.put(FileType.fileTypeToJson(f));
//        }
//        ret.put("queuedFiles", jj);
        return ret;
    }

    public static User jsonToUser(JSONObject j){

        int roll = j.getInt("roll");
        User ret = new User(roll);

        if(j.getString("currentLoginTime").equals("")) ret.currentLogin = null;
        else ret.currentLogin = LocalDateTime.parse(j.getString("currentLoginTime"));

        if(j.getString("lastLoginTime").equals("")) ret.lastLogin = null;
        else ret.lastLogin = LocalDateTime.parse(j.getString("lastLoginTime"));

        JSONArray jj;

        jj = j.getJSONArray("myRequests");
        for(int i=0; i<jj.length(); i++) ret.myRequests.add(FileRequestUserEnd.jsonToFileRequestEnd(jj.getJSONObject(i)));

        jj = j.getJSONArray("unreadMessages");
        for(int i=0; i<jj.length(); i++) ret.unreadMessages.add(Message.jsonToMessage(jj.getJSONObject(i)));

        jj = j.getJSONArray("allMessages");
        for(int i=0; i<jj.length(); i++) ret.allMessages.add(Message.jsonToMessage(jj.getJSONObject(i)));

//        JSONArray jj;
//
//        jj = j.getJSONArray("files");
//        for(int i=0; i<jj.length(); i++) ret.files.add(FileType.jsonToFileType(jj.getJSONObject(i)));
//
//        jj = j.getJSONArray("queuedFiles");
//        for(int i=0; i<jj.length(); i++) ret.queuedFiles.add(FileType.jsonToFileType(jj.getJSONObject(i)));
//
//        jj= j.getJSONArray("unreadMessages");
//        for(int i=0; i<jj.length(); i++) ret.unreadMessages.add(Message.jsonToMessage(jj.getJSONObject(i)));
//
//        jj= j.getJSONArray("allMessages");
//        for(int i=0; i<jj.length(); i++) ret.allMessages.add(Message.jsonToMessage(jj.getJSONObject(i)));

        return ret;
    }

    public void addFileRequest(FileRequestUserEnd f){ myRequests.add(f); }

    public void addUnreadMessage(Message f){
        unreadMessages.add(f);
        allMessages.add(f);
    }

    public void addMessage(Message f){
        allMessages.add(f);
    }

    public void clearUnreadMessage(){ unreadMessages.clear(); }

//    public void addFile(FileType F){
//        files.add(F);
//    }

    public int getRoll() {
        return roll;
    }

    public void setRoll(int roll) {
        this.roll = roll;
    }

    public LocalDateTime getLastLogin() {
        return lastLogin;
    }

    public void setLastLogin(LocalDateTime lastLogin) {
        this.lastLogin = lastLogin;
    }

    public LocalDateTime getCurrentLogin() {
        return currentLogin;
    }

    public void setCurrentLogin(LocalDateTime currentLogin) {
        this.currentLogin = currentLogin;
    }

    public ArrayList getMyRequests() {
        return myRequests;
    }

    public void setMyRequests(ArrayList myRequests) {
        this.myRequests = myRequests;
    }

    public ArrayList getUnreadMessages() {
        return unreadMessages;
    }

    public void setUnreadMessages(ArrayList unreadMessages) {
        this.unreadMessages = unreadMessages;
    }

    public ArrayList getAllMessages() {
        return allMessages;
    }

    public void setAllMessages(ArrayList allMessages) {
        this.allMessages = allMessages;
    }

    //    public ArrayList getFiles() {
//        return files;
//    }
//
//    public void setFiles(ArrayList files) {
//        this.files = files;
//    }
//
//    public ArrayList getUnreadMessages() {
//        return unreadMessages;
//    }
//
//    public ArrayList getAllMessages() {
//        return allMessages;
//    }
//
//    public ArrayList getQueuedFiles() {
//        return queuedFiles;
//    }
}
