import java.io.*;
import java.net.*;

public class Server {
    private static final int SERVER_PORT = 12345;
    private static final String ServerPassword ="test";
    private static final int NumberOfColumns = 7;
    private static final int NumberOfRows = 6;
    private static final char EMPTY = '-';
    private static final char PlayerOne = 'X';
    private static final char PlayerTwo = 'O';

    private char[][] board = new char[NumberOfRows][NumberOfColumns];
    private char currentPlayer = PlayerOne;

    public static void main(String[] args) {
        Server server = new Server();
        server.start();
    }



    /**
     * Starts the server, listens for client connections, handles security/password,
     * and processes the game logic.
     */
    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(SERVER_PORT)) {
            System.out.println("Server is running...");

            // Accept a connection from the client
            try (Socket clientSocket = serverSocket.accept();
                 BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                 PrintWriter writer = new PrintWriter(clientSocket.getOutputStream(), true)) {

                System.out.println("Client connected.");

                //Starts the function that makes the client enter a password
                if(!authenticateClient(reader,writer)){
                    return;
                }
                //sets up board
                initializeBoard();

                // Game loop
                while (true) {
                    // Display the board on the server console
                    displayBoardOnServer();
                    // Send the current board to the client
                    writer.println(getBoardAsString() + "END_BOARD");  // Added "END_BOARD" as a delimiter
                    writer.flush();

                    writer.println("Player "+ currentPlayer + "'s turn.");
                    writer.flush();

                    // Receive the client's move
                    String clientMove = reader.readLine();

                    //Checks and makes sure that if any character other than a number error is caught and sends out a response
                    int column = -1;
                    try{
                        column = Integer.parseInt(clientMove);
                    }catch(NumberFormatException e){
                        writer.println("Invalid move. Please enter a valid column");
                        writer.flush();
                    }
                    // Processes the move
                    String moveResult = processMove(column);

                    // Check for win or draw condition AFTER processing the move
                    if (moveResult.contains("wins") || moveResult.contains("draw")) {
                        // Display the updated board and result on the server console
                        displayBoardOnServer();
                        writer.println(getBoardAsString() + "END_BOARD");
                        writer.flush();
                        writer.println(moveResult); // Send the win/draw message
                        writer.flush();
                        break; // Exit the game loop immediately
                    }

                    // If no win or draw, confirm the move was successful
                    if (moveResult.contains("Move successful")) {
                        writer.println(moveResult); // Notify the client of the move result
                        writer.flush();
                    }

                    // Switch player
                    currentPlayer = (currentPlayer == PlayerOne) ? PlayerTwo : PlayerOne;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //gets password from the client and runs it through to see if its the correct password
    private boolean authenticateClient(BufferedReader reader, PrintWriter writer) throws IOException {
        int attempts = 0;
        // while below 5 attempts it will run asking for a password or if the password is correct
        while (attempts < 5) {
            writer.println("Enter the password (" + (5 - attempts) + " attempts remaining):");
            writer.flush();

            String clientPassword = reader.readLine();
            if (clientPassword == null) {
                System.out.println("Client disconnected during authentication.");
                return false;
            }

            System.out.println("Received password: '" + clientPassword + "'");
            //if password is correct
            if (ServerPassword.equals(clientPassword)) {
                writer.println("Password Correct.");
                writer.flush();
                System.out.println("Client authenticated successfully.");
                return true;
            } else {
                attempts++;
                if (attempts < 5) {
                    writer.println("Incorrect password. Try again.");
                    writer.flush();
                }
            }
        }
        //sends last message to client before disconnecting
        writer.println("Authentication failed. Connection terminated.");
        writer.flush();
        //prints into server terminal
        System.out.println("Client failed to authenticate after " + attempts + " attempts. Disconnecting...");
        return false;
    }
    // creates the board making sure its ready to be displayed
    private void initializeBoard() {
        for (int row = 0; row < NumberOfRows; row++) {
            for (int col = 0; col < NumberOfColumns; col++) {
                board[row][col] = EMPTY;
            }
        }
    }
    //Converts the game board to a formatted string for displaying of the board or sending to the client.
    private String getBoardAsString() {
        StringBuilder sb = new StringBuilder();
        // sets the array ready to be empty
        for (int row = 0; row < NumberOfRows; row++) {
            for (int col = 0; col < NumberOfColumns; col++) {
                sb.append(board[row][col]).append(" ");
            }
            sb.append("\n");
        }
        return sb.toString();
    }
    //Processes a move by the current player, updates the game board, and checks for a win or draw.
    private String processMove(int column) {
        if (column < 0 || column >= NumberOfColumns) {
            return "Invalid move. Try again.";
        }

        for (int row = NumberOfRows - 1; row >= 0; row--) {
            if (board[row][column] == EMPTY) {
                board[row][column] = currentPlayer;
                if (checkWin(row, column)) {
                    return "Player " + currentPlayer + " wins!";
                }
                if (checkDraw()) {
                    return "It's a draw!";
                }
                return "Move successful.";
            }
        }

        return "Column is full. Try another column.";
    }
    // Checks if the current move results in a win. returns true if the player wins, false otherwise
    private boolean checkWin(int row, int column) {
        char player = board[row][column];
        return checkDirection(row, column, 1, 0, player) ||
                checkDirection(row, column, 0, 1, player) ||
                checkDirection(row, column, 1, 1, player) ||
                checkDirection(row, column, 1, -1, player);
    }
    // Checks for a win in a specific direction. returns true if the player has four
    // in a row in the specified direction, false otherwise
    private boolean checkDirection(int row, int col, int dRow, int dCol, char player) {
        int count = 1;

        int r = row + dRow, c = col + dCol;
        while (r >= 0 && r < NumberOfRows && c >= 0 && c < NumberOfColumns && board[r][c] == player) {
            count++;
            r += dRow;
            c += dCol;
        }

        r = row - dRow;
        c = col - dCol;
        while (r >= 0 && r < NumberOfRows && c >= 0 && c < NumberOfColumns && board[r][c] == player) {
            count++;
            r -= dRow;
            c -= dCol;
        }

        return count >= 4;
    }

    //Checks for draws
    private boolean checkDraw() {
        for (int row = 0; row < NumberOfRows; row++) {
            for (int col = 0; col < NumberOfColumns; col++) {
                if (board[row][col] == EMPTY) {
                    return false;
                }
            }
        }
        return true;
    }
    // displays board on server terminal when called
    private void displayBoardOnServer() {
        System.out.println("Current Game Board:");
        System.out.println(getBoardAsString());
    }
}