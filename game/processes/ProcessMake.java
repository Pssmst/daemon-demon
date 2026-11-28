package game.processes;

import game.tasks.*;

public class ProcessMake extends Process {
	public ProcessMake() {
		this.name = "make";
	}

	@Override
	public Task[] getTasks() {
		return new Task[] {
			new TaskSort("Resolve the build order", 6),
			new TaskPayload(1, 5),
			new TaskPayload(1, 5),
		};
	}
}
