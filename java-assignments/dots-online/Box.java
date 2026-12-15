/*
 * Bryson Lewis | CSE223 | 05/27/2026
 * 
 * The following class is responsible for handling the aspects of the boxes of the grid.
 * It contains various functions related to drawing sides, determining connected sides,
 * and determining the correct side the user wanted.
 */
 
//Standard imports
import java.awt.Graphics;
import java.awt.Point;

public class Box {

	/*
	 * This static function is responsible for determining the parallel side or connected side.
	 * Since one box's side is another box's side. For example, the top side of one box may be the bottom
	 * of another box. 
	 * 
	 * It takes one argument, which is a side and returns the connected/parallel side.
	 */
	public static String getParallelSide(String side)
	{
		//Check if the side is the top and return the bottom
		if (side.equals("top"))
			return "bottom";
		
		//Check if the side is the bottom and return the top
		if (side.equals("bottom"))
			return "top";
		
		//Check if the side is the left and return the right
		if (side.equals("left"))
			return "right";
		
		//Check if the side is the right and return the left
		if (side.equals("right"))
			return "left";
			
		//An error with the input not matching any of the previous cases
		System.out.println("ERROR: FAILED TO RETRIEVE PARALLEL FOR " + side);
		return "null";
	}

	//Booleans to keep track of what lines are drawn
	private boolean t, b, l, r;
	
	//Character to keep track of what player owns the box
	private char p;
	
	//Points to keep track of the corners
	private Point topLeftCorner, topRightCorner;
	private Point bottomLeftCorner, bottomRightCorner;
	private Point centerBoxPosition;

	/*
	 * The following constructor takes an argument which is the center position of the box.
	 * From the center position, it calculates the positions of the corners.
	 * it also sets the sides to false and the owner to blank.
	 */
	public Box(Point centerPosition)
	{
		t = b = l = r = false;
		p = ' ';

		centerBoxPosition = centerPosition;
		topLeftCorner = new Point(centerPosition.x - 25, centerPosition.y - 25);
		topRightCorner = new Point(centerPosition.x + 25, centerPosition.y - 25);
		bottomLeftCorner = new Point(centerPosition.x - 25, centerPosition.y + 25);
		bottomRightCorner = new Point(centerPosition.x + 25, centerPosition.y + 25);
	}
	
	/*
	 * Simple accessor function to get the owner initial of the box.
	 */
	public char getPlayerOwner()
	{
		return p;
	}
	
	/*
	 * Resets the values of the box, specifically the side booleans and the owner. 
	 * The center position and corners do not change, so there is no need to recalculate them.
	 */
	public void reset()
	{
		t = b = l = r = false;
		p = ' ';
	}
	
	/*
	 * The following function returns a boolean value. The boolean value is tied to
	 * one of the values of the sides. It takes a string argument and checks for comparisons,
	 * returning the corresponding side boolean value.
	 */
	public boolean getSideValue(String side)
	{
		//Check if the side is the top and return the top boolean
		if (side.equals("top"))
			return t;
			
		//Check if the side is the bottom and return the bottom boolean
		if (side.equals("bottom"))
			return b;
		
		//Check if the side is the left and return the left boolean
		if (side.equals("left"))
			return l;
			
		//Check if the side is the right and return the right boolean
		if (side.equals("right"))
			return r;
			
		//No match, print an error and return a default value
		System.out.println("ERROR: UNABLE TO GET SIDE VALUE FOR " + side);
		return false;
	}
	
	/*
	 * The following function is responsible for drawing the sides of the box.
	 * It takes a Graphics object as an argument, and using the corners, draws lines depending
	 * on the boolean values of the sides.
	 */
	public void drawSides(Graphics g)
	{
		//If the top is drawn, use the top left and top right corners to draw a line
		if (t)
		{
			g.drawLine(topLeftCorner.x, topLeftCorner.y, topRightCorner.x, topRightCorner.y);
		}
		
		//If the bottom is drawn, use the bottom left and bottom right corners to draw a line
		if (b)
		{
			g.drawLine(bottomLeftCorner.x, bottomLeftCorner.y, bottomRightCorner.x, bottomRightCorner.y);
		}
		
		//If the left is drawn, use the top left and bottom left corners to draw a line
		if (l)
		{
			g.drawLine(topLeftCorner.x, topLeftCorner.y, bottomLeftCorner.x, bottomLeftCorner.y);
		}
		
		//If the right is drawn, use the top right and bottom right corners to draw a line
		if (r)
		{
			g.drawLine(topRightCorner.x, topRightCorner.y, bottomRightCorner.x, bottomRightCorner.y);
		}
		
		//Draw the text corresponding to the owner of the box
		g.drawString(String.valueOf(p), centerBoxPosition.x, centerBoxPosition.y);
	}
	
