package frame;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;

import component.DevButton;
import component.DevFrame;
import component.DevLabel;
import component.DevPanel;
import jdbc.DBManager;

public class Chage extends DevFrame {
	DevPanel panel3[] = new DevPanel[5];

	public Chage(DevFrame bform) {
		super("charge", 900, 450, bform);
		DevPanel panel = new DevPanel(new BorderLayout(), new EmptyBorder(5, 5, 5, 5));
		panel.setBackground(bg);
		add(panel);
		JLabel label = new JLabel("충전해");
		label.setFont(new Font("맑은 고딕", Font.BOLD, 35));
		label.setForeground(Color.white);
		label.setHorizontalAlignment(JLabel.CENTER);
		panel.add(label, BorderLayout.NORTH);

		DevPanel panel2 = new DevPanel(new GridLayout(1, 5, 20, 5), new EmptyBorder(15, 15, 15, 15));
		panel2.setBackground(null);
		panel.add(panel2);

		for (int i = 0; i < 5; i++) {
			panel3[i] = new DevPanel(new BorderLayout());
			panel2.add(panel3[i]);
			int cno = i;
			panel3[i].addMouseListener(new MouseAdapter() {
				@Override
				public void mousePressed(MouseEvent e) {
					updateclick(cno);
				}
			});

		}

		panel3[0].setBorder(new LineBorder(Color.green));
		DevPanel panel4 = new DevPanel(new FlowLayout(FlowLayout.RIGHT));
		panel4.setBackground(null);
		panel.add(panel4, BorderLayout.SOUTH);

		DevLabel btn = new DevLabel("좋아요 목록 보기") {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g;
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(Color.white);
				g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 30, 30);
				g2.setColor(card);
				g2.fillRoundRect(2, 2, getWidth() - 3, getHeight() - 3, 30, 30);
				g2.setColor(getForeground());
				g2.drawString(getText(), (getWidth() / 2) - 51, (getHeight() / 2) + 6);
			}
		};
		btn.setPreferredSize(new Dimension(150, 50));
		btn.addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				btn.setBackground(Color.white);
				btn.setForeground(Color.black);
				btn.repaint();
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				btn.setBackground(card);
				btn.setForeground(Color.white);
				btn.repaint();
			}
		});
		panel4.add(btn);

		setVisible(true);
	}

	private void updateclick(int cno) {
		for (int i = 0; i < 5; i++) {
			panel3[i].setBorder(null);
		}
		panel3[cno].setBorder(new LineBorder(Color.green));
	}

	public static void main(String[] args) {
		new DBManager();
		new Chage(null);
	}

}
