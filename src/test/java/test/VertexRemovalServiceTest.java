package test;

import com.vertex.model.Model;
import com.vertex.model.Polygon;
import com.vertex.model.Vector3f;
import com.vertex.service.VertexRemovalService;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

public class VertexRemovalServiceTest {

    private VertexRemovalService service;
    private Model testModel;

    @BeforeEach
    public void setUp() {
        service = new VertexRemovalService();
        testModel = createTestModel();
    }

    private Model createTestModel() {
        Model model = new Model();

        model.addVertex(new Vector3f(1.0f, 2.0f, 0.5f));
        model.addVertex(new Vector3f(-1.0f, 1.5f, 0.0f));
        model.addVertex(new Vector3f(0.5f, -1.0f, 1.0f));
        model.addVertex(new Vector3f(2.0f, 0.0f, -0.5f));

        Polygon p1 = new Polygon();
        p1.addVertexIndex(0);
        p1.addVertexIndex(1);
        p1.addVertexIndex(2);
        model.addPolygon(p1);

        Polygon p2 = new Polygon();
        p2.addVertexIndex(0);
        p2.addVertexIndex(2);
        p2.addVertexIndex(3);
        model.addPolygon(p2);

        Polygon p3 = new Polygon();
        p3.addVertexIndex(1);
        p3.addVertexIndex(2);
        p3.addVertexIndex(3);
        model.addPolygon(p3);

        return model;
    }

    @Test
    @DisplayName("Удаление вершины (удаляет связанные полигоны)")
    public void testRemoveSingleVertex() {
        Set<Integer> toRemove = new HashSet<>(Arrays.asList(0));

        VertexRemovalService.RemovalResult result = service.removeVertices(testModel, toRemove);

        assertEquals(1, result.removedVertices);
        assertEquals(2, result.removedPolygons); // 0 и 1
        assertEquals(3, result.remainingVertices);
        assertEquals(1, result.remainingPolygons);
    }

    @Test
    @DisplayName("Удаление нескольких вершин")
    public void testRemoveMultipleVertices() {
        Set<Integer> toRemove = new HashSet<>(Arrays.asList(0, 1));

        VertexRemovalService.RemovalResult result = service.removeVertices(testModel, toRemove);

        assertEquals(2, result.removedVertices);
        assertEquals(3, result.removedPolygons); // Тут все
        assertEquals(2, result.remainingVertices);
        assertEquals(0, result.remainingPolygons);
    }

    @Test
    @DisplayName("Смена индексов")
    public void testReindexingAfterRemoval() {
        Set<Integer> toRemove = new HashSet<>(Arrays.asList(1));

        service.removeVertices(testModel, toRemove);

        List<Polygon> polygons = testModel.getPolygons();
        for (Polygon p : polygons) {
            for (int idx : p.getVertexIndices()) {
                assertTrue(idx >= 0 && idx < testModel.getVertices().size(),
                    "Индекс вершины вне диапазона");
            }
        }
    }

    @Test
    @DisplayName("Если модель = null")
    public void testNullModelThrowsException() {
        Set<Integer> toRemove = new HashSet<>(Arrays.asList(0));

        assertThrows(IllegalArgumentException.class, () -> {
            service.removeVertices(null, toRemove);
        });
    }

    @Test
    @DisplayName("Пустой список вершин")
    public void testEmptyVertexListThrowsException() {
        Set<Integer> toRemove = new HashSet<>();

        assertThrows(IllegalArgumentException.class, () -> {
            service.removeVertices(testModel, toRemove);
        });
    }

    @Test
    @DisplayName("Недопустимом индексе")
    public void testInvalidIndexThrowsException() {
        Set<Integer> toRemove = new HashSet<>(Arrays.asList(10));

        assertThrows(IllegalArgumentException.class, () -> {
            service.removeVertices(testModel, toRemove);
        });
    }

    @Test
    @DisplayName("Пустая модель при удалении всех ее вершин")
    public void testRemoveAllVertices() {
        Set<Integer> toRemove = new HashSet<>(Arrays.asList(0, 1, 2, 3));

        VertexRemovalService.RemovalResult result = service.removeVertices(testModel, toRemove);

        assertEquals(4, result.removedVertices);
        assertEquals(3, result.removedPolygons);
        assertEquals(0, result.remainingVertices);
        assertEquals(0, result.remainingPolygons);
    }
}