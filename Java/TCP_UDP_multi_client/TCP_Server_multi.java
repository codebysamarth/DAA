import java.net.*;
import java.io.*;

public class TCP_Server_multi {
    public static void main(String[] args) throws Exception {

        ServerSocket server = new ServerSocket(5000);

        System.out.println("TCP Server started...");
        System.out.println("Waiting for clients...\n");

        while (true) {
            Socket socket = server.accept();

            System.out.println("Client connected!");

            Thread clientThread = new Thread(() -> {
                try {
                    BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));

                    PrintWriter out = new PrintWriter(
                        socket.getOutputStream(), true);

                    String message;

                    while ((message = in.readLine()) != null) {
                        if (message.equalsIgnoreCase("exit")) {
                            break;
                        }

                        System.out.println("Client: " + message);
                        out.println("Message received by server!");
                    }

                    socket.close();
                    System.out.println("Client disconnected.");
                } 
                catch (IOException e) {
                    System.out.println("Client connection closed.");
                }
            });

            clientThread.start();
        }
    }
}










import java.io.*;
import java.net.*;

public class TCP_client_multi{
    public static void main(String[] args){

        ServerSocket server = new ServerSocket(5000);

        System.out.println("server started...");
        System.out.println("Waiting for client..");

        while(true){
            Socket socket = server.accept();

            System.out.print("client connected");

            Thread clientThread = new Thread(() ->{
                
            }
            
            )
        }
    } 
}