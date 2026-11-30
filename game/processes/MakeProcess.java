package game.processes;

import game.tasks.*;

public class MakeProcess extends Process {
	public MakeProcess() {
		this.name = "make";
	}

	@Override
	public Task[] getTasks() {
		return new Task[] {
			new SortTask("Resolve the build order", 6),
			new PayloadTask(1, 5),
			new PayloadTask(1, 5),
		};
	}
}
