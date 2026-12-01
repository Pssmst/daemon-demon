package game;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.image.BufferedImage;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public abstract class Game extends JPanel implements Runnable, MouseListener, MouseMotionListener, MouseWheelListener, KeyListener {
	private static final long serialVersionUID = 1544878978114485164L;

	public static Dimension windowDim;
	public static Dimension gameDim;
	private int windowedScale;
	public static int scale;
	public static boolean isFullscreen;

	public JFrame window;
	public boolean running;
	public Thread gameLoop;

	private BufferedImage canvas;
	private int drawX;
	private int drawY;
	private int drawW;
	private int drawH;
	private volatile int windowMouseX;
	private volatile int windowMouseY;

	public Game() {}
	
	public Game(String name, int width, int height, int scale) {
		// Init
		this.windowedScale = (scale == 3) ? 2 : scale;
		this.window = new JFrame(name);
		Game.isFullscreen = (scale == 3); // Go fullscreen if scale is set to 3
		Game.gameDim = new Dimension(width, height);
		this.canvas = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

		if (Game.isFullscreen) {
			Game.windowDim = Toolkit.getDefaultToolkit().getScreenSize();
			Game.scale = Math.max(1, Math.min(windowDim.width / width, windowDim.height / height));
			this.window.setUndecorated(true);
		} else {
			Game.scale = scale;
			Game.windowDim = new Dimension(width * scale, height * scale);
		}
		this.drawW = windowDim.width;
		this.drawH = windowDim.height;

		// Listeners
		this.addMouseListener(this);
		this.addMouseMotionListener(this);
		this.addMouseWheelListener(this);
		this.addKeyListener(this);

		// Panel & Window setup
		this.setPreferredSize(Game.windowDim);
		this.setBackground(Color.BLACK);
		this.setFocusable(true);
		
		this.window.getContentPane().setBackground(Color.BLACK);
		this.window.add(this);

		if (!Game.isFullscreen) {
			this.window.setMinimumSize(Game.windowDim);
		}

		// Hide the real mouse cursor over the game
		BufferedImage blank = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		this.setCursor(Toolkit.getDefaultToolkit().createCustomCursor(blank, new Point(0, 0), "blank"));

		this.window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		this.window.pack();
		this.window.setResizable(false);
		this.window.setLocationRelativeTo(null);
	}
	
	// Abstract
	public abstract void init();
	public abstract void update();
	public abstract void render(Graphics2D g);

	// Screen pixels -> internal (game) pixels
	public int toGameX(int screenX) {
		return (int)Math.floor((screenX - this.drawX) * (double)Game.gameDim.width / this.drawW);
	}
	public int toGameY(int screenY) {
		return (int)Math.floor((screenY - this.drawY) * (double)Game.gameDim.height / this.drawH);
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
		g.setColor(GameColor.BLACK);
		g.fillRect(0, 0, getWidth(), getHeight());

		Graphics2D graphics = this.canvas.createGraphics();
		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
		graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
		graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_OFF);
		graphics.setColor(GameColor.BLACK);
		graphics.fillRect(0, 0, Game.gameDim.width, Game.gameDim.height);
		this.render(graphics);
		graphics.dispose();

		// Fit the canvas inside the panel, centered
		double s = Math.min((double)getWidth() / Game.gameDim.width, (double)getHeight() / Game.gameDim.height);
		this.drawW = (int)(Game.gameDim.width * s);
		this.drawH = (int)(Game.gameDim.height * s);
		this.drawX = (getWidth() - this.drawW) / 2;
		this.drawY = (getHeight() - this.drawH) / 2;

		Graphics2D g2d = (Graphics2D) g;
		g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
		g2d.drawImage(this.canvas, this.drawX, this.drawY, this.drawW, this.drawH, null);
		Toolkit.getDefaultToolkit().sync();
	}

	// Mouse
	@Override public abstract void mousePressed(MouseEvent e);
	@Override public abstract void mouseReleased(MouseEvent e);
	@Override public abstract void mouseEntered(MouseEvent e);
	@Override public abstract void mouseExited(MouseEvent e);
	@Override public abstract void mouseClicked(MouseEvent e);
	@Override public abstract void mouseWheelMoved(MouseWheelEvent e);
	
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

	public void toggleFullscreen() {
		SwingUtilities.invokeLater(() -> {
			GraphicsDevice graphicsDevice = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
			Game.isFullscreen = !Game.isFullscreen;

			// Exit exclusive fullscreen first if currently active
			if (!Game.isFullscreen && graphicsDevice.getFullScreenWindow() == this.window) {
				graphicsDevice.setFullScreenWindow(null);
			}

			// Dispose native window peer so setUndecorated() doesn't throw an exception
			this.window.dispose();
			this.window.setUndecorated(Game.isFullscreen);

			if (Game.isFullscreen) {
				Game.windowDim = Toolkit.getDefaultToolkit().getScreenSize();
				Game.scale = Math.max(1, Math.min(windowDim.width / Game.gameDim.width, windowDim.height / Game.gameDim.height));
				this.setPreferredSize(Game.windowDim);
				this.window.setMinimumSize(null);
				graphicsDevice.setFullScreenWindow(this.window);
			} else {
				Game.scale = this.windowedScale;
				Game.windowDim = new Dimension(Game.gameDim.width * Game.scale, Game.gameDim.height * Game.scale);
				this.setPreferredSize(Game.windowDim);
				this.window.setMinimumSize(Game.windowDim);
				this.window.pack();
				this.window.setLocationRelativeTo(null);
				this.window.setVisible(true);
			}

			// Re-grab keyboard focus so KeyListener keeps working
			this.requestFocusInWindow();
		});
	}

	@Override
	public void run() {
		while (running) {
			// Update (now thread safe)
			try {
				SwingUtilities.invokeAndWait(() -> update());
			} catch (Exception e) {
				System.out.println("UPDATE ERROR");
				e.printStackTrace();
			}

			// Repaint canvas
			repaint();

			// Wait a bit
			try {
				Thread.sleep(5);
			} catch (InterruptedException e) {
				System.out.println("SLEEP ERROR");
				e.printStackTrace();
			}
		}
	}

	public final void start() {
		this.init();
		this.running = true;
		this.gameLoop = new Thread(this);
		this.gameLoop.start();

		if (Game.isFullscreen) {
			GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().setFullScreenWindow(this.window);
		} else {
			this.window.setVisible(true);
		}
		this.requestFocus();
	}
}