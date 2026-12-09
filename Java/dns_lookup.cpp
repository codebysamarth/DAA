#include <iostream>
#include <winsock2.h>
#include <windows.h>
using namespace std;

int main() {
    WSADATA wsa;

    if (WSAStartup(MAKEWORD(2, 2), &wsa) != 0) {
        cout << "Winsock initialization failed." << endl;
        return 1;
    }

    char input[256];

    cout << "Enter URL or IP Address: ";
    cin >> input;

    // Try URL to IP address
    struct hostent *host = gethostbyname(input);

    if (host != NULL) {
        struct in_addr *addr =
            (struct in_addr *)host->h_addr_list[0];

        cout << "IP Address: " << inet_ntoa(*addr) << endl;
    } 
    else {
        // Try IP address to URL
        unsigned long ip = inet_addr(input);

        if (ip != INADDR_NONE) {
            host = gethostbyaddr(
                (char *)&ip, sizeof(ip), AF_INET
            );

            if (host != NULL) {
                cout << "URL/Hostname: "
                     << host->h_name << endl;
            } 
            else {
                cout << "Hostname not found." << endl;
            }
        } 
        else {
            cout << "DNS lookup failed. Check the domain name or network." << endl;
        }
    }

    WSACleanup();
    return 0;
}

// g++ dns_lookup.cpp -o dns_lookup.exe -lws2_32
// .\dns_lookup.exe