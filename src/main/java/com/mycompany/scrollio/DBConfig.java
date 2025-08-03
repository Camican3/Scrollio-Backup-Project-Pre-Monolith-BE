package com.mycompany.scrollio;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConfig implements AutoCloseable{
    private Connection con;

    public Connection getConnection() throws SQLException{
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch(ClassNotFoundException e){
            System.out.println("MySQL driver missing!");
            throw new RuntimeException(e);
        }
        this.con = DriverManager.getConnection("jdbc:mysql://localhost:3306/scrollio_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true", "root", "root");
        return con;
    }

    @Override
    public void close() throws Exception {
        if(this.con != null){
            this.con.close();
        }
    }
} 