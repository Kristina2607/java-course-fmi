package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity;

public record Course(String code, String title, Department department, int capacity) {

    public Course {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Invalid course code");
        }

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Invalid course title");
        }

        if (department == null) {
            throw new IllegalArgumentException("Department cannot be null");
        }

        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity can not be unpositive");
        }
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((code == null) ? 0 : code.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Course other = (Course) obj;
        if (code == null) {
            if (other.code != null)
                return false;
        } else if (!code.equals(other.code))
            return false;
        return true;
    }
    
}
