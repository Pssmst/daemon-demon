package game.processes;

import game.tasks.*;

public class ProcessSSH extends Process {
	public ProcessSSH() {
		this.name = "ssh";
	}

	@Override
	public Task[] getTasks() {
		return new Task[] {
			new TaskRoute("Tunnel into the remote host"),
			new TaskPayload(2, 5),
		};
	}
}
