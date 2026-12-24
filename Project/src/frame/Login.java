package frame;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.ResultSet;

import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import component.DevButton;
import component.DevFrame;
import component.DevLabel;
import component.DevPanel;
import jdbc.DBManager;

public class Login extends DevFrame {

	JTextField field[] = new JTextField[2];
	public static boolean catpcha = false;
	public static DevPanel panel6;
	public static DevLabel label2;
	int num = 0;

	public Login() {
		super("Login", 500, 470, null);

		DevPanel panel = new DevPanel(new BorderLayout(), new EmptyBorder(10, 10, 10, 10));
		add(panel);

		DevPanel panel2 = new DevPanel(new BorderLayout(), new EmptyBorder(10, 10, 10, 10));
		panel2.setPreferredSize(new Dimension(0, 80));
		panel.add(panel2, BorderLayout.NORTH);

		DevPanel panel3 = new DevPanel(new GridLayout(2, 1, 10, 10), new EmptyBorder(0, 50, 0, 50));
		panel.add(panel3);

		for (int i = 0; i < 2; i++) {
			DevPanel panel4 = new DevPanel(new BorderLayout());
			panel3.add(panel4);

			DevLabel label = new DevLabel(i == 0 ? "ID" : "PW", 20);
			panel4.add(label, BorderLayout.NORTH);
			int j = i;

			field[i] = new JTextField() {
				@Override
				protected void paintComponent(Graphics g) {
					super.paintComponent(g);

					Graphics2D g2 = (Graphics2D) g;
					g2.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
					if (getText().equals("")) {
						g2.drawString((j == 0 ? "ID" : "PW") + "를 입력해 주세요!", 5, getHeight() / 2 + 5);
					}
				}
			};
			panel4.add(field[i]);
		}
		DevPanel panel5 = new DevPanel(new BorderLayout(), new EmptyBorder(10, 50, 20, 50));
		panel5.setPreferredSize(new Dimension(0, 150));
		panel.add(panel5, BorderLayout.SOUTH);

		DevButton btn = new DevButton("로그인");
		panel5.add(btn);
		btn.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				if (field[0].getText().equals("") || field[1].getText().equals("")) {
					ei("빈칸이 있습니다.", false);
					return;
				}
				if (catpcha != true) {
					ei("캡챠 인증을 완료 하지 않았습니다! \r\n 인증을 완료 해주세요.", false);
					new Captcha();
					return;
				}
				num++;
				try {
					ResultSet rs = DBManager.getResultSet("SELECT * FROM pcdb.user where uid = '" + field[0].getText()
							+ "' and upw = '" + field[1].getText() + "'");
					if (rs.next()) {

						ei(rs.getString("uname") + "님(" + (rs.getInt("uno") == 0 ? "관리자" : "유저") + ") 환영합니다.", true);
						uno = rs.getInt("uno");
						dispose();
						new Main(null);
						return;

					}
					if (num == 5) {
						ei("5번 이상 비빌번호가 틀렸습니다. 다시 인증해주세요.", false);
						catpcha = false;
						updatecap();

					} else {
						ei("ID 또는 PW가 틀렸습니다.(남은 횟수 : 5/" + (5 - num) + ")", false);
					}
					field[0].setText("");
					field[1].setText("");

				} catch (Exception e2) {
					e2.printStackTrace();
				}
			}
		});

		panel6 = new DevPanel(new FlowLayout());
		panel6.setPreferredSize(new Dimension(0, 80));
		panel5.add(panel6, BorderLayout.SOUTH);
		updatecap();
		setVisible(true);
	}

	public static void updatecap() {
		boolean cap = catpcha;
		panel6.removeAll();
		label2 = new DevLabel(cap ? "▣ Are you Human!" : "□ Are you Human?", 17);
		label2.setHorizontalAlignment(JLabel.CENTER);
		label2.setPreferredSize(new Dimension(200, 40));
		label2.setBorder(new LineBorder(Color.white));
		panel6.add(label2);
		label2.addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				if (!cap) {
					new Captcha();
				} else {
					ei("인증이 이미 완료 되었습니다.", false);
				}

			}
		});

		panel6.revalidate();
		panel6.repaint();
	}

	public static void main(String[] args) {
		new DBManager();
		new Login();
	}

}
