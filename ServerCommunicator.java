import java.io.*;
import java.net.*;

public class ServerCommunicator {

    public static String sendMessage(
            String host,
            int port,
            String message) {

        try {

            Socket socket = new Socket(host, port);

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            PrintWriter out = new PrintWriter(
                    socket.getOutputStream(), true);

           
            in.readLine();

           
            out.println(message);

            
            String response = in.readLine();

            socket.close();

            return response;

        } catch (Exception e) {

            return "SERVER_UNAVAILABLE";
        }
    }
}