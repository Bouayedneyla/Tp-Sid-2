import java.io.*;
import java.net.*;
import java.util.*;

public class LibraryServer {

    static Map<Integer, String> books = new HashMap<>();
    static Map<Integer, Boolean> leased = new HashMap<>();
    static Map<Integer, Integer> stats = new HashMap<>();

    public static void main(String[] args) throws Exception {

        if (args.length < 1) {
            System.out.println("Usage: java LibraryServer <port>");
            return;
        }

        int port = Integer.parseInt(args[0]);

        // Books
        books.put(1, "Distributed Systems");
        books.put(2, "Operating Systems");
        books.put(3, "Computer Networks");

        // States
        for (int id : books.keySet()) {
            leased.put(id, false);
            stats.put(id, 0);
        }

        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("Library Server running on port " + port);

        while (true) {
            Socket socket = serverSocket.accept();
            new Handler(socket).start();
        }
    }

    static class Handler extends Thread {
        Socket socket;

        Handler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

                String request = in.readLine();
                if (request == null) return;

                if (request.startsWith("search")) {
                    String key = request.split(" ")[1].toLowerCase();
                    String result = "";

                    for (int id : books.keySet()) {
                        if (books.get(id).toLowerCase().contains(key)) {
                            result += id + ":" + books.get(id) + " ";
                            stats.put(id, stats.get(id) + 1);
                        }
                    }
                    out.println(result.equals("") ? "No match" : result);
                }

                else if (request.startsWith("lease")) {
                    int id = Integer.parseInt(request.split(" ")[1]);
                    if (books.containsKey(id) && !leased.get(id)) {
                        leased.put(id, true);
                        out.println("Book leased");
                    } else {
                        out.println("NOT_FOUND");
                    }
                }

                else if (request.startsWith("return")) {
                    int id = Integer.parseInt(request.split(" ")[1]);
                    if (books.containsKey(id)) {
                        leased.put(id, false);
                        out.println("Book returned");
                    } else {
                        out.println("NOT_FOUND");
                    }
                }

                else if (request.equals("stats")) {
                    out.println(stats.toString());
                }

                socket.close();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
