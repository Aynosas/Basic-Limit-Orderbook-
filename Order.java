public class Order {
    final boolean isBuying;
    int numShares;            // mutable: shrinks on partial fills, 0 = dead
    final long price;         // ticks
    final int orderKey;       // used by cancel
    final int arrival;        // tie-breaker for time priority

    public Order(boolean isBuying, int numShares, long price, int orderKey, int arrival) {
        this.isBuying = isBuying;
        this.numShares = numShares;
        this.price = price;
        this.orderKey = orderKey;
        this.arrival = arrival;
    }
}