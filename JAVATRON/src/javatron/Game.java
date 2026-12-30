package javatron;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import javax.swing.Timer;

//a match between two bikes on one keyboard. First to 3 rounds wins.
public class Game extends MainMenu.Screen implements ActionListener
{
	static final int ROWS = 40, COLS = 66, WINS_NEEDED = 3;
	//milliseconds between two moves
	private static final int SPEED = 60;
	private static final int COUNTDOWN_MOVES = 30, CRASH_MOVES = 12;
	
	static final int COUNTDOWN = 0, PLAYING = 1, ROUND_OVER = 2, GAME_OVER = 3;
	
	private final Runnable backToMenu;
	private final Timer gameTimer = new Timer(SPEED, this);
	private final Gameboard gameboard = new Gameboard(ROWS, COLS);
	private final int[] roundWins = new int[2]; // stores each player's wins
	private Bike[] bikes;
	private int numRounds, state, movesInState;
	private int winner; // who won the round, or -1 for a tie
	private boolean paused;
	
	//constructor
	public Game(Runnable backToMenu)
	{
		this.backToMenu = backToMenu;
		setFocusable(true);
		setFocusTraversalKeysEnabled(false);
		
		addKeyListener(new KeyAdapter()
		{
			public void keyPressed(KeyEvent e)
			{
				pressKey(e.getKeyCode());
			}
		});
		
		//pauses if the window is no longer the one being typed in
		addFocusListener(new FocusAdapter()
		{
			public void focusLost(FocusEvent e)
			{
				if(gameTimer.isRunning() && (state == COUNTDOWN || state == PLAYING))
					paused = true;
				repaint();
			}
		});
		newRound();
	}
	
	//starts a match from the first round
	public void newGame()
	{
		roundWins[0] = 0;
		roundWins[1] = 0;
		numRounds = 0;
		newRound();
		gameTimer.start();
	}
	
	public void stop()
	{
		gameTimer.stop();
	}
	
	//clears the board and puts both bikes back at the start
	public void newRound()
	{
		numRounds++;
		gameboard.clear();
		bikes = new Bike[]
		{
			//first bike is cyan, facing right. 2nd is yellow, facing left
			new Bike('c', ROWS/2, COLS/4, 'r'),
			new Bike('y', ROWS/2, COLS - COLS/4, 'l')
		};
		paused = false;
		setState(COUNTDOWN);
	}
	
	private void setState(int s)
	{
		state = s;
		movesInState = 0;
		repaint();
	}
	
	void pressKey(int key)
	{
		if(key == KeyEvent.VK_ESCAPE)
		{
			stop();
			backToMenu.run();
			return;
		}
		
		if(state == ROUND_OVER || state == GAME_OVER)
		{
			//waits for the crash to finish before the next round can start
			if(key == KeyEvent.VK_SPACE && movesInState >= CRASH_MOVES)
			{
				if(state == GAME_OVER)
					newGame();
				else
					newRound();
			}
			return;
		}
		
		if(key == KeyEvent.VK_P || (paused && key == KeyEvent.VK_SPACE))
		{
			paused = !paused;
			repaint();
			return;
		}
		if(paused)
			return;
		
		switch(key)
		{
			//player 1
			case KeyEvent.VK_W: bikes[0].turn('u'); break;
			case KeyEvent.VK_S: bikes[0].turn('d'); break;
			case KeyEvent.VK_A: bikes[0].turn('l'); break;
			case KeyEvent.VK_D: bikes[0].turn('r'); break;
			//player 2
			case KeyEvent.VK_UP:    bikes[1].turn('u'); break;
			case KeyEvent.VK_DOWN:  bikes[1].turn('d'); break;
			case KeyEvent.VK_LEFT:  bikes[1].turn('l'); break;
			case KeyEvent.VK_RIGHT: bikes[1].turn('r'); break;
		}
	}
	
	//runs every time the timer ticks
	public void actionPerformed(ActionEvent e)
	{
		if(paused)
			return;
		
		movesInState++;
		if(state == COUNTDOWN && movesInState >= COUNTDOWN_MOVES)
			setState(PLAYING);
		else if(state == PLAYING)
			moveBikes();
		else if((state == ROUND_OVER || state == GAME_OVER) && movesInState == CRASH_MOVES)
			for(Bike bike : bikes)
				if(bike.isDerezzed())
					gameboard.removeTrail(bike.getColor());
		repaint();
	}
	
	//both bikes are checked before either one moves, so neither has an advantage
	private void moveBikes()
	{
		for(Bike bike : bikes)
			bike.makeTurn();
		
		boolean[] crashed = new boolean[2];
		for(int i = 0; i < 2; i++)
			crashed[i] = checkCollide(bikes[i], bikes[1-i]);
		
		for(int i = 0; i < 2; i++)
		{
			if(crashed[i])
				bikes[i].setDerezzed();
			else
			{
				gameboard.setWall(bikes[i]);
				bikes[i].move();
			}
		}
		
		if(crashed[0] || crashed[1])
			checkRoundStatus();
	}
	
	private boolean checkCollide(Bike bike, Bike other)
	{
		int x = bike.getNextX(), y = bike.getNextY();
		
		return !gameboard.isOnBoard(x, y)
			|| gameboard.hasTrail(x, y)
			//the spot the other bike is on, or the spot it is moving to
			|| (x == other.getX() && y == other.getY())
			|| (x == other.getNextX() && y == other.getNextY());
	}
	
