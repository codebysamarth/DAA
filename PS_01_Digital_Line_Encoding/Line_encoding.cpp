#include <iostream>
#include <vector>
#include <string>

using namespace std;

// Function to draw an ASCII graph for the signal
void printGraph(const string& data, const vector<int>& sig) {
    cout << "\nData:  ";
    for (char c : data) cout << "   " << c << "    ";
    cout << "\n       ";
    for (size_t i = 0; i < data.length(); i++) cout << "--------";
    cout << "\n";

    // Top Level (+V)
    cout << "\t";
    for (size_t i = 0; i < sig.size(); i++) {
        if (sig[i] == 1) {
            if (i > 0 && sig[i-1] < 1) cout << "|---";
            else cout << " ---";
        } else {
            if (i > 0 && sig[i-1] == 1) cout << "|   ";
            else cout << "    ";
        }
    }
    cout << "\n";

    // Middle Level (0V)
    cout << " \t";
    for (size_t i = 0; i < sig.size(); i++) {
        if (sig[i] == 0) {
            if (i > 0 && sig[i-1] != 0) cout << "|---";
            else cout << " ---";
        } else {
            if (i > 0 && sig[i-1] == 0) cout << "|   ";
            else if (i > 0 && ((sig[i-1]==1 && sig[i]==-1) || (sig[i-1]==-1 && sig[i]==1))) cout << "|   ";
            else cout << "    ";
        }
    }
    cout << "\n";

    // Bottom Level (-V)
    cout << "\t";
    for (size_t i = 0; i < sig.size(); i++) {
        if (sig[i] == -1) {
            if (i > 0 && sig[i-1] > -1) cout << "|---";
            else cout << " ---";
        } else {
            if (i > 0 && sig[i-1] == -1) cout << "|   ";
            else cout << "    ";
        }
    }
    cout << "\n\n";
}

// 1. Unipolar NRZ (0 is High, 1 is Low)
void unipolarNRZ(const string& bits) {
    vector<int> sig(bits.length() * 2);
    for (size_t i = 0; i < bits.length(); i++) {
        int val = (bits[i] == '0') ? 1 : 0;
        sig[i*2] = val;
        sig[i*2+1] = val;
    }
    cout << "\n--- Unipolar NRZ (0=High, 1=Low) ---";
    printGraph(bits, sig);
}

// 2. Polar NRZ (0 is High, 1 is Low)
void polarNRZ(const string& bits) {
    vector<int> sig(bits.length() * 2);
    for (size_t i = 0; i < bits.length(); i++) {
        int val = (bits[i] == '0') ? 1 : -1;
        sig[i*2] = val;
        sig[i*2+1] = val;
    }
    cout << "\n--- Polar NRZ (0=+V, 1=-V) ---";
    printGraph(bits, sig);
}

// 3. NRZL (Non-Return-to-Zero Level)
void NRZL(const string& data){

    vector<int> sig(data.length() * 2);

    for(size_t i =0;i<data.length();i++){

        int val = (data[i] == '0') ? 1 : -1;

        sig[i * 2] = val;

        sig[i * 2 + 1] = val;

    }

    printGraph(data,sig);

}

// 4. NRZ Inverted (Transition on 1)
void nrzInverted(const string& bits) {
    vector<int> sig(bits.length() * 2);
    int currentState = 1; // Assume initial state is High (+V)
    for (size_t i = 0; i < bits.length(); i++) {
        if (bits[i] == '1') {
            currentState = (currentState == 1) ? -1 : 1; // Transition on 1
        }
        sig[i*2] = currentState;
        sig[i*2+1] = currentState;
    }
    cout << "\n--- NRZ Inverted (Transition on 1) ---";
    printGraph(bits, sig);
}

// 5. Bipolar (Pseudoternary: 0 alternates, 1=0V)
void bipolarAMI(const string& bits) {
    vector<int> sig(bits.length() * 2);
    int lastVoltage = -1; 
    for (size_t i = 0; i < bits.length(); i++) {
        if (bits[i] == '0') {
            lastVoltage = (lastVoltage == 1) ? -1 : 1;
            sig[i*2] = lastVoltage;
            sig[i*2+1] = lastVoltage;
        } else {
            sig[i*2] = 0;
            sig[i*2+1] = 0;
        }
    }
    cout << "\n--- Bipolar Pseudoternary (0 alternates, 1=0V) ---";
    printGraph(bits, sig);
}

// 6. Standard Manchester (0=High->Low, 1=Low->High)
void manchester(const string& bits) {
    vector<int> sig(bits.length() * 2);
    for (size_t i = 0; i < bits.length(); i++) {
        if (bits[i] == '0') {
            sig[i*2] = 1;     // High to Low
            sig[i*2+1] = -1;
        } else {
            sig[i*2] = -1;    // Low to High
            sig[i*2+1] = 1;
        }
    }
    cout << "\n--- Standard Manchester (0=High->Low, 1=Low->High) ---";
    printGraph(bits, sig);
}

// 7. Differential Manchester (Inversion/Transition on 0)
void diffManchester(const string& bits) {
    vector<int> sig(bits.length() * 2);
    int currentState = 1; // Assume previous bit ended High
    
    for (size_t i = 0; i < bits.length(); i++) {
        if (bits[i] == '0') {
            currentState = (currentState == 1) ? -1 : 1; // Inversion at start for 0
        }
        sig[i*2] = currentState;
        
        currentState = (currentState == 1) ? -1 : 1;     // Always transition in the middle
        sig[i*2+1] = currentState;
    }
    cout << "\n--- Differential Manchester (Inversion on 0) ---";
    printGraph(bits, sig);
}

int main() {
    string bits;
    cout << "Enter binary sequence (e.g., 010011): ";
    cin >> bits;
    
    for(char c : bits) {
        if(c != '0' && c != '1') {
            cout << "Error: Only binary values (0 or 1) are accepted.\n";
            return 1;
        }
    }

    int choice;
    do {
        cout << "=================================\n";
        cout << "  Digital Line Encoding Menu \n";
        cout << "=================================\n";
        cout << "1. Unipolar NRZ\n";
        cout << "2. Polar NRZ\n";
        cout << "3. NRZL (Non-Return-to-Zero Level)\n";
        cout << "4. NRZ Inverted (Transition on 1)\n";
        cout << "5. Bipolar (Pseudoternary)\n";
        cout << "6. Manchester\n";
        cout << "7. Differential Manchester (Inversion on 0)\n";
        cout << "8. Enter new binary sequence\n";
        cout << "0. Exit\n";
        cout << "---------------------------------\n";
        cout << "Select an option: ";
        cin >> choice;

        switch(choice) {
            case 1: unipolarNRZ(bits); break;
            case 2: polarNRZ(bits); break;
            case 3: NRZL(bits); break;
            case 4: nrzInverted(bits); break;
            case 5: bipolarAMI(bits); break;
            case 6: manchester(bits); break;
            case 7: diffManchester(bits); break;
            case 8: 
                cout << "Enter new binary sequence: ";
                cin >> bits;
                break;
            case 0: cout << "Exiting...\n"; break;
            default: cout << "Invalid choice. Please try again.\n";
        }
    } while(choice != 0);

    return 0;
}