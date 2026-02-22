package dao;

import db.DBConnection;
import model.Task;

import java.sql.*;
import java.util.*;

public class TaskDAO {

    public static List<Task> getTasksBySubject(int subjectId) {
        List<Task> list = new ArrayList<>();

        try (Connection con = DBConnection.getConnection()) {

            String sql = "SELECT * FROM tasks WHERE subject_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, subjectId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Task(
                        rs.getInt("task_id"),
                        rs.getString("task_title"),
                        rs.getBoolean("status")));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public static void updateTaskStatus(int taskId, boolean status) {

        try (Connection con = DBConnection.getConnection()) {

            String sql = "UPDATE tasks SET status=?, completed_date=? WHERE task_id=?";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setBoolean(1, status);

            if (status)
                ps.setDate(2, new java.sql.Date(System.currentTimeMillis()));
            else
                ps.setDate(2, null);

            ps.setInt(3, taskId);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void addTask(int subjectId, String title) {

        try (Connection con = DBConnection.getConnection()) {

            String sql = "INSERT INTO tasks(subject_id, task_title, date_added, status) VALUES(?,?,CURDATE(),0)";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, subjectId);
            ps.setString(2, title);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void deleteTask(int taskId) {

        try (Connection con = DBConnection.getConnection()) {

            String sql = "DELETE FROM tasks WHERE task_id=?";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, taskId);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
