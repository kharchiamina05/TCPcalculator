// compile: gcc calc_client.c -o calc_client
// run: ./calc_client <host> <port>

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <netdb.h>

int main(int argc, char *argv[]) {
    if (argc < 3) {
        fprintf(stderr, "Usage: %s <host> <port>\n", argv[0]);
        return 1;
    }
    char *host = argv[1];
    char *port = argv[2];
    struct addrinfo hints, *res;
    int sockfd;
    char buf[1024];

    memset(&hints, 0, sizeof hints);
    hints.ai_family = AF_UNSPEC;
    hints.ai_socktype = SOCK_STREAM;
    if (getaddrinfo(host, port, &hints, &res) != 0) {
        perror("getaddrinfo");
        return 1;
    }
    sockfd = socket(res->ai_family, res->ai_socktype, res->ai_protocol);
    if (sockfd < 0) { perror("socket"); return 1; }
    if (connect(sockfd, res->ai_addr, res->ai_addrlen) < 0) { perror("connect"); return 1; }
    freeaddrinfo(res);

    char n1[100], n2[100], op[10];
    printf("NUMBER: "); fgets(n1, sizeof n1, stdin);
    printf("NUMBER: "); fgets(n2, sizeof n2, stdin);
    printf("OPERATOR: "); fgets(op, sizeof op, stdin);

    // remove newline
    n1[strcspn(n1, "\n")] = 0;
    n2[strcspn(n2, "\n")] = 0;
    op[strcspn(op, "\n")] = 0;

    snprintf(buf, sizeof buf, "NUMBER:%s\n", n1);
    send(sockfd, buf, strlen(buf), 0);
    snprintf(buf, sizeof buf, "NUMBER:%s\n", n2);
    send(sockfd, buf, strlen(buf), 0);
    snprintf(buf, sizeof buf, "OPERATOR:%s\n", op);
    send(sockfd, buf, strlen(buf), 0);

    // receive response
    int n = recv(sockfd, buf, sizeof buf - 1, 0);
    if (n > 0) {
        buf[n] = 0;
        printf("RESULT: %s\n", buf);
    } else {
        printf("No response or connection closed.\n");
    }
    close(sockfd);
    return 0;
}