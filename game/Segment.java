package game;

import game.processes.Process;

public class Segment {
	public Process parentProcess;
	public boolean isHeap;
	public boolean isHoveredRAM;
	public boolean drawOutline;

	public int relativeX;
	public int relativeY;
	public int ramX;
	public int ramY;

	public Segment(Process parentProcess, boolean isHeap, int relativeX, int relativeY) {
		this.parentProcess = parentProcess;
		this.isHeap = isHeap;
		this.isHoveredRAM = false;
		this.relativeX = relativeX;
		this.relativeY = relativeY;
	}
}