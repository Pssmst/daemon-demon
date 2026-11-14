package game;

import java.awt.Graphics;
import java.util.ArrayList;

public class Desk extends GameObject {
	public ArrayList<Process> requestedProcesses;
	public String policy;
	public ArrayList<Window> windows;

	public Desk() {
		this.windows = new ArrayList<>();
		this.requestedProcesses = new ArrayList<>();
	}

	public void init() {
		this.policy = "";
		this.windows.clear();
		this.requestedProcesses.clear();
		this.windows.add(new Window());
		newProcessRequest();
	}

	public void newProcessRequest() {
		Process newProcess = new Process();
		this.requestedProcesses.add(newProcess);

		Window reqWindow = new Window("New Process Request", newProcess.toString());
		reqWindow.assignPID(newProcess.pid);
		this.windows.add(reqWindow);

		OS.setDelayUntilNextProcessRequest();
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
			window.isHovered = ((OS.mouseX > window.x) && (OS.mouseX < window.x + window.width) && (OS.mouseY > window.y) && (OS.mouseY < window.y + window.height));
			if (window.isHovered) {
				return;
			}
		}
    }

    @Override
    public void render(Graphics g) {
		for (Window window : this.windows) {
			window.render(g);
		}
    }
}