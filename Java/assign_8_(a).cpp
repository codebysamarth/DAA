//g++ "assign_8_(a).cpp" -o "assign_8_a"
// .\assign_8_a.exe

#include <iostream>
#include <fstream>
#include <sstream>
#include <string>
#include <map>
using namespace std;

int main() {
    ifstream file("C:\\Users\\ADMIN\\OneDrive\\Documents\\wire_analyze.csv");

    if (!file.is_open()) {
        cout << "Error opening CSV file!" << endl;
        return 1;
    }

    string line;
    map<string, int> protocolCount;

    // Skip header
    getline(file, line);

    while (getline(file, line)) {
        stringstream ss(line);
        string column;
        string protocol;

        // Read columns until the 5th column
        for (int i = 0; i <= 4; i++) {
            if (!getline(ss, column, ',')) {
                break;
            }

            if (i == 4) {
                protocol = column;

                // Remove quotation marks
                if (!protocol.empty() && protocol.front() == '"') {
                    protocol.erase(0, 1);
                }

                if (!protocol.empty() && protocol.back() == '"') {
                    protocol.pop_back();
                }

                protocolCount[protocol]++;
            }
        }
    }

    file.close();

    cout << "\nProtocol-wise Count:\n";
    cout << "--------------------\n";

    for (auto p : protocolCount) {
        cout << p.first << " = " << p.second << endl;
    }

    return 0;
}







