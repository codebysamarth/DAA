
import java.io.*;
import java.net.*;

class CalcServer {
    public static void main(String[] args) throws Exception {

        ServerSocket ss = new ServerSocket(6000);
        System.out.println("Waiting for client...");

        Socket s = ss.accept();

        DataInputStream in = new DataInputStream(s.getInputStream());
        DataOutputStream out = new DataOutputStream(s.getOutputStream());

        while (true) {
            int ch = Integer.parseInt(in.readUTF());

            if (ch == 5) break;

            double a = Double.parseDouble(in.readUTF());
            double b = Double.parseDouble(in.readUTF());

            double result = 0;

            switch (ch) {
                case 1: result = a + b; break;
                case 2: result = a - b; break;
                case 3: result = a * b; break;
                case 4:
                    if (b == 0) {
                        out.writeUTF("Division by zero!");
                        continue;
                    }
                    result = a / b;
                    break;
                default:
                    out.writeUTF("Invalid choice!");
                    continue;
            }

            out.writeUTF("Result = " + result);
        }

        s.close();
        ss.close();
    }
}
