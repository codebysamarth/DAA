
import java.net.*;
import java.io.*;

public class UDPFileReceiver {
    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket(5000);
        byte[] buffer = new byte[1500];

        System.out.println("Waiting for sender...");

        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
        socket.receive(packet);

        DataInputStream meta = new DataInputStream(
            new ByteArrayInputStream(packet.getData(), 0, packet.getLength())
        );

        String name = new File(meta.readUTF()).getName();
        long size = meta.readLong();
        int total = meta.readInt();

        System.out.println("Receiving: " + name);

        boolean[] received = new boolean[total];
        int count = 0;

        socket.setSoTimeout(3000);

        RandomAccessFile file = new RandomAccessFile("received_" + name, "rw");
        file.setLength(size);

        while (count < total) {
            try {
                packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                DataInputStream in = new DataInputStream(
                    new ByteArrayInputStream(packet.getData(), 0, packet.getLength())
                );

                int seq = in.readInt();
                int len = in.readInt();
                byte[] data = new byte[len];
                in.readFully(data);

                if (seq >= 0 && seq < total && !received[seq]) {
                    file.seek((long) seq * 1200);
                    file.write(data);
                    received[seq] = true;
                    count++;
                }
            } catch (SocketTimeoutException e) {
                System.out.println("No more packets received.");
                break;
            }
        }

        file.close();
        socket.close();

        System.out.println("Received packets: " + count + "/" + total);
        System.out.println("File saved as received_" + name);
    }
}
