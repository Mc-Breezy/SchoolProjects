/*
 * Bryson Lewis | CSE223 | 05/27/2026 (Modified 06/11/2026)
 * 
 * The following class is the main entry point of the program.
 * It creates the JFrame and initializes any components needed, such as
 * JLabels, JTextAreas, JButtons, and the GamePanel.
 * 
 * Addendum:
 * It creates a NetThread that, if a player chooses to, creates a ServerSocket that
 * another player can connect to. If the player is a client, the thread instead tries to connect
 * to the server socket.
 */
import java.awt.EventQueue;
import java.awt.Point;

import javax.swing.JFrame;
import javax.swing.border.EmptyBorder;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.JLabel;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.JRadioButton;
import javax.swing.ButtonGroup;

public class NetDot extends JFrame {

	//Static object reference to a coordinate system
	public static CoordinateSystem coSystem;

	private static final long serialVersionUID = 1L;
	
	//GUI Objects
	private GamePanel contentPane;
	private JTextField playerOneNameField;
	private JTextField playerTwoNameField;
	private JLabel currentPlayerLabel;
	private JLabel scoreLabel;
	private final ButtonGroup buttonGroup = new ButtonGroup();
	
	private NetThread netThread;
	private boolean isServer = false;
	private JTextField txtHostID;
	private JButton btnStart;

	/*
	 * The following function updates the score label in a pre-determined format.
	 * The format is P1 Initial: P1 score P2 Initial: P2 score
	 */
	private void updateScoreLabel()
	{
		scoreLabel.setText(contentPane.getPlayerOneInitial() + ": " + contentPane.getPlayerOneScore() + " " + contentPane.getPlayerTwoInitial() + ": " + contentPane.getPlayerTwoScore());
	}
	
	/*
	 * The following function uses the score label to display text.
	 * The function accepts one argument which is a String.
	 */
	private void displayText(String text)
	{
		scoreLabel.setText(text);
	}
	
	/*
	 * The following function sets the current player turn label, updates the score, and updates the score label
	 */
	public void updatePlayerScoreAndTurn()
	{
		//Update the current player label
		currentPlayerLabel.setText("Player " + contentPane.getCurrentPlayerInitial());
		//Update the score
		contentPane.updateScore();
		//Update the score label
		updateScoreLabel();
	}
	
	/*
	 * The following function gets the name field corresponding to the local player,
	 * or their opponent. It checks if the player is the server or the client, and assigns the fields
	 * from there.
	 * 
	 * Returns a JTextField for one of the players.
	 */
	public JTextField getNameField(boolean isLocal)
	{
		//NameField of the local player
		JTextField ownedNameField;

		//NameField of the opponent (other player on the network)
		JTextField opponentNameField;
		
		//If the player is the server
		if (isServer)
		{
			//Set the owned name field to player one
			ownedNameField = playerOneNameField;
			//Set the opponent name field to player two
			opponentNameField = playerTwoNameField;
		}
		else //If the player is not the server
		{
			//Set the owned name field to player two
			ownedNameField = playerTwoNameField;
			//Set the opponent name field to player one
			opponentNameField = playerOneNameField;
		}
		
		//If the local name field is being requested, return the owned name field, else return the opponent name field
		return isLocal ? ownedNameField : opponentNameField;
	}
	
	/*
	 * Gets the string value of the local player or the opponent. 
	 */
	public String getPlayerName(boolean isLocal)
	{	
		//Get the name field
		JTextField field = getNameField(isLocal);
		
		//Return the string value of the name field
		return field.getText();
	}
	
	/*
	 * The following function sets the desired player name field.
	 * isLocal defines whether it sets the local name field or the opponent name field.
	 */
	public void setPlayerName(boolean isLocal, String name)
	{
		//Get the corresponding name field
		JTextField field = getNameField(isLocal);
		
		//Set the text of the name field
		field.setText(name);
		
		//Determine whether the player is first or second
		int player;
		if (isServer)
			player = isLocal ? 0 : 1;
		else
			player = isLocal ? 1 : 0;
		
		//Use the player number to set the correct player initial
		contentPane.setPlayerInitial(player, name.charAt(0));
	}
	
	/*
	 * Updates whether the player wants to be a server or client, and sets
	 * the corresponding name fields to be editable. If the player is a client, it shows
	 * another text box for a host id to be used to connect to.
	 */
	private void updateMainGUI(boolean isServer)
	{
		//Set whether the player is a server or client
		this.isServer = isServer;
		//Set the name fields to be editable depending on whether the player is a server or client
		playerOneNameField.setEditable(isServer);
		playerTwoNameField.setEditable(!isServer);
		//Set the host id textbox visible if the player is a client
		txtHostID.setVisible(!isServer);
		//Change the text of the start button
		String startBtnText = isServer ? "Start" : "Connect";
		btnStart.setText(startBtnText);
	}
	
