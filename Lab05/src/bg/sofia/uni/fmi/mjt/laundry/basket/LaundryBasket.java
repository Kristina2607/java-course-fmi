package bg.sofia.uni.fmi.mjt.laundry.basket;

import bg.sofia.uni.fmi.mjt.laundry.exception.BasketOverloadedException;
import bg.sofia.uni.fmi.mjt.laundry.exception.EmptyBasketException;
import bg.sofia.uni.fmi.mjt.laundry.garment.Garment;

import java.util.Deque;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Iterator;

public class LaundryBasket<G extends Garment> implements Iterable<G> {
    private final String owner;
    private final double capacityKg;
    private Deque<G> basket = new ArrayDeque<>();

    public LaundryBasket(String owner, double capacityKg) {
        if (owner == null || owner.isBlank()) {
            throw new IllegalArgumentException("Inavlid owner");
        }
        if (capacityKg <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }

        this.owner = owner;
        this.capacityKg = capacityKg;
    }

    public String getOwner() {
        return this.owner;
    }

    public double getCapacityKg() {
        return this.capacityKg;
    }

    public double getWeightKg() {
        double result = 0;

        for (Garment g : basket) {
            result += g.getWeightKg();
        }
        return result;
    }

    public int size() {
        return basket.size();
    }

    public boolean isEmpty() {
        return this.size() == 0;
    }

    public void add(G garment) {
        if (garment == null) {
            throw new IllegalArgumentException("Garment cannot be null");
        }

        if (getWeightKg() + garment.getWeightKg() > capacityKg) {
            throw new BasketOverloadedException("Basket's capacity would be exceeded");
        }

        basket.push(garment);
    }

    /**
     * Puts all given garments on top of the basket in the iteration order of the collection.
     * Either all garments are put in, or none of them.
     *
     * @param garments the garments to put in
     * @throws IllegalArgumentException  if the collection is null or contains null
     * @throws BasketOverloadedException if the total weight would exceed the capacity of the basket
     */
    public void addAll(Collection<? extends G> garments) {
        if (garments == null) {
            throw new IllegalArgumentException("Invalid collection of garments");
        }

        double collectionWeight = 0;
        for (G garment : garments) {
            if (garment == null) {
                throw new IllegalArgumentException("Garment cannot be null");
            }
            
            collectionWeight += garment.getWeightKg();
        }

        if (getWeightKg() + collectionWeight > getCapacityKg()) {
            throw new BasketOverloadedException("Basket's capacity would be exceeded");
        }

        for (G garment : garments) {
            basket.push(garment);
        }
    }

    /**
     * Moves all garments from this basket on top of the other one, preserving their stack order.
     * Either all garments are moved, or none of them.
     *
     * @param other the basket to move the garments to
     * @return the number of moved garments
     * @throws IllegalArgumentException  if other is null or is the same object as this basket
     * @throws BasketOverloadedException if the total weight would exceed the capacity of the other basket
     */
    public int moveAllTo(LaundryBasket<? super G> other) {
        if (other == null || other == this) {
            throw new IllegalArgumentException("Invalid basket to move to");
        }

        if (this.getWeightKg() + other.getWeightKg() > other.getCapacityKg()) {
            throw new BasketOverloadedException("The capacity of the other basket would be exceeded");
        }

        int movedCount = basket.size();
        Deque<G> temp = new ArrayDeque<>();

        while (!basket.isEmpty()) {
            temp.push(basket.pop());
        }

        while (!temp.isEmpty()) {
            other.add(temp.pop());
        }

        return movedCount;
    }

    public G takeTop() {
        if (basket.size() == 0) {
            throw new EmptyBasketException("The basket is empty");
        }

        return basket.pop();
    }

    @Override
    public Iterator<G> iterator() {
        return basket.iterator();
    }
}