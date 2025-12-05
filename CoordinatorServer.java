import java.io.*;
import java.net.*;
import java.util.*;

public class CoordinatorServer {

    static List<InetSocketAddress> libraryServers = new ArrayList<>();

    public static void main(String[] args) throws Exception {

        // Par défaut deux serveurs
        libraryServers.add(new InetSocketAddress("localhost", 6001));
        libraryServers.add(new InetSocketAddress("localhost", 6002));

        ServerSocket serverSocket = new ServerSocket(5000);
        System.out.println("Coordinator Server running on port 5000");

        while (true) {
            Socket client = serverSocket.accept();
            new ClientHandler(client).start();
        }
    }

    static class ClientHandler extends Thread {
        Socket client;

        ClientHandler(Socket c) {
            this.client = c;
        }

        public void run() {
            try {
                BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
                PrintWriter out = new PrintWriter(client.getOutputStream(), true);

                String request = in.readLine();
                if (request == null) return;

                // SEARCH
                if (request.startsWith("search")) {
                    StringBuilder result = new StringBuilder();

                    for (InetSocketAddress lib : libraryServers) {
                        try {
                            Socket s = new Socket(lib.getHostName(), lib.getPort());
                            PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
                            BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));

                            pw.println(request);
                            result.append(br.readLine()).append("\n");
                            s.close();

                        } catch (Exception e) {
                            result.append("[Server ").append(lib.getPort()).append(" offline]\n");
                        }
                    }

                    out.println(result.toString());
                }

                // LEASE / RETURN
                else if (request.startsWith("lease") || request.startsWith("return")) {
                    boolean done = false;

                    for (InetSocketAddress lib : libraryServers) {
                        try {
                            Socket s = new Socket(lib.getHostName(), lib.getPort());
                            PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
                            BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));

                            pw.println(request);
                            String resp = br.readLine();

                            if (!resp.equals("NOT_FOUND")) {
                                out.println(resp);
                                done = true;
                                s.close();
                                break;
                            }

                            s.close();
                        } catch (Exception ignored) {}
                    }

                    if (!done)
                        out.println("Book not found");
                }

                // STATS
                else if (request.equals("stats")) {
                    StringBuilder builder = new StringBuilder();

                    for (InetSocketAddress lib : libraryServers) {
                        try {
                            Socket s = new Socket(lib.getHostName(), lib.getPort());
                            PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
                            BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));

                            pw.println("stats");
                            builder.append(br.readLine()).append("\n");
                            s.close();

                        } catch (Exception ignored) {}
                    }

                    out.println(builder.toString());
                }

                client.close();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}

