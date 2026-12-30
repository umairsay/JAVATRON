package javatron;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

//the grid the bikes ride on. The trails are kept in two char arrays, one for 
//the horizontal lines and one for the vertical lines. 'e' means empty, 
//anything else is the color of the bike that left the trail.
class Gameboard
{
	//pixels between two grid lines
	static final int CELL = 15;
	
	private final int rows, cols;
	private char[][] horizontal;
	private char[][] vertical;
	
	//constructor
	public Gameboard(int r, int c)
	{
		rows = r;
		cols = c;
		horizontal = new char[r+1][c];
		vertical = new char[r][c+1];
		clear();
	}
	
	public void clear()
	{
		for(int i = 0; i < horizontal.length; i++)
			for(int j = 0; j < horizontal[0].length; j++)
				horizontal[i][j] = 'e';
		
		for(int i = 0; i < vertical.length; i++)
			for(int j = 0; j < vertical[0].length; j++)
				vertical[i][j] = 'e';
	}
	
	//leaves a trail on the line the bike is about to ride along
	public void setWall(Bike bike)
	{
		int x = bike.getX(), y = bike.getY();
		char color = bike.getColor();
		
		switch(bike.getDirection())
		{
			case 'l':
				horizontal[x][y-1] = color;
				break;
			case 'r':
				horizontal[x][y] = color;
				break;
			case 'u':
				vertical[x-1][y] = color;
				break;
			case 'd':
				vertical[x][y] = color;
		}
	}
	
	public boolean isOnBoard(int x, int y)
	{
		return x >= 0 && x <= rows && y >= 0 && y <= cols;
	}
	
	//checks if any of the four lines that meet at this point has a trail on it
	public boolean hasTrail(int x, int y)
	{
		return (y > 0 && horizontal[x][y-1] != 'e')
			|| (y < cols && horizontal[x][y] != 'e')
			|| (x > 0 && vertical[x-1][y] != 'e')
			|| (x < rows && vertical[x][y] != 'e');
	}
	
	public void removeTrail(char color)
	{
		for(int i = 0; i < horizontal.length; i++)
			for(int j = 0; j < horizontal[0].length; j++)
				if(horizontal[i][j] == color)
					horizontal[i][j] = 'e';
		
		for(int i = 0; i < vertical.length; i++)
			for(int j = 0; j < vertical[0].length; j++)
				if(vertical[i][j] == color)
					vertical[i][j] = 'e';
	}
	
	public static Color getColor(char c)
	{
		return c == 'c' ? new Color(111,195,223) : new Color(255,255,51);
	}
	
	public void paint(Graphics2D g)
	{
		g.setColor(new Color(2,6,16));
		g.fillRect(0, 0, cols*CELL, rows*CELL);
		
		//tron grid lines
		g.setStroke(new BasicStroke(1));
		g.setColor(new Color(20,40,105));
		for(int i = 0; i <= rows; i++)
			g.drawLine(0, i*CELL, cols*CELL, i*CELL);
		for(int j = 0; j <= cols; j++)
			g.drawLine(j*CELL, 0, j*CELL, rows*CELL);
		
		//outer wall
		g.setStroke(new BasicStroke(3));
		g.setColor(new Color(77,77,255));
		g.drawRect(0, 0, cols*CELL, rows*CELL);
		
		//trails: a wide see-through line for the glow, then the bright line
		paintTrails(g, 11, 60);
		paintTrails(g, 5, 255);
	}
	
	private void paintTrails(Graphics2D g, int width, int alpha)
	{
		//flat ends for the glow so that the pieces don't overlap
		g.setStroke(new BasicStroke(width, alpha == 255 ? BasicStroke.CAP_ROUND : BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
		
		for(int i = 0; i < horizontal.length; i++)
			for(int j = 0; j < horizontal[0].length; j++)
				if(horizontal[i][j] != 'e')
				{
					g.setColor(fade(getColor(horizontal[i][j]), alpha));
					g.drawLine(j*CELL, i*CELL, (j+1)*CELL, i*CELL);
				}
		
		for(int i = 0; i < vertical.length; i++)
			for(int j = 0; j < vertical[0].length; j++)
				if(vertical[i][j] != 'e')
				{
					g.setColor(fade(getColor(vertical[i][j]), alpha));
					g.drawLine(j*CELL, i*CELL, j*CELL, (i+1)*CELL);
				}
	}
	
	static Color fade(Color c, int alpha)
	{
		return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
	}
}
