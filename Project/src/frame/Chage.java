package frame;

import java.awt.BorderLayout;

import component.DevFrame;
import component.DevPanel;
import jdbc.DBManager;

public class Chage extends DevFrame {
	public Chage() {
		super("charge", 600, 450, null);
		DevPanel panel = new DevPanel(new BorderLayout());
		add(panel);
		setVisible(true);
	}

	public static void main(String[] args) {
		new DBManager();
		new Chage();
	}

}
