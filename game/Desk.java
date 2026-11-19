package game;

import game.tasks.Task;
import java.awt.Graphics2D;
import java.util.ArrayList;

public class Desk extends GameObject {
	public ArrayList<Process> requestedProcesses;
	public String policy;
	public ArrayList<Window> windows;

	public int bgDotsSpacing;

	public Desk() {
		this.windows = new ArrayList<>();
		this.requestedProcesses = new ArrayList<>();
	}

	public void init() {
		this.policy = "";
		this.windows.clear();
		this.requestedProcesses.clear();

		this.width = 351;
		this.height = Game.gameDim.height - Text.getHeight();
		this.x = Game.gameDim.width - this.width;
		this.y = Text.getHeight();
		this.bgDotsSpacing = 13;

		this.windows.add(new Window("Policy", "No policies yet \n\n\n\n"));
		newProcessRequest();
	}

	public void newProcessRequest() {
		Process process = new Process();
		this.requestedProcesses.add(process);

		Window window = new Window("New Process Request", process.toString());
		window.assignParentProcess(process);
		this.windows.add(window);

		OS.setDelayUntilNextProcessRequest();
	}

	public void newTaskWindow(Task task) {
		Window window = new Window();
		window.setWindowTheme(0);
		//window.
		this.windows.add(window);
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
			// Mouse collision
			window.isHovered = OS.mouseCollides(window.x, window.y, window.width, window.headerHeight);
			if (window.isHovered) {
				return;
			}
		}
    }

    @Override
    public void render(Graphics2D g) {
		// Draw desk
		g.setColor(GameColor.DGRAY);
		g.drawRect(this.x, this.y, this.width, this.height);
		int row;
		int col;
		for (row = 1; row <= this.width / this.bgDotsSpacing; row++) {
			for (col = 1; col <= this.height / this.bgDotsSpacing; col++) {
				g.drawRect(this.x + col * this.bgDotsSpacing, this.y + row * this.bgDotsSpacing, 0, 0);
			}
		}

		// Draw windows
		for (Window window : this.windows) {
			window.render(g);
		}
    }
}