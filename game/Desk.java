package game;

import game.tasks.Task;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import javax.imageio.ImageIO;

public class Desk extends GameObject {
	private static final String BACKGROUND_PATH = "/assets/images/desktopXP.png";

	public ArrayList<Process> requestedProcesses;
	public String policy;
	public ArrayList<Window> windows;

	public int bgDotsSpacing;

	private BufferedImage backgroundSource;
	private BufferedImage background;
	public boolean showBackground;

	public Desk() {
		this.windows = new ArrayList<>();
		this.requestedProcesses = new ArrayList<>();
	}

	public void init() {
		this.policy = "";
		this.windows.clear();
		this.requestedProcesses.clear();

		this.width = Game.gameDim.width - (OS.ramTray.x + OS.ramTray.width + OS.padding) - 1;
		this.height = Game.gameDim.height - Text.getHeight();
		this.x = Game.gameDim.width - this.width;
		this.y = Text.getHeight();
		this.bgDotsSpacing = 13;

		loadBackground(BACKGROUND_PATH);

		this.windows.add(new Window("Policy", "No policies yet \n\n\n\n"));
		newProcessRequest();
	}

	// Loads an image from the classpath
	public void loadBackground(String path) {
		this.backgroundSource = null;
		this.background = null;

		try (InputStream in = Desk.class.getResourceAsStream(path)) {
			this.backgroundSource = scaleToCover(ImageIO.read(in), this.width, this.height);
			rebuildBackground();
		} catch (Exception e) {
			e.printStackTrace();
		}
		this.showBackground = (this.background != null);
	}

	// Dither background
	public void rebuildBackground() {
		if (this.backgroundSource != null) {
			this.background = Dither.toPalette(this.backgroundSource, GameColor.currentPalette());
		}
	}

	// Crop image to fill
	private static BufferedImage scaleToCover(BufferedImage src, int width, int height) {
		double scale = Math.max((double) width / src.getWidth(), (double) height / src.getHeight());
		int scaledW = (int) Math.ceil(src.getWidth() * scale);
		int scaledH = (int) Math.ceil(src.getHeight() * scale);

		BufferedImage out = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = out.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
		g.drawImage(src, (width - scaledW) / 2, (height - scaledH) / 2, scaledW, scaledH, null);
		g.dispose();
		return out;
	}

	public void newProcessRequest() {
		Process process = new Process();
		this.requestedProcesses.add(process);

		Window window = new Window("New Process Request", process.toString());
		window.assignParentProcess(process);
		this.windows.add(window);

		OS.setDelayUntilNextProcessRequest();
	}

	public Window newTaskWindow(Task task) {
		Window window = new Window(task.parentStack.parentProcess.type + " > " + task.name, task.description, OS.desk.width, OS.desk.height/2);

		// Must be modified after initilization, bc other it'll crash the game (idk why)
		window.contentPadding = 8;
		window.width++;
		window.contentHeight++;

		window.place(OS.desk.x, OS.desk.y + OS.desk.height / 2);
		window.canBeDragged = false;
		window.personalTheme = 1;
		window.applyWindowTheme();
		window.y = Game.gameDim.height / 2 - 9;

		this.windows.add(window);
		return window;
	}

    @Override
    public void update() {
		int index;
		for (Window window : this.windows) {
			window.update();
		}
		// Iterate from top-down so top-level windows are highlighted first
		Window window;
		for (index = this.windows.size()-1; index >= 0; index--) {
			window = this.windows.get(index);
			window.isHovered = OS.mouseCollides(window.x, window.y, window.width, window.height);
			if (window.isHovered) {
				return;
			}
		}
    }

    @Override
    public void render(Graphics2D g) {
		// Draw desk
		if (this.showBackground) {
			g.drawImage(this.background, this.x, this.y, null);
		}
		g.setColor(GameColor.GRAY);
		g.drawRect(this.x, this.y, this.width, this.height);

		// Draw background dots
		if (!this.showBackground) {
			int row;
			int col;
			for (row = 1; row <= this.height / this.bgDotsSpacing; row++) {
				for (col = 1; col <= this.width / this.bgDotsSpacing; col++) {
					g.drawRect(this.x + col * this.bgDotsSpacing, this.y + row * this.bgDotsSpacing, 0, 0);
				}
			}
		}

		// Draw windows
		for (Window window : this.windows) {
			window.render(g);
		}
    }
}