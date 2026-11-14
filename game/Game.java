package game;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.image.BufferedImage;
import javax.swing.JFrame;
import javax.swing.JPanel;

public abstract class Game extends JPanel implements Runnable, MouseListener, MouseMotionListener, KeyListener {
	private static final long serialVersionUID = 1544878978114485164L;

	public static Dimension windowDim;	// External
	public static Dimension gameDim;	// Internal
	public static int scale;
	public static boolean fullscreen;

	public JFrame window;
	public boolean running;
	public Thread gameLoop;

	private BufferedImage canvas;
	private int drawX, drawY, drawW, drawH;   // where the canvas lands on the panel
	private volatile int windowMouseX, windowMouseY; // window pixels, written by Swing's thread

	public Game() {}
	
	public Game(String name, int width, int height, int scale) {
		// Init
		this.window = new JFrame(name);
		Game.fullscreen = (scale == 3); // Go fullscreen if scale is set to 3
		Game.gameDim = new Dimension(width, height);
		this.canvas = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

		if (Game.fullscreen) {
			Game.windowDim = Toolkit.getDefaultToolkit().getScreenSize();
			Game.scale = Math.max(1, Math.min(windowDim.width / width, windowDim.height / height));
			this.window.setUndecorated(true);   // must happen before pack()/setVisible()
		} else {
			Game.scale = scale;
			Game.windowDim = new Dimension(width * scale, height * scale);
		}
		this.drawW = windowDim.width;
		this.drawH = windowDim.height;

		// Listeners
		this.addMouseListener(this);
		this.addMouseMotionListener(this);
		this.addKeyListener(this);

		// Window
		this.setPreferredSize(Game.windowDim);
		this.setBackground(GameColor.BLACK);
		this.setFocusable(true);
		this.window.add(this);

		if (!Game.fullscreen) {
			this.window.setMinimumSize(Game.windowDim);
		}

		// Hide the real mouse cursor over the game
		BufferedImage blank = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		this.setCursor(Toolkit.getDefaultToolkit().createCustomCursor(blank, new Point(0, 0), "blank"));

		this.window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		this.window.setResizable(false);
		this.window.pack();
		this.window.setLocationRelativeTo(null);
	}
	
	// Abstract
	public abstract void init();
	public abstract void update();
	public abstract void render(Graphics g);

	// Screen pixels -> internal (game) pixels
	public int toGameX(int screenX) {
		return (int) Math.floor((screenX - this.drawX) * (double) Game.gameDim.width / this.drawW);
	}
	public int toGameY(int screenY) {
		return (int) Math.floor((screenY - this.drawY) * (double) Game.gameDim.height / this.drawH);
	}

	// Current mouse position in game pixels (call from update())
	public int getMouseX() {
		return toGameX(this.windowMouseX);
	}
	public int getMouseY() {
		return toGameY(this.windowMouseY);
	}

	// Override graphics methods
	@Override
	public void paintComponent(Graphics g) {
		super.paintComponent(g);

		Graphics graphics = this.canvas.getGraphics();
		graphics.setColor(GameColor.BLACK);
		graphics.fillRect(0, 0, Game.gameDim.width, Game.gameDim.height);
		this.render(graphics);
		graphics.dispose();

		// Fit the canvas inside the panel, centered
		double s = Math.min((double) getWidth() / Game.gameDim.width, (double) getHeight() / Game.gameDim.height);
		this.drawW = (int) (Game.gameDim.width * s);
		this.drawH = (int) (Game.gameDim.height * s);
		this.drawX = (getWidth() - this.drawW) / 2;
		this.drawY = (getHeight() - this.drawH) / 2;

		g.drawImage(this.canvas, this.drawX, this.drawY, this.drawW, this.drawH, null);
		Toolkit.getDefaultToolkit().sync();
	}

	// Mouse
	@Override public abstract void mousePressed(MouseEvent e);
	@Override public abstract void mouseReleased(MouseEvent e);
	@Override public abstract void mouseEntered(MouseEvent e);
	@Override public abstract void mouseExited(MouseEvent e);
	@Override public abstract void mouseClicked(MouseEvent e);
	
	@Override
	public void mouseMoved(MouseEvent e) {
		this.windowMouseX = e.getX();
		this.windowMouseY = e.getY();
	}
	@Override
	public void mouseDragged(MouseEvent e) {
		this.windowMouseX = e.getX();
		this.windowMouseY = e.getY();
	}

	// Keys
    @Override public abstract void keyPressed(KeyEvent e);
	@Override public abstract void keyReleased(KeyEvent e);
	@Override public abstract void keyTyped(KeyEvent e);

	@Override
	public void run() {
		while (running) {
			update();
			repaint();
			try {
				Thread.sleep(5);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
	}

	public final void start() {
		this.init();
		this.running = true;
		this.gameLoop = new Thread(this);
		this.gameLoop.start();

		if (Game.fullscreen) {
			GraphicsEnvironment.getLocalGraphicsEnvironment()
				.getDefaultScreenDevice().setFullScreenWindow(this.window);
		} else {
			this.window.setVisible(true);
		}
		this.requestFocus();
	}
}