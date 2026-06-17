package dao;

import database.DBConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.Course;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CourseDAO {

	public boolean addCourse(Course course) {

	    String sql =
	            """
	            INSERT INTO course(
	                course_id,
	                course_code,
	                course_name)
	            VALUES(?,?,?)
	            """;

	    try {

	        Connection conn =
	                DBConnection.getConnection();

	        PreparedStatement ps =
	                conn.prepareStatement(sql);

	        ps.setString(1, course.getCourseId());
	        ps.setString(2, course.getCourseCode());
	        ps.setString(3, course.getCourseName());

	        return ps.executeUpdate() > 0;

	    } catch(Exception e) {

	        e.printStackTrace();

	    }

	    return false;
	}

	public boolean updateCourse(Course course) {

	    String sql =
	            """
	            UPDATE course
	            SET course_code=?,
	                course_name=?
	            WHERE course_id=?
	            """;

	    try {

	        Connection conn =
	                DBConnection.getConnection();

	        PreparedStatement ps =
	                conn.prepareStatement(sql);

	        ps.setString(1, course.getCourseCode());
	        ps.setString(2, course.getCourseName());
	        ps.setString(3, course.getCourseId());

	        return ps.executeUpdate() > 0;

	    } catch(Exception e) {

	        e.printStackTrace();

	    }

	    return false;
	}

	public boolean deleteCourse(String id) {

	    try {

	        Connection conn =
	                DBConnection.getConnection();

	        PreparedStatement ps =
	                conn.prepareStatement(
	                        "DELETE FROM course WHERE course_id=?");

	        ps.setString(1, id);

	        return ps.executeUpdate() > 0;

	    } catch(Exception e) {

	        e.printStackTrace();

	    }

	    return false;
	}

    public ObservableList<Course> getAllCourses() {

        ObservableList<Course> list =
                FXCollections.observableArrayList();

        try {

            Connection conn =
                    DBConnection.getConnection();

            PreparedStatement ps =
                    conn.prepareStatement(
                            "SELECT * FROM course");

            ResultSet rs =
                    ps.executeQuery();

            while(rs.next()) {

                list.add(

                        new Course(
                                rs.getString("course_id"),
                                rs.getString("course_code"),
                                rs.getString("course_name")
                        )

                );

            }

        } catch(Exception e) {

            e.printStackTrace();

        }

        return list;
    }

}