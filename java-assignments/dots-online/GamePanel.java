/*
 * Bryson Lewis | CSE223 | 05/27/2026 (Modified 06/11/2026)
 * 
 * The following class is responsible for drawing the game board,
 * and keeping track of elements like the score and initials.
 * 
 * Addendum:
 * Added a few function to help with networking, such as deciding if it is
 * the local player's turn, and setting the initial based on the player number.
 */
import java.awt.Graphics;
import java.awt.Point;

import javax.swing.JPanel;

public class GamePanel extends JPanel{
	
	//Boolean for whether the game has started or not
	private boolean hasGameStarted = false;
	
	//Variables related to whose turn it is 
	//and whether or not to keep the turn the same
	private boolean keepTurn = false;
	private int playerTurn = 1;
	
	//The player score values
	private int playerOneScore = 0;
	private int playerTwoScore = 0;
	
	//Variables related to the grid
	private int boxSize = 50; //Size of the boxes
	private int startingPositionX = 50; //Starting screen x value of the first dot
	private int startingPositionY = 70; //Starting screen y value of the first dot
	private int gridSizeX = 9; //The amount of columns in the grid
	private int gridSizeY = 9; //The amount of rows in the grid
	
	//Variables related to the player initials
	private char playerOneInitial;
	private char playerTwoInitial;
	
	//Multidimensional array to hold the box information
	private Box[][] boxGrid;
	
	//Simple boolean function to check if it is the current player's turn
	public boolean isPlayerTurn(boolean isServer)
	{
		int player = isServer ? 0 : 1;
		
		return player == playerTurn;
	}
	
	//Simple accessor to get the value of the starting x position offset
	public int getStartingXOffset()
	{
		return startingPositionX;
	}
	
	//Simple accessor to get the value of the starting y position offset
	public int getStartingYOffset()
	{
		return startingPositionY;
	}
	
	//Simple accessor/getter for the score of player one
	public int getPlayerOneScore()
	{
		return playerOneScore;
	}
	
	//Simple accessor/getter for the score of player two
	public int getPlayerTwoScore()
	{
		return playerTwoScore;
	}
	
	//Accessor for getting the initial of whose turn it is
	public char getCurrentPlayerInitial()
	{
		//Check if it is the first players turn
		if (playerTurn == 0)
			return playerOneInitial;
		
		//If not, return the second player's initial
		return playerTwoInitial;	
	}
	
	//Accessor to get the current player's turn
	public int getPlayerTurn()
	{
		return playerTurn;
	}
	
	//Mutator to set the value of keepTurn, which determines whether
	//the player's turn will change after drawing a line.
	public void setKeepTurn(boolean keep)
	{
		keepTurn = keep;
	}
	
	//Mutator to change whose turn it is. If the keepTurn boolean is set to true,
	//then it does not change the turn, and clears the flag.
	public void setPlayerTurn(int player)
	{
		//Check if the turn should change
		if (keepTurn)
		{
			//Clear the flag
			keepTurn = false;
			//System.out.println("Turn kept");
			return;
		}

		playerTurn = player;
	}
	
	/*
	 * Mutator that takes in a player integer (0 is player one, 1 is player two),
	 * and sets the corresponding initial.
	 */
	public void setPlayerInitial(int player, char initial)
	{
		if (player == 0)
			setPlayerOneInitial(initial);
		else
			setPlayerTwoInitial(initial);
	}
	
	//Mutator to set the initial for player one
	public void setPlayerOneInitial(char initial)
	{
		playerOneInitial = initial;
	}
	
	//Accessor for getting player one's initial
	public char getPlayerOneInitial()
	{
		return playerOneInitial;
	}
	
	//Mutator for setting player two's initial
	public void setPlayerTwoInitial(char initial)
	{
		playerTwoInitial = initial;
	}
	
	//Accessor for getting player two's initial
	public char getPlayerTwoInitial()
	{
		return playerTwoInitial;
	}
	
	//Accessor for getting the boolean value for if the game has started
	public boolean getGameStarted()
	{
		return hasGameStarted;
	}
	
	//Mutator for setting if the game has started
	public void setGameStarted(boolean hasStarted)
	{
		hasGameStarted = hasStarted;
	}
	
	/*
	 * The following function is responsible for getting a box.
	 * It takes two arguments, a row and column value. It tries to retrieve
	 * the box at those indices.
	 */
	public Box getBox(int row, int col)
	{
		//Check if the boxGrid is null
		if (boxGrid == null)
			return null;
			
		//Check if the row index is inside the bounds of the array
		if (row < 0 || row >= boxGrid.length)
			return null;
		
		//Check if the column index is inside the bounds of the array
		if (col < 0 || col >= boxGrid[row].length)
			return null;

		//Return the box at [row][col]
		return boxGrid[row][col];
	}
	
	/*
	 * The following function is responsible for getting a box that is connected to another.
	 * It takes three arguments, a userY coordinate, a userX coordinate, and a side.
	 * Using the side, it determines what calculation would give the correct connected box.
	 */
	public Box getConnectedBox(int userY, int userX, String side)
	{
		//If the side is the top, the connected box is up one row
		if (side.equals("top"))
			return getBox(userY - 1, userX);
		
		//If the side is the bottom, the connected box is down one row
		if (side.equals("bottom"))
			return getBox(userY + 1, userX);
		
		//If the side is the left, the connected box is to the left one
		if (side.equals("left"))
			return getBox(userY, userX - 1);
		
		//If the side is the right, the connected box is to the right one
		if (side.equals("right"))
			return getBox(userY, userX + 1);
			
		//If no match, return null
		return null;
	}
	
