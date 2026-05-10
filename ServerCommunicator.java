import java.io.*;
import java.net.Socket;

public class ServerCommunicator {

    // =========================
    // SEND MESSAGE TO REMOTE SERVER
    // =========================
    public static String sendMessage(

            String host,
            int port,
            String message) {

        try (

                Socket socket = new Socket(host, port);

                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));

                PrintWriter out = new PrintWriter(
                        socket.getOutputStream(), true)

        ) {

            // =========================
            // CONNECTION HANDSHAKE
            // =========================
            String welcomeMessage = in.readLine();

            System.out.println(
                    "Connected to remote server: "
                            + welcomeMessage
            );

            // =========================
            // SEND REQUEST
            // =========================
            System.out.println(
                    "Sending message: " + message
            );

            out.println(message);

            // =========================
            // RECEIVE RESPONSE
            // =========================
            String response = in.readLine();

            System.out.println(
                    "Received response: " + response
            );

            return response;

        } catch (Exception e) {

            System.out.println(
                    "Remote server unavailable"
            );

            return "SERVER_UNAVAILABLE";
        }
    }

    // =========================
    // SERVER HEALTH CHECK
    // =========================
    public static boolean pingServer(

            String host,
            int port) {

        String response = sendMessage(
                host,
                port,
                "PING"
        );

        return response.equals("PONG");
    }

    // =========================
    // 2PC PREPARE PHASE
    // =========================
    public static String prepareTransaction(

            String host,
            int port,
            int accountId,
            double amount) {

        return sendMessage(

                host,
                port,

                "PREPARE "
                        + accountId + " "
                        + amount
        );
    }

    // =========================
    // 2PC COMMIT PHASE
    // =========================
    public static String commitTransaction(

            String host,
            int port,
            int accountId,
            double amount) {

        return sendMessage(

                host,
                port,

                "COMMIT "
                        + accountId + " "
                        + amount
        );
    }

    // =========================
    // 2PC ROLLBACK
    // =========================
    public static String rollbackTransaction(

            String host,
            int port,
            int accountId,
            double amount) {

        return sendMessage(

                host,
                port,

                "ROLLBACK "
                        + accountId + " "
                        + amount
        );
    }
}