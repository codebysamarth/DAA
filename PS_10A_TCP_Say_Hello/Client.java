
import java.net.*;
import java.io.*;
import java.util.*;

class Client {
    public static void main(String[] args) throws Exception {

        Socket s = new Socket("localhost", 5000);
        System.out.println("Connected to server!");

        BufferedReader in = new BufferedReader(
            new InputStreamReader(s.getInputStream()));

        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.print("You: ");
            String msg = sc.nextLine();
            out.println(msg);

            if (msg.equalsIgnoreCase("exit"))
                break;

            msg = in.readLine();
            System.out.println("Server: " + msg);

            if (msg.equalsIgnoreCase("exit"))
                break;
        }

        s.close();
    }
}
