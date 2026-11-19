package game;

public class Segment {
	public Process parentProcess;
	public boolean isHeap;
	public boolean isHoveredRAM;
	public boolean isHoveredCPU;

	public int relativeX;
	public int relativeY;
	public int ramX;
	public int ramY;

	public Segment(Process parentProcess, boolean isHeap, int relativeX, int relativeY) {
		this.parentProcess = parentProcess;
		this.isHeap = isHeap;
		this.relativeX = relativeX;
		this.relativeY = relativeY;
		
		this.isHoveredRAM = false;
		this.isHoveredCPU = false;
	}
}