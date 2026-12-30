package javatron;

import java.util.LinkedList;

public class Bike 
{
	//x is the row and y is the column of the grid point the bike is on
	private int x, y;
	private char direction, c; 
	private boolean derezzed; 
	//turns that were pressed but not made yet, so two quick turns both count
	private LinkedList<Character> turns = new LinkedList<Character>();
	
	//creates new bike with certain color, starting point and direction
	public Bike(char color, int x1, int y1, char d)
	{
		c = color; 
		x = x1;
		y = y1;
		direction = d;
	}
	
	public void move()
	{
		x = getNextX();
		y = getNextY();
	}
	
	//the grid point the bike will be on after it moves
	public int getNextX()
	{
		if(direction == 'u')
			return x - 1;
		if(direction == 'd')
			return x + 1;
		return x;
	}
	public int getNextY()
	{
		if(direction == 'l')
			return y - 1;
		if(direction == 'r')
			return y + 1;
		return y;
	}
	
	//saves a turn for the next move. A bike can't turn back into its own trail
	public void turn(char d)
	{
		char last = turns.isEmpty() ? direction : turns.getLast();
		if(turns.size() < 2 && d != last && d != opposite(last))
			turns.add(d);
	}
	
	//makes the next saved turn, if there is one
	public void makeTurn()
	{
		if(!turns.isEmpty())
			direction = turns.removeFirst();
	}
	
	private static char opposite(char d)
	{
		switch(d)
		{
			case 'u': return 'd';
			case 'd': return 'u';
			case 'l': return 'r';
			default:  return 'l';
		}
	}

	public int getX()
	{
		return x;
	}
	public int getY()
	{
		return y;
	}
	
	public char getColor()
	{
		return c;
	}
	
	public char getDirection()
	{
		return direction;
	}
	
	public boolean isDerezzed()
	{
		return derezzed;
	}
	public void setDerezzed()
	{
		derezzed = true;
	}
}
