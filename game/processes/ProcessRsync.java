package game.processes;

import game.tasks.*;

public class ProcessRsync extends Process {
	public ProcessRsync() {
		this.name = "rsync"; // Remote sync
	}

	@Override
	public Task[] getTasks() {
		return new Task[] {
			new TaskSort("Order the files by age", 6),
			new TaskRoute("Push changes to the backup"),
			new TaskPayload(2, 4),
		};
	}
}
