package game.tasks;

import game.GameObject;
import game.OS;
import game.Process;
import game.Stack;
import game.Window;
import java.awt.Graphics2D;

public abstract class Task extends GameObject {
	public static Task[] create(String processType) {
		if (processType.equals(Process.types[0])) {
			return new Task[] {
				new TaskPayload("Echo text into output"),
			};
		} else if (processType.equals(Process.types[1])) {
			return new Task[] {
				new TaskPayload("Send payload to server"),
				new TaskPayload("Recieve message from server")
			};
		}
		throw new IllegalArgumentException("Unknown process type: " + processType);
	}
	
	public final String name;
	public final String description;
	public boolean isActive;
	public Stack parentStack;
	public double completion;
	public Window window;

	public Task(String name, String description) {
		this.name = name;
		this.description = description;
		this.isActive = false;
	}

	public void init() {
		System.out.println("Starting task: " + this.name);
		this.isActive = true;
		this.window = OS.desk.newTaskWindow(this);
	}
	
	@Override public abstract void update();
	@Override public abstract void render(Graphics2D g);

	public void end() {
		System.out.println("Ending task: " + this.name);
		this.isActive = false;

		// Delete window from windows
		int index;
		Window window;
		for (index = 0; index < OS.desk.windows.size(); index++) {
			window = OS.desk.windows.get(index);
			if (window == this.window) {
				OS.desk.windows.remove(index);
			}
		}
	}
}

/*
echo: Prints a string of text to the screen and exits. It takes a single input, writes it to standard output, and immediately terminates
	- payload

sync: Flushes buffered data from RAM directly onto the physical disk. It runs a single system call to prevent data loss and shuts down

whoami: Checks the current user ID and prints the name. It looks up one tiny value in memory and closes

pwd (Print Working Directory): Reads the current folder path and outputs it. It requires zero complex logic or networking

kill: Sends a single termination signal to another process ID. It fires one signal at a target PID and finishes

date: Reads the system's hardware clock and prints the current time

clear: Sends a single escape code to wipe the terminal screen clean
*/