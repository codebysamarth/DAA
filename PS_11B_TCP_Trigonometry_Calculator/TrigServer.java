
import java.io.*;
import java.net.*;

public class TrigServer {
    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(7000);
        System.out.println("Server waiting...");

        Socket s = ss.accept();

        DataInputStream in = new DataInputStream(s.getInputStream());
        DataOutputStream out = new DataOutputStream(s.getOutputStream());

        while (true) {
            int ch = Integer.parseInt(in.readUTF());

            if (ch == 5)
                break;

            if (ch < 1 || ch > 4) {
                out.writeUTF("Invalid choice!");
                continue;
            }

            double deg = Double.parseDouble(in.readUTF());
            double rad = Math.toRadians(deg);
            double result = 0;
            String op = "";

            switch (ch) {
                case 1:
                    op = "sin";
                    result = Math.sin(rad);
                    break;

                case 2:
                    op = "cos";
                    result = Math.cos(rad);
                    break;

                case 3:
                    op = "tan";
                    if (Math.abs(Math.cos(rad)) < 1e-10) {
                        out.writeUTF("Undefined!");
                        continue;
                    }
                    result = Math.tan(rad);
                    break;

                case 4:
                    op = "cot";
                    if (Math.abs(Math.sin(rad)) < 1e-10) {
                        out.writeUTF("Undefined!");
                        continue;
                    }
                    result = 1 / Math.tan(rad);
                    break;
            }

            out.writeUTF(op + "(" + deg + ") = " + result);
        }

        s.close();
        ss.close();
    }
}
