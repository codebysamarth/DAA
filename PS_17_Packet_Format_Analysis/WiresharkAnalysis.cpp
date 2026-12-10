#include <iostream>
#include <fstream>
#include <sstream>
#include <string>
#include <map>
#include <iomanip>
using namespace std;

int main() {
    ifstream file("wire.csv");

    if (!file.is_open()) {
        cout << "Error opening CSV file!" << endl;
        return 1;
    }

    string line;
    map<string, int> protocolCount;
    int total = 0;

    // Skip header
    getline(file, line);

    while (getline(file, line)) {
        stringstream ss(line);
        string column;
        string protocol;

        // Read 5th column
        for (int i = 0; i <= 4; i++) {
            if (!getline(ss, column, ','))
                break;

            if (i == 4) {
                protocol = column;

                if (!protocol.empty() && protocol.front() == '"')
                    protocol.erase(0, 1);

                if (!protocol.empty() && protocol.back() == '"')
                    protocol.pop_back();

                protocolCount[protocol]++;
                total++;
            }
        }
    }

    file.close();

    cout << "\nProtocol-wise Count and Percentage:\n";
    cout << "-----------------------------------\n";

    cout << left << setw(20) << "Protocol"
         << setw(15) << "Count"
         << "Percentage\n";

    cout << "-----------------------------------\n";

    for (auto p : protocolCount) {
        double percentage = (p.second * 100.0) / total;

        cout << left << setw(20) << p.first
             << setw(15) << p.second
             << fixed << setprecision(2)
             << percentage << "%\n";
    }

    cout << "-----------------------------------\n";
    cout << "Total Packets: " << total << endl;

    return 0;
}