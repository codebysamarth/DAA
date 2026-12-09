
import java.io.*;
import java.net.*;
import java.util.*;

class CalcClient {
    public static void main(String[] args) throws Exception {

        Socket s = new Socket("localhost", 6000);

        DataInputStream in = new DataInputStream(s.getInputStream());
        DataOutputStream out = new DataOutputStream(s.getOutputStream());

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n1.Add  2.Subtract  3.Multiply  4.Divide  5.Exit");
            System.out.print("Enter choice: ");

            int ch = sc.nextInt();
            out.writeUTF(String.valueOf(ch));

            if (ch == 5) break;

            if (ch < 1 || ch > 4) {
                System.out.println("Invalid choice!");
                continue;
            }

            System.out.print("Enter two numbers: ");
            double a = sc.nextDouble();
            double b = sc.nextDouble();

            out.writeUTF(String.valueOf(a));
            out.writeUTF(String.valueOf(b));

            System.out.println(in.readUTF());
        }

        s.close();
    }
}
