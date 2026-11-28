package game;

import game.processes.Process;

public class Heap extends Segment {
	public Heap(Process parentProcess, int relativeX, int relativeY) {
		super(parentProcess, true, relativeX, relativeY);
		OS.lastValidId = OS.id - 1;
	}
}