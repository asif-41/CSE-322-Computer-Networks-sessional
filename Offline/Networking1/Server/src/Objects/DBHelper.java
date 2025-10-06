package Objects;

import Server.Server;
import org.json.JSONArray;

import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Scanner;

public class DBHelper {

    private String dbPath;

    public DBHelper(String dbPath) {
        this.dbPath = dbPath;
    }




    public void initiate(){
        try{
            File file = new File(dbPath + "User_data");
            Scanner sc = new Scanner(file);

            String temp = "";
            while(sc.hasNextLine()) temp += sc.nextLine() + "\n";

            JSONArray jsonArray = new JSONArray('[' + temp + ']');
            for(int i=0; i<jsonArray.length(); i++)
                Server.serverInstance.getRegisteredUsers().add(User.jsonToUser(jsonArray.getJSONObject(i)));

            file = new File(dbPath + "Request_data");
            sc = new Scanner(file);

            temp = "";
            while(sc.hasNextLine()) temp += sc.nextLine() + "\n";

            jsonArray = new JSONArray('[' + temp + ']');
            for(int i=0; i<jsonArray.length(); i++)
                Server.serverInstance.getRequestList().add(FileRequests.jsonToFileRequests(jsonArray.getJSONObject(i)));

        }catch (Exception e){
            System.out.println("Error in initiating database! " + e);
        }
    }

    public void add(User user){
        File f = new File(dbPath + "User_data");

        try{
            FileWriter fw = new FileWriter(f, true);
            if(Server.serverInstance.getRegisteredUsers().size() > 1) fw.append(',');
            fw.append(User.userToJson(user).toString());
            fw.close();
        }catch (Exception e){
            System.out.println("Error in adding user to database! " + e);
        }
    }

    public void save(){
        ArrayList temp = Server.serverInstance.getRegisteredUsers();
        File f = new File(dbPath + "User_data");

        try{
            FileWriter fw = new FileWriter(f);

            String s = "";
            for(int i=0; i<temp.size(); i++){
                User u = (User) temp.get(i);
                s += User.userToJson(u);

                if(i != temp.size()-1) s += ",";
            }
            fw.write(s);
            fw.close();
        }catch (Exception e){
            System.out.println("Error in saving database! " + e);
        }

        temp = Server.serverInstance.getRequestList();
        f = new File(dbPath + "Request_data");

        try{
            FileWriter fw = new FileWriter(f);

            String s = "";
            for(int i=0; i<temp.size(); i++){
                FileRequests u = (FileRequests) temp.get(i);
                s += FileRequests.fileRequestToJson(u);

                if(i != temp.size()-1) s += ",";
            }
            fw.write(s);
            fw.close();
        }catch (Exception e){
            System.out.println("Error in saving database! " + e);
        }
    }








    public void setDbPath(String dbPath) {
        this.dbPath = dbPath;
    }

    public String getDbPath() {
        return dbPath;
    }
}
