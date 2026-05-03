import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    public static void main(String[] args) {
        int port = 5000;
        Bank bank = new Bank();

        System.out.println("Server running on port " + port);

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                Socket client = serverSocket.accept();
                System.out.println("New client connected");

                new Thread(new ClientHandler(client, bank)).start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}