package bg.sofia.uni.fmi.mjt.laundry;

import java.util.Queue;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import bg.sofia.uni.fmi.mjt.laundry.basket.LaundryBasket;
import bg.sofia.uni.fmi.mjt.laundry.exception.AlreadyQueuedException;
import bg.sofia.uni.fmi.mjt.laundry.exception.EmptyQueueException;
import bg.sofia.uni.fmi.mjt.laundry.garment.Garment;
import bg.sofia.uni.fmi.mjt.laundry.program.WashProgram;

public class LaundryRoom implements LaundryRoomAPI {
    private final Queue<WashJob<?>> schedule;
    private final Map<String, Integer> tokens;

    public LaundryRoom() {
        schedule = new ArrayDeque<>();
        tokens = new HashMap<>();
    }

    @Override
    public <G extends Garment> WashJob<G> scheduleWash(LaundryBasket<G> basket, WashProgram<? super G> program) {
        if (basket == null || program == null) {
            throw new IllegalArgumentException("Basket and program cannot be null");
        }
        if (basket.isEmpty()) {
            throw new IllegalArgumentException("This basket is empty");
        }

        for (WashJob<?> wb : schedule) {
            if (wb.basket() == basket) {
                throw new AlreadyQueuedException("This basket is already queued");
            }
        }

        WashJob<G> newWash = new WashJob<>(basket, program);
        schedule.add(newWash);
        return newWash;
    }

    @Override
    public boolean cancelWash(LaundryBasket<?> basket) {
        if (basket == null) {
            throw new IllegalArgumentException("Basket cannot be null");
        }

        for (WashJob<?> wb : schedule) {
            if (wb.basket() == basket) {
                schedule.remove(wb);
                return true;
            }
        }
        return false;
    }

    @Override
    public WashJob<?> runNext() {
        if (schedule.isEmpty()) {
            throw new EmptyQueueException("The schedule is empty");
        }

        WashJob<?> nextWash = schedule.poll();
        nextWash.wash();

        String owner = nextWash.basket().getOwner();
        if (!tokens.containsKey(owner)) {
            tokens.put(owner, 0);
        }
        tokens.put(owner, getTokensSpent(owner) + 1);

        return nextWash;
    }

    @Override
    public List<WashJob<?>> getScheduledWashes() {
        return List.copyOf(schedule);
    }

    @Override 
    public int getTokensSpent(String owner) {
        if (owner == null || owner.isBlank()) {
            throw new IllegalArgumentException("Invalid owner");
        }

        if (!tokens.containsKey(owner)) {
            return 0;
        }
        return tokens.get(owner);
    }
}
