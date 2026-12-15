/*
 * Bryson Lewis | CSE223 | 06/11/2026
 * 
 * The following class extends a thread. It is responsible for 
 * handling the networking and sockets for the program. It handles exchanging
 * names, sending and parsing mouse events, and sending/handling a quit event.
 */
import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Scanner;

public class NetThread extends Thread {
	
	private boolean isServer;
	private ServerSocket ss;
	private Socket sock;
	private NetDot main;
	
	private Scanner sc;
	private PrintWriter pw;
	private boolean isConnected;
	private String serverAddress;
	
	/*
	 * Constructor that stores a reference to whether the player is a server,
	 * what the serverAddress is the client is trying to connect to, and a reference
	 * to the NetDot class instance.
	 */
	public NetThread(boolean isServer, String serverAddress, NetDot main)
	{
		this.isServer = isServer;
		this.main = main;
		this.serverAddress = serverAddress;
	}
	
	/*
	 * Sends a mouse event to the other player. The format is:
	 * M: x y
	 * There is a space separating the x and y coordinates
	 */
	public void sendMouseEvent(int x, int y)
	{
		pw.println("M: " + x + " " + y);
		pw.flush();
	}
	
	/*
	 * Sends a quit event to the other player.
	 * If the print writer is null, then it exits the application directly.
	 */
	public void sendQuitSignal()
	{
		if (pw == null)
		{
			System.exit(1);
			return;
		}
	
		pw.println("Quit");
		pw.flush();
		
		quitApplication();
	}
	
	/*
	 * Closes the print writer, scanner, and socket. If the player was the server,
	 * it also closes the server socket.
	 */
	private void quitApplication()
	{
		//Close the print writer and the scanner
		pw.close();
		sc.close();
		
		//If the player was the server
		if (isServer)
		{
			//Try to close the server socket
			try {
				ss.close();
			} catch (IOException e) {
				e.printStackTrace();
				System.exit(-1);
			}
		}
		
		//For both the server and client, try to close the socket
		try {
			sock.close();
		} catch (IOException e) {
			e.printStackTrace();
			System.exit(-1);
		}
		
		//Exit the program
		System.exit(1);
	}
	
	/*
	 * Send the local player name to the other player
	 */
	private void sendPlayerName(String name)
	{
		pw.println(name);
		pw.flush();
	}
	
	/*
	 * Main run function of the thread. Creates the server socket if the player is a server.
	 * If the player is a client, it creates a normal socket. After the creation of the sockets,
	 * it sends the player names to each other, and then listens for events from the other player.
	 * These events include a quit signal, and a mouse event signal.
	 */
	public void run()
	{
		//If the player is a server
		if (isServer)
		{
			//Try to create a server socket on port 1234
			try {
				ss = new ServerSocket(1234);
			} catch (IOException e) {
				e.printStackTrace();
				System.exit(-1);	
			}
			
			//Try to accept a connection
			try {
				//Wait and try to accept a connection
				sock = ss.accept();
				//Create a scanner to listen for client input (Client->Server)
				sc = new Scanner(sock.getInputStream());
				//Create a print writer to write output to the client (Server->Client)
				pw = new PrintWriter(sock.getOutputStream());
				//A connection has been established
				isConnected = true;
			} catch (IOException e) {
				e.printStackTrace();
				System.exit(-1);
			}
		}
		else //If the player is a client
		{
			try {
				//Create a socket that listens and tries to connect to the server address at port 1234
				sock = new Socket(serverAddress, 1234);
				//Create a scanner to listen for server input (Server->Client)
				sc = new Scanner(sock.getInputStream()); 
				//Create a print writer to write output to the server (Client->Server)
				pw = new PrintWriter(sock.getOutputStream());
			} catch (UnknownHostException e) {
				e.printStackTrace();
				System.exit(-1);
			} catch (IOException e) {
				e.printStackTrace();
				System.exit(-1);
			}
		}
		
		//After the connection is established, send the player names
		sendPlayerName(main.getPlayerName(true));
		main.setPlayerName(false, sc.nextLine());
		
		//Update the score and current player labels
		main.updatePlayerScoreAndTurn();

		//Wait for events from the other player
		while (sc.hasNextLine())
		{
			//Read the next line
			String nextLine = sc.nextLine();
			
			//Check if the other player sent a quit command
			if (nextLine.equals("Quit"))
			{
				//Debug to the console that the player received a quit command
				System.out.println("Received quit instruction");
				//Call the quit application function that cleans up everything and exits the program
				quitApplication();
				//Continue the loop
				continue;
			}
			
			//Check if the other player sent a mouse command
			if (nextLine.startsWith("M: "))
			{
				//Debug message for when the event is received
				System.out.println("Mouse click received: " + nextLine);
				//Isolate the input coordinates x | y
				nextLine = nextLine.replace("M: ", "");
				
				//Split the string into parts after removing the M: 
				//A space is used as the delimiter
				String[] parts = nextLine.split(" ");
				
				//If the string is not split into two parts (the x and y respectively), then there was an error
				if (parts.length != 2)
				{
					//Print out the error
					System.out.println("Error: Not enough parts were sent with the mouse event!");
					//Print out how many parts of the string there was
					System.out.println("There were " + parts.length + " separate parts");
					
					//Print out each individual part
					for (int i = 0; i < parts.length; i++)
					{
						System.out.println(parts[i]);
					}
					
					//Quit the application
					sendQuitSignal();
					return;
				}
				
				//Declare an x and y variable
				int x;
				int y;
				
				//Try to parse the x and y coordinates from the parts
				try
				{
					x = Integer.parseInt(parts[0]);
					y = Integer.parseInt(parts[1]);
				}	
				catch (Exception e)
				{
					//If it fails, print the error and quit
					e.printStackTrace();
					sendQuitSignal();
					return;
				}
				
				//Handle the mouse click event on the receiving player side
				main.handleMouseClick(x, y);
			}
		}
	}
}
