
import java.io.*;
import java.net.*;

class AudioReceiver {
    public static void main(String[] args) throws Exception {

        ServerSocket ss = new ServerSocket(7100);
        System.out.println("Waiting for sender...");

        Socket s = ss.accept();

        DataInputStream in = new DataInputStream(s.getInputStream());

        String name = new File(in.readUTF()).getName();
        long size = in.readLong();

        String n = name.toLowerCase();

        if (!(n.endsWith(".mp3") || n.endsWith(".wav") ||
              n.endsWith(".aac") || n.endsWith(".m4a") ||
              n.endsWith(".ogg") || n.endsWith(".flac"))) {
            System.out.println("Invalid audio file!");
            s.close();
            ss.close();
            return;
        }

        FileOutputStream out = new FileOutputStream("received_" + name);

        byte[] buffer = new byte[8192];
        long received = 0;
        int count;

        while (received < size) {
            count = in.read(buffer, 0,
                    (int)Math.min(buffer.length, size - received));

            if (count == -1) break;

            out.write(buffer, 0, count);
            received += count;
        }

        out.close();
        s.close();
        ss.close();

        if (received == size)
            System.out.println("Audio received: " + name);
        else
            System.out.println("Transfer incomplete!");
    }
}
