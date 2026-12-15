/*
 * Bryson Lewis | CSE223 | 05/27/2027
 * 
 * The following Java file is responsible for handling the coordinate system.
 * It contains functions for converting user coordinates to screen coordinates
 * and screen coordinates to user coordinates. This is used for the grid, to 
 * convert mouse position to grid position.
 */

public class CoordinateSystem {
	//X and y max and min values
	private int xMin, xMax, yMin, yMax;

	/*
	 * The scale function is responsible for setting the 
	 * x and y min and max values.
	 */
	public void scale(int xMin, int xMax, int yMin, int yMax)
	{
		this.xMin = xMin;
		this.xMax = xMax;
		this.yMin = yMin;
		this.yMax = yMax;
	}

	/*
	 * The userXToScreen function is responsible for converting a user x coordinate to screen space.
	 * It takes two arguments, a user x value, and a value for the width.
	 * It uses the equation newX = width/(xMax-xMin) * (x-xMin) and breaks up the equation
	 * into different variables.
	 * 
	 * It returns an X in terms of screen coordinates.
	 */
	public int userXToScreen(double x, double width)
	{
		//Get the scale factor that will be multiplied by (x - xMin)
		double scaleFactor = width/(xMax - xMin);
		
		//Get the difference between x and xMin
		double difference = (x - xMin);
		
		//Multiply the difference by the scaleFactor
		double finalX = difference * scaleFactor;

		//System.out.println("SF = " + scaleFactor + " multiplier = " + multiplier + " outcome = " + finalX);
		
		//Return the result
		return (int)finalX;
	}

	/*
	 * Similar to the userXToScreen function, this function instead takes a Y value.
	 * It takes a user Y value and the height as arguments. It uses the equation
	 * newY = height/(yMax-yMin) * (y-yMin) to translate the coordinate.
	 * 
	 * It returns a Y in terms of screen coordinates.
	 */
	public int userYToScreen(double y, double height)
	{
		//Calculate the scale factor 
		double scaleFactor = height/(yMax - yMin);
		
		//Get the difference
		double difference = (y - yMin);
		
		//Multiply the difference by the scaleFactor
		double finalY = difference * scaleFactor;
		
		//Return the result
		return (int)finalY;
	}
	
	/*
	 * This function is a reverse of userXToScreen. It converts an x screen
	 * coordinate to a user coordinate. It takes two arguments, an x value and a width value.
	 */
	public int screenXToUser(double x, double width)
	{
		//Determine the scale factor
		double scaleFactor = (xMax - xMin)/width;
		
		//Multiply the x by the scale factor and add xMin
		double product = (x * scaleFactor) + xMin;
		
		//Return the result
		return (int)product;
	}

	/*
	 * This function is a reverse of userYToScreen. It converts a y screen coordinate
	 * to a user coordinate. It takes two arguments, a y value and a height value.
	 */
	public int screenYToUser(double y, double height)
	{
		//Calculate the scale factor
		double scaleFactor = (yMax - yMin)/height;
		
		//Multiply the y value by the scaleFactor and add yMin
		double product = (y * scaleFactor) + yMin;
		
		//Return the result
		return (int)product;
	}
}
