/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package pe.gob.serfor.mcsniffs.repository.util;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public class DBHelper {

    private static final Logger log = LogManager.getLogger(DBHelper.class);
    public static Connection openDatabase() {
        try {
            Class.forName(Constantes.DRIVER);
            Connection conn = DriverManager.getConnection("jdbc:sqlite:"+Constantes.PATH);
            if (conn != null) {
                DatabaseMetaData meta = conn.getMetaData();
            }
            return conn;
        } catch (SQLException e) {
            log.error("DBHelper - openDatabase"+"Ocurrió un error :" + e.getMessage());
        } catch (ClassNotFoundException e) {
            log.error("DBHelper - openDatabase"+"Ocurrió un error :" + e.getMessage());
        }
        return null;
    }

    public void closeDatabase(Connection conn) {
        try {
            conn.close();
        } catch (SQLException e) {
            log.error("DBHelper - openDatabase"+"Ocurrió un error :" + e.getMessage());
        }
    }
}
