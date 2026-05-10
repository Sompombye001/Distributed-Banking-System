import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class Client {

    public static void main(String[] args) {

        // =========================
        // DEFAULT SERVER SETTINGS
        // =========================
        String host = "localhost";
        int port = 5000;

        // =========================
        // OPTIONAL CUSTOM PORT
        // =========================
        if (args.length >= 1) {

            try {

                port = Integer.parseInt(args[0]);

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid port number"
                );

                return;
            }
        }

        try (

                Socket socket =
                        new Socket(host, port);

                BufferedReader in =
                        new BufferedReader(
                                new InputStreamReader(
                                        socket.getInputStream()
                                )
                        );

                PrintWriter out =
                        new PrintWriter(
                                socket.getOutputStream(),
                                true
                        );

                Scanner scanner =
                        new Scanner(System.in)

        ) {

            // =========================
            // CONNECTION MESSAGE
            // =========================
            System.out.println(
                    "================================="
            );

            System.out.println(
                    in.readLine()
            );

            System.out.println(
                    "Connected to port: " + port
            );

            System.out.println(
                    "================================="
            );

            // =========================
            // COMMAND GUIDE
            // =========================
            System.out.println("Available Commands:");

            System.out.println(
                    "CREATE <id> <name> <balance>"
            );

            System.out.println(
                    "DEPOSIT <id> <amount>"
            );

            System.out.println(
                    "WITHDRAW <id> <amount>"
            );

            System.out.println(
                    "TRANSFER <from> <to> <amount>"
            );

            System.out.println(
                    "BALANCE <id>"
            );

            System.out.println(
                    "REMOTE_TRANSFER <from> <to> <amount> <host> <port>"
            );

            System.out.println(
                    "EXIT"
            );

            System.out.println(
                    "================================="
            );

            // =========================
            // CLIENT LOOP
            // =========================
            while (true) {

                System.out.print("> ");

                String command =
                        scanner.nextLine();

                // =========================
                // EXIT CLIENT
                // =========================
                if (command.equalsIgnoreCase("EXIT")) {

                    System.out.println(
                            "Disconnected from server"
                    );

                    break;
                }

                // =========================
                // SEND COMMAND
                // =========================
                out.println(command);

                // =========================
                // RECEIVE RESPONSE
                // =========================
                String response =
                        in.readLine();

                System.out.println(
                        response
                );
            }

        } catch (Exception e) {

            System.out.println(
                    "Unable to connect to server"
            );

            e.printStackTrace();
        }
    }
}