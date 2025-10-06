package Objects;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class FileRequestUserEnd {

    private String fileName;
    private String requester;
    private LocalDateTime requestTime;

    private ArrayList acceptors;
    private ArrayList acceptTimes;

    public FileRequestUserEnd(String fileName, String requester) {
        this.fileName = fileName;

        this.requester = requester;
        acceptors = new ArrayList<String>();

        requestTime = LocalDateTime.now();
        acceptTimes = new ArrayList<LocalDateTime>();
    }

    public static JSONObject fileRequestUserToJson(FileRequestUserEnd f){
        JSONObject j = new JSONObject();
        JSONObject jjj = new JSONObject();
        JSONArray jj = new JSONArray();

        j.put("fileName", f.fileName);
        j.put("requester", f.requester);
        j.put("requestTime", f.requestTime);

        for(int i=0; i<f.acceptors.size(); i++){
            String acceptor = (String) f.acceptors.get(i);
            LocalDateTime accepttime = (LocalDateTime) f.acceptTimes.get(i);

            jjj.put("time", accepttime);
            jjj.put("acceptor", acceptor);

            jj.put(jjj);
        }
        j.put("acceptors", jj);
        return j;
    }

    public static FileRequestUserEnd jsonToFileRequestEnd(JSONObject j){

        FileRequestUserEnd f = new FileRequestUserEnd(j.getString("fileName"), j.getString("requester"));
        f.setRequestTime(LocalDateTime.parse(j.getString("requestTime")));

        JSONArray jj = j.getJSONArray("acceptors");
        for(int i=0; i<jj.length(); i++){
            JSONObject jjj = jj.getJSONObject(i);

            f.addAcceptor(jjj.getString("acceptor"), LocalDateTime.parse("time"));
        }
        return f;
    }


    public void addAcceptor(String name, LocalDateTime time){
        acceptors.add(name);
        acceptTimes.add(time);
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getRequester() {
        return requester;
    }

    public void setRequester(String requester) {
        this.requester = requester;
    }

    public LocalDateTime getRequestTime() {
        return requestTime;
    }

    public void setRequestTime(LocalDateTime requestTime) {
        this.requestTime = requestTime;
    }

    public ArrayList getAcceptors() {
        return acceptors;
    }

    public void setAcceptors(ArrayList acceptors) {
        this.acceptors = acceptors;
    }

    public ArrayList getAcceptTimes() {
        return acceptTimes;
    }

    public void setAcceptTimes(ArrayList acceptTimes) {
        this.acceptTimes = acceptTimes;
    }


}