	/*
	 * The following function returns a boolean value that determines
	 * whether the game is over. It checks if the total number of boxes
	 * is equal to the sum of both scores.
	 */
	public boolean isGameOver()
	{
		//Check if boxGrid is null
		if (boxGrid == null)
			return true;
			
		//Calculate the total number of boxes.
		int totalBoxes = boxGrid.length * boxGrid[0].length;
		
		//Check if the total number of boxes is equal to the sum of both scores.
		return totalBoxes == (playerOneScore + playerTwoScore);
	}
	
	/*
	 * The following function is responsible for updating the score values
	 * for each player. It sets both values to zero, then iterates through
	 * every box and determines what box belongs to the player using the initial.
	 */
	public void updateScore()
	{
		//Safety check to see if the boxGrid is null
		if (boxGrid == null)
			return;

		//Set the player scores to zero
		playerOneScore = 0;
		playerTwoScore = 0;

		//Iterate through the multidimensional array
		for (int y = 0; y < boxGrid.length; y++)
		{
			for (int x = 0; x < boxGrid[y].length; x++)
			{
				//Get the current box
				Box current = boxGrid[y][x];
				
				//Get the owner of the box
				char owner = current.getPlayerOwner();
				
				//Check if the box belongs to a player and if so, increment the player's score 
				if (owner == playerOneInitial)
					playerOneScore++;
				if (owner == playerTwoInitial)
					playerTwoScore++;
			}
		}
	}
	
	/*
	 * The following function is responsible for initializing the 
	 * multidimensional array of boxes. It also sets the scale of the coordinate system
	 * and calculates the center position for each box.
	 */
	public void initializeBoxGrid()
	{
		//If the boxGrid is already initialized, return
		if (boxGrid != null)
			return;

		//Set the scale of the coordinate system
		NetDot.coSystem.scale(0, gridSizeX-1, 0, gridSizeY-1);

		//Initialize the multidimensional array of boxes
		boxGrid = new Box[gridSizeY-1][gridSizeX-1];
		
		//Iterate through it
		for (int x = 0; x < gridSizeX-1; x++)
		{
			/*
			 * Calculate the center x coordinate of the box by adding the
			 * offset + distance from starting x + half of the width of a box
			 */
			int xCoord = startingPositionX + (x * boxSize) + boxSize/2;

			for (int y = 0; y < gridSizeY-1; y++)
			{
				/*
				 * Calculate the center y coordinate of the box by adding the
				 * yOffset + distance from the starting y + half of the height
				 */
				int yCoord = startingPositionY + (y * boxSize) + boxSize/2;
				
				//Initialize the box at the correct place in the array and pass through the point using the xCoord and yCoor
				boxGrid[y][x] = new Box(new Point(xCoord, yCoord));
				//g.drawString("[" + y + ", " + x + "]", xCoord, yCoord);
			}
		}
	}
	
	/*
	 * The following function is responsible for drawing the game board.
	 * It draws the dots of the grid and draws the sides of the boxes that have any.
	 * 
	 * It takes one argument, which is a Graphics object.
	 */
	public void drawGameboard(Graphics g)
	{
		//Iterate through the number of dots
		for (int i = 0; i < gridSizeX; i++)
		{
			for (int j = 0; j < gridSizeY; j++)
			{
				//Calculate the x and y position using the offset + distance from original x/y value
				int x = startingPositionX + (i * boxSize);
				int y = startingPositionY + (j * boxSize);
				
				//Draw the dot
				g.fillOval(x, y, 3, 3);
			}
		}
		
		//Check if the boxGrid is null, if it is, do not run any of the code below
		if (boxGrid == null)
			return;

		//Iterate through the multidimensional array of boxes
		for (int y = 0; y < boxGrid.length; y++)
		{
			for (int x = 0; x < boxGrid[y].length; x++)
			{
				//Call the drawSides function and pass through the g Graphics object.
				boxGrid[y][x].drawSides(g);
			}
		}
		
		//g.drawLine(Dots.coSystem.userXToScreen(0, 400) + 50, Dots.coSystem.userYToScreen(0, 400) + 70,
		//Dots.coSystem.userXToScreen(8, 400) + 50, Dots.coSystem.userYToScreen(0, 400)+ 70);
	}
	
	/*
	 * The following function is responsible for resetting the game board.
	 * It iterates through all of the boxes and calls the reset function.
	 */
	public void resetBoard()
	{
		//Check if the boxGrid is null
		if (boxGrid == null)
			return;
	
		//Iterate through the multidimensional array of boxes
		for (int y = 0; y < boxGrid.length; y++)
		{
			for (int x = 0; x < boxGrid[y].length; x++)
			{
				//Call the reset function of the box
				boxGrid[y][x].reset();
			}
		}
	}
	
	/*
	 * The following function overrides the original paint method of the JPanel.
	 * It still calls the original paint function by calling super.paint(g).
	 * The function also draws the game board.
	 */
	public void paint(Graphics g)
	{
		//Call the original paint method of the JPanel
		super.paint(g);
		
		//Draw the game board
		drawGameboard(g);
	}
}
