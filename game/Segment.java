package game;

public class Segment {
	public static int size = 20;
	public static int margin = 3;
	public static int padding = 3;
	public static int innerSize = Segment.size - 1 - Segment.margin * 2;

	/*
	Large:
		size = 11-inf
		margin = 2-3
		padding = 2-3
	Medium (No background outline)
		size = 6-10
		margin: 2
		padding: 1-2
	Small (No background outline)
		size = 5
		margin: 1 (none)
		padding: 1 (none)
	*/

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