	/*
	 * This function is responsible for updating the boolean values for the sides and determining
	 * if the box has been solved. If it has, the player keeps their turn and gets to go again.
	 * 
	 * It takes two arguments, a string which is determines the side, and a reference to the GamePanel object.
	 */
	public void updateBoxData(String side, GamePanel gp)
	{
		//Check if the side is the top and if so, set the top boolean to true
		if (side.equals("top"))
		{
			t = true;
		}
		
		//Check if the side is the bottom and set the bottom boolean to true
		if (side.equals("bottom"))
		{
			b = true;
		}
		
		//Check if the side is the left and set the left boolean to true
		if (side.equals("left"))
		{
			l = true;
		}
		
		//Check if the side is the right and set the right boolean to true
		if (side.equals("right"))
		{
			r = true;
		}
		
		//The box is solved when the top, bottom, left, and right sides are all set to true
		boolean solved = t && b && l && r;
		
		//If the box is solved
		if (solved)
		{
			//Don't change turns
			gp.setKeepTurn(true);
			
			//Set the owner equal to the current player's turn
			p = gp.getCurrentPlayerInitial();
		}
	}
	
	/*
	 * The following function is responsible for determining what the closest side of the box is
	 * depending on where the mouse was when it clicked. It takes one argument, which is the mouse position
	 * of where the click happened. It uses the midpoint of each side, calculates the distance to each, and picks the 
	 * one with the smallest distance.
	 */
	public String getClosestSide(Point mousePosition)
	{
		//Calculate the midpoints of each side by using the midpoint formula (x1 + x2)/2 and (y1 + y2)/2
		Point topMid = new Point((topLeftCorner.x + topRightCorner.x)/2, (topLeftCorner.y + topRightCorner.y)/2);
		Point bottomMid = new Point((bottomLeftCorner.x + bottomRightCorner.x)/2, (bottomLeftCorner.y + bottomRightCorner.y)/2);
		Point leftMid = new Point((topLeftCorner.x + bottomLeftCorner.x)/2, (topLeftCorner.y + bottomLeftCorner.y)/2);
		Point rightMid = new Point((topRightCorner.x + bottomRightCorner.x)/2, (topRightCorner.y + bottomRightCorner.y)/2);
		//Point topMid = new Point(topLeftCorner.x + 25, topLeftCorner.y);
		//Point bottomMid = new Point(bottomLeftCorner.x + 25, bottomLeftCorner.y);
		//Point leftMid = new Point(topLeftCorner.x, topLeftCorner.y + 25);
		//Point rightMid = new Point(topRightCorner.x, topRightCorner.y + 25);
		
		//Calculate the distance from the mouse click position and the mid points of each side
		double distanceToTop = mousePosition.distanceSq(topMid);
		double distanceToBottom = mousePosition.distanceSq(bottomMid);
		double distanceToLeft = mousePosition.distanceSq(leftMid);
		double distanceToRight = mousePosition.distanceSq(rightMid);
		
		//Set a default min distance, which is the top by default
		double minDistance = distanceToTop;
		
		//Set the side string to the default, which is the top
		String side = "top";
		
		//Check if the distance to the bottom midpoint is less than the min distance so far
		if (distanceToBottom < minDistance)
		{
			//Set the min distance and side to the bottom
			minDistance = distanceToBottom;
			side = "bottom";
		}
		
		//Check if the distance to the right midpoint is less than the min distance
		if (distanceToRight < minDistance)
		{
			//Set the min distance and the side to the right
			minDistance = distanceToRight;
			side = "right";
		}
		
		//Check if the distance to the left midpoint is less than the min distance
		if (distanceToLeft < minDistance)
		{
			//Set the min distance and side to the left
			minDistance = distanceToLeft;
			side = "left";
		}
		
		//Return the closest side
		return side;
	}
}
