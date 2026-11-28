package game.processes;

import game.tasks.*;

public class ProcessPing extends Process {
	public ProcessPing() {
		this.name = "ping";
	}

	@Override
	public Task[] getTasks() {
		return new Task[] {
			new TaskPayload(2, 7),
			new TaskRoute("Route packet to server")
		};
	}
}
