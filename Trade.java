public class Trade {
    final int maker;      // resting order
    final int taker;      // incoming order
    final int numShares;
    final long price;

    public Trade(int maker, int taker, int numShares, long price) {
        this.maker = maker; 
        this.taker = taker;
        this.numShares = numShares; 
        this.price = price;
    }

    @Override public String toString() {
        return "Trade(maker #" + maker + ", taker #" + taker + ", " + numShares + " @ " + price + ")";
    }
}