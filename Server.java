import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    private int port;
    private String serverName;
    private Bank bank;

    public Server(String serverName, int port) {
        this.serverName = serverName;
        this.port = port;
        this.bank = new Bank();
    }

    public void startServer() {

        System.out.println(serverName + " running on port " + port);

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            while (true) {

                Socket client = serverSocket.accept();

                System.out.println(serverName + ": Client connected");

                new Thread(
                        new ClientHandler(client, bank)
                ).start();
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    public static void main(String[] args) {

        String name = args[0];
        int port = Integer.parseInt(args[1]);

        Server server = new Server(name, port);

        server.startServer();
    }
}