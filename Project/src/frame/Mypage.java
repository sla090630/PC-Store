package frame;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.ResultSet;
import java.text.DecimalFormat;

import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import component.DevButton;
import component.DevFrame;
import component.DevLabel;
import component.DevPanel;
import jdbc.DBManager;

public class Mypage extends DevFrame {

	JRadioButton rbtn[] = new JRadioButton[3];

	public Mypage(DevFrame bform) {
		super("Mypage", 1300, 600, bform);
		DevPanel panel = new DevPanel(new BorderLayout(), new EmptyBorder(10, 10, 10, 10));
		add(panel);

		DevPanel panel2 = new DevPanel(new BorderLayout());
		panel.add(panel2, BorderLayout.NORTH);

		DevPanel panel3 = new DevPanel(new BorderLayout()) {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				Graphics2D g2 = (Graphics2D) g;
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(Color.black);

				g2.setStroke(new BasicStroke(60));

				g2.drawOval(-21, -8, getWidth() + 42, getHeight() + 14);

			}
		};
		panel2.add(panel3, BorderLayout.WEST);

		JLabel img = new JLabel(Devicon("icon/MyPage.png", 150, 150));
		panel3.add(img);

		DevPanel panel4 = new DevPanel(new GridLayout(3, 1), new EmptyBorder(20, 10, 0, 0));
		panel2.add(panel4);

		try {
			ResultSet rs = DBManager.getResultSet("SELECT * FROM pcdb.user where uno = " + uno);
			rs.next();
			DevLabel label = new DevLabel(rs.getString("uname") + "님의 페이지", 25);
			panel4.add(label);

			int cl = rs.getInt("color");
			panel3.setBackground(cl == 0 ? Color.white : cl == 1 ? Color.GREEN : card);

			DevPanel panel5 = new DevPanel(new BorderLayout());
			panel4.add(panel5);

			DevLabel label2 = new DevLabel("프로필 색 지정");
			panel5.add(label2, BorderLayout.NORTH);

			DevPanel panel6 = new DevPanel(new FlowLayout(FlowLayout.LEFT));
			panel5.add(panel6);
			String colortxt[] = { "하얀색", "초록색", "고동색" };
			ButtonGroup group = new ButtonGroup();

			for (int i = 0; i < 3; i++) {
				rbtn[i] = new JRadioButton(colortxt[i]);
				rbtn[i].setBackground(Color.black);
				rbtn[i].setForeground(Color.white);

				group.add(rbtn[i]);
				panel6.add(rbtn[i]);

				int click = i;

				rbtn[i].addActionListener(new ActionListener() {

					@Override
					public void actionPerformed(ActionEvent e) {
						panel3.setBackground(click == 0 ? Color.white : click == 1 ? Color.GREEN : card);
						panel3.repaint();
					}
				});
			}

			rbtn[cl].setSelected(true);

			DevPanel panel7 = new DevPanel(new FlowLayout(FlowLayout.RIGHT));
			panel7.setPreferredSize(new Dimension(800, 0));
			panel2.add(panel7, BorderLayout.EAST);

			DevLabel btn = new DevLabel("좋아요 목록 보기") {
				@Override
				protected void paintComponent(Graphics g) {
					Graphics2D g2 = (Graphics2D) g;
					g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

					g2.setColor(getBackground());
					g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 30, 30);
					g2.setColor(getForeground());
					g2.drawString(getText(), (getWidth() / 2) - 51, (getHeight() / 2) + 6);
				}
			};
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
			btn.setBackground(card);
			btn.setPreferredSize(new Dimension(130, 50));
			btn.setHorizontalAlignment(JLabel.CENTER);
			btn.setOpaque(false);

			panel7.add(btn);

			DevPanel panel8 = new DevPanel(new BorderLayout(), new EmptyBorder(5, 5, 45, 5));
			panel.add(panel8, BorderLayout.WEST);

			DevPanel panel9 = new DevPanel(new GridLayout(0, 2, -100, 10));
			panel8.add(panel9);

