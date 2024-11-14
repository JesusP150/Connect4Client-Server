import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int SERVER_PORT = 12345;
    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    private Scanner scanner;

    public static void main(String[] args) {
        Client client = new Client();
        client.start();
    }

    public void start() {
        try {
            socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true);
            scanner = new Scanner(System.in);

            System.out.println("Connected to the server.");

            while (true) {
                // Read and display the current game board from the server
                StringBuilder boardStateBuilder = new StringBuilder();
                String line;

                // Read lines until "END_BOARD" marker is reached
                while (!(line = reader.readLine()).equals("END_BOARD")) {
                    boardStateBuilder.append(line).append("\n");
                }

                String boardState = boardStateBuilder.toString();
                System.out.println("Current Game Board:");
                displayBoard(boardState);

                // Check if the game is over
                if (boardState.contains("wins") || boardState.contains("draw")) {
                    System.out.println(boardState);  // Display the result
                    break;
                }

                System.out.print("Enter the column (1-7) to drop your piece: ");
                int column = scanner.nextInt() - 1;
                scanner.nextLine();

                writer.println(column);

                String serverResponse = reader.readLine();
                System.out.println("Server: " + serverResponse);
            }

            System.out.println("Game Over. Thanks for playing!");
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                // This closes the socket, reader, and writer that we opened
                if (socket != null) socket.close();
                if (reader != null) reader.close();
                if (writer != null) writer.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void displayBoard(String boardState) {
        String[] rows = boardState.split("\n");
        for (String row : rows) {
            System.out.println(row.trim());
        }
    }
}


