
import java.io.*;
import java.net.*;
import java.util.*;

class AudioSender {
    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter audio file path: ");
        File file = new File(sc.nextLine().trim());

        String name = file.getName().toLowerCase();

        if (!file.exists() || !file.isFile() ||
            !(name.endsWith(".mp3") || name.endsWith(".wav") ||
              name.endsWith(".aac") || name.endsWith(".m4a") ||
              name.endsWith(".ogg") || name.endsWith(".flac"))) {

            System.out.println("Invalid audio file!");
            return;
        }

        Socket s = new Socket("localhost", 7100);

        DataOutputStream out = new DataOutputStream(s.getOutputStream());
        FileInputStream in = new FileInputStream(file);

        out.writeUTF(file.getName());
        out.writeLong(file.length());

        byte[] buffer = new byte[8192];
        int count;

        while ((count = in.read(buffer)) != -1)
            out.write(buffer, 0, count);

        out.flush();

        System.out.println("Audio sent successfully!");

        in.close();
        s.close();
    }
}
