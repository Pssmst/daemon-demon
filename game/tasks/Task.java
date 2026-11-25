package game.tasks;

import game.OS;
import game.Process;
import game.Stack;
import game.Window;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;

public abstract class Task {
	public static Task[] create(String processType) {
		if (processType.equals(Process.types[0])) {
			return new Task[] {
				new TaskPayload("Echo text into output"),
			};
		} else if (processType.equals(Process.types[1])) {
			return new Task[] {
				new TaskPayload("Send payload to server"),
				new TaskRoute("Route packet to server")
			};
		} else if (processType.equals(Process.types[2])) {
			return new Task[] {
				new TaskRoute("Route packet to server"),
			};
		}
		throw new IllegalArgumentException("Unknown process type: " + processType);
	}
	
	public String name;
	public String description;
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
		System.out.println("Starting task: " + this.name);
		this.isActive = true;
		this.parentWindow = OS.desk.newTaskWindow(this);
	}
	
	public abstract void update();
	public abstract void render(Graphics2D g, int x, int y);

	public void keyPressed(KeyEvent e) {}
	public void keyReleased(KeyEvent e) {}
	public void mousePressed(MouseEvent e) {}
	public void mouseReleased(MouseEvent e) {}
	public void mouseWheelMoved(MouseWheelEvent e) {}

	// Mouse game coordinate relative to parentWindow
	public int localMouseX() {
		return OS.mouseX - this.parentWindow.taskX();
	}
	public int localMouseY() {
		return OS.mouseY - this.parentWindow.taskY();
	}

	public void end() {
		System.out.println("Ending task: " + this.name);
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
	}
}