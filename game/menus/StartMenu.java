package game.menus;

import game.Button;
import game.Game;
import game.GameColor;
import game.OS;
import game.Text;
import java.awt.Graphics2D;

public class StartMenu extends Menu {
    public StartMenu() {
		this.buttons = new Button[] {
			new Button("Exit Game", 5, 5, 100, Text.getHeight() + 3, () -> {
				System.exit(0);
			}),
			new Button("Start Game", 5, 30, 100, Text.getHeight() + 3, () -> {
				OS.canInit = true;
			}),
		};
    }
	
	@Override
	public void update() {
		this.isActive = OS.isInStart;
		super.update();
	}
	
	@Override
	public void render(Graphics2D g) {
		if (!this.isActive) return;

		g.setColor(GameColor.BLACK);
		g.fillRect(0, 0, Game.gameDim.width, Game.gameDim.height);
		String str = "DAEMON DEMON";
		Text.drawText(g, str, Game.gameDim.width/2 - Text.getWidth(str)/2, Text.getHeight(2) - Text.getHeight(str)/2, GameColor.WHITE, GameColor.BLACK);
		super.render(g);
	}
}
