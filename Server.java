import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    private int port;
    private String serverName;
    private Bank bank;

    // =========================
    // CONSTRUCTOR
    // =========================
    public Server(
            String serverName,
            int port) {

        this.serverName = serverName;
        this.port = port;
        this.bank = new Bank();
    }

    // =========================
    // START SERVER
    // =========================
    public void startServer() {

        System.out.println(
                "================================="
        );

        System.out.println(
                serverName + " started on port " + port
        );

        System.out.println(
                "Distributed Banking Server Running..."
        );

        System.out.println(
                "================================="
        );

        try (

                ServerSocket serverSocket =
                        new ServerSocket(port)

        ) {

            while (true) {

                // =========================
                // ACCEPT CLIENT CONNECTION
                // =========================
                Socket client =
                        serverSocket.accept();

                System.out.println(

                        "[" + serverName + "] "
                                + "Client connected: "
                                + client.getInetAddress()
                );

                // =========================
                // MULTITHREADING
                // =========================
                Thread clientThread = new Thread(

                        new ClientHandler(
                                client,
                                bank
                        )
                );

                clientThread.start();
            }

        } catch (Exception e) {

            System.out.println(
                    "[" + serverName + "] Server error"
            );

            e.printStackTrace();
        }
    }

    // =========================
    // MAIN METHOD
    // =========================
    public static void main(String[] args) {

        // =========================
        // VALIDATION
        // =========================
        if (args.length < 2) {

            System.out.println(
                    "Usage: java Server <ServerName> <Port>"
            );

            System.out.println(
                    "Example: java Server ServerA 5000"
            );

            return;
        }

        try {

            String name = args[0];

            int port =
                    Integer.parseInt(args[1]);

            Server server =
                    new Server(name, port);

            server.startServer();

        } catch (NumberFormatException e) {

            System.out.println(
                    "Invalid port number"
            );
        }
    }
}