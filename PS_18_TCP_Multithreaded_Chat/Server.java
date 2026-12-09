
import java.io.*;
import java.net.*;

public class Server {
    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(5000);
        System.out.println("Server waiting...");

        while (true) {
            Socket s = ss.accept();
            new Thread(() -> {
                try {
                    BufferedReader in = new BufferedReader(
                        new InputStreamReader(s.getInputStream()));

                    PrintWriter out = new PrintWriter(
                        s.getOutputStream(), true);

                    String name = in.readLine();
                    out.println("Connected to server!");

                    String msg;
                    while ((msg = in.readLine()) != null) {
                        System.out.println(name + ": " + msg);

                        if (msg.equalsIgnoreCase("exit"))
                            break;

                        Thread.sleep(10000);
                        out.println("ACK: Message received by server");
                    }

                    s.close();
                } catch (Exception e) {
                    System.out.println("Client disconnected");
                }
            }).start();
        }
    }
}
