import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) {
        final int PORT = 5000;

        try (Socket socket = new Socket("localhost", PORT);
             BufferedReader in = new BufferedReader(
                 new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(
                 socket.getOutputStream(), true);
             Scanner sc = new Scanner(System.in)) {

            System.out.println("Connected to Server.");

            while (true) {
                System.out.println("\n1. Arithmetic Calculator");
                System.out.println("2. Trigonometry Calculator");
                System.out.println("3. Exit");
                System.out.print("Enter choice: ");

                String choice = sc.nextLine().trim();

                if (!choice.equals("1") &&
                    !choice.equals("2") &&
                    !choice.equals("3")) {
                    System.out.println("Invalid choice!");
                    continue;
                }

                out.println(choice);

                if (choice.equals("3")) {
                    System.out.println("Client disconnected.");
                    break;
                }

                if (choice.equals("1")) {
                    System.out.print("Enter first number: ");
                    String a = sc.nextLine().trim();

                    System.out.print("Enter second number: ");
                    String b = sc.nextLine().trim();

                    System.out.print("Enter operator (+, -, *, /): ");
                    String op = sc.nextLine().trim();

                    out.println(a);
                    out.println(b);
                    out.println(op);

                } else {
                    System.out.print("Enter function (sin/cos/tan): ");
                    String function = sc.nextLine().trim();

                    System.out.print("Enter angle in degrees: ");
                    String angle = sc.nextLine().trim();

                    out.println(function);
                    out.println(angle);
                }

                String response = in.readLine();
                System.out.println("Server response: " + response);
            }

        } 
        catch (IOException e) {
            System.out.println("Connection error: " + e.getMessage());
            System.out.println("Start the server first.");
        }
    }
}






