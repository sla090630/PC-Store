package jdbc;

import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DBManager {
	public static Statement st;
	public static Connection cn;

	public DBManager() {
		try {
			cn = DriverManager.getConnection("jdbc:mysql://localhost/?serverTimezone=UTC", "root", "1234");
			st = cn.createStatement();
			st.executeUpdate("use `pcdb`");

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static ResultSet getResultSet(String sql) throws SQLException {
		return st.executeQuery(sql);
	}

	public static PreparedStatement getPreparedStatement(String sql) throws SQLException {
		return cn.prepareStatement(sql);
	}

}
