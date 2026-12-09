import java.io.*;
import java.net.*;
import java.util.Scanner;

public class selective_server {
    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(9876)) {
            System.out.println("================================");
            System.out.println("        Selective Repeat Receiver");
            System.out.println("================================");
            System.out.println("Receiver started...\n");

            Socket socket = serverSocket.accept();
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            Scanner scanner = new Scanner(System.in);

            String frameStr;
            while ((frameStr = in.readLine()) != null) {
                if (frameStr.equals("EXIT")) break;
                
                System.out.println(frameStr + " received");
                System.out.print("Correct? (y/n): ");
                String ans = scanner.nextLine();
                
                // Dynamically extract Sequence Number
                int seqNum = Integer.parseInt(frameStr.substring(frameStr.indexOf("(Seq ") + 5, frameStr.indexOf(")")));
                
                if (ans.equalsIgnoreCase("y")) {
                    System.out.println("ACK" + seqNum + "\n");
                    out.println("ACK" + seqNum);
                } else {
                    System.out.println("NAK" + seqNum + "\n");
                    out.println("NAK" + seqNum);
                }
            }
        } catch (Exception e) {
            // Ignore
        }
    }
}