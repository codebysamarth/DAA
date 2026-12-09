#include <iostream>
#include <string>
using namespace std;

// 1. XOR Operation (One-liner inside loop)
string xor_op(string a, string b) {
    string res = "";
    // Start at 1 to drop the MSB
    for (int i = 1; i < a.length(); i++) {
        res += (a[i] == b[i]) ? "0" : "1";
    }
    return res;
}

// 2. Division Logic (Drastically shortened)
string divide(string div, string gen) {
    int pick = gen.length();
    string tmp = div.substr(0, pick);
    string zeros(pick, '0'); // Create a string of all zeros once
    
    // Loop until we pull down all bits
    while (pick < div.length()) {
        // XOR with generator if MSB is 1, else XOR with zeros. Then append next bit.
        tmp = xor_op(tmp, (tmp[0] == '1' ? gen : zeros)) + div[pick++];
    }
    
    // Final XOR for the last remaining chunk
    return xor_op(tmp, (tmp[0] == '1' ? gen : zeros));
}

// 3. Sender Side (Simplified string appending)
void sender(string data, string gen, string &codeword) {
    // Append (Generator Length - 1) zeros
    string app_data = data + string(gen.length() - 1, '0'); 
    
    string crc = divide(app_data, gen);
    codeword = data + crc;
    
    cout << "\n[Sender] Data: " << data << " | CRC: " << crc << " | Codeword: " << codeword << "\n";
}

// 4. Receiver Side (Replaced loop with .find)
void receiver(string code, string gen) {
    string rem = divide(code, gen);
    cout << "[Receiver] Remainder: " << rem << "\n";
    
    // If we find even a single '1' in the remainder, there is an error
    if (rem.find('1') != string::npos) {
        cout << "=> [X] ERROR DETECTED!\n";
    } else {
        cout << "=> [V] SUCCESS! NO ERROR.\n";
    }
}

int main() {
    string data, gen, codeword;
    
    cout << "Enter Data: "; cin >> data;
    cout << "Enter Generator: "; cin >> gen;
    
    sender(data, gen, codeword);
    
    char choice;
    cout << "\nEnter custom codeword to simulate error? (y/n): "; cin >> choice;
    
    if (choice == 'y' || choice == 'Y') {
        cout << "Enter Codeword: "; cin >> codeword;
    }
    
    receiver(codeword, gen);
    
    return 0;
}