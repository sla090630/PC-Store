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
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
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

	private static final DateTimeFormatter PARSE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
	int user_point = 0;
	JRadioButton rbtn[] = new JRadioButton[3];

	private static LocalDateTime parseDateTime(String value) {
		String s = value.trim().replace('T', ' ').replaceFirst(" (\\d):", " 0$1:");
		if (s.length() == 16) {
			s += ":00";
		}
		return LocalDateTime.parse(s, PARSE_FMT);
	}

	private void addOrderRow(DevPanel list, DevFrame back, String title, String status, String detail, int price,
			String paySql, int id) {
		DevPanel row = new DevPanel(new BorderLayout(), new EmptyBorder(5, 5, 5, 5));
		row.setPreferredSize(new Dimension(0, 107));
		row.setBackground(bg);
		list.add(row);

		row.add(new DevLabel(title), BorderLayout.NORTH);

		DevPanel info = new DevPanel(new GridLayout(3, 1));
		row.add(info);

		info.add(new DevLabel("배송상태 : " + status));

		if (paySql != null) {
			info.add(new DevLabel("결제 금액 : " + new DecimalFormat("#,###").format(price) + "원"));

			DevPanel payPanel = new DevPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
			info.add(payPanel);

			DevButton btn = new DevButton("결제하기");
			btn.setBackground(Color.green);
			btn.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					try {
						if (user_point > price) {
							PreparedStatement prep = DBManager.getPreparedStatement(paySql);
							prep.setInt(1, id);
							prep.executeUpdate();
							dispose();
							new Mypage(back);
						} else {
							int q = JOptionPane.showConfirmDialog(null, "포인트가 부족합니다. 충전 하시겠습니까?", "질문",
									JOptionPane.YES_NO_OPTION);

							if (q == JOptionPane.YES_OPTION) {

							} else {
								ei("포인트가 부족으로 결제가 취소 되었습니다.", false);
							}
						}

					} catch (Exception ex) {
						ex.printStackTrace();
					}
				}
			});
			payPanel.add(btn);
		} else {
			info.add(new DevLabel(detail));
		}
	}

	public Mypage(DevFrame bform) {
		super("Mypage", 1300, 600, bform);
		try {
			ResultSet rs = DBManager.getResultSet("SELECT * FROM pcdb.user where uno = " + uno);
			rs.next();
			user_point = rs.getInt("upoint");

		} catch (Exception e) {
			e.printStackTrace();
		}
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

						try {
							PreparedStatement prep = DBManager
									.getPreparedStatement("UPDATE pcdb.user SET color = ? WHERE uno = ?");
							prep.setInt(1, click);
							prep.setInt(2, uno);
							prep.executeUpdate();
						} catch (Exception e2) {
							e2.printStackTrace();
						}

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
					dispose();
					new LikeList(Mypage.this);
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
			DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
			int cnt = 0;

			ResultSet rs = DBManager.getResultSet("SELECT pccart.pcno, pccart.pcdate, pcset.setname, pcset.setprice "
					+ "FROM pcdb.pccart INNER JOIN pcdb.pcset ON pccart.setno = pcset.setno " + "WHERE pccart.uno = "
					+ uno);
			while (rs.next()) {
				String pcdate = rs.getString("pcdate");
				String status;
				String detail = null;
				String paySql = null;

				if (pcdate == null || pcdate.isBlank()) {
					status = "결제전";
					paySql = "UPDATE pcdb.pccart SET pcdate = NOW() WHERE pcno = ?";
				} else {
					LocalDateTime complete = parseDateTime(pcdate).plusDays(7);
					boolean done = !LocalDateTime.now().isBefore(complete);
					status = done ? "배송완료" : "배송중";
					detail = (done ? "배송 완료일 : " : "배송 예정일 : ") + complete.format(fmt);
				}

				addOrderRow(panel11, bform, "[PC 세트] " + rs.getString("setname"), status, detail, rs.getInt("setprice"),
						paySql, rs.getInt("pcno"));
				cnt++;
			}

			ResultSet rs2 = DBManager.getResultSet("SELECT cart.cartno, cart.ctype, cart.cdate, product.pname, "
					+ "product.pprice FROM pcdb.cart INNER JOIN pcdb.product ON cart.pno = product.pno "
					+ "WHERE cart.uno = " + uno);
			while (rs2.next()) {
				int pty = rs2.getInt("ctype");
				String status;
				String detail = null;
				String paySql = null;

				if (pty == 1) {
					status = "결제전";
					paySql = "UPDATE pcdb.cart SET ctype = 2, cdate = NOW() WHERE cartno = ?";
				} else {
					status = pty == 2 ? "배송중" : "배송완료";
					detail = (pty == 2 ? "배송 예정일 : " : "배송 완료시각 : ") + rs2.getString("cdate");
				}

				addOrderRow(panel11, bform, "[부품] " + rs2.getString("pname"), status, detail, rs2.getInt("pprice"),
						paySql, rs2.getInt("cartno"));
				cnt++;
			}

			while (cnt < 3) {
				panel11.add(new DevPanel(null));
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
