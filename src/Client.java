import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    private static final String serverIP = "localhost";
    private static final String ServerIP = "192.168.1.90"; //personal laptop to test over network
    private static final int ServerPort = 44444;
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
            //Creates new socket, reader, writer, and scanner that are used within this code to send and receive messages from the server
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

        //the main gameplay for the client side that is sending and waiting for
        // responses from the server until the game is over
    private void playConnectFour() throws IOException{
        boolean playAgain = true;

        while (playAgain) {
            while (true) {
                StringBuilder boardStateBuilder = new StringBuilder();
                String line;

                while (!(line = reader.readLine()).equals("END_BOARD")) {
                    boardStateBuilder.append(line).append("\n");
                }

                String boardState = boardStateBuilder.toString();
                System.out.println(" ");
                System.out.println("Current Game Board:");
                displayBoard(boardState);

                String statusMessage = reader.readLine();
                System.out.println("Server: " + statusMessage);

                if (statusMessage.contains("wins") || statusMessage.contains("draw")) {
                    break;
                }

                int column = -1;
                boolean validInput = false;
                while(!validInput){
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
            }

            // Prompt to play again
            System.out.println("Server: " + reader.readLine());
            String response = scanner.nextLine();
            writer.println(response);
            writer.flush();

            if (!response.equalsIgnoreCase("yes")) {
                playAgain = false;
            }
        }

        System.out.println("Thanks for playing!");
    }

        // Client side of the password system that sends and waits to receive conformation that password is correct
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
    //Displays the board when called on the client side.
    private void displayBoard(String boardState) {
        String[] rows = boardState.split("\n");
        for (String row : rows) {
            System.out.println(row.trim());
        }
    }
}
