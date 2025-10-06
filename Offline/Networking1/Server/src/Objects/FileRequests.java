package Objects;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class FileRequests {

    private String fileName;
    private ArrayList requesters;
    private ArrayList requestTimes;

    private ArrayList acceptors;
    private ArrayList acceptTimes;

    public FileRequests(String fileName) {
        this.fileName = fileName;

        requesters = new ArrayList<String>();
        acceptors = new ArrayList<String>();

        requestTimes = new ArrayList<LocalDateTime>();
        acceptTimes = new ArrayList<LocalDateTime>();
    }

    public static FileRequests jsonToFileRequests(JSONObject j){

        FileRequests ret = new FileRequests(j.getString("fileName"));

        JSONObject jjj;
        JSONArray jj;

        jj = j.getJSONArray("requests");
        for(int i=0; i<jj.length(); i++){
            jjj = jj.getJSONObject(i);
            ret.addRequester(jjj.getString("requester"), LocalDateTime.parse(jjj.getString("requestTime")));
        }

        jj = j.getJSONArray("accepts");
        for(int i=0; i<jj.length(); i++){
            jjj = jj.getJSONObject(i);
            ret.addAcceptor(jjj.getString("acceptor"), LocalDateTime.parse(jjj.getString("acceptTime")));
        }
        return ret;
    }

    public static JSONObject fileRequestToJson(FileRequests f){

        JSONObject j = new JSONObject();
        JSONObject jj;
        JSONArray jjj;

        j.put("fileName", f.fileName);

        jjj = new JSONArray();
        for(int i=0; i<f.requesters.size(); i++){
            jj = new JSONObject();
            jj.put("requester", f.requesters.get(i));
            jj.put("requestTime", f.requestTimes.get(i).toString());

            jjj.put(jj);
        }
        j.put("requests", jjj);

        jjj = new JSONArray();
        for(int i=0; i<f.acceptors.size(); i++){
            jj = new JSONObject();
            jj.put("acceptor", f.acceptors.get(i));
            jj.put("acceptTime", f.acceptTimes.get(i).toString());

            jjj.put(jj);
        }
        j.put("accepts", jjj);

        return j;
    }


    public void addAcceptor(String roll, LocalDateTime time){
        acceptors.add(roll);
        acceptTimes.add(time);
    }

    public void addRequester(String roll, LocalDateTime time){
        requesters.add(roll);
        requestTimes.add(time);
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public ArrayList getRequesters() {
        return requesters;
    }

    public void setRequesters(ArrayList requesters) {
        this.requesters = requesters;
    }

    public ArrayList getRequestTimes() {
        return requestTimes;
    }

    public void setRequestTimes(ArrayList requestTimes) {
        this.requestTimes = requestTimes;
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
