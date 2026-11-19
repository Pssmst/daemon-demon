package game;

import java.awt.Color;

public class Theme {
	public String name;

	public Color BLACK, DRED, DGREEN, DYELLOW, DBLUE, DMAGENTA, DCYAN, GRAY,
				 DGRAY, RED,  GREEN,  YELLOW,  BLUE,  MAGENTA,  CYAN,  WHITE;

	public Theme(String name,
		int BLACK, int DRED, int DGREEN, int DYELO, int DBLU, int DMAG, int DCYAN, int GRAY_,
		int DGRAY, int _RED, int _GREEN, int _YELO, int _BLU, int _MAG, int _CYAN, int WHITE
	) {
		this.name = name;

		this.BLACK = new Color(BLACK);
		this.DRED = new Color(DRED);
		this.DGREEN = new Color(DGREEN);
		this.DYELLOW = new Color(DYELO);
		this.DBLUE = new Color(DBLU);
		this.DMAGENTA = new Color(DMAG);
		this.DCYAN = new Color(DCYAN);
		this.GRAY = new Color(GRAY_);
		
		this.DGRAY = new Color(DGRAY);
		this.RED = new Color(_RED);
		this.GREEN = new Color(_GREEN);
		this.YELLOW = new Color(_YELO);
		this.BLUE = new Color(_BLU);
		this.MAGENTA = new Color(_MAG);
		this.CYAN = new Color(_CYAN);
		this.WHITE = new Color(WHITE);
	}
}
