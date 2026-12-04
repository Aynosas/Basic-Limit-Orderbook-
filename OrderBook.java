import java.util.*;

public class OrderBook {
    private final Hashtable<Integer, Order> orders = new Hashtable<>();
    private int arrivalCounter = 0;

    // Bids are organized as highest price first, asks are organized as lowest prices first. Ties broken by earliest arrival (orderKey)
    private final PriorityQueue<Order> bidQueue = new PriorityQueue<>((a, b) -> {
        int c = Long.compare(b.price, a.price);
        return c != 0 ? c : Integer.compare(a.arrival, b.arrival);
    });
    private final PriorityQueue<Order> askQueue = new PriorityQueue<>((a, b) -> {
        int c = Long.compare(a.price, b.price);
        return c != 0 ? c : Integer.compare(a.arrival, b.arrival);
    });

    public List<Trade> add(boolean isBuying, int numShares, long price, int orderKey) {
        Order o = new Order(isBuying, numShares, price, orderKey, arrivalCounter++);
        List<Trade> trades = new ArrayList<>();
        PriorityQueue<Order> opposite = isBuying ? askQueue : bidQueue;

        // Match against the best opposite orders
        while (o.numShares > 0) {
            Order best = opposite.peek();
            if (best == null) break;
            if (best.numShares == 0) { // cancelled, discard
            	opposite.poll(); continue; 
            }   

            boolean crosses = isBuying ? best.price <= o.price : best.price >= o.price;
            if (!crosses) break;

            int q = Math.min(o.numShares, best.numShares);
            o.numShares -= q;
            best.numShares -= q;
            trades.add(new Trade(best.orderKey, o.orderKey, q, best.price)); // resting price

            if (best.numShares == 0) {
                opposite.poll();
                orders.remove(best.orderKey);
            }
        }

        // Anything not filled goes into its own side's heap and into the lookup table.
        if (o.numShares > 0) {
            (isBuying ? bidQueue : askQueue).add(o);
            orders.put(o.orderKey, o);
        }
        return trades;
    }

    // Cancels orders by simply setting shares to 0.
    public void cancel(int orderKey) {
        Order o = orders.remove(orderKey);
        if (o != null) o.numShares = 0;
    }

    private Order top(PriorityQueue<Order> q) {
        while (!q.isEmpty() && q.peek().numShares == 0) q.poll();  // removes cancelled orders that are still at top of heap
        return q.peek();
    }

    public Long bestBid() { Order o = top(bidQueue); return o == null ? null : o.price; }
    public Long bestAsk() { Order o = top(askQueue); return o == null ? null : o.price; }

    public Long spread() {                       // the spread represents the diff. between bestBid and ask
        Long b = bestBid();
        Long a = bestAsk();
        return (a == null || b == null) ? null : a - b;
    }

    public static void main(String[] args) {
        OrderBook book = new OrderBook();
        book.add(false, 100, 101, 1);                       // t1 SELL #1
        book.add(false, 50, 101, 2);                        // t2 SELL #2
        book.add(false, 80, 102, 3);                        // t3 SELL #3
        System.out.println(book.add(true, 120, 101, 4));    // t4 BUY #4 -> 2 trades
        book.cancel(3);                                     // t5 CANCEL #3
        System.out.println(book.add(true, 10, 100, 5));     // t6 BUY #5 -> rests, no trades
        System.out.println(book.bestBid() + " / " + book.bestAsk() + " spread " + book.spread());
    }
}