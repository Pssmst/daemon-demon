package game.processes;

import game.tasks.*;

public class ProcessRoute extends Process {
	public ProcessRoute() {
		this.name = "route";
	}

	@Override
	public Task[] getTasks() {
		return new Task[] {
			new TaskRoute("Route packet to server", 12),
		};
	}
}
