import java.io.*;
import java.net.Socket;
import java.util.Scanner;
import javax.crypto.SecretKey;

public class Client {
    public static void main(String[] args) {
        try (
            Socket socket = new Socket("localhost", 5000);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            Scanner scanner = new Scanner(System.in)
        ) {
            // --- Setup encryption ---
            // Use a fixed, pre‑shared key (must be identical on server side)
            // For this example, we use a simple 16‑byte AES key.
            // In a real system you would share this securely.
            byte[] fixedKeyBytes = {
                0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07,
                0x08, 0x09, 0x0A, 0x0B, 0x0C, 0x0D, 0x0E, 0x0F
            };
            SecretKey key = AESUtil.getKeyFromBytes(fixedKeyBytes);
            SecureChannel channel = new SecureChannel(key);

            // Receive the first encrypted welcome message
            String encryptedWelcome = in.readLine();
            String welcome = channel.decryptMessage(encryptedWelcome);
            System.out.println(welcome);

            while (true) {
                System.out.print("> ");
                String command = scanner.nextLine();

                // Encrypt the command before sending
                String encryptedCommand = channel.encryptMessage(command);
                out.println(encryptedCommand);

                // Receive and decrypt the response
                String encryptedResponse = in.readLine();
                String response = channel.decryptMessage(encryptedResponse);
                System.out.println(response);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}