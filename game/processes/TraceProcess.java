package game.processes;

import game.tasks.*;

public class TraceProcess extends Process {
	public TraceProcess() {
		this.name = "trace";
	}

	@Override
	public Task[] getTasks() {
		return new Task[] {
			new RouteTask("Probe the first hop", 6),
			new RouteTask("Probe the middle hop", 6),
			new RouteTask("Probe the final hop", 6),
		};
	}
}
