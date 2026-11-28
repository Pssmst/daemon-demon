package game.processes;

import game.tasks.*;

public class ProcessBuild extends Process {
	public ProcessBuild() {
		this.name = "build";
	}

	@Override
	public Task[] getTasks() {
		return new Task[] {
			new TaskPayload(1, 9),
		};
	}
}
