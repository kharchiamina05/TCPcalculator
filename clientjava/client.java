package clientjava;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class client {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java client <host> <port>");
            return;
        }
        String host = args[0];
        int port = Integer.parseInt(args[1]);

        try (Socket socket = new Socket(host, port);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            Scanner sc = new Scanner(System.in)) {

            System.out.print("NUMBER: ");
            String n1 = sc.nextLine().trim();
            System.out.print("NUMBER: ");
            String n2 = sc.nextLine().trim();
            System.out.print("OPERATOR: ");
            String op = sc.nextLine().trim();

            out.println("NUMBER:" + n1);
            out.println("NUMBER:" + n2);
            out.println("OPERATOR:" + op);

            String response = in.readLine();
            if (response != null) {
                System.out.println("RESULT: " + response);
            } else {
                System.out.println("No response from server.");
            }

        } catch (IOException e) {
            System.err.println("Network error: " + e.getMessage());
        }
    }
}