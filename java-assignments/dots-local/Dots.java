/*
 * Bryson Lewis | CSE223 | 05/27/2026
 * 
 * The following class is the main entry point of the program.
 * It creates the JFrame and initializes any components needed, such as
 * JLabels, JTextAreas, JButtons, and the GamePanel.
 */
import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.border.EmptyBorder;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.JLabel;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class Dots extends JFrame {

	//Static object reference to a coordinate system
	public static CoordinateSystem coSystem;

	private static final long serialVersionUID = 1L;
	
	//GUI Objects
	private GamePanel contentPane;
	private JTextField playerOneNameField;
	private JTextField playerTwoNameField;
	private JLabel currentPlayerLabel;
	private JLabel scoreLabel;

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

	/**
	 * Launch the application.
	 * Creates the Dots frame and sets it visible.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					Dots frame = new Dots();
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
	public Dots() {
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

				//Get the userX and userY coordinate. Make sure to keep in mind the offset of the starting position
				int userX = coSystem.screenXToUser(e.getX()-contentPane.getStartingXOffset(), 400);
				int userY = coSystem.screenYToUser(e.getY()-contentPane.getStartingYOffset(), 400);
				//System.out.println("Mouse Clicked: " + e.getPoint());
				//System.out.println("User Coords: " + userY + "x" + userX);
				
				//Get the box that the user clicked in
				Box selectedBox = contentPane.getBox(userY, userX);
				
				//Get the closest side of the box the user clicked in
				String side = selectedBox.getClosestSide(e.getPoint());
				
				//System.out.println("Closest Side: " + side);
				
				//Check if the user picked a side that already has a line drawn
				if (selectedBox.getSideValue(side))
				{
					displayText("Please pick a side without a line");
					//System.out.println("Please pick a different side");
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

				//Update the score label
				updateScoreLabel();
				
				//Check if the game is over
				if (contentPane.isGameOver())
				{
					//The game has finished so it has not started
					contentPane.setGameStarted(false);
					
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
		});
		
		//Set the border of the contentPane
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		
		//Set the contentPane of the frame
		setContentPane(contentPane);
		
		//Set the layout to be Absolute
		contentPane.setLayout(null);
		
		//Initialize the start button object
		JButton btnStart = new JButton("Start");
		
		//Add a listener for when the button is clicked
		btnStart.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent arg0) {
				//Get the name from the text field for player one
				String playerOneName = playerOneNameField.getText();

				//Check if the length is zero
				if (playerOneName.length() == 0)
				{
					//Set the initial for player one to a blank space
					contentPane.setPlayerOneInitial(' ');
				}
				else
				{
					//Set the initial to the first char
					contentPane.setPlayerOneInitial(playerOneName.charAt(0));
				}
				
				//Check if the player one initial is a space
				if (contentPane.getPlayerOneInitial() == ' ') 
				{
					//Display a warning, and return
					displayText("Please enter a name for Player One");
					//System.out.println("Please enter a name for player one");
					return;
				}
				
				//Get the name of the second player from the text area for player two
				String playerTwoName = playerTwoNameField.getText();
				
				//Check if the length is zero
				if (playerTwoName.length() == 0)
				{
					//Set the player two initial to a blank space
					contentPane.setPlayerTwoInitial(' ');
				}
				else
				{
					//Set the player two initial to the first char
					contentPane.setPlayerTwoInitial(playerTwoName.charAt(0));
				}
				
				//If the initial is a blank space, print a warning and return
				if (contentPane.getPlayerTwoInitial() == ' ')
				{
					displayText("Please enter a name for Player Two");
					//System.out.println("Please enter a name for player two");
					return;
				}
				
				//Check if the initials are the same, if so, print a warning and return
				if (contentPane.getPlayerOneInitial() == contentPane.getPlayerTwoInitial())
				{
					displayText("Please enter names that start with different letters");
					//System.out.println("Please enter names starting with different letters");
					return;
				}
				
				//Reset the board
				contentPane.resetBoard();
				
				//Change the start text to restart
				btnStart.setText("Restart");
				
				//The game has started, so set hasGameStarted to true
				contentPane.setGameStarted(true);
				
				//Set the player turn to the first player
				contentPane.setPlayerTurn(0);
				
				//Update the current player label
				currentPlayerLabel.setText("Player " + contentPane.getCurrentPlayerInitial());
				
				//Update the score
				contentPane.updateScore();
				
				//Update the score label
				updateScoreLabel();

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
		playerOneNameField.setBounds(520, 277, 114, 21);
		
		//Add it to the contentPane
		contentPane.add(playerOneNameField);
		
		//Set the columns
		playerOneNameField.setColumns(10);
		
		//Initialize the player one name label
		JLabel playerOneNameLabel = new JLabel("P1's Name:");

		//Set the bounds
		playerOneNameLabel.setBounds(520, 248, 114, 17);
		
		//Add it to the contentPane
		contentPane.add(playerOneNameLabel);
		
		//Initialize the label for player two name label
		JLabel playerTwoNameLabel = new JLabel("P2's Name:");
		
		//Set the bounds
		playerTwoNameLabel.setBounds(520, 360, 105, 17);
		
		//Add it to the contentPane
		contentPane.add(playerTwoNameLabel);
		
		//Initialize the text field for player two's name
		playerTwoNameField = new JTextField();
		
		//Set the bounds
		playerTwoNameField.setBounds(520, 389, 114, 21);
		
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

	}
}
