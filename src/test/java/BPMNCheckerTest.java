import org.example.checker.BPMNChecker;
import org.example.model.BPMNError;
import org.example.model.Node;
import org.example.parser.MermaidParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BPMNCheckerTest {
    private static final String PATH = "src/test/resources/models/";

    private BPMNChecker check(String file) throws Exception {
        MermaidParser parser = new MermaidParser(PATH + file);
        BPMNChecker checker = new BPMNChecker(parser);

        checker.detectErrors();
        return checker;
    }

    private boolean hasError(BPMNChecker checker, String errorId) {
        for (BPMNError error : checker.getErrorList()) {
            if (error.errorId().equals(errorId)) {
                return true;
            }
        }
        return false;
    }

    // have error at an exact node
    private boolean hasError(BPMNChecker checker, String errorId, String nodeKey) {
        for (BPMNError error : checker.getErrorList()) {
            if (error.errorId().equals(errorId)) {
                for (Node node : error.nodes()) {
                    if (node.getKey().equals(nodeKey)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    // clean
    @Test
    void testCleanModelNoFindings() throws Exception {
        BPMNChecker checker = check("clean.txt");
        assertTrue(checker.getErrorList().isEmpty());
    }

    // CON 1-5
    @Test
    void testCON01() throws Exception {
        BPMNChecker checker = check("CON-01.txt");
        assertTrue(hasError(checker, "CON-01"));
    }

    @Test
    void testCON02() throws Exception {
        BPMNChecker checker = check("CON-02.txt");
        assertTrue(hasError(checker, "CON-02"));
    }

    @Test
    void testCON03() throws Exception {
        BPMNChecker checker = check("CON-03.txt");
        assertTrue(hasError(checker, "CON-03"));
    }

    @Test
    void testCON04() throws Exception {
        BPMNChecker checker = check("CON-04.txt");
        assertTrue(hasError(checker, "CON-04", "6:task"));
    }

    @Test
    void testCON05() throws Exception {
        BPMNChecker checker = check("CON-05.txt");
        assertTrue(hasError(checker, "CON-05"));
    }

    // SE 1-5
    @Test
    void testSE01() throws Exception {
        BPMNChecker checker = check("SE-01.txt");
        assertTrue(hasError(checker, "SE-01"));
    }

    @Test
    void testSE02() throws Exception {
        BPMNChecker checker = check("SE-02.txt");
        assertTrue(hasError(checker, "SE-02"));
    }

    @Test
    void testSE03() throws Exception {
        BPMNChecker checker = check("SE-03.txt");
        assertTrue(hasError(checker, "SE-03"));
    }

    @Test
    void testSE04() throws Exception {
        BPMNChecker checker = check("SE-04.txt");
        assertTrue(hasError(checker, "SE-04"));
    }

    @Test
    void testSE05() throws Exception {
        BPMNChecker checker = check("SE-05.txt");
        assertTrue(hasError(checker, "SE-05"));
    }


    // GTW 1-6 + in complex cases with one more model try to cover all edge/related cases

    @Test
    void testGTW01() throws Exception {
        BPMNChecker checker = check("GTW-01.txt");
        assertTrue(hasError(checker, "GTW-01"));
    }

    @Test
    void testGTW02() throws Exception {
        BPMNChecker checker = check("GTW-02.txt");
        assertTrue(hasError(checker, "GTW-02"));
    }

    @Test
    void testGTW03() throws Exception {
        BPMNChecker checker = check("GTW-03.txt");
        assertTrue(hasError(checker, "GTW-03"));
    }

    @Test
    void testGTW04() throws Exception {
        BPMNChecker checker = check("GTW-04.txt");
        assertTrue(hasError(checker, "GTW-04"));
    }

    @Test
    void testGTW05() throws Exception {
        BPMNChecker checker = check("GTW-05.txt");
        assertTrue(hasError(checker, "GTW-05"));
    }

    @Test
    void testGTW06() throws Exception {
        BPMNChecker checker = check("GTW-06.txt");
        assertTrue(hasError(checker, "GTW-06"));
    }

    @Test
    void testGTW03NoTrigger() throws Exception {
        BPMNChecker checker = check("GTW-03.txt");
        assertFalse(hasError(checker, "GTW-03", "3:parallelgateway"));
    }

    @Test
    void testGTW04RejoinLater() throws Exception {
        BPMNChecker checker = check("GTW-04-a.txt");
        assertTrue(hasError(checker, "GTW-04", "7:parallelgateway"));
    }

    @Test
    void testGTW04DeadEndTask() throws Exception {
        BPMNChecker checker = check("GTW-04-a.txt");
        assertTrue(hasError(checker, "GTW-04", "12:exclusivegateway"));
    }

    @Test
    void testGTW04SameEndEvent() throws Exception {
        BPMNChecker checker = check("GTW-04-a.txt");
        assertTrue(hasError(checker, "GTW-04", "16:exclusivegateway"));
    }

    @Test
    void testGTW04NoTrigger() throws Exception {
        BPMNChecker checker = check("GTW-04-a.txt");
        assertFalse(hasError(checker, "GTW-04", "3:parallelgateway"));
    }

//  XOR 1

    @Test
    void testXOR01() throws Exception {
        BPMNChecker checker = check("XOR-01.txt");
        assertTrue(hasError(checker, "XOR-01"));
    }

    // AND

    @Test
    void testAND01() throws Exception {
        BPMNChecker checker = check("AND-01.txt");
        assertTrue(hasError(checker, "AND-01"));
    }

    @Test
    void testAND01ConditionalTask() throws Exception {
        BPMNChecker checker = check("AND-01-a.txt");
        assertTrue(hasError(checker, "AND-01", "13:parallelgateway"));
    }

    @Test
    void testAND01XorThroughImplicitSplit() throws Exception {
        BPMNChecker checker = check("AND-01-a.txt");
        assertTrue(hasError(checker, "AND-01", "18:parallelgateway"));
        assertFalse(hasError(checker, "AND-01", "16:task"));
    }

    @Test
    void testAND01XorInsideAndBranch() throws Exception {
        BPMNChecker checker = check("AND-01-a.txt");
        assertTrue(hasError(checker, "AND-01", "23:parallelgateway"));
    }

    @Test
    void testAND01NoTriggerTwoStarts() throws Exception {
        BPMNChecker checker = check("AND-01-a.txt");
        assertFalse(hasError(checker, "AND-01", "2:parallelgateway"));
    }

    @Test
    void testAND01NoTriggerUnconditionalTask() throws Exception {
        BPMNChecker checker = check("AND-01-a.txt");
        assertFalse(hasError(checker, "AND-01", "5:parallelgateway"));
    }

    @Test
    void testAND01NoTriggerNestedAnd() throws Exception {
        BPMNChecker checker = check("AND-01-a.txt");
        assertFalse(hasError(checker, "AND-01", "10:parallelgateway"));
    }


// OR 1

    @Test
    void testOR01() throws Exception {
        BPMNChecker checker = check("OR-01.txt");
        assertTrue(hasError(checker, "OR-01"));
    }


    // SUB 1-2

    @Test
    void testSUB01() throws Exception {
        BPMNChecker checker = check("SUB-01.txt");
        assertTrue(hasError(checker, "SUB-01"));
    }

    @Test
    void testSUB02() throws Exception {
        BPMNChecker checker = check("SUB-02.txt");
        assertTrue(hasError(checker, "SUB-02"));
    }

    // LBL 1
    @Test
    void testLBL01() throws Exception {
        BPMNChecker checker = check("LBL-01.txt");
        assertTrue(hasError(checker, "LBL-01"));
    }

    // EDGE 1
    @Test
    void testEDGE01() throws Exception {
        BPMNChecker checker = check("EDGE-01.txt");
        assertTrue(hasError(checker, "EDGE-01"));
    }

    // LOOP 1-2

    @Test
    void testLOOP01() throws Exception {
        BPMNChecker checker = check("LOOP-01.txt");
        assertTrue(hasError(checker, "LOOP-01"));
    }

    @Test
    void testLOOP02() throws Exception {
        BPMNChecker checker = check("LOOP-02.txt");
        assertTrue(hasError(checker, "LOOP-02"));
    }

    @Test
    void testLOOP02DecidesThroughTask() throws Exception {
        BPMNChecker checker = check("LOOP-02-a.txt");
        assertTrue(hasError(checker, "LOOP-02", "3:parallelgateway"));
    }

    @Test
    void testLOOP02AndJoinAsEntry() throws Exception {
        BPMNChecker checker = check("LOOP-02-a.txt");
        assertTrue(hasError(checker, "LOOP-02", "5:parallelgateway"));
    }

    @Test
    void testLOOP02NoTriggerAndBlock() throws Exception {
        BPMNChecker checker = check("LOOP-02-a.txt");
        assertFalse(hasError(checker, "LOOP-02", "9:parallelgateway"));
        assertFalse(hasError(checker, "LOOP-02", "11:parallelgateway"));
    }



}
