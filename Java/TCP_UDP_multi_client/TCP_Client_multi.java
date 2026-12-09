import java.net.*;
import java.io.*;
import java.util.Scanner;

public class TCP_Client_multi {
    public static void main(String[] args) throws Exception {

        Socket socket = new Socket("localhost", 5000);

        PrintWriter out = new PrintWriter(
            socket.getOutputStream(), true);

        BufferedReader in = new BufferedReader(
            new InputStreamReader(socket.getInputStream()));

        Scanner sc = new Scanner(System.in);

        System.out.println("Connected to TCP Server!");

        while (true) {
            System.out.print("Enter message (exit to quit): ");
            String message = sc.nextLine();

            out.println(message);

            if (message.equalsIgnoreCase("exit")) {
                break;
            }

            String response = in.readLine();
            System.out.println("Server: " + response);
        }

        socket.close();
        sc.close();

        System.out.println("Client disconnected.");
    }
}









