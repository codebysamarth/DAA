#include<iostream>
#include<string>
using namespace std;

int main() {

    string data, divisor;
    string received;

    cout<<"Enter the data : ";
    cin>>data;

    cout<<"\nEnter the divisor : ";
    cin>>divisor;

    int n = data.length();
    int m = divisor.length();

    string temp = data;
    for(int i=0;i<m-1;i++) {
        temp += '0';
    }

    for(int i=0;i<n;i++) {
        if(temp[i] == '1') {
            for(int j=0;j<m;j++) {
                if(temp[i+j] == divisor[j]) {
                    temp[i+j] = '0';
                }
                else {
                    temp[i+j] = '1';
                }
            }
        }
    }

    string crc = temp.substr(n, m-1);
    cout<<"\nCRC Remainder : "<<crc;

    string transmitted = data + crc;
    cout<<"\nTransmitted data : "<<transmitted<<endl;

    cout<<"Enter the received data : ";
    cin>>received;

    for(int i=0;i<n;i++) {
        if(received[i] == '1') {
            for(int j=0;j<m;j++) {
                if(received[i+j] == divisor[j]) {
                    received[i+j] = '0';
                }
                else {
                    received[i+j] = '1';
                }
            }
        }
    }

    bool error = false;

    for(int i=n;i<n+m-1;i++) {
        if(received[i] == '1') {
            error = true;
            break;
        }
    }

    cout<<"\nReceived data : "<<received;

    if(error) {
        cout<<"\nError Detected";
    }
    else {
        cout<<"\nNo Error Detected";
    }

    return 0;
}












