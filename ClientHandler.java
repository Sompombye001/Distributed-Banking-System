import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private Socket socket;
    private Bank bank;

    public ClientHandler(Socket socket, Bank bank) {

        this.socket = socket;
        this.bank = bank;
    }

    @Override
    public void run() {

        try (

                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));

                PrintWriter out = new PrintWriter(
                        socket.getOutputStream(), true)

        ) {

            out.println("Connected to Distributed Bank Server");

            String input;

            while ((input = in.readLine()) != null) {

                System.out.println("Received: " + input);

                String[] parts = input.split(" ");

                String command = parts[0];

                String response;

                switch (command) {

                    // =========================
                    // SERVER STATUS CHECK
                    // =========================
                    case "PING":

                        response = "PONG";
                        break;

                    // =========================
                    // 2PC PREPARE PHASE
                    // =========================
                    case "PREPARE":

                        response = bank.prepareTransaction(

                                Integer.parseInt(parts[1]),
                                Double.parseDouble(parts[2])
                        );

                        break;

                    // =========================
                    // 2PC COMMIT PHASE
                    // =========================
                    case "COMMIT":

                        response = bank.commitTransaction(

                                Integer.parseInt(parts[1]),
                                Double.parseDouble(parts[2])
                        );

                        break;

                    // =========================
                    // 2PC ROLLBACK
                    // =========================
                    case "ROLLBACK":

                        response = bank.rollbackTransaction(

                                Integer.parseInt(parts[1]),
                                Double.parseDouble(parts[2])
                        );

                        break;

                    // =========================
                    // REMOTE DEPOSIT
                    // =========================
                    case "REMOTE_DEPOSIT":

                        response = bank.deposit(

                                Integer.parseInt(parts[1]),
                                Double.parseDouble(parts[2])
                        );

                        break;

                    // =========================
                    // DISTRIBUTED TRANSFER
                    // =========================
                    case "REMOTE_TRANSFER":

                        response = bank.remoteTransfer(

                                Integer.parseInt(parts[1]),
                                Integer.parseInt(parts[2]),
                                Double.parseDouble(parts[3]),
                                parts[4],
                                Integer.parseInt(parts[5])
                        );

                        break;

                    // =========================
                    // CREATE ACCOUNT
                    // =========================
                    case "CREATE":

                        response = bank.createAccount(

                                Integer.parseInt(parts[1]),
                                parts[2],
                                Double.parseDouble(parts[3])
                        );

                        break;

                    // =========================
                    // DEPOSIT
                    // =========================
                    case "DEPOSIT":

                        response = bank.deposit(

                                Integer.parseInt(parts[1]),
                                Double.parseDouble(parts[2])
                        );

                        break;

                    // =========================
                    // WITHDRAW
                    // =========================
                    case "WITHDRAW":

                        response = bank.withdraw(

                                Integer.parseInt(parts[1]),
                                Double.parseDouble(parts[2])
                        );

                        break;

                    // =========================
                    // LOCAL TRANSFER
                    // =========================
                    case "TRANSFER":

                        response = bank.transfer(

                                Integer.parseInt(parts[1]),
                                Integer.parseInt(parts[2]),
                                Double.parseDouble(parts[3])
                        );

                        break;

                    // =========================
                    // CHECK BALANCE
                    // =========================
                    case "BALANCE":

                        response = bank.checkBalance(

                                Integer.parseInt(parts[1])
                        );

                        break;

                    // =========================
                    // INVALID COMMAND
                    // =========================
                    default:

                        response = "Invalid command";
                }

                out.println(response);
            }

        } catch (Exception e) {

            System.out.println("Client disconnected");
        }
    }
}