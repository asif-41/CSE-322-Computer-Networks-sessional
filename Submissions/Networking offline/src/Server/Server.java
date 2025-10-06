import java.net.ServerSocket;
import java.net.Socket;

public class Server implements Runnable {

    private int port;
    ServerSocket serverSocket;

    private static long maxBuffer = 1073741824;   //  1000 MB
    private static long maxChunk = 16384;       //  128 KB
    private static long minChunk = 8192;        //  8 KB

    public Server(int port) {
        this.port = port;
        serverSocket = null;
    }

    @Override
    public void run() {
        setupListener();
    }

    private void setupListener(){
        try{
            serverSocket = new ServerSocket(port);
            while(true){
                System.out.println("Server: listening at port: " + port);

                Socket s = serverSocket.accept();
                System.out.println("Server: a new connection!");
                new Thread(new ServerToClient(s, this)).start();
            }
        }catch (Exception e){
            System.out.println("Error in setting up server!\n");
            e.printStackTrace();
        }
    }

    public long getMaxBuffer() {
        return maxBuffer;
    }

    public void setMaxBuffer(long maxBuffer) {
        this.maxBuffer = maxBuffer;
    }

    public long getMaxChunk() {
        return maxChunk;
    }

    public void setMaxChunk(long maxChunk) {
        this.maxChunk = maxChunk;
    }

    public long getMinChunk() {
        return minChunk;
    }

    public void setMinChunk(long minChunk) {
        this.minChunk = minChunk;
    }
}