			String text[] = { "아이디", "비밀번호", "이름", "잔액", "이메일", "전화번호" };
			String info[] = { rs.getString("uid"), rs.getString("upw"), rs.getString("uname"), rs.getString("upoint"),
					rs.getString("umail"), rs.getString("uphone") };
			for (int i = 0; i < 6; i++) {
				DevLabel label3 = new DevLabel(text[i]);
				panel9.add(label3);

				if (i == 3) {
					DevPanel panel10 = new DevPanel(new FlowLayout());
					panel9.add(panel10);

					DevLabel label4 = new DevLabel(info[i] + "원");
					panel10.add(label4);

					DevLabel btn2 = new DevLabel("충전하기") {
						@Override
						protected void paintComponent(Graphics g) {
							Graphics2D g2 = (Graphics2D) g;
							g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

							g2.setColor(getBackground());
							g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 30, 30);
							g2.setColor(getForeground());
							g2.drawString(getText(), (getWidth() / 2) - 27, (getHeight() / 2) + 6);
						}
					};
					btn2.addMouseListener(new MouseAdapter() {
						@Override
						public void mousePressed(MouseEvent e) {
							btn2.setBackground(Color.white);
							btn2.setForeground(Color.black);
							btn2.repaint();
						}

						@Override
						public void mouseReleased(MouseEvent e) {
							btn2.setBackground(card);
							btn2.setForeground(Color.white);
							btn2.repaint();
						}
					});
					btn2.setBackground(card);
					btn2.setPreferredSize(new Dimension(100, 30));
					btn2.setHorizontalAlignment(JLabel.CENTER);
					btn2.setOpaque(false);

					panel10.add(btn2);
				} else {
					JTextField field = new JTextField(info[i]);
					field.setBorder(new LineBorder(Color.white));
					field.setBackground(Color.black);
					field.setForeground(Color.white);
					field.setCaretColor(Color.white);
					field.setHorizontalAlignment(JLabel.CENTER);
					panel9.add(field);

				}

			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		DevPanel panel11 = new DevPanel(new GridLayout(0, 1, 10, 10), new EmptyBorder(10, 10, 10, 10));
		JScrollPane sc = new JScrollPane(panel11);
		sc.setBorder(null);
		panel.add(sc);

		try {

			ResultSet rs = DBManager.getResultSet(
					"SELECT * FROM pcdb.cart inner join product on product.pno = cart.pno where uno = " + 1);
			int cnt = 0;
			while (rs.next()) {

				DevPanel panel12 = new DevPanel(new BorderLayout(), new EmptyBorder(5, 5, 5, 5));
				panel12.setPreferredSize(new Dimension(0, 107));
				panel12.setBackground(bg);
				panel11.add(panel12);

				DevLabel label5 = new DevLabel(rs.getString("pname"));
				panel12.add(label5, BorderLayout.NORTH);

				DevPanel panel13 = new DevPanel(new GridLayout(3, 1));
				panel12.add(panel13);

				int pty = rs.getInt("ctype");

				DevLabel label6 = new DevLabel("배송상태 : " + (pty == 1 ? "결제전" : pty == 2 ? "배송중" : "배송완료"));
				panel13.add(label6);
				if (pty == 1) {
					String price = new DecimalFormat("#,###").format(rs.getInt("pprice"));
					DevLabel label7 = new DevLabel("결제 금액 : " + price+"원");
					panel13.add(label7);
					DevPanel panel_f = new DevPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
					panel13.add(panel_f);
					DevButton btn = new DevButton("결제하기");
					btn.setBackground(Color.green);
					panel_f.add(btn);

				} else {
					DevLabel label7 = new DevLabel((pty == 2 ? "배송 예정일 : " : "배송 완료시각 : ") + rs.getString("cdate"));
					panel13.add(label7);
				}

				cnt++;
			}

			while (cnt < 3) {
				DevPanel panel_dump = new DevPanel(new BorderLayout());
				panel11.add(panel_dump);
				cnt++;
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		setVisible(true);
	}

	public static void main(String[] args) {
		new DBManager();
		new Mypage(null);
	}

}
