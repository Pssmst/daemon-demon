package game.processes;

import game.tasks.*;

public class ProcessDev extends Process {
	public ProcessDev() {
		this.name = "dev";
	}

	@Override
	public Task[] getTasks() {
		return new Task[] {
			new TaskPayload(0, 7),
			new TaskRoute("Dev route"),
			new TaskSort("Dev sort", 7),
		};
	}
}