	/*
	 * The following function handles the events of when a mouse is clicked successfully.
	 * It converts the x and y coordinates into user coordinates and gets the corresponding box.
	 * Then, it gets the side and sets the boolean value if possible and updates the connected box.
	 * The player turn is updated, same with the score and score label.
	 */
	public void handleMouseClick(int xCoord, int yCoord)
	{
		//Get the userX and userY coordinate. Make sure to keep in mind the offset of the starting position
		int userX = coSystem.screenXToUser(xCoord-contentPane.getStartingXOffset(), 400);
		int userY = coSystem.screenYToUser(yCoord-contentPane.getStartingYOffset(), 400);
			
		//Get the box that the user clicked in
		Box selectedBox = contentPane.getBox(userY, userX);
				
		//Get the closest side of the box the user clicked in
		String side = selectedBox.getClosestSide(new Point(xCoord, yCoord));
		
		//Check if the user picked a side that already has a line drawn
		if (selectedBox.getSideValue(side))
		{
			//Only show the warning to the local player
			if (contentPane.isPlayerTurn(isServer))
				displayText("Please pick a side without a line");

			return;
		}
				
		//Update the box data of the selected box
		selectedBox.updateBoxData(side, contentPane);
				
		//Get the box that is connected to the box the user selected
		Box connectedBox = contentPane.getConnectedBox(userY, userX, side);
				
		//If the connected box is not null (IE: The side drawn was not an outer edge of the grid)
		//determine the parallel side and update the connected box
		if (connectedBox != null)
		{
			//Get the parallel side of the connected box
			String parallelSide = Box.getParallelSide(side);
				
			//Update the connected box
			connectedBox.updateBoxData(parallelSide, contentPane);
		}
				
		//Set the player turn to the next player. 
		contentPane.setPlayerTurn((contentPane.getPlayerTurn() + 1) % 2);
		
		//Update the text of the label that displays the current player's turn
		currentPlayerLabel.setText("Player " + contentPane.getCurrentPlayerInitial());
		
		//Update the score
		contentPane.updateScore();

		updateScoreLabel();
				
		//Check if the game is over
		if (contentPane.isGameOver())
		{
			//Update the score text to display game over
			displayText("GAME OVER!");
					
			//Get the initial of the winner, defaults to player one
			char winnerInitial = contentPane.getPlayerOneInitial();
					
			int playerOneScore = contentPane.getPlayerOneScore();
			int playerTwoScore = contentPane.getPlayerTwoScore();
					
			//If the score of player two is greater than the score of player one, correct the winner's initial
			if (playerTwoScore > playerOneScore)
			{
				winnerInitial = contentPane.getPlayerTwoInitial();
			}
					
			//Update the current player label
			currentPlayerLabel.setText("Player " + winnerInitial + " won!");
					
			//Check if both scores match and the game was a tie
			if (playerTwoScore == playerOneScore)
			{
				currentPlayerLabel.setText("It was a tie");
			}
		}
				
		//Call the repaint function
		repaint();
	}

