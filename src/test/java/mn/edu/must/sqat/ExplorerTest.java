package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;

import static mn.edu.must.sqat.GumballMachine.State.*;
import static org.junit.jupiter.api.Assertions.*;

class ExplorerTest {

    private static final String[] EVENTS = {
            "insertCoin", "ejectCoin", "turnCrank", "refill(2)"
    };

    @Test
    void checkAllSequencesUpToDepthFive() {
        int checked = 0, violations = 0;
        String first = null;

        for (int depth = 0; depth <= 5; depth++) {
            int combinations = 1 << (2 * depth);

            for (int initial : new int[]{0, 1, 3}) {
                for (int code = 0; code < combinations; code++) {
                    GumballMachine m = new GumballMachine(initial);
                    List<String> sequence = new ArrayList<>();

                    int value = code;
                    for (int step = 0; step < depth; step++) {
                        int event = value % EVENTS.length;
                        value /= EVENTS.length;
                        sequence.add(EVENTS[event]);

                        switch (event) {
                            case 0 -> m.insertCoin();
                            case 1 -> m.ejectCoin();
                            case 2 -> m.turnCrank();
                            case 3 -> m.refill(2);
                        }
                    }

                    checked++;
                    List<String> broken = new ArrayList<>();

                    if (m.getGumballs() < 0)
                        broken.add("I1");

                    if ((m.getState() == SOLD_OUT) != (m.getGumballs() == 0))
                        broken.add("I2");

                    if (m.hasCoin() != (m.getState() == READY))
                        broken.add("I3");

                    if (!broken.isEmpty()) {
                        violations++;

                        if (first == null) {
                            first = "initial=" + initial
                                    + ", depth=" + depth
                                    + ", sequence=" + sequence
                                    + ", invariants=" + broken
                                    + ", state=" + m.getState()
                                    + ", gumballs=" + m.getGumballs()
                                    + ", hasCoin=" + m.hasCoin()
                                    + ", dispensed=" + m.getDispensed();
                        }
                    }
                }
            }
        }

        System.out.println("Checked sequences: " + checked);
        System.out.println("Violating sequences: " + violations);
        System.out.println("Shortest counterexample: "
                + (first == null ? "none" : first));

        assertEquals(4095, checked, "All sequences must be checked");
        assertEquals(0, violations, "Invariant violations detected");
    }
}
