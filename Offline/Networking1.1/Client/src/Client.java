import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class Client implements Runnable {

    private int port;
    private String ip;

    private Socket s;
    private DataInputStream dataInputStream;
    private DataOutputStream dataOutputStream;

    private String roll;
    private boolean endConnection;

    Scanner sc = new Scanner(System.in);

    public Client(String ip, int port) {
        this.port = port;
        this.ip = ip;

        roll = "";
    }

    @Override
    public void run() {
        setupStream();
        System.out.println("-> Connected to server!");

        endConnection = false;
        receiveMessage();
    }



    private void setupStream(){
        try{
            s = new Socket(ip, port);
            dataOutputStream = new DataOutputStream(s.getOutputStream());
            dataOutputStream.flush();
            dataInputStream = new DataInputStream(s.getInputStream());
        }catch (Exception e){
            System.out.println("Error in setting up server\n");
            closeConnection();
        }
    }

    private void closeConnection(){
        roll = "";
        System.out.println("-> You got disconnected");
        try{
            dataOutputStream.close();
            dataInputStream.close();
            s.close();
        }catch (Exception e){
            System.out.println("Error in closing connection!\n");
            e.printStackTrace();
        }

    }


    private void sendMessage(String s){
        try{
            dataOutputStream.writeUTF(s);
            dataOutputStream.flush();
        }catch (Exception e){
            System.out.println("Error in sending message!\n");
            closeConnection();
        }
    }

    private void receiveMessage(){

        while(! endConnection){

            String s = "";

            try{
                s = dataInputStream.readUTF();
            }catch (Exception e){
                System.out.println("Error in receiving message!\n");
                endConnection = true;
                closeConnection();
            }

            String request;
            String[] data = s.split("\n");
            if(data[0].split("-").length < 2) closeConnection();

            request = data[0].split("-")[1];

            if(request.equals("Login")){
                String message = data[1].split("-")[1];
                System.out.println("Server: " + message);

                System.out.print("-> ");
                String r = "";
                while(sc.hasNextLine()){
                    try{
                        r = sc.nextLine();
                        int k = Integer.parseInt(r);
                        break;
                    }catch (Exception e){
                        System.out.println("-> Enter a valid roll!");
                        System.out.print("-> ");
                    }
                }
                sendMessage("Request-Login\nId-" + r + "\n");
            }
            else if(request.equals("LoginResponse")){
                boolean success = Boolean.parseBoolean(data[1].split("-")[1]);
                String msg = data[3].split("-")[1];
                if(! success) {
                    System.out.println("Server: " + msg);
                }
                else{
                    roll = data[2].split("-")[1];
                    System.out.println("Server: " + msg);

                    System.out.println(roll + "->");
                }
            }
            else if(request.equals("RegisteredUsers")){
                System.out.println("\nRegistered Users: " + data[1] + "\n");
            }
            else if(request.equals("ActiveUsers")){
                System.out.println("\nActive Users: " + data[1] + "\n");
            }
            else if(request.equals("Show")){
                System.out.println(data[1].split("-")[1]);
            }
            else if(request.equals("FileRequest")){
                String type = data[1].split("-")[1];
                if(type.equals("Ask")){
                    System.out.println("Server: Enter requested file name: ");
                    System.out.print(roll + "-> ");
                    sendMessage(sc.nextLine());
                }
                else if(type.equals("Desc")){
                    System.out.println("Server: Enter file shor description: ");
                    System.out.print(roll + "-> ");
                    sendMessage(sc.nextLine());
                }
                else if(type.equals("Acknowledged")){
                    System.out.println("Server: Your request has been acknowledged!");
                }
            }
            else if(request.equals("ShowMessage")){
                int k = 0;
                for(int i=1, cnt=1; i<data.length; i+=2, cnt++){
                    if(data.equals("")) break;
                    System.out.println("\nMessage " + cnt);
                    System.out.println(data[i] + "\n" + data[i+1]);
                    k++;
                }
                if(k == 0) System.out.println("\nYou have 0 new message.\n");
            }
            else if(request.equals("Upload")){
                String type = data[1].split("-")[1];
                if(type.equals("Location")){
                    System.out.println("Server: Enter file absolute path!");
                    System.out.print(roll + "-> ");

                    String loc = "";
                    File f = null;
                    while(sc.hasNextLine()){
                        loc = sc.nextLine();
                        try{
                            f = new File(loc);
                            if(f.exists()) break;
                            System.out.println("Server: Enter a valid file path!");
                            System.out.print(roll + "-> ");
                        }catch (Exception e){
                            System.out.println("Server: Enter a valid file path!");
                            System.out.print(roll + "-> ");
                        }
                    }
                    sendMessage("Name-" + f.getName() + "\nSize-" + f.length() + "\nPath-" + f.getAbsolutePath());
                }
                else if(type.equals("Access")){
                    System.out.println("Server: Enter file access type!");
                    System.out.println("Server: " + data[3]);
                    System.out.print(roll + "-> ");

                    String t = "";
                    while(sc.hasNextLine()){
                        t = sc.nextLine();
                        try{
                            int k = Integer.parseInt(t);
                            if(k != 1 && k != 2){
                                System.out.println("Server: Enter a valid file type!");
                                System.out.println("Server: " + data[3]);
                                System.out.print(roll + "-> ");
                            }
                            else{
                                sendMessage(t);
                                break;
                            }
                        }catch (Exception e){
                            System.out.println("Server: Enter a valid file path!");
                            System.out.println("Server: " + data[3]);
                            System.out.print(roll + "-> ");
                        }
                    }
                }
                else if(type.equals("RequestId")){
                    System.out.println("Server: Enter id of the request!");
                    System.out.println("Server: " + data[3]);
                    System.out.print(roll + "-> ");

                    String t = "";
                    while(sc.hasNextLine()){
                        t = sc.nextLine();
                        try{
                            int k = Integer.parseInt(t);
                            if(k < -1){
                                System.out.println("Server: Enter a valid valid request!");
                                System.out.println("Server: " + data[3]);
                                System.out.print(roll + "-> ");
                            }
                            else{
                                sendMessage(t);
                                break;
                            }
                        }catch (Exception e){
                            System.out.println("Server: Enter a valid valid request!");
                            System.out.println("Server: " + data[3]);
                            System.out.print(roll + "-> ");
                        }
                    }
                }
                else if(type.equals("Abort")){
                    System.out.println(data[2].split("-")[1]);
                }
                else if(type.equals("Confirm")){
                    boolean success = Boolean.parseBoolean(data[2].split("-")[1]);
                    if(success){
                        System.out.println(data[3].split("-")[1]);

                        int fileId = Integer.parseInt(data[4].split("-")[1]);
                        String path = data[5].split("-")[1];
                        long chunkSize = Long.parseLong(data[6].split("-")[1]);

                        fileSender(fileId, path, chunkSize);
                    }
                    else System.out.println(data[3].split("-")[1]);
                }
            }
            else if(request.equals("MyFiles")){
                int pubC = Integer.valueOf(data[1].split("-")[1]);
                int priC = Integer.valueOf(data[2].split("-")[1]);

                System.out.println("Public file count: " + pubC);
                for(int i=0; i<pubC; i++) System.out.println(data[i+3]);

                System.out.println("\nPrivate file count: " + priC);
                for(int i=0; i<priC; i++) System.out.println(data[i+pubC+3]);
                System.out.println("\n");
            }
            else if(request.equals("PublicFiles")){
                int pubC = Integer.valueOf(data[1].split("-")[1]);

                System.out.println("Public file count: " + pubC);
                for(int i=0; i<pubC; i++) System.out.println(data[i+2]);
                System.out.println("\n");
            }
            else if(request.equals("SpecificUserFiles")){
                String type = data[1].split("-")[1];
                if(type.equals("Ask")) {
                    System.out.println(data[2].split("-")[1]);
                    System.out.print(roll + "-> ");

                    String id = "";
                    while (sc.hasNextLine()) {
                        id = sc.nextLine();
                        try {
                            int k = Integer.parseInt(id);
                            if(id.equals(roll)){
                                System.out.println("Server: Enter a valid roll number!");
                                System.out.println("Server: Use my files to see your files.");
                                System.out.print(roll + "-> ");
                            }
                            sendMessage(id);
                            break;
                        } catch (Exception e) {
                            System.out.println("Server: Enter a valid roll number!");
                            System.out.print(roll + "-> ");
                        }
                    }
                }
                else if(type.equals("Data")){
                    boolean success = Boolean.parseBoolean(data[2].split("-")[1]);
                    String id = data[3].split("-")[1];
                    if(!success){
                        System.out.println("Server: No user with id " + id + "\n");
                    }
                    else{
                        int pubC = Integer.valueOf(data[4].split("-")[1]);

                        System.out.println("Public files of " + id + " -> count: " + pubC);
                        for(int i=0; i<pubC; i++) System.out.println(data[i+5]);
                        System.out.println("\n");
                    }
                }
            }
            else if(request.equals("Download")){
                String type = data[1].split("-")[1];
                if(type.equals("Ask")) {
                    System.out.println(data[2].split("-")[1]);
                    System.out.print(roll + "-> ");

                    String id = "";
                    while (sc.hasNextLine()) {
                        id = sc.nextLine();
                        try {
                            int k = Integer.parseInt(id);
                            sendMessage(id);
                            break;
                        } catch (Exception e) {
                            System.out.println("Server: Enter a valid file id!");
                            System.out.print(roll + "-> ");
                        }
                    }
                }
                else if(type.equals("Confirm")){
                    boolean success = Boolean.parseBoolean(data[2].split("-")[1]);
                    if(!success) System.out.println(data[3].split("-")[1]);
                    else {
                        System.out.println(data[3].split("-")[1]);
                        fileReceiver();
                    }
                }
            }
            else if(request.equals("Options")){
                for(int i=1; i<data.length; i++) System.out.println("\t"+data[i]);

                System.out.print(roll + "-> ");
                String c = "";
                while(sc.hasNextLine()){
                        c = sc.nextLine();
                        if(c.equals("L") || c.equals("r") ||c.equals("c") ||c.equals("p") ||c.equals("mf") ||
                                c.equals("ps") ||c.equals("rf") ||c.equals("sm") ||c.equals("u") ||c.equals("d") ||
                                c.equals("l") || c.equals("e")) break;
                        else{
                            System.out.println("Enter a valid command!");
                            System.out.print(roll + "-> ");
                        }
                }
                if(c.equals("e")) closeConnection();
                else if(c.equals("l")) sendMessage("Request-Logout\n");
                else if(c.equals("r")) sendMessage("Request-RegisteredUsers\n");
                else if(c.equals("c")) sendMessage("Request-ActiveUsers\n");
                else if(c.equals("rf")) sendMessage("Request-FileRequest\n");
                else if(c.equals("sm")) sendMessage("Request-ShowMessage\n");
                else if(c.equals("u")) sendMessage("Request-Upload\n");
                else if(c.equals("p")) sendMessage("Request-PublicFiles\n");
                else if(c.equals("mf")) sendMessage("Request-MyFiles\n");
                else if(c.equals("ps")) sendMessage("Request-SpecificUserFiles\n");
                else if(c.equals("d")) sendMessage("Request-Download\n");
            }
        }

    }

    private void fileReceiver(){

        boolean paise = false;
        String name = "";
        long size = 0;
        long chunkSize = 0;
        long chunkCount = 0;
        long done = 0;
        long receiveSize = 0;
        byte[] bytes;

        try{
            String r = dataInputStream.readUTF();
            String[] rr = r.split("\n");
            name = rr[0].split("-")[1];
            size = Long.parseLong(rr[1].split("-")[1]);
            chunkSize = Long.parseLong(rr[2].split("-")[1]);
            chunkCount = Long.parseLong(rr[3].split("-")[1]);
            paise = true;
        }catch (Exception e){
        }

        if(! paise) {
            System.out.println("Download operation failed.");
            sendMessage("Abort");
            return ;
        }
        sendMessage("Start");

        File f = new File("./Downloads/" + name);
        if(! f.exists()){
            f.delete();
            try{
                f.createNewFile();
            }catch (Exception e){
                e.printStackTrace();
            }
        }

        try{
            FileOutputStream fileOutputStream = new FileOutputStream(f);
            BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(fileOutputStream);

            for(int i=0; i<chunkCount; i++){
                receiveSize = chunkSize;
                if(i == chunkCount-1) {
                    receiveSize = size % chunkSize;
                    if(receiveSize == 0) receiveSize = chunkSize;
                }

                bytes = new byte[(int) receiveSize];
                dataInputStream.read(bytes);
                done += receiveSize;

                bufferedOutputStream.write(bytes, 0, (int) receiveSize);
                System.out.println("Received data from server. data size: " + receiveSize + " chunk count: " + chunkCount);
            }
            bufferedOutputStream.flush();
            bufferedOutputStream.close();
            fileOutputStream.close();
            System.out.println("Download complete.");
        }catch (Exception e){
            e.printStackTrace();
        }

        if(size != done){
            System.out.println("Downloaded file is corrupted!");
            f.delete();
        }
    }

    private void fileSender(int id, String path, long chunkSize){
        File f = new File(path);
        long done = 0;
        long size = f.length();
        long sendSize = 0;
        byte[] bytes;
        int cnt = 0;

        try{
            FileInputStream fileInputStream = new FileInputStream(f);
            BufferedInputStream bufferedInputStream = new BufferedInputStream(fileInputStream);

            while(true){
                if(size - done > chunkSize) sendSize = chunkSize;
                else sendSize = size - done;

                bytes = new byte[(int) sendSize];
                bufferedInputStream.read(bytes, 0, (int) sendSize);
                dataOutputStream.write(bytes);
                dataOutputStream.flush();
                done += sendSize;

                System.out.println("Server: sent data from roll: " + roll + " data size: " + sendSize + " chunk count: " + ++cnt);
                try{
                    s.setSoTimeout(30000);
                    String s = dataInputStream.readUTF();
                    String req = s.split("-")[1];

                    if(req.equals("NextChunk")) {
                        sendMessage("Okay");
                        this.s.setSoTimeout(0);
                    }
                    else if(req.equals("Completed")){
                        System.out.println("Server: File upload completed!");
                        System.out.println("Server: Your file id: " + id + "\n");
                        sendMessage("Okay");
                        this.s.setSoTimeout(0);
                        break;
                    }
                }catch (Exception e){
                    System.out.println("Error in confirmation message!");
                    System.out.println("Server is idle!!");
                    sendMessage("Timeout");
                    s.setSoTimeout(0);
                    break;
                }
            }
        }catch (Exception e){
            System.out.println("Error in sending file.");
        }
    }











}
