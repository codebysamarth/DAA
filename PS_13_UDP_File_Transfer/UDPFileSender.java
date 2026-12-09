
import java.net.*;
import java.io.*;
import java.util.*;

public class UDPFileSender {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter receiver IP: ");
        InetAddress ip = InetAddress.getByName(sc.nextLine());

        System.out.print("Enter file path: ");
        File file = new File(sc.nextLine());

        if (!file.exists() || !file.isFile()) {
            System.out.println("File not found!");
            return;
        }

        DatagramSocket socket = new DatagramSocket();

        int PORT = 5000;
        int CHUNK = 1200;
        long size = file.length();
        int total = (int) ((size + CHUNK - 1) / CHUNK);

        ByteArrayOutputStream mb = new ByteArrayOutputStream();
        DataOutputStream meta = new DataOutputStream(mb);

        meta.writeUTF(file.getName());
        meta.writeLong(size);
        meta.writeInt(total);

        byte[] m = mb.toByteArray();
        socket.send(new DatagramPacket(m, m.length, ip, PORT));

        FileInputStream fis = new FileInputStream(file);
        int seq = 0;
        byte[] data;

        while ((data = fis.readNBytes(CHUNK)).length > 0) {
            ByteArrayOutputStream pb = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(pb);

            out.writeInt(seq++);
            out.writeInt(data.length);
            out.write(data);

            byte[] packet = pb.toByteArray();
            socket.send(new DatagramPacket(packet, packet.length, ip, PORT));
        }

        fis.close();
        socket.close();

        System.out.println("File sent using UDP!");
    }
}
