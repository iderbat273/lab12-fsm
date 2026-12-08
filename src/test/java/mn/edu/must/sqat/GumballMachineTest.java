package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static mn.edu.must.sqat.GumballMachine.State.*;
import static org.junit.jupiter.api.Assertions.*;

class GumballMachineTest {

    private void assertMachine(
            GumballMachine m,
            GumballMachine.State expectedState,
            int expectedGumballs,
            int expectedDispensed) {

        assertAll(
                () -> assertEquals(expectedState, m.getState()),
                () -> assertEquals(expectedGumballs, m.getGumballs()),
                () -> assertEquals(expectedDispensed, m.getDispensed())
        );
    }

    // T01: Initial -> IDLE
    @Test
    void initialToIdle() {
        GumballMachine m = new GumballMachine(3);
        assertMachine(m, IDLE, 3, 0);
    }

    // T02: Initial -> SOLD_OUT
    @Test
    void initialToSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertMachine(m, SOLD_OUT, 0, 0);
    }

    // T03: IDLE -> READY
    @Test
    void idleInsertCoinToReady() {
        GumballMachine m = new GumballMachine(3);

        assertTrue(m.insertCoin());

        assertMachine(m, READY, 3, 0);
    }

    // T04: IDLE -> IDLE
    @Test
    void idleEjectCoinStaysIdle() {
        GumballMachine m = new GumballMachine(3);

        assertFalse(m.ejectCoin());

        assertMachine(m, IDLE, 3, 0);
    }

    // T05: IDLE -> IDLE
    @Test
    void idleTurnCrankStaysIdle() {
        GumballMachine m = new GumballMachine(3);

        assertFalse(m.turnCrank());

        assertMachine(m, IDLE, 3, 0);
    }

    // T06: IDLE -> IDLE
    @Test
    void idleRefillStaysIdle() {
        GumballMachine m = new GumballMachine(3);

        assertTrue(m.refill(2));

        assertMachine(m, IDLE, 5, 0);
    }

    // T07: READY -> READY
    @Test
    void readyInsertCoinStaysReady() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());

        assertFalse(m.insertCoin());

        assertMachine(m, READY, 3, 0);
    }

    // T08: READY -> IDLE
    @Test
    void readyEjectCoinToIdle() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());

        assertTrue(m.ejectCoin());

        assertMachine(m, IDLE, 3, 0);
    }

    // T09: READY -> IDLE [gumballs > 1]
    @Test
    void readyTurnCrankMultipleToIdle() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());

        assertTrue(m.turnCrank());

        assertMachine(m, IDLE, 2, 1);
    }

    // T10: READY -> SOLD_OUT [gumballs == 1]
    @Test
    void readyTurnCrankLastToSoldOut() {
        GumballMachine m = new GumballMachine(1);
        assertTrue(m.insertCoin());

        assertTrue(m.turnCrank());

        assertMachine(m, SOLD_OUT, 0, 1);
    }

    // T11: READY -> READY
    @Test
    void readyRefillStaysReady() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());

        assertTrue(m.refill(2));

        assertMachine(m, READY, 5, 0);
    }

    // T12: SOLD_OUT -> SOLD_OUT
    @Test
    void soldOutInsertCoinStaysSoldOut() {
        GumballMachine m = new GumballMachine(0);

        assertFalse(m.insertCoin());

        assertMachine(m, SOLD_OUT, 0, 0);
    }

    // T13: SOLD_OUT -> SOLD_OUT
    @Test
    void soldOutEjectCoinStaysSoldOut() {
        GumballMachine m = new GumballMachine(0);

        assertFalse(m.ejectCoin());

        assertMachine(m, SOLD_OUT, 0, 0);
    }

    // T14: SOLD_OUT -> SOLD_OUT
    @Test
    void soldOutTurnCrankStaysSoldOut() {
        GumballMachine m = new GumballMachine(0);

        assertFalse(m.turnCrank());

        assertMachine(m, SOLD_OUT, 0, 0);
    }

    // T15: SOLD_OUT -> IDLE
    @Test
    void soldOutRefillToIdle() {
        GumballMachine m = new GumballMachine(0);

        assertTrue(m.refill(2));

        assertMachine(m, IDLE, 2, 0);
    }

    // T16: Invalid refill in all three states
    @Test
    void nonPositiveRefillLeavesAllStatesUnchanged() {
        GumballMachine idle = new GumballMachine(3);

        GumballMachine ready = new GumballMachine(3);
        assertTrue(ready.insertCoin());

        GumballMachine soldOut = new GumballMachine(0);

        for (GumballMachine m :
                new GumballMachine[]{idle, ready, soldOut}) {

            GumballMachine.State state = m.getState();
            int gumballs = m.getGumballs();
            int dispensed = m.getDispensed();
            boolean coin = m.hasCoin();

            for (int n : new int[]{0, -1}) {
                assertFalse(m.refill(n));
                assertMachine(m, state, gumballs, dispensed);
                assertEquals(coin, m.hasCoin());
            }
        }
    }

    // D1: Regression for the shortest counterexample
    @Test
    void regressionLastGumballClearsCoin() {
        GumballMachine m = new GumballMachine(1);

        assertMachine(m, IDLE, 1, 0);
        assertFalse(m.hasCoin());

        assertTrue(m.insertCoin());
        assertMachine(m, READY, 1, 0);
        assertTrue(m.hasCoin());

        assertTrue(m.turnCrank());
        assertMachine(m, SOLD_OUT, 0, 1);

        assertFalse(
                m.hasCoin(),
                "I3: SOLD_OUT must not retain a coin"
        );
    }
}
