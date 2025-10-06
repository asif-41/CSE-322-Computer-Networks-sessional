package Objects;

import org.json.JSONObject;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Message {

    private int requester;
    private int accepter;
    private LocalDateTime sentTime;
    private String fileName;
    private int type;

    private static DateTimeFormatter dtf = DateTimeFormatter.ofPattern("hh:mm a");

    //  TYPE = 0 means request
    //  TYPE = 1 means someone accepted


    public Message(int roll, LocalDateTime sentTime, String fileName, int type) {
        this.sentTime = sentTime;
        this.fileName = fileName;
        this.type = type;

        if(type == 0) {
            requester = roll;
            accepter = -1;
        }
        else {
            requester = -1;
            accepter = roll;
        }
    }



    public static Message jsonToMessage(JSONObject msg){

        int k1 = msg.getInt("requester");
        int k2 = msg.getInt("accepter");

        int t = msg.getInt("type");
        String fn = msg.getString("fileName");
        LocalDateTime s = LocalDateTime.parse(msg.getString("time"));

        int k;
        if(t == 0) k = k1;
        else k = k2;

        return new Message(k, s, fn, t);
    }

    public static JSONObject msgToJson(Message msg){

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("requester", msg.requester);
        jsonObject.put("accepter", msg.accepter);
        jsonObject.put("fileName", msg.fileName);
        jsonObject.put("type", msg.type);
        jsonObject.put("time", msg.sentTime);

        return jsonObject;
    }



    @Override
    public String toString() {
        if(type == 0) return requester + " requested file: " + fileName.toString() + " at (" + dtf.format(sentTime) + ")";
        else return "File " + fileName + " has been uploaded by " + accepter + " at (" + dtf.format(sentTime) + ")";
    }

    public int getRequester() {
        return requester;
    }

    public void setRequester(int requester) {
        this.requester = requester;
    }

    public int getAccepter() {
        return accepter;
    }

    public void setAccepter(int accepter) {
        this.accepter = accepter;
    }

    public LocalDateTime getSentTime() {
        return sentTime;
    }

    public void setSentTime(LocalDateTime sentTime) {
        this.sentTime = sentTime;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }
}