	//the bike that is left gets a point. If both crashed, nobody does
	private void checkRoundStatus()
	{
		if(bikes[0].isDerezzed() && bikes[1].isDerezzed())
			winner = -1;
		else
		{
			winner = bikes[0].isDerezzed() ? 1 : 0;
			roundWins[winner]++;
		}
		setState(checkEndGame() ? GAME_OVER : ROUND_OVER);
	}
	
	public boolean checkEndGame()
	{
		return roundWins[0] == WINS_NEEDED || roundWins[1] == WINS_NEEDED;
	}
	
	int getState()
	{
		return state;
	}
	int getWinner()
	{
		return winner;
	}
	int getWins(int player)
	{
		return roundWins[player];
	}
	Bike getBike(int player)
	{
		return bikes[player];
	}
	
	void paintScreen(Graphics2D g)
	{
		g.setColor(Color.BLACK);
		g.fillRect(0, 0, MainMenu.SCREEN_W, MainMenu.SCREEN_H);
		
		paintScore(g, 0, 43);
		paintScore(g, 1, MainMenu.SCREEN_W - 43);
		MainMenu.drawCentered(g, "ROUND " + numRounds, MainMenu.SCREEN_W/2, 58, 30, Color.WHITE);
		
		int left = (MainMenu.SCREEN_W - COLS*Gameboard.CELL) / 2, top = 90;
		g.translate(left, top);
		gameboard.paint(g);
		for(Bike bike : bikes)
			paintBike(g, bike);
		g.translate(-left, -top);
		
		MainMenu.drawCentered(g, "P  pause      ESC  menu", MainMenu.SCREEN_W/2, 725, 16, Color.GRAY);
		paintMessage(g);
	}
	
	//player's name and a box for each win needed
	private void paintScore(Graphics2D g, int player, int x)
	{
		Color color = Gameboard.getColor(bikes[player].getColor());
		String name = "PLAYER " + (player + 1);
		g.setFont(MainMenu.font(22));
		g.setColor(color);
		int side = player == 0 ? 1 : -1;
		g.drawString(name, player == 0 ? x : x - g.getFontMetrics().stringWidth(name), 45);
		
		g.setStroke(new BasicStroke(2));
		for(int i = 0; i < WINS_NEEDED; i++)
		{
			int boxX = x + side*i*30 - (player == 0 ? 0 : 20);
			if(i < roundWins[player])
				g.fillRect(boxX, 58, 20, 12);
			g.drawRect(boxX, 58, 20, 12);
		}
	}
	
	private void paintBike(Graphics2D g, Bike bike)
	{
		int x = bike.getY()*Gameboard.CELL, y = bike.getX()*Gameboard.CELL;
		Color color = Gameboard.getColor(bike.getColor());
		
		if(bike.isDerezzed())
		{
			//ring that grows and fades where the bike crashed
			int size = Math.min(movesInState, CRASH_MOVES);
			g.setStroke(new BasicStroke(4));
			g.setColor(Gameboard.fade(color, 255 - size*14));
			int r = 8 + size*4;
			g.drawOval(x - r, y - r, r*2, r*2);
			g.drawLine(x - 7, y - 7, x + 7, y + 7);
			g.drawLine(x - 7, y + 7, x + 7, y - 7);
			return;
		}
		
		g.setColor(Gameboard.fade(color, 90));
		g.fillOval(x - 12, y - 12, 24, 24);
		boolean sideways = bike.getDirection() == 'l' || bike.getDirection() == 'r';
		int w = sideways ? 18 : 10, h = sideways ? 10 : 18;
		g.setColor(Color.WHITE);
		g.fillRoundRect(x - w/2, y - h/2, w, h, 8, 8);
	}
	
	private void paintMessage(Graphics2D g)
	{
		if(paused)
			paintBox(g, "PAUSED", "Press SPACE to keep going", Color.WHITE);
		else if(state == COUNTDOWN)
		{
			int number = 3 - movesInState * 3 / COUNTDOWN_MOVES;
			MainMenu.drawCentered(g, "" + number, MainMenu.SCREEN_W/2, 330, 110, Color.WHITE);
			MainMenu.drawCentered(g, "W A S D", 290, 440, 24, Gameboard.getColor('c'));
			MainMenu.drawCentered(g, "ARROW KEYS", MainMenu.SCREEN_W - 290, 440, 24, Gameboard.getColor('y'));
		}
		else if((state == ROUND_OVER || state == GAME_OVER) && movesInState >= CRASH_MOVES)
		{
			Color color = winner == -1 ? Color.WHITE : Gameboard.getColor(bikes[winner].getColor());
			if(state == GAME_OVER)
				paintBox(g, "PLAYER " + (winner + 1) + " WINS THE GAME", "Press SPACE to play again", color);
			else if(winner == -1)
				paintBox(g, "TIE", "Press SPACE for the next round", color);
			else
				paintBox(g, "PLAYER " + (winner + 1) + " WINS THE ROUND", "Press SPACE for the next round", color);
		}
	}
	
	private void paintBox(Graphics2D g, String title, String text, Color color)
	{
		int w = 640, h = 150, x = (MainMenu.SCREEN_W - w) / 2, y = 315;
		g.setColor(new Color(0,0,0,215));
		g.fillRect(x, y, w, h);
		g.setColor(color);
		g.setStroke(new BasicStroke(2));
		g.drawRect(x, y, w, h);
		MainMenu.drawCentered(g, title, MainMenu.SCREEN_W/2, y + 70, 36, color);
		MainMenu.drawCentered(g, text, MainMenu.SCREEN_W/2, y + 115, 20, Color.WHITE);
	}
}
