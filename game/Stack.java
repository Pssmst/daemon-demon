package game;

import game.processes.Process;
import game.tasks.Task;

public class Stack extends Segment {
	public LogicalProcessor parentLogicalProcessor;
	public int cpuX;
	public int cpuY;
	public int tid;
	public boolean isInCPU;

	// Assigned when created in Process
	public Task task;

	public Stack(Process parentProcess, int relativeX, int relativeY) {
		super(parentProcess, false, relativeX, relativeY);
		this.tid = ++OS.id;
		this.isInCPU = false;
	}
}
