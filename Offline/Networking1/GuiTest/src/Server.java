import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.sql.Array;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class Server extends JFrame {

    public static Server serverInstance = null;

    private ServerGUI gui;

    private String ip;
    private int port;
    private int filePort;

    private ArrayList registeredUsers;
    private ArrayList connectedUsers;
    private ArrayList filesList;

    private int bufferSize;
    private int minChunkSize;
    private int maxChunkSize;

    private static DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yy hh:mm a");





    public Server(String ip){
        this.ip = ip;

        bufferSize = 1000;
        registeredUsers = new ArrayList<String>();
        connectedUsers = new ArrayList<String>();
        filesList = new ArrayList<String>();

        gui = new ServerGUI(this);
    }


    //=========================================================================================================
    //
    //          GETTERS AND SETTERS
    //
    //=========================================================================================================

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

    public ArrayList getFilesList() {
        return filesList;
    }

    public void setFilesList(ArrayList filesList) {
        this.filesList = filesList;
    }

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
}
