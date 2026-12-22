package bg.sofia.uni.fmi.mjt.laundry.garment;

public abstract class Garment {
    private final String brand;
    private final double weightKg;
    private boolean isClean;
    
    public Garment(String brand, double weightKg) {
        if (brand == null || brand.isBlank()) {
            throw new IllegalArgumentException("Invalid brand");
        }

        if (weightKg <= 0) {
            throw new IllegalArgumentException("Wight must be positive");
        }
        this.brand = brand;
        this.weightKg = weightKg;
        this.isClean = false;
    }

    public String getBrand() {
        return this.brand;
    }

    public double getWeightKg() {
        return this.weightKg;
    }

    public boolean isClean() {
        return this.isClean;
    }

    public void markClean() {
        this.isClean = true;
    }

}