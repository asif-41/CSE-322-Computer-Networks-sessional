public class Main {

    public static void main(String[] args) {
        // write your code here
        Client c = new Client("localhost", 420);
        new Thread(c).start();

    }
}
