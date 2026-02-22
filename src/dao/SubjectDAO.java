package dao;

import db.DBConnection;
import model.Subject;

import java.sql.*;
import java.util.*;

public class SubjectDAO {

    public static List<Subject> getAllSubjects() {
        List<Subject> list = new ArrayList<>();

        try(Connection con = DBConnection.getConnection()) {

            String sql = "SELECT * FROM subjects";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while(rs.next()) {
                list.add(new Subject(
                        rs.getInt("subject_id"),
                        rs.getString("subject_name")
                ));
            }

        } catch(Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}
