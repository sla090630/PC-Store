
package frame;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;

import component.DevButton;
import component.DevFrame;
import component.DevPanel;
import component.TpingLabel;
import jdbc.DBManager;

public class Main extends DevFrame {

	boolean opentxt = true;

	Color bg = new Color(18, 22, 34);
	Color card = new Color(29, 36, 52);
	Color green = new Color(45, 241, 102);
	Color cyan = new Color(0, 255, 255);
	Color gray = new Color(165, 177, 198);

	DevPanel products;
	JLabel sectionTitle;
	JTextField searchField;

	public Main(DevFrame form) {
		super("Main", 1500, 860, form);
		setMinimumSize(new Dimension(1500, 590));
		getContentPane().setBackground(bg);
		setLayout(new BorderLayout());

		add(createHeader(), BorderLayout.NORTH);
		add(createSidebar(), BorderLayout.WEST);
		add(createContent(), BorderLayout.CENTER);

		setLocationRelativeTo(null);
		setVisible(true);
	}

	private DevPanel createHeader() {
		DevPanel header = new DevPanel(new BorderLayout(20, 0));
		header.setBackground(bg);
		header.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, new Color(55, 68, 91)),
				new EmptyBorder(15, 20, 15, 20)));

		JLabel logo = new JLabel("▣  PC BUILDER");
		logo.setForeground(cyan);
		logo.setFont(new Font("맑은 고딕", Font.BOLD, 23));
		header.add(logo, BorderLayout.WEST);

		logo.addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				dispose();
				new Main(null);
				return;
			}
		});

		DevPanel search = new DevPanel(new BorderLayout(8, 0));
		search.setOpaque(false);

		searchField = new JTextField();
		searchField.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
		searchField.setBackground(card);
		searchField.setForeground(Color.white);
		searchField.setCaretColor(Color.white);
		searchField.setBorder(
				new CompoundBorder(new LineBorder(new Color(65, 80, 105), 1, true), new EmptyBorder(10, 12, 10, 12)));

		DevButton searchButton = new DevButton("검색");
		search.setBackground(green);

		searchButton.addActionListener(e -> {

			if (searchField.getText().trim().isEmpty()) {
				ei("검색어를 입력해 주세요.", false);
				return;
			} else {
				dispose();
				new Search(this, searchField.getText());
				return;

			}
		});

		searchField.addActionListener(e -> searchButton.doClick());

		search.add(searchField, BorderLayout.CENTER);
		search.add(searchButton, BorderLayout.EAST);
		header.add(search, BorderLayout.CENTER);

		return header;
	}

	private DevPanel createSidebar() {
		DevPanel side = new DevPanel(new FlowLayout());
		side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
		side.setBackground(new Color(16, 21, 33));
		side.setBorder(new EmptyBorder(20, 12, 15, 12));
		side.setPreferredSize(new Dimension(175, 0));

		JLabel title = new JLabel("  MENU");
		title.setForeground(gray);
		title.setFont(new Font("맑은 고딕", Font.BOLD, 13));
		title.setAlignmentX(Component.LEFT_ALIGNMENT);

		side.add(title);
		side.add(Box.createVerticalStrut(18));

		String[] menu = uno == 0 ? new String[] { "상품 정보 변경", "조립 PC 등록", "광고 수정", "재고 수정", "로그아웃" }
				: new String[] { "내 PC견적", "검색하기", "PC 세트", "마이페이지", "로그아웃" };

		for (String name : menu) {
			DevButton item = new DevButton(name);
			item.setBackground(card);
			item.setHorizontalAlignment(SwingConstants.LEFT);
			item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
			item.setAlignmentX(Component.LEFT_ALIGNMENT);
			item.setBorder(new EmptyBorder(12, 14, 12, 8));

			item.addActionListener(e -> {
				if (name.equals("내 PC견적") || name.equals("조립 PC 등록")) {
					dispose();
					new CratePc(this, 0);
				}
				if (name.equals("PC 세트")) {
					showSets();
				}
				if (name.equals("검색하기")) {
					dispose();
					new Search(this, "");
				}
				if (name.equals("마이페이지")) {
					dispose();
					new Mypage(this);
				}
				if (name.equals("설정")) {
					ei("설정 메뉴입니다.", true);
				}
				if (name.equals("로그아웃")) {
					dispose();
					ei("로그아웃 되었습니다.", true);
					uno = 0;
					new Login();
				}
			});

			side.add(item);
			side.add(Box.createVerticalStrut(9));
		}

		side.add(Box.createVerticalStrut(18));

		DevPanel promo = new DevPanel(new FlowLayout());
		promo.setLayout(new BoxLayout(promo, BoxLayout.Y_AXIS));
		promo.setBackground(card);
		promo.setBorder(new CompoundBorder(new LineBorder(new Color(55, 75, 100)), new EmptyBorder(15, 12, 15, 12)));
		promo.setAlignmentX(Component.LEFT_ALIGNMENT);
		promo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 170));

		JLabel promoTitle = new JLabel("광고시청");
		promoTitle.setForeground(cyan);
		promoTitle.setFont(new Font("맑은 고딕", Font.BOLD, 17));

		JLabel promoText = new JLabel("<html>광고 1개당 150원을<br> 벌 기회!");
		promoText.setForeground(Color.white);
		promoText.setFont(new Font("맑은 고딕", Font.PLAIN, 12));

		DevButton start = new DevButton("바로 시작하기 →");
		start.setBackground(green);
		start.setAlignmentX(Component.LEFT_ALIGNMENT);
		start.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				dispose();
				new Advert(Main.this);
			}
		});

		promo.add(promoTitle);
		promo.add(Box.createVerticalStrut(10));
		promo.add(promoText);
		promo.add(Box.createVerticalStrut(15));
		promo.add(start);

		side.add(promo);

		return side;
	}

	private DevPanel createContent() {
		DevPanel content = new DevPanel(new BorderLayout(0, 15));
		content.setBackground(bg);
		content.setBorder(new EmptyBorder(18, 18, 18, 18));

		DevPanel top = new DevPanel(new FlowLayout(FlowLayout.LEFT));
		top.setPreferredSize(new Dimension(0, 75));
		top.setBackground(new Color(13, 34, 53));
		top.setBorder(new CompoundBorder(new LineBorder(new Color(32, 100, 130)), new EmptyBorder(22, 22, 22, 22)));
		try {
			ResultSet rs = DBManager.getResultSet("SELECT * FROM pcdb.user where uno = " + uno);
			rs.next();
			String txt = rs.getString("uname") + "" + (rs.getInt("uno") == 0 ? " 관리자" : "") + "님 환영합니다!";
			TpingLabel label = new TpingLabel(txt);
			top.add(label);

		} catch (Exception e) {
			e.printStackTrace();
		}

		DevPanel categoriesPanel = new DevPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		categoriesPanel.setBackground(bg);

		String[] types = { "전체", "CPU", "메인보드", "RAM", "VGA", "SSD", "케이스", "파워", "쿨러" };

		for (String type : types) {
			DevButton b = new DevButton(type);
			b.setBackground(card);

			b.addActionListener(e -> {
				sectionTitle.setText("상품 카테고리 · " + type);
				showProducts(type.equals("전체") ? "" : type);
			});

			categoriesPanel.add(b);
		}

		DevPanel upper = new DevPanel(new BorderLayout(0, 15));
		upper.setBackground(bg);
		upper.add(top, BorderLayout.CENTER);
		upper.add(categoriesPanel, BorderLayout.SOUTH);

		sectionTitle = new JLabel("상품 카테고리 · 전체");
		sectionTitle.setForeground(Color.white);
		sectionTitle.setFont(new Font("맑은 고딕", Font.BOLD, 19));

		DevPanel titlePanel = new DevPanel(new BorderLayout());
		titlePanel.setBackground(bg);
		titlePanel.add(sectionTitle, BorderLayout.WEST);

		products = new DevPanel(new GridLayout(0, 3, 12, 12));
		products.setBackground(bg);
		products.setBorder(new EmptyBorder(8, 0, 8, 0));

		showProducts("");

		JScrollPane scroll = new JScrollPane(products);
		scroll.setBorder(null);
		scroll.getViewport().setBackground(bg);
		scroll.getVerticalScrollBar().setUnitIncrement(18);
		scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

		DevPanel listPanel = new DevPanel(new BorderLayout(0, 8));
		listPanel.setBackground(bg);
		listPanel.add(titlePanel, BorderLayout.NORTH);
		listPanel.add(scroll, BorderLayout.CENTER);

		content.add(upper, BorderLayout.NORTH);
		content.add(listPanel, BorderLayout.CENTER);

		return content;
	}

	private String convertCategory(String keyword) {
		if (keyword == null) {
			return "";
		}

		switch (keyword) {
		case "CPU":
			return "Cpu";
		case "RAM":
			return "Ram";
		case "메인보드":
			return "Motherboard";
		case "VGA":
			return "Gpu";
		case "SSD":
			return "Ssd";
		case "케이스":
			return "Case";
		case "파워":
			return "Power";
		case "쿨러":
			return "Fan/Cooler";
		default:
			return "";
		}
	}

	private void showProducts(String keyword) {
		products.removeAll();
		products.setLayout(new GridLayout(0, 3, 12, 12));

		String search = keyword == null ? "" : keyword.trim();
		String categoryFilter = convertCategory(search);

		if (!categoryFilter.isEmpty()) {
			search = "";
		}

		String sql = "SELECT p.pno, p.pname, p.pdesc, p.pprice, p.pstock, " + "c.cname, s.sname " + "FROM product p "
				+ "JOIN subcategory s ON p.sno = s.sno " + "JOIN category c ON s.cno = c.cno " + "WHERE (? = '' OR "
				+ "p.pname LIKE ? OR p.pdesc LIKE ? OR " + "c.cname LIKE ? OR s.sname LIKE ?) "
				+ "AND (? = '' OR c.cname = ?) " + "ORDER BY p.pno";

		int count = 0;

		try (PreparedStatement ps = DBManager.getPreparedStatement(sql)) {
			ps.setString(1, search);
			ps.setString(2, "%" + search + "%");
			ps.setString(3, "%" + search + "%");
			ps.setString(4, "%" + search + "%");
			ps.setString(5, "%" + search + "%");
			ps.setString(6, categoryFilter);
			ps.setString(7, categoryFilter);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					int pno = rs.getInt("pno");
					String name = rs.getString("pname");
					String desc = rs.getString("pdesc");
					int price = rs.getInt("pprice");
					int stock = rs.getInt("pstock");
					String category = rs.getString("cname");
					String subcategory = rs.getString("sname");

					products.add(createProduct(pno, name, desc, price, stock, category, subcategory));

					count++;
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
			ei("상품 조회에 실패했습니다.\n" + e.getMessage(), false);
		}

		if (count == 0) {
			products.setLayout(new BorderLayout());

			JLabel empty = new JLabel("상품이 없거나 검색 결과가 없습니다.");
			empty.setHorizontalAlignment(SwingConstants.CENTER);
			empty.setForeground(gray);
			empty.setFont(new Font("맑은 고딕", Font.BOLD, 16));

			products.add(empty, BorderLayout.CENTER);
		}

		products.revalidate();
		products.repaint();
	}

	private DevPanel createProduct(int pno, String name, String desc, int price, int stock, String category,
			String subcategory) {
		DevPanel item = new DevPanel(new FlowLayout());
		item.setLayout(new BoxLayout(item, BoxLayout.Y_AXIS));
		item.setBackground(card);
		item.setBorder(new CompoundBorder(new LineBorder(new Color(58, 72, 95)), new EmptyBorder(15, 13, 15, 13)));

		JLabel categoryLabel = new JLabel(category + " / " + subcategory);
		categoryLabel.setForeground(green);
		categoryLabel.setFont(new Font("맑은 고딕", Font.BOLD, 11));
		categoryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel nameLabel = new JLabel(name);
		nameLabel.setForeground(Color.white);
		nameLabel.setFont(new Font("맑은 고딕", Font.BOLD, 14));
		nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel specLabel = new JLabel(desc);
		specLabel.setForeground(gray);
		specLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 11));
		specLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		DecimalFormat df = new DecimalFormat("#,###");

		String formattedPrice = df.format(price) + "원";
		JLabel priceLabel = new JLabel(formattedPrice);
		priceLabel.setForeground(green);
		priceLabel.setFont(new Font("맑은 고딕", Font.BOLD, 19));
		priceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel stockLabel = new JLabel("재고: " + stock + "개");
		stockLabel.setForeground(gray);
		stockLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 11));
		stockLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		DevButton add = new DevButton(uno!=0? "+ 상품 상세정보":"+ 상품 정보수정");
		add.setBackground(new Color(18, 70, 59));
		add.setAlignmentX(Component.LEFT_ALIGNMENT);

		add.addActionListener(e -> {
			dispose();
			new ProductInfo(pno, this);
		});

		item.add(Box.createVerticalStrut(8));
		item.add(categoryLabel);
		item.add(Box.createVerticalStrut(7));
		item.add(nameLabel);
		item.add(Box.createVerticalStrut(7));
		item.add(specLabel);
		item.add(Box.createVerticalStrut(12));
		item.add(priceLabel);
		item.add(Box.createVerticalStrut(5));
		item.add(stockLabel);
		item.add(Box.createVerticalStrut(12));
		item.add(add);

		return item;
	}

	private void showSets() {
		sectionTitle.setText("추천 조립 PC 세트");
		products.removeAll();
		products.setLayout(new GridLayout(0, 2, 12, 12));

		String sql = "SELECT setno, setname, setdesc, setstock, " + "setprice + "
				+ "COALESCE((SELECT pprice FROM product WHERE pno = cpu_pno), 0) + "
				+ "COALESCE((SELECT pprice FROM product WHERE pno = ram_pno), 0) + "
				+ "COALESCE((SELECT pprice FROM product WHERE pno = mb_pno), 0) + "
				+ "COALESCE((SELECT pprice FROM product WHERE pno = gpu_pno), 0) + "
				+ "COALESCE((SELECT pprice FROM product WHERE pno = psu_pno), 0) + "
				+ "COALESCE((SELECT pprice FROM product WHERE pno = ssd_pno), 0) + "
				+ "COALESCE((SELECT pprice FROM product WHERE pno = case_pno), 0) + "
				+ "COALESCE((SELECT pprice FROM product WHERE pno = cooler_pno), 0) "
				+ "AS totalprice FROM pcset ORDER BY setno";

		int count = 0;

		try (PreparedStatement ps = DBManager.getPreparedStatement(sql); ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				int setno = rs.getInt("setno");
				String name = rs.getString("setname");
				String desc = rs.getString("setdesc");
				int price = rs.getInt("totalprice");
				int stock = rs.getInt("setstock");

				DevPanel item = new DevPanel(new FlowLayout());
				item.setLayout(new BoxLayout(item, BoxLayout.Y_AXIS));
				item.setBackground(card);
				item.setBorder(
						new CompoundBorder(new LineBorder(new Color(58, 72, 95)), new EmptyBorder(20, 18, 20, 18)));

				JLabel icon = new JLabel("PC SET");
				icon.setForeground(cyan);
				icon.setFont(new Font("맑은 고딕", Font.BOLD, 14));

				JLabel nameLabel = new JLabel(name);
				nameLabel.setForeground(Color.white);
				nameLabel.setFont(new Font("맑은 고딕", Font.BOLD, 17));

				JLabel descLabel = new JLabel(desc);
				descLabel.setForeground(gray);
				descLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 12));

				String formattedPrice = NumberFormat.getNumberInstance(Locale.KOREA).format(price) + "원";

				JLabel priceLabel = new JLabel(formattedPrice);
				priceLabel.setForeground(green);
				priceLabel.setFont(new Font("맑은 고딕", Font.BOLD, 20));

				JLabel stockLabel = new JLabel("재고: " + stock + "개");
				stockLabel.setForeground(gray);
				stockLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 11));

				DevButton detail = new DevButton("상세 보기 →");
				detail.setBackground(green);
				DevFrame bform = this;
				detail.addActionListener(new ActionListener() {

					@Override
					public void actionPerformed(ActionEvent e) {
						dispose();
						new PcInfo(bform, setno);
					}
				});

				item.add(icon);
				item.add(Box.createVerticalStrut(12));
				item.add(nameLabel);
				item.add(Box.createVerticalStrut(12));
				item.add(descLabel);
				item.add(Box.createVerticalStrut(18));
				item.add(priceLabel);
				item.add(Box.createVerticalStrut(6));
				item.add(stockLabel);
				item.add(Box.createVerticalStrut(15));
				item.add(detail);

				products.add(item);
				count++;
			}

		} catch (SQLException e) {
			e.printStackTrace();
			ei("조립 PC 세트 조회에 실패했습니다.\n" + e.getMessage(), false);
		}

		if (count == 0) {
			products.setLayout(new BorderLayout());

			JLabel empty = new JLabel("등록된 조립 PC 세트가 없습니다.");
			empty.setHorizontalAlignment(SwingConstants.CENTER);
			empty.setForeground(gray);
			empty.setFont(new Font("맑은 고딕", Font.BOLD, 16));

			products.add(empty, BorderLayout.CENTER);
		}

		products.revalidate();
		products.repaint();
	}

	public static void main(String[] args) {
		new DBManager();
		new Main(null);
	}
}