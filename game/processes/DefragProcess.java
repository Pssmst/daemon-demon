package game.processes;

import game.tasks.*;

public class DefragProcess extends Process {
	public DefragProcess() {
		this.name = "defrag";
	}

	@Override
	public Task[] getTasks() {
		return new Task[] {
			new SortTask("Defragment the disk blocks", 5),
			new SortTask("Compact the free space", 5),
		};
	}
}
