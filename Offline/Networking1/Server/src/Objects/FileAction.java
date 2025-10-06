package Objects;

import Server.ServerToClient;

import java.time.LocalDateTime;

public class FileAction {

    private int id;
    private String name;
    private int type;
    private long size;
    private int owner;
    private int action;
    LocalDateTime time;

    private ServerToClient serverToClient;

    //  action = 0 upload, 1 download, -1 none
    //  type = 0 public, 1 private


    public FileAction(String name, int type, long size, int roll, int action, ServerToClient serverToClient) {
        this.name = name;
        this.type = type;
        this.size = size;
        this.owner = roll;
        this.action = action;
        this.serverToClient = serverToClient;
        id = -1;
        time = LocalDateTime.now();
    }

    public LocalDateTime getTime() {
        return time;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }

    public ServerToClient getServerToClient() {
        return serverToClient;
    }

    public void setServerToClient(ServerToClient serverToClient) {
        this.serverToClient = serverToClient;
    }

    public int getAction() {
        return action;
    }

    public void setAction(int action) {
        this.action = action;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public int getOwner() {
        return owner;
    }

    public void setOwner(int owner) {
        this.owner = owner;
    }

    public String getTypeString(){
        if(type == 0) return "public";
        else return "private";
    }
}
