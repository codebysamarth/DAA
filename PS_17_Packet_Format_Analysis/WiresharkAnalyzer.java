
import java.util.*;

public class WiresharkAnalyzer {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String hex = "";

        System.out.println("Paste Hex Stream (type END):");

        while (true) {
            String s = sc.nextLine();
            if (s.equalsIgnoreCase("END")) break;
            hex += s.replaceAll("\\s+", "");
        }

        int n = hex.length() / 2;
        int[] p = new int[n];

        for (int i = 0; i < n; i++)
            p[i] = Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);

        if (n < 34) {
            System.out.println("Invalid packet!");
            return;
        }

        // Ethernet Header
        System.out.println("\n--- ETHERNET HEADER ---");

        System.out.printf("Destination MAC: %02X:%02X:%02X:%02X:%02X:%02X\n",
            p[0],p[1],p[2],p[3],p[4],p[5]);

        System.out.printf("Source MAC: %02X:%02X:%02X:%02X:%02X:%02X\n",
            p[6],p[7],p[8],p[9],p[10],p[11]);

        int type = (p[12] << 8) | p[13];
        System.out.printf("EtherType: 0x%04X\n", type);

        if (type != 0x0800) {
            System.out.println("Not an IPv4 packet!");
            return;
        }

        // IP Header
        int ip = 14;
        int ihl = (p[ip] & 15) * 4;
        int protocol = p[ip + 9];

        System.out.println("\n--- IP HEADER ---");

        System.out.println("Version: " + (p[ip] >> 4));
        System.out.println("Header Length: " + ihl);
        System.out.println("TTL: " + p[ip + 8]);

        System.out.println("Source IP: " +
            p[ip+12]+"."+p[ip+13]+"."+p[ip+14]+"."+p[ip+15]);

        System.out.println("Destination IP: " +
            p[ip+16]+"."+p[ip+17]+"."+p[ip+18]+"."+p[ip+19]);

        System.out.println("Protocol Number: " + protocol);

        int t = ip + ihl;

        // TCP Header
        if (protocol == 6) {
            System.out.println("\n--- TCP HEADER ---");

            System.out.println("Source Port: " + ((p[t]<<8)|p[t+1]));
            System.out.println("Destination Port: " + ((p[t+2]<<8)|p[t+3]));

            int flags = p[t+13];

            System.out.println("SYN: " + ((flags & 2) != 0));
            System.out.println("ACK: " + ((flags & 16) != 0));
            System.out.println("FIN: " + ((flags & 1) != 0));
            System.out.println("RST: " + ((flags & 4) != 0));
            System.out.println("PSH: " + ((flags & 8) != 0));
        }

        // UDP Header
        else if (protocol == 17) {
            System.out.println("\n--- UDP HEADER ---");

            System.out.println("Source Port: " + ((p[t]<<8)|p[t+1]));
            System.out.println("Destination Port: " + ((p[t+2]<<8)|p[t+3]));
            System.out.println("UDP Length: " + ((p[t+4]<<8)|p[t+5]));
        }

        else if (protocol == 1)
            System.out.println("\nICMP Packet Detected");

        else
            System.out.println("\nOther Protocol");
    }
}
