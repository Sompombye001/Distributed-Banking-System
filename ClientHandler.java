import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import javax.crypto.SecretKey;

public class ClientHandler implements Runnable {
    private Socket socket;
    private Bank bank;

    public ClientHandler(Socket socket, Bank bank) {
        this.socket = socket;
        this.bank = bank;
    }

    public void run() {
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            // --- Setup encryption (must match Client.java) ---
            byte[] fixedKeyBytes = {
                0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07,
                0x08, 0x09, 0x0A, 0x0B, 0x0C, 0x0D, 0x0E, 0x0F
            };
            SecretKey key = AESUtil.getKeyFromBytes(fixedKeyBytes);
            SecureChannel channel = new SecureChannel(key);

            // Send encrypted welcome message
            out.println(channel.encryptMessage("Connected to Bank Server"));

            String encryptedCommand;
            while ((encryptedCommand = in.readLine()) != null) {
                // Decrypt the client's command
                String command = channel.decryptMessage(encryptedCommand);
                String[] parts = command.split(" ");
                String action = parts[0];
                String response = "";

                switch (action) {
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
                    case "TRANSFER":
                        response = bank.transfer(
                            Integer.parseInt(parts[1]),
                            Integer.parseInt(parts[2]),
                            Double.parseDouble(parts[3])
                        );
                        break;
                    case "BALANCE":
                        response = bank.checkBalance(Integer.parseInt(parts[1]));
                        break;
                    default:
                        response = "Invalid command";
                }

                // Encrypt and send the response
                out.println(channel.encryptMessage(response));
            }

            out.close();
            in.close();
        } catch (Exception e) {
            System.out.println("Client disconnected: " + e.getMessage());
        }
    }
}