
#include <iostream>
#include <iomanip>
#include <sstream>
#include <vector>
#include <string>
using namespace std;

unsigned int get16(vector<unsigned char>& p, int i) {
    return (p[i] << 8) | p[i + 1];
}

unsigned int get32(vector<unsigned char>& p, int i) {
    return ((unsigned int)p[i] << 24) |
           ((unsigned int)p[i + 1] << 16) |
           ((unsigned int)p[i + 2] << 8) |
           p[i + 3];
}

string mac(vector<unsigned char>& p, int start) {
    stringstream s;
    for (int i = 0; i < 6; i++) {
        if (i) s << ":";
        s << hex << setw(2) << setfill('0')
          << (int)p[start + i];
    }
    return s.str();
}

string ip(vector<unsigned char>& p, int start) {
    stringstream s;
    s << dec;
    for (int i = 0; i < 4; i++) {
        if (i) s << ".";
        s << (int)p[start + i];
    }
    return s.str();
}

int main() {
    vector<unsigned char> p;
    string value;

    cout << "Enter packet bytes in hexadecimal.\n";
    cout << "Example: 00 11 22 33 44 55 AA BB CC DD EE FF "
            "08 00 45 00 00 28 12 34 40 00 40 06 00 00 "
            "C0 A8 01 02 C0 A8 01 03 "
            "00 50 1F 90 00 00 00 01 00 00 00 00 "
            "50 02 20 00 00 00 00 00\n\n";

    cout << "Enter bytes: ";

    while (cin >> value) {
        unsigned int byteValue;
        stringstream ss;
        ss << hex << value;

        if (!(ss >> byteValue) || byteValue > 255) {
            cout << "Invalid hexadecimal byte: " << value << endl;
            return 1;
        }

        p.push_back((unsigned char)byteValue);
    }

    if (p.size() < 14) {
        cout << "Invalid packet: Ethernet header is incomplete.\n";
        return 1;
    }

    cout << "\n===== ETHERNET HEADER =====\n";
    cout << "Destination MAC: " << mac(p, 0) << endl;
    cout << "Source MAC     : " << mac(p, 6) << endl;

    unsigned int type = get16(p, 12);
    cout << "EtherType      : 0x" << hex << type << dec << endl;

    if (type == 0x0806) {
        cout << "Protocol       : ARP (not IP)\n";
        return 0;
    }

    if (type != 0x0800) {
        cout << "This program supports Ethernet II with IPv4 only.\n";
        return 0;
    }

    if (p.size() < 34) {
        cout << "Incomplete IPv4 header.\n";
        return 1;
    }

    int offset = 14;
    int version = p[offset] >> 4;
    int ihl = (p[offset] & 0x0F) * 4;

    if (version != 4 || ihl < 20 || p.size() < offset + ihl) {
        cout << "Invalid or incomplete IPv4 header.\n";
        return 1;
    }

    cout << "\n===== IP HEADER =====\n";
    cout << "Version        : " << version << endl;
    cout << "Header Length  : " << ihl << " bytes\n";
    cout << "Total Length   : " << get16(p, offset + 2) << " bytes\n";
    cout << "Identification : " << get16(p, offset + 4) << endl;
    cout << "TTL            : " << (int)p[offset + 8] << endl;

    unsigned int protocol = p[offset + 9];
    cout << "Protocol       : " << protocol;

    if (protocol == 6) cout << " (TCP)\n";
    else if (protocol == 17) cout << " (UDP)\n";
    else cout << " (Other)\n";

    cout << "Source IP      : " << ip(p, offset + 12) << endl;
    cout << "Destination IP : " << ip(p, offset + 16) << endl;

    int transport = offset + ihl;

    if (protocol == 6) {
        cout << "\n===== TCP HEADER =====\n";

        if (p.size() < (size_t)(transport + 20)) {
            cout << "Incomplete TCP header.\n";
            return 1;
        }

        int tcpLength = ((p[transport + 12] >> 4) & 0x0F) * 4;

        if (tcpLength < 20 || p.size() < (size_t)(transport + tcpLength)) {
            cout << "Invalid or incomplete TCP header.\n";
            return 1;
        }

        cout << "Source Port      : " << get16(p, transport) << endl;
        cout << "Destination Port : " << get16(p, transport + 2) << endl;
        cout << "Sequence Number  : " << get32(p, transport + 4) << endl;
        cout << "Acknowledgment   : " << get32(p, transport + 8) << endl;
        cout << "Header Length    : " << tcpLength << " bytes\n";

        unsigned char flags = p[transport + 13];
        cout << "Flags            : ";

        if (flags & 0x02) cout << "SYN ";
        if (flags & 0x10) cout << "ACK ";
        if (flags & 0x01) cout << "FIN ";
        if (flags & 0x04) cout << "RST ";
        if (flags & 0x08) cout << "PSH ";
        if (flags & 0x20) cout << "URG ";
        cout << endl;

    } else if (protocol == 17) {
        cout << "\n===== UDP HEADER =====\n";

        if (p.size() < (size_t)(transport + 8)) {
            cout << "Incomplete UDP header.\n";
            return 1;
        }

        cout << "Source Port      : " << get16(p, transport) << endl;
        cout << "Destination Port : " << get16(p, transport + 2) << endl;
        cout << "UDP Length       : " << get16(p, transport + 4) << " bytes\n";
        cout << "Checksum         : 0x" << hex
             << get16(p, transport + 6) << dec << endl;

    } else {
        cout << "\nNo TCP or UDP header to analyze.\n";
    }

    cout << "\nPacket analysis completed.\n";
    return 0;
}
