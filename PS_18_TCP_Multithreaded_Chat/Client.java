
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter name: ");
        String name = sc.nextLine();

        Socket s = new Socket("127.0.0.1", 5000);

        BufferedReader in = new BufferedReader(
            new InputStreamReader(s.getInputStream()));

        PrintWriter out = new PrintWriter(
            s.getOutputStream(), true);

        out.println(name);
        System.out.println(in.readLine());

        while (true) {
            System.out.print("Enter message: ");
            String msg = sc.nextLine();

            out.println(msg);

            if (msg.equalsIgnoreCase("exit"))
                break;

            System.out.println("Waiting for ACK...");
            System.out.println(in.readLine());
        }

        s.close();
    }
}
