package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity;

public record Student(String facultyNumber, String name) {

    public Student {
        if (facultyNumber == null || facultyNumber.isBlank()) {
            throw new IllegalArgumentException("Invalid faculty number");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Invalid name");
        }
    }       

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((facultyNumber == null) ? 0 : facultyNumber.hashCode());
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
        Student other = (Student) obj;
        if (facultyNumber == null) {
            if (other.facultyNumber != null)
                return false;
        } else if (!facultyNumber.equals(other.facultyNumber))
            return false;
        return true;
    }
    
}