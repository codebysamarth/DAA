#include<iostream>
using namespace std;

int main() {
    string data, received;

    cout<<"Enter the sender side : ";
    cin>>data;

    int m = data.length();
    int r = 0;

    while((1<<r) < m+r+1) {
        r++;
    }
    
    int n = m + r;
    int h[20] = {0};
    int j = 0;

    for(int i=1;i<=n;i++) {
        if((i & (i-1)) != 0) {
            h[i] = data[j] - '0';
            j++;
        }
    }

    for(int p=0;p<r;p++) {
        int pos = 1<<p;
        int parity = 0;
        for(int i=1;i<=n;i++) {
            if((i & pos) != 0) {
                parity = parity ^ h[i];
            }
        }
        h[pos] = parity;
    }

    cout<<"\nHamming Code Sent = ";
    for(int i=1;i<=n;i++) {
        cout<<h[i];
    }

    cout<<"\nEnter the received side : ";
    cin>>received;

    int  error = 0;
    for(int p=0;p<r;p++) {
        int pos = 1<<p;
        int parity = 0;
        for(int i=1;i<=n;i++) {
            if((i & pos) != 0) {
                parity = parity ^ (received[i-1] - '0');
            }
        }
        if(parity != 0) {
            error = error + pos;
        }
    }

    if(error == 0) {
        cout<<"\nNo Error Detected"<<endl;
    }
    else {
        cout<<"\nError detected at position "<<error<<endl;
        if(received[error-1] == '1') {
            received[error-1] = '0';
        }
        else {
            received[error-1] = '1';
        }
        cout<<"\nCorrected code = "<<received<<endl;
    }

    string original = "";
    for(int i=1;i<=n;i++) {
        if((i & (i-1)) != 0) {
            original += received[i-1];
        }
    }

    cout<<"\nOriginal Data = "<<original<<endl;
}







#include<iostream>
using namespace std;

int main(){

    int i, j, p;
    string data, received;
    
    cout << "Enter the data : ";
    cin >> data;

    int m = data.length();
    int r = 0;

    while((1 << r) < m+r+1){
        r++;
    }

    int n = m+r;
    int h[20] = {0};
    j = 0;

    for(i = 1; i <= n; i++){
        if((i & (i-1)) != 0){
            h[i] = data[j] - '0';
            j++;
        }
    }

    for(p = 0; p < r; p++){
       int pos = 1 << p;
       int parity = 0;

       for(i = 1; i <= n; i++){
           if((i & pos) != 0){
              parity = parity ^ h[i];
           }
       }
       h[pos] = parity;
    }

    cout << "\nThe hamming code : ";
    for(i = 1; i <= n; i++){
        cout << h[i];
    }

    int error = 0;
    cout << "Enter the received : ";
    for(p = 0; p < r; p++){
        int pos = 1 << p;
        int parity = 0;

        for(i = 1; i <= n; i++){
            if((i & pos) != 0){
                parity = parity ^ (received[i-1] - '0');
            }
        }
        if(parity != 0){
            error = error + pos;
        }
    }

    if(error == 0){
        cout << "No error detected";
    }
    else{
        cout << "Error occured at position : " << error;

        if(received[error - 1] != 0){
            received[error - 1] = 1;
        }
        else{
            received[error - 1] = 0;
        }

        cout << "corrected code : " <<  received;
    }

    string original = "";
    for(i = 1; i <= n; i++){
        if((i & (i-1)) != 0){
            original += received[i-1];
        }
    }
    



    return 0;
}