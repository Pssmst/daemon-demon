package game.menus;

import game.Button;
import game.Game;
import game.GameObject;
import java.awt.Graphics2D;

public class Menu extends GameObject {
	public Button[] buttons;
	public boolean isActive;

	public Menu() {
		this.x = 0;
		this.y = 0;
		this.width = Game.gameDim.width;
		this.height = Game.gameDim.height;
		init();
	}
	public Menu(int x, int y, int width, int height) {
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = height;
		init();
	}

	public void init() {
		this.isActive = false;
	}

	@Override
	public void update() {
		for (Button button : this.buttons) {
			button.update();
		}
	}

	@Override
	public void render(Graphics2D g) {
		if (!this.isActive) return;
		for (Button button : this.buttons) {
			button.render(g);
		}
	}

	public void click() {
		if (!this.isActive) return;
		for (Button button : this.buttons) {
			if (button.isHovered) {
				button.run();
			}
		}
	}
}