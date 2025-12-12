package serverjava;

import java.io.*;
import java.net.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class server {
    private static final String LOG_FILE = "logs/server.log";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) throws IOException {
        int port = 12345;
        if (args.length > 0) port = Integer.parseInt(args[0]);

        // create logs folder if needed
        new File("logs").mkdirs();

        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("Server started on port " + port);

        while (true) {
            Socket client = serverSocket.accept();
            new Thread(new ClientHandler(client)).start();
        }
    }

    private static synchronized void appendLog(String line) {
        try (FileWriter fw = new FileWriter(LOG_FILE, true);
            BufferedWriter bw = new BufferedWriter(fw);
            PrintWriter out = new PrintWriter(bw)) {
            out.println(line);
        } catch (IOException e) {
            System.err.println("Log error: " + e.getMessage());
        }
    }

    private static class ClientHandler implements Runnable {
        private Socket sock;
        ClientHandler(Socket s) { this.sock = s; }

        public void run() {
            String clientAddr = sock.getRemoteSocketAddress().toString();
            try (BufferedReader in = new BufferedReader(new InputStreamReader(sock.getInputStream()));
                PrintWriter out = new PrintWriter(sock.getOutputStream(), true)) {

                // Read 3 lines (protocol)
                String line1 = in.readLine();
                String line2 = in.readLine();
                String line3 = in.readLine();

                String time = "[" + LocalDateTime.now().format(FMT) + "]";
                if (line1 == null || line2 == null || line3 == null) {
                    String err = time + " Error from " + clientAddr + " : Incomplete request";
                    appendLog(err);
                    out.println("ERROR:Incomplete request");
                    return;
                }

                // Validate format
                if (!line1.startsWith("NUMBER:") || !line2.startsWith("NUMBER:") || !line3.startsWith("OPERATOR:")) {
                    String err = time + " Error from " + clientAddr + " : Invalid format";
                    appendLog(err);
                    out.println("ERROR:Invalid format");
                    return;
                }

                String v1s = line1.substring(7).trim();
                String v2s = line2.substring(7).trim();
                String ops = line3.substring(9).trim();

                double a, b;
                try {
                    a = Double.parseDouble(v1s);
                    b = Double.parseDouble(v2s);
                } catch (NumberFormatException e) {
                    String err = time + " Error from " + clientAddr + " : Invalid number format (" + v1s + ", " + v2s + ")";
                    appendLog(err);
                    out.println("ERROR:Invalid number format");
                    return;
                }

                double result;
                switch (ops) {
                    case "+":
                        result = a + b; break;
                    case "-":
                        result = a - b; break;
                    case "*":
                    case "x":
                        result = a * b; break;
                    case "/":
                        if (b == 0) {
                            String err = time + " Error from " + clientAddr + " : Division by zero";
                            appendLog(err);
                            out.println("ERROR:Division by zero");
                            return;
                        }
                        result = a / b; break;
                    default:
                        String err = time + " Error from " + clientAddr + " : Unknown operator " + ops;
                        appendLog(err);
                        out.println("ERROR:Unknown operator");
                        return;
                }

                String resLine = String.valueOf(result);
                out.println("RESULT:" + resLine);

                String log = time + " Received from " + clientAddr + " : " + a + " " + ops + " " + b + " -> Result: " + result;
                appendLog(log);

            } catch (IOException e) {
                System.err.println("Client handler error: " + e.getMessage());
            } finally {
                try { sock.close(); } catch (IOException ignored) {}
            }
        }
    }
}