
import org.example.model.Edge;
import org.example.model.Node;
import org.example.model.NodeType;
import org.example.parser.InputValidationException;
import org.example.parser.MermaidParser;
import org.example.parser.Reason;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MermaidParserTest {

    private static final String PATH = "src/test/resources/parser/";


    @Test
    void testNodeTypes() throws Exception {
        MermaidParser mermaidParser = new MermaidParser(PATH + "all_elements.txt");
        LinkedHashMap<String, Node> nodes = mermaidParser.getNodes();

        assertEquals(NodeType.STARTEVENT, nodes.get("0:startevent").getType());
        assertEquals(NodeType.ENDEVENT, nodes.get("14:endevent").getType());
        assertEquals(NodeType.TASK, nodes.get("1:task").getType());
        assertEquals(NodeType.PARALLELGATEWAY, nodes.get("2:parallelgateway").getType());
        assertEquals(NodeType.EXCLUSIVEGATEWAY, nodes.get("10:exclusivegateway").getType());
        assertEquals(NodeType.INCLUSIVEGATEWAY, nodes.get("6:inclusivegateway").getType());
        assertEquals(NodeType.SUBPROCESS, nodes.get("18:subprocess").getType());
        assertEquals(NodeType.SUBGRAPH, nodes.get("SP:subgraph").getType());
    }

    @Test
    void testNodeKeys() throws Exception {
        MermaidParser mermaidParser = new MermaidParser(PATH + "all_elements.txt");
        LinkedHashMap<String, Node> nodes = mermaidParser.getNodes();

        assertEquals(20, nodes.size());
        assertTrue(nodes.containsKey("0:startevent"));
        assertTrue(nodes.containsKey("1:task"));
        assertTrue(nodes.containsKey("2:parallelgateway"));
        assertTrue(nodes.containsKey("14:endevent"));
        assertTrue(nodes.containsKey("18:subprocess"));
        assertTrue(nodes.containsKey("SP:subgraph"));
    }

    @Test
    void testNodeLabels() throws Exception {
        MermaidParser mermaidParser = new MermaidParser(PATH + "all_elements.txt");
        LinkedHashMap<String, Node> nodes = mermaidParser.getNodes();

        assertEquals("Startevent", nodes.get("0:startevent").getLabel());
        assertEquals("A", nodes.get("1:task").getLabel());
        assertEquals("AND", nodes.get("2:parallelgateway").getLabel());
        assertEquals("Endevent", nodes.get("14:endevent").getLabel());
        assertEquals("Subprocess", nodes.get("SP:subgraph").getLabel());
    }

    @Test
    void testEdgeCount() throws Exception {
        MermaidParser mermaidParser = new MermaidParser(PATH + "all_elements.txt");
        List<Edge> edges = mermaidParser.getEdges();

        assertEquals(21, edges.size());
    }

    @Test
    void testEdgeWithConditionSingleCase() throws Exception {
        MermaidParser mermaidParser = new MermaidParser(PATH + "all_elements.txt");
        List<Edge> edges = mermaidParser.getEdges();

        assertTrue(edges.contains(new Edge("6:inclusivegateway", "o1", "7:task")));
    }

    @Test
    void testEdgeWithoutCondition() throws Exception {
        MermaidParser mermaidParser = new MermaidParser(PATH + "all_elements.txt");
        List<Edge> edges = mermaidParser.getEdges();

        assertTrue(edges.contains(new Edge("0:startevent", null, "1:task")));
    }

    @Test
    void testSubprocessLocation() throws Exception {
        MermaidParser mermaidParser = new MermaidParser(PATH + "all_elements.txt");
        LinkedHashMap<String, Node> nodes = mermaidParser.getNodes();

        assertEquals("SP", nodes.get("15:startevent").getLocation());
        assertEquals("SP", nodes.get("16:task").getLocation());
        assertEquals("SP", nodes.get("17:endevent").getLocation());
        assertNull(nodes.get("0:startevent").getLocation());
        assertNull(nodes.get("1:task").getLocation());
        assertNull(nodes.get("SP:subgraph").getLocation());
    }

    @Test
    void testBareIdRejected() {
        InputValidationException e = assertThrows(InputValidationException.class,
                () -> new MermaidParser(PATH + "bare_id.txt"));
        assertEquals(Reason.BARE_ID_PROBLEM, e.getReason());
    }

    @Test
    void testNonNumericIdRejected() {
        InputValidationException e = assertThrows(InputValidationException.class,
                () -> new MermaidParser(PATH + "non_numeric_id.txt"));
        assertEquals(Reason.NON_NUMERIC_BPMN_NODE_ID, e.getReason());
    }

    @Test
    void testChainedEdgeRejected() {
        InputValidationException e = assertThrows(InputValidationException.class,
                () -> new MermaidParser(PATH + "chained_edge.txt"));
        assertEquals(Reason.UNRECOGNIZED_SYNTAX, e.getReason());
    }

    @Test
    void testUnbalancedShapeRejected() {
        InputValidationException e = assertThrows(InputValidationException.class,
                () -> new MermaidParser(PATH + "unbalanced_shape.txt"));
        assertEquals(Reason.UNRECOGNIZED_SYNTAX, e.getReason());
    }

    @Test
    void testMissingHeaderRejected() {
        InputValidationException e = assertThrows(InputValidationException.class,
                () -> new MermaidParser(PATH + "no_header.txt"));
        assertEquals(Reason.UNRECOGNIZED_SYNTAX, e.getReason());
    }
}
