import java.io.*;
import java.net.*;

public class Server {
    public static void main(String[] args) {
        final int PORT = 5000;

        try (ServerSocket ss = new ServerSocket(PORT)) {
            System.out.println("Server started...");
            System.out.println("Waiting for client...");

            try (Socket socket = ss.accept();
                 BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream()));
                 PrintWriter out = new PrintWriter(
                     socket.getOutputStream(), true)) {

                System.out.println("Client connected.");

                String choice;

                while ((choice = in.readLine()) != null) {

                    if (choice.equals("3")) {
                        System.out.println("Client exited.");
                        break;
                    }

                    if (choice.equals("1")) {
                        double a = Double.parseDouble(in.readLine());
                        double b = Double.parseDouble(in.readLine());
                        String op = in.readLine();

                        double result = 0;
                        boolean valid = true;

                        switch (op) {
                            case "+":
                                result = a + b;
                                break;
                            case "-":
                                result = a - b;
                                break;
                            case "*":
                                result = a * b;
                                break;
                            case "/":
                                if (b == 0) {
                                    out.println("Error: Division by zero.");
                                    System.out.println(
                                        "Error: Division by zero.");
                                    valid = false;
                                } else {
                                    result = a / b;
                                }
                                break;
                            default:
                                out.println("Error: Invalid operator.");
                                System.out.println("Invalid operator.");
                                valid = false;
                        }

                        if (valid) {
                            String message = "Arithmetic: " + a + " "
                                + op + " " + b + " = " + result;

                            System.out.println(message);
                            out.println("Result = " + result);
                        }

                    } 
                    else if (choice.equals("2")) {
                        String function = in.readLine();
                        double angle = Double.parseDouble(in.readLine());
                        double radians = Math.toRadians(angle);
                        double result;

                        switch (function.toLowerCase()) {
                            case "sin":
                                result = Math.sin(radians);
                                break;
                            case "cos":
                                result = Math.cos(radians);
                                break;
                            case "tan":
                                if (Math.abs(Math.cos(radians)) < 1e-10) {
                                    out.println(
                                        "Error: Tangent is undefined.");
                                    System.out.println(
                                        "Error: Tangent is undefined.");
                                    continue;
                                }
                                result = Math.tan(radians);
                                break;
                            default:
                                out.println("Error: Invalid function.");
                                System.out.println("Invalid function.");
                                continue;
                        }

                        String message = "Trigonometry: " + function
                            + "(" + angle + ") = " + result;

                        System.out.println(message);
                        out.println("Result = " + result);

                    } 
                    else {
                        out.println("Error: Invalid menu choice.");
                        System.out.println("Invalid menu choice.");
                    }
                }
            }

        } 
        catch (IOException | NumberFormatException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}









