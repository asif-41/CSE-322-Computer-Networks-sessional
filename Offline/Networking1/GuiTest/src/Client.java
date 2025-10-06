//import javax.imageio.ImageIO;
//import javax.swing.*;
//import javax.swing.border.EmptyBorder;
//import java.awt.*;
//import java.awt.image.BufferedImage;
//import java.io.File;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//import java.util.ArrayList;
//
//public class Client extends JFrame {
//
//    private ClientGUI gui;
//
//    private boolean isConnected;
//    private boolean isLoggedIn;
//    private boolean isShowingUnreadMessages;
//
//    private ArrayList registeredUsers;
//    private ArrayList connectedUsers;
//    private ArrayList unreadMessages;
//    private ArrayList allMessages;
//
//    private ArrayList publicFiles;
//    private ArrayList myPublicFiles;
//    private ArrayList myPrivateFiles;
//    private ArrayList downloadedFiles;
//    private ArrayList queueFiles;
//    private ArrayList requestedFiles;
//
//
//
//
//
//    public Client(){
//
//        isConnected = false;
//        isLoggedIn = false;
//        isShowingUnreadMessages = false;
//
//        registeredUsers = new ArrayList<String>();
//        connectedUsers = new ArrayList<String>();
//        unreadMessages = new ArrayList<Message>();
//        allMessages = new ArrayList<Message>();
//
//        publicFiles = new ArrayList<FileType>();
//        myPublicFiles = new ArrayList<FileType>();
//        myPrivateFiles = new ArrayList<FileType>();
//        downloadedFiles = new ArrayList<FileType>();
//        queueFiles = new ArrayList<FileType>();
//        requestedFiles = new ArrayList<FileType>();
//
//        gui = new ClientGUI(this);
//    }
//
//
//
//
//
//
//
//    //=========================================================================================================
//    //
//    //          GUI RELATED FUNCTIONS
//    //
//    //=========================================================================================================
//
//    private void initiateValues(int k){
//
//        //  k = 0, connected
//        //  k = 1, disconnected
//        //  k = 2, logged in
//        //  k = 3, logged out
//
//        if(k == 1) isConnected = false;
//        else isConnected = true;
//
//        if(k == 2) isLoggedIn = true;
//        else isLoggedIn = false;
//
//        isShowingUnreadMessages = false;
//
//        //  FILL DATA
//
//        if(k == 2){
//            for(int i=0; i<100; i++) registeredUsers.add("hehe " + i);
//            for(int i=0; i<10; i++) connectedUsers.add("hehe " + i);
//            for(int i=0; i<100; i++) unreadMessages.add(new Message("asif", LocalDateTime.now(), "hehe", i%2));
//            for(int i=0; i<100; i++) allMessages.add(new Message("asif", LocalDateTime.now(), "hehe", i%2));
//
//            for(int i=0; i<100; i++) {
//                publicFiles.add(new FileType(0, "hehe", null, null));
//                myPublicFiles.add(new FileType(0, "hehe", null, null));
//                myPrivateFiles.add(new FileType(0, "hehe", null, null));
//                downloadedFiles.add(new FileType(0, "hehe", null, null));
//                queueFiles.add(new FileType(0, "hehe", null, null));
//                requestedFiles.add(new FileType(0, "hehe", null, null));
//            }
//        }
//        else{
//            registeredUsers.clear();
//            connectedUsers.clear();
//            unreadMessages.clear();
//            allMessages.clear();
//
//            publicFiles.clear();
//            myPublicFiles.clear();
//            myPrivateFiles.clear();
//            downloadedFiles.clear();
//            queueFiles.clear();
//            requestedFiles.clear();
//        }
//    }
//
//    public void connectButtonClick(){
//
//        if(!isConnected){
//            // try to connect
//            // now isConnected == true
//
//            isConnected = true;
//
//            if(isConnected) {
//                initiateValues(0);
//                gui.connectRequestGUIAction();
//            }
//            else{
//                // add status that connection failed;
//                initiateValues(1);
//            }
//        }
//        else{
//            // close connection
//            // now isConnected = false
//            // now isLoggedIn = false
//            // clear registered users, connected users, clear unreadMessages, clear all messages
//
//            initiateValues(1);
//            gui.connectRequestGUIAction();
//        }
//    }
//
//    public void loginButtonClick(){
//
//        if(!isLoggedIn){
//            // try to login
//            // now isLoggedIn == true
//            // fill registered users, connected users, unread messages, all messages
//
//            isLoggedIn = true;
//
//            if(isLoggedIn) {
//                initiateValues(2);
//                gui.loginRequestGUIAction();
//            }
//            else{
//                // add status that login failed;
//                initiateValues(3);
//            }
//        }
//        else{
//            // logout
//            // now isLoggedIn = false
//            // clear registered users, connected users, unread messages, all messages
//
//            initiateValues(3);
//            gui.loginRequestGUIAction();
//        }
//    }
//
//    public void showUnreadMessages(){
//        if(isShowingUnreadMessages) {
//            isShowingUnreadMessages = false;
//            for(int i=0; i<unreadMessages.size(); i++) allMessages.add(unreadMessages.get(i));
//            unreadMessages.clear();
//
//            //  send server to update unread messages, all messages
//        }
//        else isShowingUnreadMessages = true;
//
//        gui.unreadClickGUIAction();
//    }
//
//    public void tryToUpload(String path, int type){
//
//        // type = 0 for private
//        // type = 1 for public
//
//        System.out.println("File: " + path);
//        System.out.println("Type: " + type);
//
//        gui.uploadClickGUIAction();
//    }
//
//
//
//
//
//
//
//
//
//    //=========================================================================================================
//    //
//    //          GETTERS AND SETTERS
//    //
//    //=========================================================================================================
//
//    public boolean isConnected() {
//        return isConnected;
//    }
//
//    public void setConnected(boolean connected) {
//        isConnected = connected;
//    }
//
//    public boolean isLoggedIn() {
//        return isLoggedIn;
//    }
//
//    public void setLoggedIn(boolean loggedIn) {
//        isLoggedIn = loggedIn;
//    }
//
//    public boolean isShowingUnreadMessages() {
//        return isShowingUnreadMessages;
//    }
//
//    public void setShowingUnreadMessages(boolean showingUnreadMessages) {
//        isShowingUnreadMessages = showingUnreadMessages;
//    }
//
//    public ArrayList getRegisteredUsers() {
//        return registeredUsers;
//    }
//
//    public ArrayList getConnectedUsers() {
//        return connectedUsers;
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
//    public ArrayList getPublicFiles() {
//        return publicFiles;
//    }
//
//    public ArrayList getMyPublicFiles() {
//        return myPublicFiles;
//    }
//
//    public ArrayList getMyPrivateFiles() {
//        return myPrivateFiles;
//    }
//
//    public ArrayList getDownloadedFiles() {
//        return downloadedFiles;
//    }
//
//    public ArrayList getQueueFiles() {
//        return queueFiles;
//    }
//
//    public ArrayList getRequestedFiles() {
//        return requestedFiles;
//    }
//}
