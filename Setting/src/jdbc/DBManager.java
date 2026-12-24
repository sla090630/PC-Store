package jdbc;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;

import javax.swing.JOptionPane;

public class DBManager {
	public static Statement st;
	public static Connection cn;
	public static String path = System.getProperty("user.dir").replace("\\", "/") + "/datafiles/";
	String name[] = { "cart", "category", "like", "pccart", "pcset", "product", "subcategory", "user" };

	public DBManager() {
		try {
			cn = DriverManager.getConnection(
					"jdbc:mysql://localhost/?serverTimezone=UTC&allowMultiQueries=true&characterEncoding=UTF-8", "root",
					"1234");
			st = cn.createStatement();
			try {
				st.executeUpdate("CREATE SCHEMA IF NOT EXISTS `pcdb`;\r\n" + "\r\n" + "USE `pcdb`;\r\n" + "\r\n"
						+ "DROP TABLE IF EXISTS `pccart`;\r\n" + "DROP TABLE IF EXISTS `pcset`;\r\n"
						+ "DROP TABLE IF EXISTS `like`;\r\n"
						+ "DROP TABLE IF EXISTS `cart`;\r\n" + "DROP TABLE IF EXISTS `product`;\r\n"
						+ "DROP TABLE IF EXISTS `subcategory`;\r\n" + "DROP TABLE IF EXISTS `category`;\r\n"
						+ "DROP TABLE IF EXISTS `user`;");

			} catch (SQLException e) {
			}

			String table =
					//DB 만들기 전 같은 DB가 있으면 삭제하고 다시 생성
					"CREATE SCHEMA IF NOT EXISTS `pcdb`;\r\n" 
					+ "\r\n"
					+ "USE `pcdb`;\r\n"
					+ "\r\n"
					+ "DROP TABLE IF EXISTS `pccart`;\r\n"
					+ "DROP TABLE IF EXISTS `pcset`;\r\n"
					+ "DROP TABLE IF EXISTS `like`;\r\n"
					+ "DROP TABLE IF EXISTS `cart`;\r\n"
					+ "DROP TABLE IF EXISTS `product`;\r\n"
					+ "DROP TABLE IF EXISTS `subcategory`;\r\n"
					+ "DROP TABLE IF EXISTS `category`;\r\n"
					+ "DROP TABLE IF EXISTS `user`;\r\n"
					+ "\r\n"
					
					//유저
					+"CREATE TABLE `pcdb`.`user` (\r\n"
					+ "  `uno` INT UNSIGNED NOT NULL,\r\n" + "  `uid` VARCHAR(20) NULL,\r\n"
					+ "  `upw` VARCHAR(20) NULL,\r\n" + "  `uname` VARCHAR(20) NULL,\r\n"
					+ "  `upoint` INT UNSIGNED NOT NULL DEFAULT 0,\r\n" 
					+"  `color` INT NOT NULL DEFAULT 0,\r\n"
					+ "  `umail` VARCHAR(45) NULL,\r\n" 
					+ "  `uphone` VARCHAR(45) NULL,\r\n"
					+ "  PRIMARY KEY (`uno`));\r\n" + "\r\n"
					
					//카테고리
					+ "CREATE TABLE `pcdb`.`category` (\r\n"
					+ "  `cno` INT UNSIGNED NOT NULL,\r\n"
					+ "  `cname` VARCHAR(45) NULL,\r\n"
					+ "  `x` INT NOT NULL DEFAULT 0,\r\n"
					+ "  `y` INT NOT NULL DEFAULT 0,\r\n"
					+ "  PRIMARY KEY (`cno`));\r\n"
					
					//서브카테고리
					+ "CREATE TABLE `pcdb`.`subcategory` (\r\n"
					+ "  `sno` INT UNSIGNED NOT NULL,\r\n"
					+ "  `cno` INT UNSIGNED NOT NULL,\r\n"
					+ "  `sname` VARCHAR(45) NULL,\r\n"
					+ "  `w` INT NOT NULL DEFAULT 0,\r\n"
					+ "  `h` INT NOT NULL DEFAULT 0,\r\n"
					+ "  PRIMARY KEY (`sno`),\r\n"
					+ "  INDEX `fk_subcategory_category_idx` (`cno`),\r\n"
					+ "  CONSTRAINT `fk_subcategory_category`\r\n"
					+ "    FOREIGN KEY (`cno`) REFERENCES `pcdb`.`category` (`cno`)\r\n"
					+ "    ON DELETE CASCADE ON UPDATE CASCADE);\r\n"
					
					//프로독트
					+ "CREATE TABLE `pcdb`.`product` (\r\n" + "  `pno` INT UNSIGNED NOT NULL,\r\n"
					+ "  `sno` INT UNSIGNED NOT NULL,\r\n" + "  `pname` VARCHAR(100) NULL,\r\n"
					+ "  `pdesc` VARCHAR(255) NULL,\r\n" + "  `pprice` INT UNSIGNED NULL,\r\n"
					+ "  `pstock` INT UNSIGNED NOT NULL DEFAULT 0,\r\n" + "  PRIMARY KEY (`pno`),\r\n"
					+ "  INDEX `fk_product_subcategory_idx` (`sno`),\r\n" + "  CONSTRAINT `fk_product_subcategory`\r\n"
					+ "    FOREIGN KEY (`sno`) REFERENCES `pcdb`.`subcategory` (`sno`)\r\n"
					+ "    ON DELETE CASCADE ON UPDATE CASCADE);\r\n" + "\r\n" + "\r\n" + "\r\n" + "\r\n"
					
					//카트
					+ "CREATE TABLE `pcdb`.`cart` (\r\n" + "  `cartno` INT UNSIGNED NOT NULL AUTO_INCREMENT,\r\n"
					+ "  `uno` INT UNSIGNED NOT NULL,\r\n" + "  `pno` INT UNSIGNED NOT NULL,\r\n"
					+ "  `cqty` INT UNSIGNED NOT NULL DEFAULT 1,\r\n"
					+ "  `ctype` TINYINT UNSIGNED NOT NULL DEFAULT 1,\r\n" + "  `cdate` DATETIME NULL DEFAULT NULL,\r\n"
					+ "  `cdays` TINYINT UNSIGNED NULL DEFAULT NULL,\r\n" + "  PRIMARY KEY (`cartno`),\r\n"
					+ "  INDEX `fk_cart_user_idx` (`uno`),\r\n" + "  INDEX `fk_cart_product_idx` (`pno`),\r\n"
					+ "  CONSTRAINT `chk_cart_ctype` CHECK (`ctype` IN (1, 2, 3)),\r\n"
					+ "  CONSTRAINT `chk_cart_cdays` CHECK (`cdays` IS NULL OR `cdays` BETWEEN 1 AND 30),\r\n"
					+ "  CONSTRAINT `fk_cart_user`\r\n" + "    FOREIGN KEY (`uno`) REFERENCES `pcdb`.`user` (`uno`)\r\n"
					+ "    ON DELETE CASCADE ON UPDATE CASCADE,\r\n" + "  CONSTRAINT `fk_cart_product`\r\n"
					+ "    FOREIGN KEY (`pno`) REFERENCES `pcdb`.`product` (`pno`)\r\n"
					+ "    ON DELETE CASCADE ON UPDATE CASCADE);\r\n" + "\r\n" + "\r\n" + "\r\n"
					
					//좋아요목록
					+ "CREATE TABLE `pcdb`.`like` (\r\n"
					+ "  `lno` INT UNSIGNED NOT NULL AUTO_INCREMENT,\r\n"
					+ "  `uno` INT UNSIGNED NOT NULL,\r\n"
					+ "  `pno` INT UNSIGNED NOT NULL,\r\n"
					+ "  PRIMARY KEY (`lno`),\r\n"
					+ "  UNIQUE INDEX `uk_like` (`uno`, `pno`),\r\n"
					+ "  INDEX `fk_like_product_idx` (`pno`),\r\n"
					+ "  CONSTRAINT `fk_like_user`\r\n"
					+ "    FOREIGN KEY (`uno`) REFERENCES `pcdb`.`user` (`uno`)\r\n"
					+ "    ON DELETE CASCADE ON UPDATE CASCADE,\r\n"
					+ "  CONSTRAINT `fk_like_product`\r\n"
					+ "    FOREIGN KEY (`pno`) REFERENCES `pcdb`.`product` (`pno`)\r\n"
					+ "    ON DELETE CASCADE ON UPDATE CASCADE);\r\n"
					
					//컴퓨터세트
					+ "CREATE TABLE `pcdb`.`pcset` (\r\n" + "  `setno` INT UNSIGNED NOT NULL AUTO_INCREMENT,\r\n"
					+ "  `setname` VARCHAR(100) NULL,\r\n" + "  `setdesc` VARCHAR(255) NULL,\r\n"
					+ "  `setprice` INT UNSIGNED NULL,\r\n" + "  `setstock` INT UNSIGNED NOT NULL DEFAULT 0,\r\n"
					+ "  `cpu_pno` INT UNSIGNED NOT NULL,\r\n" + "  `ram_pno` INT UNSIGNED NOT NULL,\r\n"
					+ "  `mb_pno` INT UNSIGNED NOT NULL,\r\n" + "  `gpu_pno` INT UNSIGNED NOT NULL,\r\n"
					+ "  `psu_pno` INT UNSIGNED NOT NULL,\r\n" + "  `ssd_pno` INT UNSIGNED NOT NULL,\r\n"
					+ "  `case_pno` INT UNSIGNED NOT NULL,\r\n" + "  `cooler_pno` INT UNSIGNED NOT NULL,\r\n"
					+ "  PRIMARY KEY (`setno`),\r\n"
					+ "  CONSTRAINT `fk_pcset_cpu` FOREIGN KEY (`cpu_pno`) REFERENCES `pcdb`.`product` (`pno`),\r\n"
					+ "  CONSTRAINT `fk_pcset_ram` FOREIGN KEY (`ram_pno`) REFERENCES `pcdb`.`product` (`pno`),\r\n"
					+ "  CONSTRAINT `fk_pcset_mb` FOREIGN KEY (`mb_pno`) REFERENCES `pcdb`.`product` (`pno`),\r\n"
					+ "  CONSTRAINT `fk_pcset_gpu` FOREIGN KEY (`gpu_pno`) REFERENCES `pcdb`.`product` (`pno`),\r\n"
					+ "  CONSTRAINT `fk_pcset_psu` FOREIGN KEY (`psu_pno`) REFERENCES `pcdb`.`product` (`pno`),\r\n"
					+ "  CONSTRAINT `fk_pcset_ssd` FOREIGN KEY (`ssd_pno`) REFERENCES `pcdb`.`product` (`pno`),\r\n"
					+ "  CONSTRAINT `fk_pcset_case` FOREIGN KEY (`case_pno`) REFERENCES `pcdb`.`product` (`pno`),\r\n"
					+ "  CONSTRAINT `fk_pcset_cooler` FOREIGN KEY (`cooler_pno`) REFERENCES `pcdb`.`product` (`pno`));\r\n"
					+ "\r\n"
					
					//PC세트 장바구니
					+ "CREATE TABLE `pcdb`.`pccart` (\r\n"
					+ "  `pcno` INT UNSIGNED NOT NULL AUTO_INCREMENT,\r\n"
					+ "  `uno` INT UNSIGNED NOT NULL,\r\n"
					+ "  `setno` INT UNSIGNED NOT NULL,\r\n"
					+ "  `pcdate` DATETIME NULL DEFAULT NULL,\r\n"
					+ "  PRIMARY KEY (`pcno`),\r\n"
					+ "  INDEX `fk_pccart_user_idx` (`uno`),\r\n"
					+ "  INDEX `fk_pccart_pcset_idx` (`setno`),\r\n"
					+ "  CONSTRAINT `fk_pccart_user`\r\n"
					+ "    FOREIGN KEY (`uno`) REFERENCES `pcdb`.`user` (`uno`)\r\n"
					+ "    ON DELETE CASCADE ON UPDATE CASCADE,\r\n"
					+ "  CONSTRAINT `fk_pccart_pcset`\r\n"
					+ "    FOREIGN KEY (`setno`) REFERENCES `pcdb`.`pcset` (`setno`)\r\n"
					+ "    ON DELETE CASCADE ON UPDATE CASCADE);";

			st.execute(table);
			insertData();
			JOptionPane.showMessageDialog(null, "세팅이 완료 되었습니다.", "정보", JOptionPane.INFORMATION_MESSAGE);
		} catch (Exception e) {
			JOptionPane.showMessageDialog(null, "세팅에 문제가 생겼습니다.\r\n" + "확인 후 다시 실행해 주세요.", "경고",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	public void insertData() {
		String[] tables = { "user", "category", "subcategory", "product", "cart", "like", "pcset", "pccart" };

		try {
			for (String table : tables) {

				String file = path + table + ".txt";

				java.util.List<String> lines = Files.readAllLines(Paths.get(file), StandardCharsets.UTF_8);

				if (lines.isEmpty()) {
					continue;
				}

				String[] columns = lines.get(0).replace("\uFEFF", "").split("\t", -1);

				StringBuilder sql = new StringBuilder();
				sql.append("INSERT INTO `").append(table).append("` (");

				for (int i = 0; i < columns.length; i++) {
					if (i > 0)
						sql.append(",");
					sql.append("`").append(columns[i].trim()).append("`");
				}

				sql.append(") VALUES (");

				for (int i = 0; i < columns.length; i++) {
					if (i > 0)
						sql.append(",");
					sql.append("?");
				}

				sql.append(")");

				try (PreparedStatement ps = cn.prepareStatement(sql.toString())) {

					for (int i = 1; i < lines.size(); i++) {

						if (lines.get(i).isBlank())
							continue;

						String[] data = lines.get(i).split("\t", -1);

						if (data.length != columns.length) {
							throw new Exception(table + ".txt " + (i + 1) + "번째 줄: 컬럼 개수 불일치");
						}

						for (int j = 0; j < data.length; j++) {
							String value = data[j].trim();

							if (value.isEmpty()) {
								ps.setNull(j + 1, java.sql.Types.NULL);
							} else {
								ps.setString(j + 1, value);
							}
						}
						try {
							ps.executeUpdate();
						} catch (SQLException e) {
							e.printStackTrace();
							throw e;
						}
					}
				}

			}

		} catch (Exception e) {
			e.printStackTrace();
			JOptionPane.showMessageDialog(null, "데이터 삽입 오류!\n" + e.getMessage(), "오류", JOptionPane.ERROR_MESSAGE);
		}
	}

	public static void main(String[] args) {
		new DBManager();
	}
}