//import org.json.JSONObject;
//
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//
//public class Message {
//
//    private int sender;
//    private LocalDateTime sentTime;
//    private String fileName;
//    private int type;
//
//    private static DateTimeFormatter dtf = DateTimeFormatter.ofPattern("hh:mm a");
//
//    //  TYPE = 0 means request
//    //  TYPE = 1 means someone uploaded
//
//    public Message(int sender, LocalDateTime sentTime, String fileName, int type) {
//        this.sender = sender;
//        this.sentTime = sentTime;
//        this.fileName = fileName;
//        this.type = type;
//    }
//
//    public static Message jsonToMessage(JSONObject msg){
//
//        int k = msg.getInt("sender");
//        String fn = msg.getString("fileName");
//        int t = msg.getInt("type");
//        LocalDateTime s;
//
//        if(msg.getString("time").equals("")) s = null;
//        else s = LocalDateTime.parse(msg.getString("time"));
//
//        return new Message(k, s, fn, t);
//    }
//
//    public static JSONObject msgToJson(Message msg){
//
//        JSONObject jsonObject = new JSONObject();
//        jsonObject.put("sender", msg.sender);
//        jsonObject.put("fileName", msg.fileName);
//        jsonObject.put("type", msg.type);
//        jsonObject.put("time", msg.sentTime);
//
//        return jsonObject;
//    }
//
//
//
//    @Override
//    public String toString() {
//        if(type == 0) return sender + " requested file: " + fileName.toString() + " at (" + dtf.format(sentTime) + ")";
//        else return "File " + fileName + " has been uploaded by " + sender + " at (" + dtf.format(sentTime) + ")";
//    }
//
//
//    public int getSender() {
//        return sender;
//    }
//
//    public LocalDateTime getSentTime() {
//        return sentTime;
//    }
//
//    public String getFileName() {
//        return fileName;
//    }
//
//    public int getType() {
//        return type;
//    }
//}
