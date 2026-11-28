package game;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class State {
	private static final String FILE_NAME = "save.dat";

	public static int day = 0;
	public static int startDayPoints = 0;
	public static int ramTrayCols = 4;
	public static int ramTrayRows = 4;
	public static int numCores = 2;
	public static int numLogicalProcessors = 2;
	public static String desktopImagePath = "/assets/images/desktopXP.png";

	public static void load() {
		File file = new File(FILE_NAME);
		if (!file.exists()) {
			System.out.println("Data file not found");
			return;
		}

		try {
			ObjectInputStream in = new ObjectInputStream(new FileInputStream(file));

			State.day					= in.readInt();
			State.startDayPoints		= in.readInt();
			State.ramTrayCols			= in.readInt();
			State.ramTrayRows			= in.readInt();
			State.numCores				= in.readInt();
			State.numLogicalProcessors	= in.readInt();
			State.desktopImagePath		= in.readUTF();

			in.close();
		}
		catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public static void save() {
		try {
			ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_NAME));

			out.writeInt(State.day);
			out.writeInt(State.startDayPoints);
			out.writeInt(State.ramTrayCols);
			out.writeInt(State.ramTrayRows);
			out.writeInt(State.numCores);
			out.writeInt(State.numLogicalProcessors);
			out.writeUTF(State.desktopImagePath);
			
			out.close();
		}
		catch (IOException e) {
			e.printStackTrace();
		}
	}
}
