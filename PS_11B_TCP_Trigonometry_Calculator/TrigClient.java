
import java.io.*;
import java.net.*;
import java.util.*;

public class TrigClient {
    public static void main(String[] args) throws Exception {
        Socket s = new Socket("localhost", 7000);

        DataInputStream in = new DataInputStream(s.getInputStream());
        DataOutputStream out = new DataOutputStream(s.getOutputStream());

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n1. Sin");
            System.out.println("2. Cos");
            System.out.println("3. Tan");
            System.out.println("4. Cot");
            System.out.println("5. Exit");

            System.out.print("Enter choice: ");
            int ch = sc.nextInt();

            out.writeUTF(String.valueOf(ch));

            if (ch == 5)
                break;

            if (ch >= 1 && ch <= 4) {
                System.out.print("Enter angle: ");
                double deg = sc.nextDouble();

                out.writeUTF(String.valueOf(deg));
            }

            System.out.println("Server: " + in.readUTF());
        }

        s.close();
    }
}
