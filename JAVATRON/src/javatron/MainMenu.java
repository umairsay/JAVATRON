package javatron;

import java.awt.BasicStroke;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.LinearGradientPaint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

//the window, with the home screen, the instructions and the game
public class MainMenu extends JFrame
{
	//everything is drawn at this size, then scaled to fit the window
	static final int SCREEN_W = 1075, SCREEN_H = 750;
	
	private final CardLayout cards = new CardLayout();
	private final JPanel screens = new JPanel(cards);
	private final Game game = new Game(() -> cards.show(screens, "home"));
	
	public MainMenu()
	{
		super("Javatron");
		screens.add(createHome(), "home");
		screens.add(createInstructions(), "instructions");
		screens.add(game, "game");
		add(screens);
		pack();
		
		//makes the window smaller if it doesn't fit on the screen
		Rectangle space = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
		setSize(Math.min(getWidth(), space.width), Math.min(getHeight(), space.height));
		setLocationRelativeTo(null);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
	}
	
	private Screen createHome() //creates the homeScreen
	{
		Screen home = new Screen()
		{
			void paintScreen(Graphics2D g)
			{
				paintBackground(g);
				drawTitle(g, "JAVATRON", 230, 100, 400, 80, 63);
			}
		};
		
		home.addButton("Play Game", 100, 300, event -> startGame());
		home.addButton("Instructions", 100, 340, event -> cards.show(screens, "instructions"));
		return home;
	}
	
	private void startGame()
	{
		cards.show(screens, "game");
		game.requestFocusInWindow();
		game.newGame();
	}
	
	//creates the instructions page
	private Screen createInstructions()
	{
		Screen instructions = new Screen()
		{
			void paintScreen(Graphics2D g)
			{
				paintBackground(g);
				g.setColor(new Color(0,0,0,150));
				g.fillRect(0, 0, SCREEN_W, SCREEN_H);
				
				drawTitle(g, "INSTRUCTIONS", SCREEN_W/2 - 230, 60, 460, 70, 48);
				drawKeys(g, "PLAYER 1", new String[]{"W", "A", "S", "D"}, 300, Gameboard.getColor('c'));
				drawKeys(g, "PLAYER 2", new String[]{"\u2191", "\u2190", "\u2193", "\u2192"}, SCREEN_W - 300, Gameboard.getColor('y'));
				
				drawCentered(g, "Don't hit a wall or a trail, even your own.", SCREEN_W/2, 470, 24, Color.WHITE);
				drawCentered(g, "The last bike left wins the round. First to " + Game.WINS_NEEDED + " wins the game.", SCREEN_W/2, 510, 24, Color.WHITE);
				drawCentered(g, "P  pause      ESC  menu", SCREEN_W/2, 560, 20, Color.LIGHT_GRAY);
			}
		};
		
		instructions.addButton("Back", 100, 630, event -> cards.show(screens, "home"));
		return instructions;
	}
	
	//four keys laid out like they are on the keyboard: up, left, down, right
	private static void drawKeys(Graphics2D g, String player, String[] keys, int x, Color color)
	{
		drawCentered(g, player, x, 210, 28, color);
		int[] keyX = {x, x - 70, x, x + 70}, keyY = {240, 310, 310, 310};
		for(int i = 0; i < 4; i++)
		{
			g.setColor(Color.BLACK);
			g.fillRoundRect(keyX[i] - 30, keyY[i], 60, 60, 12, 12);
			g.setColor(color);
			g.setStroke(new BasicStroke(2));
			g.drawRoundRect(keyX[i] - 30, keyY[i], 60, 60, 12, 12);
			drawCentered(g, keys[i], keyX[i], keyY[i] + 40, 28, color);
		}
	}
	
	//night sky over a grid that runs off to the horizon
	private static void paintBackground(Graphics2D g)
	{
		int horizon = 450, middle = 640;
		g.setPaint(new GradientPaint(0, 0, new Color(0,3,10), 0, horizon, new Color(6,62,82)));
		g.fillRect(0, 0, SCREEN_W, horizon);
		g.setPaint(new GradientPaint(0, horizon, new Color(4,44,60), 0, SCREEN_H, new Color(0,4,10)));
		g.fillRect(0, horizon, SCREEN_W, SCREEN_H - horizon);
		
		g.setStroke(new BasicStroke(1.5f));
		g.setPaint(new GradientPaint(0, horizon, new Color(111,195,223,30), 0, SCREEN_H, new Color(111,195,223,170)));
		for(int i = -30; i <= 30; i++)
			g.drawLine(middle + i*12, horizon, middle + i*130, SCREEN_H);
		for(double y = 4; y < SCREEN_H - horizon; y *= 1.35)
			g.drawLine(0, horizon + (int)y, SCREEN_W, horizon + (int)y);
		
		//glow on the horizon
		for(int i = 12; i > 0; i--)
		{
			g.setColor(new Color(111,195,223,14));
			g.fillRect(0, horizon - i*2, SCREEN_W, i*4);
		}
		g.setColor(new Color(200,240,255));
		g.fillRect(0, horizon - 1, SCREEN_W, 2);
		
		//two bikes racing towards the front
		paintTrail(g, Gameboard.getColor('c'), middle - 24, horizon, middle - 165, 640);
		paintTrail(g, Gameboard.getColor('y'), middle + 24, horizon, middle + 220, 700);
	}
	
