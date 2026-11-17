package game;

public class Segment {
	public Process parentProcess;
	public boolean isHeap;
	public boolean isHovered;

	// Coordinate on RAM Tray
	public int gridX;
	public int gridY;

	public Segment(Process parentProcess, boolean isHeap) {
		this.parentProcess = parentProcess;
		this.isHeap = isHeap;
		this.isHovered = false;
	}
}