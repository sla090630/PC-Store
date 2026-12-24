package component;

import java.awt.Color;
import java.util.Random;
import javax.swing.SwingUtilities;
import javax.swing.border.MatteBorder;

public class TpingLabel extends DevLabel {
	String txt;
	boolean typing = true;
	Random rand = new Random();

	int t_ms = rand.nextInt(100) + 100;
	int f_ms = rand.nextInt(50) + 100;

	public TpingLabel(String text) {
		super(" ", 15);
		txt = text;
		setBorder(new MatteBorder(0, 0, 1, 0, Color.white));
		typing();
	}

	private void typing() {
		new Thread(() -> {
			while (true) {
				try {
					for (int i = 0; i <= txt.length(); i++) {
						int index = typing ? i : txt.length() - i;
						SwingUtilities.invokeLater(() -> setText(txt.substring(0, index)));
						Thread.sleep(typing ? t_ms : f_ms);
					}
					Thread.sleep(1200);
					typing = !typing;
				} catch (Exception e) {
					return;
				}
			}
		}).start();
	}
}