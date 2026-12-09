
import java.net.*;
import java.io.*;
import java.util.*;

class Server {
    public static void main(String[] args) throws Exception {

        ServerSocket ss = new ServerSocket(5000);
        System.out.println("Waiting for client...");

        Socket s = ss.accept();
        System.out.println("Client connected!");

        BufferedReader in = new BufferedReader(
            new InputStreamReader(s.getInputStream()));

        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        Scanner sc = new Scanner(System.in);

        while (true) {
            String msg = in.readLine();
            if (msg.equalsIgnoreCase("exit"))
                break;

            System.out.println("Client: " + msg);

            System.out.print("You: ");
            msg = sc.nextLine();
            out.println(msg);

            if (msg.equalsIgnoreCase("exit"))
                break;
        }

        s.close();
        ss.close();
    }
}
