package game.tasks;

import game.Core;
import game.LogicalProcessor;
import game.OS;
import game.Stack;
import game.Window;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;

public abstract class Task {
	public String name;
	public String description;
	public String guide;
	public boolean isActive;
	public Stack parentStack;
	public double completion;
	public Window parentWindow;

	public Task(String name, String description) {
		this.name = name;
		this.description = description;
		this.isActive = false;
	}

	public void init() {
		this.isActive = true;
		this.parentWindow = OS.desk.newTaskWindow(this);
	}
	
	public void update() {
		if (this.completion >= 1.0) {
			end();
		}
	}
	public abstract void render(Graphics2D g, int x, int y);

	public void keyPressed(KeyEvent e) {}
	public void keyReleased(KeyEvent e) {}
	public void mousePressed(MouseEvent e) {}
	public void mouseReleased(MouseEvent e) {}
	public void mouseWheelMoved(MouseWheelEvent e) {}

	// Mouse game coordinate relative to parentWindow
	public int mouseX() {
		return OS.mouseX - this.parentWindow.taskX();
	}
	public int mouseY() {
		return OS.mouseY - this.parentWindow.taskY();
	}

	public void end() {
		this.isActive = false;

		// Delete window from windows
		int index;
		Window window;
		for (index = 0; index < OS.desk.windows.size(); index++) {
			window = OS.desk.windows.get(index);
			if (window == this.parentWindow) {
				window.destroy();
			}
		}

		// Remove from RAMTray
		OS.ramTray.removeSegment(this.parentStack);

		// Remove from CPUTray
		for (Core core : OS.cpuTray.cores) {
			for (LogicalProcessor logicalProcessor : core.logicalProcessors) {
				if (logicalProcessor.childStack == this.parentStack) {
					logicalProcessor.childStack = null;
				}
			}
		}
		// Remove from task
		this.parentStack = null;
	}
}