	/**
	 * Launch the application.
	 * Creates the Dots frame and sets it visible.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					NetDot frame = new NetDot();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 * Initializes the components and any event listeners that are needed.
	 * These event listeners are for a mouse click and the start button.
	 */
	public NetDot() {
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		//Set the size of the frame 
		setBounds(100, 100, 670, 550);

		//Initialize the contentPane object
		contentPane = new GamePanel();

		//Initialize the static coordinate system object
		coSystem = new CoordinateSystem();
		
		//Initialize the multidimensional array of boxes
		contentPane.initializeBoxGrid();

		//Add a mouse listener that listens for when the mouse is clicked
		contentPane.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				//Check if the game has not started
				if (!contentPane.getGameStarted())
				{
					//If it has not started, print the message to the user, and return
					displayText("The game has not started");
					//System.out.println("Game has not started yet");
					return;
				}
				
				//Check if the player is trying to make a move that is not on their turn
				if (!contentPane.isPlayerTurn(isServer))
				{
					displayText("It is not your turn");
					return;
				}
				
				//Check if the user clicked within the bounds of the grid.
				//If they have not, display the warning to the user and return.
				if (e.getX() < 50 || e.getX() > 450)
				{
					displayText("Please click inside of the grid");
					//System.out.println("Please click inside of the grid");
					return;
				}
				if (e.getY() < 70 || e.getY() > 470)
				{
					displayText("Please click inside of the grid");
					//System.out.println("Please click inside of the grid");
					return;
				}

				netThread.sendMouseEvent(e.getX(), e.getY());

				handleMouseClick(e.getX(), e.getY());
			}
		});
		
		//Set the border of the contentPane
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		
		//Set the contentPane of the frame
		setContentPane(contentPane);
		
		//Set the layout to be Absolute
		contentPane.setLayout(null);
		
		//Initialize the start button object
		btnStart = new JButton("Start");
		
		//Add a listener for when the button is clicked
		btnStart.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent arg0) {
				//Check if the game has started, if so, the button is now a quit button
				if (contentPane.getGameStarted())
				{
					//Print a debug message
					System.out.println("Quitting!");
					//Send the quit signal to the other player
					netThread.sendQuitSignal();
					return;
				}
			
				//Get the local player name field
				JTextField ownedNameField = isServer ? playerOneNameField : playerTwoNameField;
				//Determine the default initial for when the field is blank
				char pInitial = isServer ? 'S' : 'C';
				//Determine the default name for when the field is blank
				String pName = isServer ? "Server" : "Client";
				//Get the player numerical value (0 is server)
				int player = isServer ? 0 : 1;

				//Get the string value from the text field the player owns
				String localPlayerName = ownedNameField.getText();

				//Check if the length is zero
				if (localPlayerName.length() == 0)
				{
					//Set the default initial and name to "Server" or "Client" if the name box is blank
					contentPane.setPlayerInitial(player, pInitial);
					ownedNameField.setText(pName);
				}
				else
				{
					//Set the initial to the first char
					contentPane.setPlayerInitial(player, localPlayerName.charAt(0));
				}

				//Change the start text to quit
				btnStart.setText("Quit");

				//Create new thread to handle networking
				netThread = new NetThread(isServer, txtHostID.getText(), NetDot.this);
				//Start the thread
				netThread.start();
				
				//Reset the board
				contentPane.resetBoard();
				
				//The game has started, so set hasGameStarted to true
				contentPane.setGameStarted(true);
				
				//Set the player turn to the first player
				contentPane.setPlayerTurn(0);

				//Request to repaint
				repaint();
			}
		});
		
		//Set the button bounds
		btnStart.setBounds(520, 90, 105, 27);
		
		//Add the button to the contentPane
		contentPane.add(btnStart);
		
		//Initialize the text field for player one's name
		playerOneNameField = new JTextField();
		
		//Set the bounds
		playerOneNameField.setBounds(520, 214, 114, 21);
		
		//Add it to the contentPane
		contentPane.add(playerOneNameField);
		
		//Set the columns
		playerOneNameField.setColumns(10);
		
		//Initialize the player one name label
		JLabel playerOneNameLabel = new JLabel("P1's Name:");

		//Set the bounds
		playerOneNameLabel.setBounds(520, 187, 114, 17);
		
		//Add it to the contentPane
		contentPane.add(playerOneNameLabel);
		
		//Initialize the label for player two name label
		JLabel playerTwoNameLabel = new JLabel("P2's Name:");
		
		//Set the bounds
		playerTwoNameLabel.setBounds(520, 313, 105, 17);
		
		//Add it to the contentPane
		contentPane.add(playerTwoNameLabel);
		
		//Initialize the text field for player two's name
		playerTwoNameField = new JTextField();
		
		//Set the bounds
		playerTwoNameField.setBounds(520, 342, 114, 21);
		
		//Add it to the contentPane
		contentPane.add(playerTwoNameField);
		
		//Set the columns
		playerTwoNameField.setColumns(10);
		
		//Initialize the label for the score
		scoreLabel = new JLabel("Score");
		
		//Set the bounds
		scoreLabel.setBounds(47, 24, 410, 17);
		
		//Add it to the conentPane
		contentPane.add(scoreLabel);
		
		//Initialize the player turn label
		currentPlayerLabel = new JLabel("Player 1");
		
		//Set the bounds of the label
		currentPlayerLabel.setBounds(47, 46, 155, 17);
		
		//Add it to the contentPane
		contentPane.add(currentPlayerLabel);
		
		//Create a radio button that marks the player as a server
		JRadioButton rdbtnServer = new JRadioButton("Server");
		rdbtnServer.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				//Debug message for when the button is clicked
				System.out.println("Server button pressed! Value = " + rdbtnServer.isSelected());
				//Update the main GUI to reflect the player being a server
				updateMainGUI(true);
			}
		});
		buttonGroup.add(rdbtnServer);
		rdbtnServer.setBounds(520, 154, 130, 25);
		contentPane.add(rdbtnServer);
		
		//Create a radio button that marks the player as a client
		JRadioButton rdbtnClient = new JRadioButton("Client");
		rdbtnClient.setSelected(true);
		rdbtnClient.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				//Debug message for when the button is clicked
				System.out.println("Client button pressed! Value = " + rdbtnClient.isSelected());
				//Update the main GUI to reflect the player being a client
				updateMainGUI(false);
			}
		});
		buttonGroup.add(rdbtnClient);
		rdbtnClient.setBounds(520, 276, 130, 25);
		contentPane.add(rdbtnClient);
		
		//Text box with the host id
		txtHostID = new JTextField();
		txtHostID.setText("localhost");
		txtHostID.setBounds(520, 389, 114, 21);
		contentPane.add(txtHostID);
		txtHostID.setColumns(10);
		
		//Set the player to be a client by default
		updateMainGUI(false);
	}
}
