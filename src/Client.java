import java.io.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.*;
import java.util.Scanner;

public class Client {
    private static final String serverIP = "localhost";
    private static final String ServerIP = "192.168.1.90"; //personal laptop to test over network
    private static final int ServerPort = 12345;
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
            //Creates new socket, reader, writer, and scanner that are used within this code
            socket = new Socket(serverIP, ServerPort);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true);
            scanner = new Scanner(System.in);

            System.out.println("Connected to the server.");
            //sends over the password to enter the server
            passwordSystem();
            //game loop
            playConnectFour();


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


    private void playConnectFour() throws IOException{
        while (true) {
            boolean validInput = false;
            // Read and display the current game board from the server
            StringBuilder boardStateBuilder = new StringBuilder();
            String line;

            // Read lines until "END_BOARD" marker is reached
            while (!(line = reader.readLine()).equals("END_BOARD")) {
                boardStateBuilder.append(line).append("\n");
            }
            //Displays the current board and also displays the current player from what it receives from the server
            String boardState = boardStateBuilder.toString();
            System.out.println("Current Game Board:");
            displayBoard(boardState);

            String currentPlayerMessage = reader.readLine();
            System.out.println("Server: " + currentPlayerMessage);


            // Check if the game is over
            if (boardState.contains("wins") || boardState.contains("draw")) {
                break;
            }

            int column = -1;

            while(!validInput){
                if(boardState.contains("wins") || boardState.contains("draw")){
                    validInput = true;
                }
                System.out.print("Enter the column (1-7) to drop your piece: ");
                String input = scanner.nextLine();
                try{
                    column = Integer.parseInt(input)-1;
                    validInput = true;
                }catch (NumberFormatException e){
                    System.out.println("Invalid input. Please enter a number between 1 and 7.");
                }
            }
            writer.println(column);
            writer.flush();

            String serverResponse = reader.readLine();
            System.out.println("Server: " + serverResponse);
        }
        System.out.println("Game Over. Thanks for playing!");


    }

    private void passwordSystem() throws IOException{
        while (true) {
            String serverPrompt = reader.readLine(); // Receive prompt from the server
            System.out.println("Server: " + serverPrompt);

            if (serverPrompt.startsWith("Authentication successful") || serverPrompt.startsWith("Password Correct")) {
                break;
            }
            if (serverPrompt.contains("Connection terminated")) {
                System.out.println("Server: " + serverPrompt);
                return; // Exit if authentication fails after max attempts
            }
            if(serverPrompt.contains("Enter the password")){
                System.out.print("Password: ");
                String password = scanner.nextLine();
                writer.println(password); // Send password to the server
                writer.flush();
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


