package game.processes;

import game.tasks.*;

public class ProcessTrace extends Process {
	public ProcessTrace() {
		this.name = "trace";
	}

	@Override
	public Task[] getTasks() {
		return new Task[] {
			new TaskRoute("Probe the first hop"),
			new TaskRoute("Probe the middle hop"),
			new TaskRoute("Probe the final hop"),
		};
	}
}
