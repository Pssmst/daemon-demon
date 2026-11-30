package game.processes;

import game.tasks.*;

public class SSHProcess extends Process {
	public SSHProcess() {
		this.name = "ssh";
	}

	@Override
	public Task[] getTasks() {
		return new Task[] {
			new RouteTask("Tunnel into the remote host"),
			new PayloadTask(2, 5),
		};
	}
}
