import java.io.*;
import java.net.*;
import java.util.Scanner;

public class selective_client {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        // 1. DYNAMIC INPUTS (No defaults)
        System.out.print("Enter number of frames: ");
        int totalFrames = scanner.nextInt();
        
        System.out.print("Enter number of sequence bits: ");
        int bits = scanner.nextInt(); 
        
        // 2. DYNAMIC CALCULATIONS
        int windowSize = (int) Math.pow(2, bits - 1); 
        int maxSeq = (int) Math.pow(2, bits);         
        int timeout = 5; 

        System.out.println("\n================================");
        System.out.println("        Selective Repeat Sender");
        System.out.println("================================");
        System.out.println("Window Size = " + windowSize);
        System.out.println("Timeout = " + timeout + " seconds");
        System.out.println("================================\n");

        try (Socket socket = new Socket("localhost", 9876)) {
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            boolean[] acked = new boolean[totalFrames]; 
            int base = 0;       // Oldest unacknowledged frame
            int nextSeqNum = 0; // Next new frame to send

            // This loop handles ANY number of frames you enter
            while (base < totalFrames) {
                
                // Send all frames that fit in the current window
                while (nextSeqNum < base + windowSize && nextSeqNum < totalFrames) {
                    int seq = nextSeqNum % maxSeq; // Dynamic wrapping (0,1,2,3,0,1...)
                    
                    if (nextSeqNum == base) {
                        int end = Math.min(base + windowSize - 1, totalFrames - 1);
                        System.out.println("Sending window: " + base + " to " + end);
                    }
                    
                    System.out.println("Frame " + nextSeqNum + " (Seq " + seq + ") sent");
                    out.println("Frame " + nextSeqNum + " (Seq " + seq + ")");
                    nextSeqNum++;
                }

                // Wait for your input on the Receiver side
                try {
                    socket.setSoTimeout(timeout * 1000); // 5 seconds real timeout
                    String response = in.readLine();
                    if (response == null) break;

                    int seqNum = Integer.parseInt(response.substring(3)); 
                    System.out.println(response + " received");

                    if (response.startsWith("ACK")) {
                        // Mark the specific frame as acknowledged
                        for (int i = base; i < nextSeqNum; i++) {
                            if (i % maxSeq == seqNum) {
                                acked[i] = true;
                                break;
                            }
                        }
                        // Slide window forward
                        while (base < totalFrames && acked[base]) {
                            base++;
                        }
                    } 
                    else if (response.startsWith("NAK")) {
                        // Retransmit the specific frame you said 'n' to
                        for (int i = base; i < nextSeqNum; i++) {
                            if (i % maxSeq == seqNum && !acked[i]) {
                                System.out.println("Retransmitting Frame " + i);
                                out.println("Frame " + i + " (Seq " + (i % maxSeq) + ")");
                                break;
                            }
                        }
                    }
                } 
                catch (SocketTimeoutException e) {
                    // If you take longer than 5 seconds to type y/n, it triggers this
                    System.out.println("Timeout!");
                    for (int i = base; i < nextSeqNum; i++) {
                        if (!acked[i]) {
                            System.out.println("Retransmitting Frame " + i);
                            out.println("Frame " + i + " (Seq " + (i % maxSeq) + ")");
                        }
                    }
                }
            }
            
            System.out.println("\nAll frames sent and acknowledged successfully!");
            out.println("EXIT");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}