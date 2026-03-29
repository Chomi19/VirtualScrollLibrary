package VirtualScrollLibrary;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.Properties;
import java.io.InputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.time.OffsetDateTime;
import java.sql.Timestamp;
import java.nio.charset.StandardCharsets;


public class DatabaseManager {

    private static final String URL;
    private static final String USER;
    private static final String PASS;

    private static final String ALGORITHM = "AES";
    private static final String KEY = "errno999po63ert3";

    public static class DatabaseException extends RuntimeException {
        public DatabaseException(String message) {
            super(message);
        }

        public DatabaseException(String message, Throwable cause) {
            super(message, cause);
        }
    }


    public static String decrypt(String encrypted) throws Exception {
        SecretKeySpec secretKey = new SecretKeySpec(KEY.getBytes(), ALGORITHM);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        byte[] decoded = Base64.getDecoder().decode(encrypted);
        byte[] decrypted = cipher.doFinal(decoded);
        return new String(decrypted, "UTF-8");
    }

    static {
        try{
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        Properties props = new Properties();

        String tempUrl = null;
        String tempUser = null;
        String tempPass = null;
        String decryptedPass = null;

        boolean isTestMode = "true".equals(System.getProperty("test.mode"));
        String resourcePath = isTestMode ? 
            "dbconfig-test.properties" : 
            "dbconfig.properties";

        try (InputStream input = DatabaseManager.class.getClassLoader().getResourceAsStream(resourcePath)) {
            props.load(input);
            tempUrl = props.getProperty("db.url");
            tempUser = props.getProperty("db.user");
            tempPass = props.getProperty("db.pass");
        } catch (Exception e) {
            System.err.println("Could not load " + resourcePath + " from classpath.");
            e.printStackTrace();
        }
                // try (FileInputStream fis = new FileInputStream("src/main/resources/dbconfig.properties")) {
        //     props.load(fis);
        // } catch (Exception e) {
        //     System.err.println("Could not load dbconfig.properties from file path.");
        //     e.printStackTrace();
        // }
        try {
            decryptedPass = decrypt(tempPass);
        } catch (Exception e) {
            System.err.println("Failed to decrypt password.");
            e.printStackTrace();            
        }
        

        URL = tempUrl + decryptedPass;
        USER = tempUser;
        PASS = decryptedPass;
    }

    public static String getAccountID(String username) {
        return getAccountDetails(username, "account_id");
    }

    public static String getAccountDetails(String username, String parameter) {
        String sql = "SELECT " + parameter + " FROM Account WHERE LOWER(username) = ?";

        try (Connection connection = DriverManager.getConnection(URL, USER, PASS);
            PreparedStatement preparedStatement = prepareStatement(connection, sql, username.toLowerCase())) {             

            ResultSet result = preparedStatement.executeQuery();

            if (result.next()) {
                String value = result.getString(parameter);
                return value;
            } else {
                return null;
            }

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public static Account getFullAccount(String username) {
        String sql = "SELECT A.*, COUNT(S.scroll_id) AS uploads " +
                    "FROM Account A " +
                    "LEFT JOIN Scroll S ON (A.account_id = S.uploader_id) " +
                    "WHERE username = ? " +
                    "GROUP BY A.account_id";

        try (Connection connection = DriverManager.getConnection(URL, USER, PASS);
            PreparedStatement preparedStatement = prepareStatement(connection, sql, username)) {

            ResultSet result = preparedStatement.executeQuery();

            if (result.next()) {
                int id = result.getInt("account_id");
                String firstName = result.getString("first_name");
                String lastName = result.getString("last_name");
                String phone = result.getString("phone");
                String email = result.getString("email");
                String userType = result.getString("user_type");
                int uploadCount = result.getInt("uploads");
                Account account = new Account(id, username, firstName, lastName, phone, email, userType, uploadCount);
                return account;
            } else {
                return null;
            }

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public static boolean checkCredentials(String username, String password) {
        String sql = "SELECT password FROM Account WHERE username = ?";

        try (Connection connection = DriverManager.getConnection(URL, USER, PASS);
            PreparedStatement ps = prepareStatement(connection, sql, username)) {
                
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String correctHash = rs.getString("password");
                return Account.verifyPassword(password, correctHash);
            } else {
                return false;
            }

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public static boolean createAccount(String username, String password, String first_name, String last_name, String phone, String email) {
        String sql = "INSERT INTO Account (first_name, last_name, username, password, email, phone)" +
                    " VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DriverManager.getConnection(URL, USER, PASS);
            PreparedStatement preparedStatement = prepareStatement(connection, sql, first_name, last_name, username, password, email, phone)) {

            int rowsInserted = preparedStatement.executeUpdate();

            if (rowsInserted == 1) {
                return true;
            } else {
                return false;
            }

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            String errorCode = e.getSQLState();
            if (errorCode.equals("23505")) {
                throw new DatabaseException("Duplicate Username");
            }
            return false;
        }
    }


    public static boolean editAccount(int accountID, String parameter, String replacement) {
        String sql = "UPDATE Account SET " + parameter + " = ? WHERE account_id = ?";

        try (Connection connection = DriverManager.getConnection(URL, USER, PASS);
            PreparedStatement preparedStatement = prepareStatement(connection, sql, replacement, accountID)) {               

            int rowsModified = preparedStatement.executeUpdate();

            if (rowsModified == 1) {
                return true;
            } else {
                return false;
            }

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            String errorCode = e.getSQLState();
            if (errorCode.equals("23505")) {
                throw new DatabaseException("Duplicate Username");
            }
            return false;
        }
    }

    public static boolean removeAccount(int accountID) {
        String deleteScrollsSql = "DELETE FROM Scroll WHERE uploader_id = ?";
        String deleteAccountSql = "DELETE FROM Account WHERE account_id = ?";

        try (Connection connection = DriverManager.getConnection(URL, USER, PASS)) {

            connection.setAutoCommit(false);

            try (PreparedStatement psScrolls = prepareStatement(connection, deleteScrollsSql, accountID)) {
                psScrolls.executeUpdate();
            }
            int rowsModified;
            try (PreparedStatement psAccount = prepareStatement(connection, deleteAccountSql, accountID)) {
                rowsModified = psAccount.executeUpdate();
            }

            connection.commit();
            return rowsModified == 1;

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public static ArrayList<Account> getAllAccounts(String orderBy, boolean ascending) {

        ArrayList<Account> accounts = new ArrayList<>();
        String asc = ascending ? "ASC" : "DESC";

        String sql = "SELECT A.*, COUNT(S.scroll_id) AS uploads " +
                    "FROM Account A " +
                    "LEFT JOIN Scroll S ON (A.account_id = S.uploader_id) " +
                    "GROUP BY A.account_id " +
                    "ORDER BY " + orderBy + " " + asc;

        try (Connection connection = DriverManager.getConnection(URL, USER, PASS);
            PreparedStatement preparedStatement = connection.prepareStatement(sql)) {             
            ResultSet result = preparedStatement.executeQuery();

            while (result.next()) {
                int id = result.getInt("account_id");
                String username = result.getString("username");
                String firstName = result.getString("first_name");
                String lastName = result.getString("last_name");
                String phone = result.getString("phone");
                String email = result.getString("email");
                String userType = result.getString("user_type");
                int uploadCount = result.getInt("uploads");
                Account account = new Account(id, username, firstName, lastName, phone, email, userType, uploadCount);
                accounts.add(account);
            }
            return accounts;

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
            return null;
        } 
    }        

    public static Scroll getScrollDetails(int scroll_id) {

        String sql = "SELECT S.*, A.username, COUNT(L.log_id) AS downloads, COUNT(L2.log_id) as uploads " +
                    "FROM Scroll S " +
                    "INNER JOIN Account A ON (S.uploader_id = A.account_id) " +
                    "LEFT JOIN ScrollDownloadLog L ON (S.scroll_id = L.scroll_id) " +
                    "LEFT JOIN ScrollUploadLog L2 ON (S.scroll_id = L2.scroll_id) " +
                    "WHERE S.scroll_id = ? " +
                    "GROUP BY S.scroll_id, A.username";

        try (Connection connection = DriverManager.getConnection(URL, USER, PASS);
            PreparedStatement preparedStatement = prepareStatement(connection, sql, scroll_id)) {             
            ResultSet result = preparedStatement.executeQuery();

            if (result.next()) {
                int id = result.getInt("scroll_id");
                String name = result.getString("name");
                int uploaderID = result.getInt("uploader_id");
                OffsetDateTime uploadDate = result.getObject("upload_timestamp", OffsetDateTime.class);
                int downloadCount = result.getInt("downloads");
                int uploadCount = result.getInt("uploads");
                byte[] contents = result.getBytes("contents");
                String username = result.getString("username");
                Scroll scroll = new Scroll(name, uploaderID, contents);
                scroll.setScrollID(id);
                scroll.setUploadDate(uploadDate);
                scroll.setDownloadCount(downloadCount);
                scroll.setUploadCount(uploadCount);
                scroll.setUploaderName(username);
                return scroll;
            } else {
                return null;
            }

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    public static ArrayList<Scroll> getAllScrolls(String orderBy, boolean ascending) {

        ArrayList<Scroll> scrolls = new ArrayList<>();
        String asc = ascending ? "ASC" : "DESC";

        String sql = "SELECT S.*, A.username, COUNT(DISTINCT L.log_id) AS downloads, COUNT(DISTINCT L2.log_id) as uploads " +
                    "FROM Scroll S " +
                    "INNER JOIN Account A ON (S.uploader_id = A.account_id) " +
                    "LEFT JOIN ScrollDownloadLog L ON (S.scroll_id = L.scroll_id) " +
                    "LEFT JOIN ScrollUploadLog L2 ON (S.scroll_id = L2.scroll_id) " +
                    "GROUP BY S.scroll_id, A.username " +
                    "ORDER BY " + orderBy + " " + asc;

        try (Connection connection = DriverManager.getConnection(URL, USER, PASS);
            PreparedStatement preparedStatement = connection.prepareStatement(sql)) {             
            ResultSet result = preparedStatement.executeQuery();

            while (result.next()) {
                int id = result.getInt("scroll_id");
                String name = result.getString("name");
                int uploaderID = result.getInt("uploader_id");
                OffsetDateTime uploadDate = result.getObject("upload_timestamp", OffsetDateTime.class);
                int downloadCount = result.getInt("downloads");
                int uploadCount = result.getInt("uploads");
                byte[] contents = result.getBytes("contents");
                String username = result.getString("username");
                Scroll scroll = new Scroll(name, uploaderID, contents);
                scroll.setScrollID(id);
                scroll.setUploadDate(uploadDate);
                scroll.setDownloadCount(downloadCount);
                scroll.setUploadCount(uploadCount);
                scroll.setUploaderName(username);
                scrolls.add(scroll);
            }
            return scrolls;

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
            return null;
        } 
    }  

    public static boolean addDownloadLog(int scrollID, String scrollName, int accountID) {
        String sql = "INSERT INTO ScrollDownloadLog (scroll_id, scroll_name, account_id)" +
                    " VALUES (?, ?, ?)";

        try (Connection connection = DriverManager.getConnection(URL, USER, PASS);
            PreparedStatement preparedStatement = prepareStatement(connection, sql, scrollID, scrollName, accountID)) {

            int rowsInserted = preparedStatement.executeUpdate();

            if (rowsInserted == 1) {
                return true;
            } else {
                return false;
            }

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            String errorCode = e.getSQLState();
            return false;
        }
    }

    public static ArrayList<Scroll> getMyScrolls(int account_id, String orderBy, boolean ascending) {
        String accountString = Integer.toString(account_id);
        return getFilteredScrolls("uploader_id", "=", accountString, orderBy, ascending);
    }

    public static ArrayList<Scroll> getFilteredScrolls(String parameter, String operator, String check, String orderBy, boolean ascending) {
        ArrayList<Scroll> scrolls = new ArrayList<>();
        String asc = ascending ? "ASC" : "DESC";

        if (parameter.equals("S.upload_timestamp")) {
            parameter = "DATE(S.upload_timestamp)";
        }

        String baseQuery =
            "SELECT S.*, A.username, COUNT(DISTINCT L.log_id) AS downloads, COUNT(DISTINCT L2.log_id) AS uploads " +
            "FROM Scroll S " +
            "INNER JOIN Account A ON (S.uploader_id = A.account_id) " +
            "LEFT JOIN ScrollDownloadLog L ON (S.scroll_id = L.scroll_id) " +
            "LEFT JOIN ScrollUploadLog L2 ON (S.scroll_id = L2.scroll_id) ";

        String whereClause = "";
        String havingClause = "";

        if (parameter.equals("downloads")) {
            havingClause = "HAVING COUNT(L.log_id) " + operator + " ?";
        } else if (parameter.equals("uploads")) {
            havingClause = "HAVING COUNT(L2.log_id) " + operator + " ?";
        } else {
            whereClause = "WHERE " + parameter + " " + operator + " ?";
        }

        String sql =
            baseQuery +
            (whereClause.isEmpty() ? "" : whereClause + " ") +
            "GROUP BY S.scroll_id, A.username " +
            (havingClause.isEmpty() ? "" : havingClause + " ") +
            "ORDER BY " + orderBy + " " + asc;

        try (Connection connection = DriverManager.getConnection(URL, USER, PASS);
            PreparedStatement preparedStatement = prepareStatement(connection, sql, check)) {  

            if (parameter.equals("uploader_id") || parameter.equals("S.scroll_id") || parameter.equals("downloads") || parameter.equals("uploads")) {
                int numerical = Integer.parseInt(check);
                preparedStatement.setInt(1, numerical);
            }

            if (parameter.equals("DATE(S.upload_timestamp)")) {
                OffsetDateTime offsetDateTime = OffsetDateTime.parse(check); 
                Timestamp timestamp = Timestamp.from(offsetDateTime.toInstant()); 
                preparedStatement.setTimestamp(1, timestamp);
            }

            ResultSet result = preparedStatement.executeQuery();

            while (result.next()) {
                int id = result.getInt("scroll_id");
                String name = result.getString("name");
                int uploaderID = result.getInt("uploader_id");
                OffsetDateTime uploadDate = result.getObject("upload_timestamp", OffsetDateTime.class);
                int downloadCount = result.getInt("downloads");
                int uploadCount = result.getInt("uploads");
                byte[] contents = result.getBytes("contents");
                String username = result.getString("username");
                Scroll scroll = new Scroll(name, uploaderID, contents);
                scroll.setScrollID(id);
                scroll.setUploadDate(uploadDate);
                scroll.setDownloadCount(downloadCount);
                scroll.setUploadCount(uploadCount);
                scroll.setUploaderName(username);
                scrolls.add(scroll);
            }
            return scrolls;

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }  
    }

    public static ArrayList<Scroll> getScrollsAdmin(String orderBy, boolean ascending) {
        ArrayList<Scroll> scrollInfo = new ArrayList<>();
        String asc = ascending ? "ASC" : "DESC";

        String sql =
            "SELECT " +
            "  latest.scroll_id, " +
            "  latest.scroll_name, " +
            "  latest.account_id, " +
            "  latest.upload_timestamp, " +
            "  COALESCE(A.username, '{deleted}') AS username, " +
            "  S.contents, " +
            "  (SELECT COUNT(*) FROM scrolluploadlog WHERE scroll_id = latest.scroll_id) AS uploads, " +
            "  (SELECT COUNT(*) FROM scrolldownloadlog WHERE scroll_id = latest.scroll_id) AS downloads " +
            "FROM (" +
            "    SELECT U1.* " +
            "    FROM scrolluploadlog U1 " +
            "    WHERE U1.upload_timestamp = (" +
            "        SELECT MAX(U2.upload_timestamp) " +
            "        FROM scrolluploadlog U2 " +
            "        WHERE U2.scroll_id = U1.scroll_id" +
            "    )" +
            ") AS latest " +
            "LEFT JOIN account A ON latest.account_id = A.account_id " +
            "LEFT JOIN scroll S ON latest.scroll_id = S.scroll_id " +
            "ORDER BY " + orderBy + " " + asc;


        try (Connection connection = DriverManager.getConnection(URL, USER, PASS);
            PreparedStatement preparedStatement = prepareStatement(connection, sql)) {  

            ResultSet result = preparedStatement.executeQuery();

        while (result.next()) {
            byte[] contentBytes = result.getBytes("contents");
            if (contentBytes == null) {
                contentBytes = "{deleted}".getBytes(StandardCharsets.UTF_8);
            }

            Scroll scroll = new Scroll(
                result.getString("scroll_name") != null ? result.getString("scroll_name") : "{deleted}",
                result.getInt("account_id"),
                contentBytes
            );

            scroll.setScrollID(result.getInt("scroll_id"));
            scroll.setUploadDate(result.getObject("upload_timestamp", OffsetDateTime.class));
            scroll.setDownloadCount(result.getInt("downloads"));
            scroll.setUploadCount(result.getInt("uploads"));
            scroll.setUploaderName(result.getString("username") != null ? result.getString("username") : "{deleted}");

            scrollInfo.add(scroll);
            }
            return scrollInfo;

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }  
    }

    
    public static void addScroll(String scrollName, int uploader_id, byte[] byteaValue) {
    	// change the contents to a binary array
    	 String sql = "INSERT INTO scroll(name, uploader_id, contents) " +
                 "VALUES (?, ?, ?) RETURNING scroll_id";
    	 
    	 String uploadlogSql = "INSERT INTO scrolluploadlog(scroll_id, scroll_name, account_id) VALUES(?, ?, ?)";
    	 
     
     try {
         Class.forName("org.postgresql.Driver");
         try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql);
        	 PreparedStatement ul = conn.prepareStatement(uploadlogSql)) {


             pstmt.setString(1, scrollName);
             pstmt.setInt(2, uploader_id);
             pstmt.setBytes(3, byteaValue);
             
             ResultSet rs = pstmt.executeQuery();
             rs.next();
             int scrollId = rs.getInt("scroll_id");
             
             ul.setInt(1, scrollId);
             ul.setString(2, scrollName);
             ul.setInt(3, uploader_id);

             int rowsInserted = ul.executeUpdate();


             if (rowsInserted > 0) {
                 System.out.println("✩₊˚.⋆☾⋆⁺₊✧ Scroll has been uploaded into the Library of Agility ✩₊˚.⋆☾⋆⁺₊✧");
             } else {
                 System.out.println("Insert failed — no rows affected.");
             }


         } catch (SQLException e) {
             System.err.println("Database error: " + e.getMessage());
             e.printStackTrace();
         }
     }
     catch (Exception e) {
         System.out.println("NOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO");
         e.printStackTrace();
     }
    }
    
    public static boolean checkUploaderId(int uploaderId) {
    	 String sql = "SELECT * FROM account where account_id = ?";
     	

         try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
                 PreparedStatement pstmt = conn.prepareStatement(sql)){;
                 
                 
                 pstmt.setInt(1, uploaderId);
                 ResultSet rs = pstmt.executeQuery();
                 
             if(rs.next()) {
            	 return true;
             }else {
            	 return false;
             }
             
         } catch (SQLException e) {
             System.err.println("Database error: " + e.getMessage());
             e.printStackTrace();
             return false;
         }
    }
    
public static void updateScrollName(String scrollName, int uploader_id, int scroll_id) {
    String sql = "UPDATE scroll SET name = ? WHERE uploader_id = ? AND scroll_id = ?";
    String uploadlogSql = "INSERT INTO scrolluploadlog(scroll_id, scroll_name, account_id) VALUES(?, ?, ?)";

    try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
         PreparedStatement pstmt = conn.prepareStatement(sql);
         PreparedStatement ul = conn.prepareStatement(uploadlogSql)) {

        conn.setAutoCommit(false);

        pstmt.setString(1, scrollName);
        pstmt.setInt(2, uploader_id);
        pstmt.setInt(3, scroll_id);
        int rowsUpdated = pstmt.executeUpdate();

        if (rowsUpdated == 1) {
            ul.setInt(1, scroll_id);
            ul.setString(2, scrollName);
            ul.setInt(3, uploader_id);
            int rowsInserted = ul.executeUpdate();

            if (rowsInserted == 1) {
                conn.commit();
                System.out.println("✩₊˚.⋆☾⋆⁺₊✧ Scroll has been updated and logged ✩₊˚.⋆☾⋆⁺₊✧");
            } else {
                conn.rollback();
                System.out.println("Insert failed — no rows affected.");
            }
        } else {
            conn.rollback();
            System.out.println("Update failed — no rows affected.");
        }

    } catch (SQLException e) {
        System.err.println("Database error: " + e.getMessage());
        e.printStackTrace();
    }
}

    
public static void updateScrollContents(byte[] contents, int uploader_id, int scroll_id) {
    String sql = "UPDATE scroll SET contents = ? WHERE uploader_id = ? AND scroll_id = ?";
    String uploadlogSql = "INSERT INTO scrolluploadlog(scroll_id, scroll_name, account_id) VALUES(?, ?, ?)";

    try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
         PreparedStatement pstmt = conn.prepareStatement(sql);
         PreparedStatement ul = conn.prepareStatement(uploadlogSql)) {

        conn.setAutoCommit(false); 

        pstmt.setBytes(1, contents);
        pstmt.setInt(2, uploader_id);
        pstmt.setInt(3, scroll_id);

        int rowsUpdated = pstmt.executeUpdate();

        if (rowsUpdated == 1) {
            String getNameSql = "SELECT name FROM scroll WHERE scroll_id = ?";
            try (PreparedStatement psName = conn.prepareStatement(getNameSql)) {
                psName.setInt(1, scroll_id);
                ResultSet rs = psName.executeQuery();
                String scrollName = rs.next() ? rs.getString("name") : "{unknown}";

                ul.setInt(1, scroll_id);
                ul.setString(2, scrollName);
                ul.setInt(3, uploader_id);
                int rowsInserted = ul.executeUpdate();

                if (rowsInserted == 1) {
                    conn.commit();
                    System.out.println("✩₊˚.⋆☾⋆⁺₊✧ Scroll contents updated and logged ✩₊˚.⋆☾⋆⁺₊✧");
                } else {
                    conn.rollback();
                    System.out.println("Insert into scrolluploadlog failed — no rows affected.");
                }
            }
        } else {
            conn.rollback();
            System.out.println("Update failed — no rows affected.");
        }

    } catch (SQLException e) {
        System.err.println("Database error: " + e.getMessage());
        e.printStackTrace();
    }
}

    
    public static void deleteScrolls(int scrollId, int uploader_id) {
    	
    	String sql = "DELETE FROM scroll WHERE scroll_id = ? AND uploader_id = ?";
       	

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
                PreparedStatement pstmt = conn.prepareStatement(sql)){;
                
                pstmt.setInt(1, scrollId);
                pstmt.setInt(2, uploader_id);
                
            int rowsInserted = pstmt.executeUpdate();

            if (rowsInserted > 0) {
                System.out.println("✩₊˚.⋆☾⋆⁺₊✧ Scroll has been deleted ✩₊˚.⋆☾⋆⁺₊✧");
            } else {
           	 System.out.println("Insert failed — no rows affected.");
            }

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    	
    }


    public static PreparedStatement prepareStatement(Connection conn, String sql, Object... params) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(sql);

        for (int i = 0; i < params.length; i++) {
            Object param = params[i];
            int index = i + 1;

            if (param == null) {
                ps.setObject(index, null);
            } else if (param instanceof String) {
                ps.setString(index, (String) param);
            } else if (param instanceof Integer) {
                ps.setInt(index, (Integer) param);
            } else {
                ps.setObject(index, param);
            }
        }
        return ps;
    }

}