#include<iostream>
#include<string>
using namespace std;

int main(){

    int i, j;
    string CRC, data, divisor, received;

    cout << "Enter the data : ";
    cin >> data;

    cout << "\nEnter the divisior : ";
    cin >> divisor;

    int n = data.length();
    int m = divisor.length();

    string temp = data + string(m-1, '0');

    for(i = 0; i <= temp.length()-m; i++){
        if(temp[i] == '1'){
            for(j = 0; j < m; j++){
                temp[i+j] = (temp[i+j] == divisor[j]) ? '0' : '1';
            }
        }
    } 

    CRC = temp.substr(n, m-1);

    string transmitted = data + CRC;

    cout << "\n-----Sender Side-----";
    cout << "\nCRC = " << CRC << "\n";
    cout << "Transmitted Data : " << transmitted << "\n";

    cout << "\nEnter the received data : ";
    cin >> received;

    string check = received;

    for(i = 0; i <= check.length()-m; i++){
        if(check[i] == '1'){
            for(j = 0; j < m; j++){
                check[i+j] = (check[i+j] == divisor[j]) ? '0' : '1';
            }
        }
    }

    string remainder = check.substr(check.length() - (m-1));

    cout << "\nRemainder = " << remainder << "\n";

    bool error = false;

    for(char bit : remainder){
        if(bit == '1'){
            error = true;
            break;
        }
    }

    if(error){
        cout << "Error Detected!" << "\n";
    }
    else{
        cout << "No error detected!" << "\n";
    }

    return 0;
}









#include<iostream>
#include<string>
using namespace std;

int main(){
    int i, j;
    string data, divisor, CRC, transmitted, temp, check, received;

    cout << "Enter the data : ";
    cin >> data;

    cout << "Enter the divisor : ";
    cin >> divisor;

    int n = data.length();
    int m = divisor.length();

    temp = data + string(m-1, '0');

    for(i = 0; i <= temp.length()-m; i++){
        if(temp[i] == '1'){
            for(j = 0; j < m; j++){
                temp[i+j] = (temp[i+j] == divisor[j]) ? '0' : '1';
            }
        }
    }

    CRC = temp.substr(n, m-1);
    transmitted = data + CRC;


    cout << "Enter the received : ";
    cin >> received;

    check = received;

    for(i = 0; i <= check.length()-m; i++){
        if(check[i] == '1'){
            for(j = 0; j < m; j++){
                check[i+j] = (check[i+j] == divisor[j]) ? '0' : 1;
            }
        }
    }

    string remainder = check.substr(che)

    return 0;
}