	//a trail that gets wider as it gets closer, with a bike at the end
	private static void paintTrail(Graphics2D g, Color color, int x1, int y1, int x2, int y2)
	{
		g.setColor(Gameboard.fade(color, 60));
		g.fillPolygon(new int[]{x1, x2 - 14, x2 + 14}, new int[]{y1, y2, y2}, 3);
		g.setColor(color);
		g.fillPolygon(new int[]{x1, x2 - 5, x2 + 5}, new int[]{y1, y2, y2}, 3);
		g.setColor(Gameboard.fade(color, 90));
		g.fillOval(x2 - 24, y2 - 24, 48, 48);
		g.setColor(Color.WHITE);
		g.fillRoundRect(x2 - 8, y2 - 14, 16, 28, 14, 14);
	}
	
	static Font font(int size)
	{
		return new Font(Font.SANS_SERIF, Font.BOLD, size);
	}
	
	static void drawCentered(Graphics2D g, String text, int x, int y, int size, Color color)
	{
		g.setFont(font(size));
		g.setColor(color);
		g.drawString(text, x - g.getFontMetrics().stringWidth(text)/2, y);
	}
	
	//text with a white border around it
	private static void drawTitle(Graphics2D g, String text, int x, int y, int width, int height, int size)
	{
		g.setColor(Color.WHITE);
		g.setStroke(new BasicStroke(2));
		g.drawRect(x, y, width, height);
		drawCentered(g, text, x + width/2, y + height/2 + size*36/100, size, Color.WHITE);
	}
	
	//a panel that is drawn at SCREEN_W x SCREEN_H and scaled to fit the window
	static abstract class Screen extends JPanel
	{
		Screen()
		{
			super(null);
			setBackground(Color.BLACK);
			setPreferredSize(new Dimension(SCREEN_W, SCREEN_H));
		}
		
		abstract void paintScreen(Graphics2D g);
		
		void addButton(String name, int x, int y, ActionListener action)
		{
			MenuItem item = new MenuItem(name, x, y);
			item.addActionListener(action);
			add(item);
		}
		
		private double scale()
		{
			return Math.min(getWidth() / (double)SCREEN_W, getHeight() / (double)SCREEN_H);
		}
		
		public void doLayout()
		{
			double s = scale(), left = (getWidth() - SCREEN_W*s) / 2, top = (getHeight() - SCREEN_H*s) / 2;
			for(int i = 0; i < getComponentCount(); i++)
			{
				MenuItem item = (MenuItem)getComponent(i);
				item.setBounds((int)(left + item.x*s), (int)(top + item.y*s), (int)(MenuItem.W*s), (int)(MenuItem.H*s));
			}
		}
		
		protected void paintComponent(Graphics graphics)
		{
			super.paintComponent(graphics);
			Graphics2D g = (Graphics2D)graphics.create();
			smooth(g);
			double s = scale();
			g.translate((getWidth() - SCREEN_W*s) / 2, (getHeight() - SCREEN_H*s) / 2);
			g.scale(s, s);
			g.clipRect(0, 0, SCREEN_W, SCREEN_H);
			paintScreen(g);
			g.dispose();
		}
	}
	
	private static void smooth(Graphics2D g)
	{
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
	}
	
	//creates the individual menu item 
	private static class MenuItem extends JButton
	{
		static final int W = 200, H = 34;
		final int x, y;
		
		MenuItem(String name, int x, int y)
		{
			super(name);
			this.x = x;
			this.y = y;
			setBorderPainted(false);
			setContentAreaFilled(false);
			setOpaque(false);
		}
		
		protected void paintComponent(Graphics graphics)
		{
			Graphics2D g = (Graphics2D)graphics.create();
			smooth(g);
			g.scale(getWidth() / (double)W, getHeight() / (double)H);
			
			//cyan when it is pressed, a blue highlight when the mouse is over it
			if(getModel().isPressed())
				g.setColor(Color.CYAN);
			else if(getModel().isRollover() || isFocusOwner())
				g.setPaint(new LinearGradientPaint(0, 0, W, 0, new float[]{0, .1f, .9f, 1}, 
						new Color[]{Color.CYAN, Color.BLACK, Color.BLACK, Color.CYAN}));
			else
				g.setColor(new Color(0,0,0,180));
			g.fillRect(0, 0, W, H);
			
			g.setColor(Color.WHITE);
			g.fillRect(0, 0, W, 1);
			g.fillRect(0, H - 1, W, 1);
			drawCentered(g, getText(), W/2, 24, 19, Color.WHITE);
			g.dispose();
		}
	}
	
	//the main method that launches all the code
	public static void main(String[] args) 
	{
		SwingUtilities.invokeLater(() -> new MainMenu().setVisible(true));
	}
}
