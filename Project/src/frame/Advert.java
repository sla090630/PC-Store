package frame;

import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.PreparedStatement;
import java.util.Random;

import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;

import com.mysql.cj.xdevapi.PreparableStatement;

import component.DevFrame;
import component.DevLabel;
import component.DevPanel;
import jdbc.DBManager;

public class Advert extends DevFrame {
	DevPanel panel_ad;
	JLabel img;
	float alpha = 0;
	boolean fade = true;
	DevLabel label2;

	DevFrame bf = this;

	Random rand = new Random();
	int stno = rand.nextInt(4) + 1;
	boolean runing = true;
	int point = 0;

	public Advert(DevFrame bform) {
		super("advert", 850, 600, bform);
		DevPanel panel = new DevPanel(new BorderLayout(10, 10), new EmptyBorder(10, 10, 10, 10));
		add(panel);

		DevPanel panel2 = new DevPanel(new FlowLayout(FlowLayout.LEFT));
		panel2.setPreferredSize(new Dimension(0, 30));
		panel.add(panel2, BorderLayout.NORTH);

		DevLabel label = new DevLabel("<", 30);
		panel2.add(label);

		label.addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				try {
					dispose();
					runing = false;
					bform.setVisible(true);
				} catch (Exception e2) {
					e2.printStackTrace();
				}

			}
		});

		panel_ad = new DevPanel(new BorderLayout());
		panel.add(panel_ad);

		img = new JLabel(Devicon("advertisement/" + stno + ".png", 840, 390)) {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();

				g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

				super.paintComponent(g2);
			}
		};
		panel_ad.add(img, BorderLayout.NORTH);
		
		label2 = new DevLabel("누적 : 0");
		panel_ad.add(label2, BorderLayout.SOUTH);

		updatead();

		setVisible(true);
	}

	private void updatead() {
		Thread th = new Thread(() -> {
			try {
				while (runing) {
					alpha += fade ? 0.03f : -0.03f;

					if (alpha >= 1) {
						alpha = 1;
						fade = false;
						Thread.sleep(2000);
					}

					if (alpha <= 0) {
						alpha = 0;
						fade = true;
						stno++;
						if (stno > 4) {
							stno = 1;
						}

						try {
							PreparedStatement prep = DBManager.getPreparedStatement(
									"UPDATE pcdb.user SET upoint = upoint + ? WHERE uno = " + uno);
							prep.setInt(1, 150);
							prep.executeUpdate();
							point += 150;
						} catch (Exception e) {
							e.printStackTrace();
						}

						img.setIcon(Devicon("advertisement/" + stno + ".png", 840, 390));
						img.addMouseListener(new MouseAdapter() {
							@Override
							public void mousePressed(MouseEvent e) {
								
								new PcInfo(bf, stno);
								
							}
						});
						label2.setText("누적 :" + point);
					}

					panel_ad.repaint();
					Thread.sleep(20);
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		});

		th.start();
	}

	public static void main(String[] args) {
		new DBManager();
		new Advert(null);
	}
}
