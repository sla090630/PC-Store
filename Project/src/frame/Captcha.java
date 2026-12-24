
package frame;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import component.DevButton;
import component.DevFrame;
import component.DevLabel;
import component.DevPanel;
import jdbc.DBManager;

public class Captcha extends DevFrame {
	DevPanel panel2;
	JTextField field;
	Random random = new Random();
	String expression;

	int x;
	int y;
	int num = 0;
	String[] operators = { "+", "-", "*", "/", "%" };
	String op;

	int c;

	public Captcha() {
		super("Captcha", 400, 450, null);
		DevPanel panel = new DevPanel(new BorderLayout(), new EmptyBorder(40, 40, 40, 40));
		add(panel);

		panel2 = new DevPanel(new FlowLayout());
		panel.add(panel2, BorderLayout.NORTH);
		rand();

		DevPanel panel3 = new DevPanel(new BorderLayout());
		panel.add(panel3);

		DevButton btn = new DevButton("인증 확인");
		panel3.add(btn, BorderLayout.NORTH);
		btn.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				if (field.getText().trim().equals(String.valueOf(c))) {
					Login.catpcha = true;
					ei("인증 완료!", true);
					dispose();
					Login.catpcha = true;
					Login.updatecap();
				} else {
					if (num == 5) {
						ei("5번 연속으로 틀렸습니다. 프로그램을 종료합니다.", false);
						dispose();
						return;
					}

					ei("정답이 아닙니다! (남은 횟수 : " + (5 - num) + ")", false);
					num++;
					rand();
				}
			}
		});

		setVisible(true);
	}

	public int rand() {

		x = random.nextInt(99) + 1;
		y = random.nextInt(99) + 1;

		op = operators[random.nextInt(operators.length)];

		if (op.equals("/")) {
			y = random.nextInt(9) + 1;
			x = y * (random.nextInt(9) + 1);
		}

		switch (op) {
		case "+":
			c = x + y;
			break;
		case "-":
			c = x - y;
			break;
		case "*":
			c = x * y;
			break;
		case "/":
			c = x / y;
			break;
		case "%":
			c = x % y;
			break;
		}


		
			expression = x + " " + op + " " + y + " =";
		
		panel2.removeAll();
		DevLabel label = new DevLabel(expression, 20);
		panel2.add(label);

		field = new JTextField();
		field.setBackground(Color.black);
		field.setForeground(Color.white);
		field.setFont(new Font("맑은 고딕", Font.BOLD, 20));
		field.setPreferredSize(new Dimension(100, 25));
		panel2.add(field);
		panel2.revalidate();
		panel2.repaint();
		return c;
	}

	public static void main(String[] args) {
		new DBManager();
		new Captcha();
	}
}
