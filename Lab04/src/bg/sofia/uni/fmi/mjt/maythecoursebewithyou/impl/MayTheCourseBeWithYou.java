package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.impl;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.MayTheCourseBeWithYouAPI;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.StatisticsDashboard;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Course;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Student;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.exception.CourseAlreadyEnrolledException;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.exception.CourseNotEnlistedException;

public class MayTheCourseBeWithYou implements MayTheCourseBeWithYouAPI {
    private final Map<String, CourseEnrollment> enrollments;
    private final Map<String, Student> students;
    private final StatisticsDashboard dashboard;

    public MayTheCourseBeWithYou() {
        this.enrollments = new HashMap<>();
        this.students = new HashMap<>();
        this.dashboard = new StatisticsDashboardImpl(
            Collections.unmodifiableMap(enrollments), 
            Collections.unmodifiableMap(students));
    }

    @Override
    public void enlistCourse(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Invalid argument");
        }
        if (enrollments.containsKey(course.code())) {
            throw new CourseAlreadyEnrolledException("This course is already enlisted");
        }
        
        CourseEnrollment newCourse = new CourseEnrollment(course);
        enrollments.put(course.code(), newCourse);
    }

    @Override
    public Course delistCourse(String courseCode) {
        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("Invalid argument");
        }
        if (!enrollments.containsKey(courseCode)) {
            throw new CourseNotEnlistedException("No course with this code is enlisted");
        }

        Course removed = enrollments.get(courseCode).course();
        enrollments.remove(courseCode);
        return removed;
    }

    @Override
    public boolean enroll(Student student, String courseCode) {
        if (student == null || courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("Invalid argument");
        }
        if (!enrollments.containsKey(courseCode)) {
            throw new CourseNotEnlistedException("This course is not enlisted");
        }

        CourseEnrollment currCourse = enrollments.get(courseCode);

        boolean isSeated = currCourse.enroll(student.facultyNumber());
        students.putIfAbsent(student.facultyNumber(), student);
        return isSeated;
    }

    @Override
    public boolean drop(Student student, String courseCode) {
        if (student == null || courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("Invalid argument");
        }
        if (!enrollments.containsKey(courseCode)) {
            throw new CourseNotEnlistedException("This course is not enlisted");
        }

        CourseEnrollment currCourse = enrollments.get(courseCode);

        boolean isDropped = currCourse.drop(student.facultyNumber());
        return isDropped;
    }

    @Override
    public StatisticsDashboard getStatisticsDashboard() {
        return dashboard;
    } 
}

