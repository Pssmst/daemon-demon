package game.processes;

import game.tasks.*;

public class ProcessDefrag extends Process {
	public ProcessDefrag() {
		this.name = "defrag";
	}

	@Override
	public Task[] getTasks() {
		return new Task[] {
			new TaskSort("Defragment the disk blocks", 5),
			new TaskSort("Compact the free space", 5),
		};
	}
}
