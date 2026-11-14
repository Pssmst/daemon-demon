package game;

public class Heap extends Segment {
	public Heap(Process parentProcess) {
		super(parentProcess, true);
		OS.lastValidId = OS.id - 1;
	}
}