
#include <iostream>
#include <vector>
#include <string>
using namespace std;

vector<int> encode(string data) {
    vector<int> c(8, 0);

    c[7] = data[0]-'0';
    c[6] = data[1]-'0';
    c[5] = data[2]-'0';
    c[3] = data[3]-'0';

    c[1] = c[3] ^ c[5] ^ c[7];
    c[2] = c[3] ^ c[6] ^ c[7];
    c[4] = c[5] ^ c[6] ^ c[7];

    return vector<int>(c.begin()+1, c.end());
}

void decode(vector<int> rec) {
    vector<int> r(8, 0);

    for (int i = 0; i < 7; i++)
        r[i+1] = rec[i];

    int s1 = r[1]^r[3]^r[5]^r[7];
    int s2 = r[2]^r[3]^r[6]^r[7];
    int s4 = r[4]^r[5]^r[6]^r[7];

    int err = s4*4 + s2*2 + s1;

    cout << "Syndrome: " << s4 << s2 << s1 << endl;

    if (err == 0)
        cout << "No error detected!\n";
    else {
        cout << "Error at position: " << err << endl;
        r[err] ^= 1;
        cout << "Error corrected!\n";
    }

    cout << "Original Data: "
         << r[7] << r[6] << r[5] << r[3] << endl;
}

int main() {
    string data;
    int pos;

    cout << "Enter 4-bit data: ";
    cin >> data;

    if (data.length() != 4 || data.find_first_not_of("01") != string::npos) {
        cout << "Invalid input!";
        return 0;
    }

    vector<int> code = encode(data);

    cout << "Encoded Codeword: ";
    for (int b : code) cout << b;
    cout << endl;

    cout << "Enter error position (1-7, 0 for no error): ";
    cin >> pos;

    if (pos >= 1 && pos <= 7)
        code[pos-1] ^= 1;

    cout << "Received Codeword: ";
    for (int b : code) cout << b;
    cout << endl;

    decode(code);

    return 0;
}
