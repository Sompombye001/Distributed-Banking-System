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

            out.println("Connected to Bank Server");

            String input;

            while ((input = in.readLine()) != null) {

                String[] parts = input.split(" ");

                String command = parts[0];

                String response = "";

                switch (command) {

                   
                    case "PING":
                        response = "PONG";
                        break;

                    
                    case "REMOTE_DEPOSIT":

                        response = bank.deposit(
                                Integer.parseInt(parts[1]),
                                Double.parseDouble(parts[2])
                        );

                        break;

                    case "REMOTE_TRANSFER":

                        response = bank.remoteTransfer(

                                Integer.parseInt(parts[1]),
                                Integer.parseInt(parts[2]),
                                Double.parseDouble(parts[3]),
                                parts[4],
                                Integer.parseInt(parts[5])
                        );

                        break;

                  
                    case "CREATE":

                        response = bank.createAccount(
                                Integer.parseInt(parts[1]),
                                parts[2],
                                Double.parseDouble(parts[3])
                        );

                        break;

                    
                    case "DEPOSIT":

                        response = bank.deposit(
                                Integer.parseInt(parts[1]),
                                Double.parseDouble(parts[2])
                        );

                        break;

                    case "WITHDRAW":

                        response = bank.withdraw(
                                Integer.parseInt(parts[1]),
                                Double.parseDouble(parts[2])
                        );

                        break;

                    // Local transfer
                    case "TRANSFER":

                        response = bank.transfer(
                                Integer.parseInt(parts[1]),
                                Integer.parseInt(parts[2]),
                                Double.parseDouble(parts[3])
                        );

                        break;

                    // Check balance
                    case "BALANCE":

                        response = bank.checkBalance(
                                Integer.parseInt(parts[1])
                        );

                        break;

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