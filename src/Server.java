import java.io.*;
import java.net.*;

public class Server {
    private static final int SERVER_PORT = 12345;
    private static final int NUM_COLUMNS = 7;
    private static final int NUM_ROWS = 6;
    private static final char EMPTY = '-';
    private static final char PLAYER_X = 'X';
    private static final char PLAYER_O = 'O';

    private char[][] board = new char[NUM_ROWS][NUM_COLUMNS];
    private char currentPlayer = PLAYER_X;

    public static void main(String[] args) {
        Server server = new Server();
        server.start();
    }

    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(SERVER_PORT)) {
            System.out.println("Server is running...");

            // Accept a connection from the client
            try (Socket clientSocket = serverSocket.accept();
                 BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                 PrintWriter writer = new PrintWriter(clientSocket.getOutputStream(), true)) {

                System.out.println("Client connected.");
                initializeBoard();

                // Game loop
                while (true) {
                    // Send the current board to the client
                    writer.println(getBoardAsString() + "END_BOARD");  // Added "END_BOARD" as a delimiter
                    // Receive the client's move
                    String clientMove = reader.readLine();
                    int column = Integer.parseInt(clientMove);
                    // Process the move
                    String moveResult = processMove(column);
                    // Send result back to the client
                    writer.println(moveResult);
                    // Check for win or draw condition
                    if (moveResult.contains("wins") || moveResult.contains("draw")) {
                        writer.println(getBoardAsString() + "END_BOARD");
                        writer.println(moveResult);  // Send the win/draw message
                        break;
                    }
                    // Switch player
                    currentPlayer = (currentPlayer == PLAYER_X) ? PLAYER_O : PLAYER_X;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void initializeBoard() {
        for (int row = 0; row < NUM_ROWS; row++) {
            for (int col = 0; col < NUM_COLUMNS; col++) {
                board[row][col] = EMPTY;
            }
        }
    }

    private String getBoardAsString() {
        StringBuilder sb = new StringBuilder();
        for (int row = 0; row < NUM_ROWS; row++) {
            for (int col = 0; col < NUM_COLUMNS; col++) {
                sb.append(board[row][col]).append(" ");
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    private String processMove(int column) {
        if (column < 0 || column >= NUM_COLUMNS) {
            return "Invalid move. Try again.";
        }

        for (int row = NUM_ROWS - 1; row >= 0; row--) {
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

    private boolean checkWin(int row, int column) {
        char player = board[row][column];
        return checkDirection(row, column, 1, 0, player) ||
                checkDirection(row, column, 0, 1, player) ||
                checkDirection(row, column, 1, 1, player) ||
                checkDirection(row, column, 1, -1, player);
    }

    private boolean checkDirection(int row, int col, int dRow, int dCol, char player) {
        int count = 1;

        int r = row + dRow, c = col + dCol;
        while (r >= 0 && r < NUM_ROWS && c >= 0 && c < NUM_COLUMNS && board[r][c] == player) {
            count++;
            r += dRow;
            c += dCol;
        }

        r = row - dRow;
        c = col - dCol;
        while (r >= 0 && r < NUM_ROWS && c >= 0 && c < NUM_COLUMNS && board[r][c] == player) {
            count++;
            r -= dRow;
            c -= dCol;
        }

        return count >= 4;
    }

    private boolean checkDraw() {
        for (int row = 0; row < NUM_ROWS; row++) {
            for (int col = 0; col < NUM_COLUMNS; col++) {
                if (board[row][col] == EMPTY) {
                    return false;
                }
            }
        }
        return true;
    }
}