package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.impl;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.StatisticsDashboard;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Course;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Student;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.exception.CourseNotEnlistedException;

public class StatisticsDashboardImpl implements StatisticsDashboard {
    private final Map<String, CourseEnrollment> enrollments;
    private final Map<String, Student> students;

    public StatisticsDashboardImpl(Map<String, CourseEnrollment> enrollments,
                                        Map<String, Student> students) {
        this.enrollments = enrollments;
        this.students = students;
    }

    @Override
    public Set<Course> getMostContestedCourses() {
        List<CourseEnrollment> sorted = new ArrayList<>(enrollments.values());

        sorted.sort(Comparator.comparingInt(CourseEnrollment::waitlistCount).reversed()
            .thenComparing(Comparator.comparingInt(CourseEnrollment::seatedCount).reversed())
            .thenComparing(e -> e.course().title()));

        Set<Course> result = new LinkedHashSet<>();
        for (CourseEnrollment enrollment: sorted) {
            result.add(enrollment.course());
        }
        return Collections.unmodifiableSet(result);
    }

    private int countCourses(String facultyNumber) {
        int count = 0;

        for (CourseEnrollment enrollment : enrollments.values()) {
            if (enrollment.isSeated(facultyNumber)) {
                count++;
            }
        }
        return count;
    }

    @Override
    public List<Student> getBusiestStudents() {
        List<Student> sorted = new ArrayList<>(students.values());

        sorted.sort(Comparator.comparingInt((Student student)->countCourses(student.facultyNumber())).reversed()
            .thenComparing(student -> student.facultyNumber()));

        return Collections.unmodifiableList(sorted);
    }

    @Override
    public Map<String, Integer> countStudentsPerCourse() {
        Map<String, Integer> result = new HashMap<>();

        for (Map.Entry<String, CourseEnrollment> entry : enrollments.entrySet()) {
            String courseCode = entry.getKey();
            CourseEnrollment enrollment = entry.getValue();

            result.put(courseCode, enrollment.seatedCount());
        }

        return Collections.unmodifiableMap(result);
    }

    @Override
    public Set<Student> getEnrolledStudents(String courseCode) {
        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("Invalid code");
        }
        if (!enrollments.containsKey(courseCode)) {
            throw new CourseNotEnlistedException("No course with this code is enlisted");
        }

        Set<Student> enrolledStudents = new HashSet<>();
        CourseEnrollment currCourse = enrollments.get(courseCode);

        for (String facultyNumber : currCourse.seatedIds()) {
            Student student = students.get(facultyNumber);
            enrolledStudents.add(student);
        }
        return Collections.unmodifiableSet(enrolledStudents);
    }

    @Override
    public List<Student> getWaitlist(String courseCode) {
        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("Invalid code");
        }
        if (!enrollments.containsKey(courseCode)) {
            throw new CourseNotEnlistedException("No course with this code is enlisted");
        }

        List<Student> result = new ArrayList<>();
        CourseEnrollment currCourse = enrollments.get(courseCode);

        for (String facultyNumber : currCourse.waitlistIds()) {
            Student student = students.get(facultyNumber);
            result.add(student);
        }
        return Collections.unmodifiableList(result);
    }
}
