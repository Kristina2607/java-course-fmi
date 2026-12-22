package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.impl;

import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Course;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.exception.AlreadyEnrolledException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

class CourseEnrollment {
    Course course;
    private final Set<String> seatedStudents;
    private final List<String> waitList;

    public CourseEnrollment(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Illegal argument");
        }
        this.course = course;
        this.seatedStudents = new HashSet<>();
        this.waitList = new ArrayList<>();
    }

    /**
     * Enrolls the student with the given faculty number. Seats them if the course has room (its
     * seated count is below the course's {@code capacity}), otherwise places them at the back of
     * the waitlist.
     *
     * @param facultyNumber the faculty number of the student to enroll
     * @return true if the student got a seat, false if they were placed on the waitlist
     * @throws AlreadyEnrolledException if the student is already seated or already waitlisted
     */
    boolean enroll(String facultyNumber) {
        if (seatedStudents.contains(facultyNumber)
            || waitList.contains(facultyNumber)) {
            throw new AlreadyEnrolledException("This student is already in the enrollment for this course.");
        }

        if (course.capacity() > seatedStudents.size()) {
            seatedStudents.add(facultyNumber);
            return true;
        }
        
        waitList.add(facultyNumber);
        return false;
    }

    boolean drop(String facultyNumber) {
        if (seatedStudents.contains(facultyNumber)) {
            seatedStudents.remove(facultyNumber);
            if (waitList.size() > 0) {
                seatedStudents.add(waitList.get(0));
                waitList.remove(0);
            }
            return true;
        } else if (waitList.contains(facultyNumber)) {
            waitList.remove(facultyNumber);
            return true;
        }
        
        return false;
    }

    Course course() {
        return course;
    }

    int seatedCount() {
        return seatedStudents.size();
    }

    boolean isSeated(String facultyNumber) {
        if (seatedIds().contains(facultyNumber)) {
            return true;
        }
        return false;
    }

    int waitlistCount() {
        return waitList.size();
    }

    boolean isWaiting(String facultyNumber) {
        if (waitlistIds().contains(facultyNumber)) {
            return true;
        }
        return false;
    }
    
    Set<String> seatedIds() {
        return Set.copyOf(seatedStudents);
    }

    List<String> waitlistIds() {
        return List.copyOf(waitList);
    }

}