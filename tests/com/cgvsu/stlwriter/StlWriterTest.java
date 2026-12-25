package com.cgvsu.stlwriter;

import com.cgvsu.io.ModelWriter;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

class StlWriterTest {

    private final ModelWriter writer = new StlWriter();

    @Test
    void testWriteTriangleToStl() {
        Model model = new Model();
        model.addVertex(new Vector3f(0.0f, 0.0f, 0.0f));
        model.addVertex(new Vector3f(1.0f, 0.0f, 0.0f));
        model.addVertex(new Vector3f(0.0f, 1.0f, 0.0f));

        Polygon polygon = new Polygon();
        polygon.setVertexIndices(Arrays.asList(0, 1, 2));
        model.addPolygon(polygon);

        String result = writer.writeToString(model);

        Assertions.assertTrue(result.startsWith("solid model\n"));
        Assertions.assertTrue(result.contains("vertex 0.0 0.0 0.0"));
        Assertions.assertTrue(result.contains("vertex 1.0 0.0 0.0"));
        Assertions.assertTrue(result.contains("vertex 0.0 1.0 0.0"));
        Assertions.assertTrue(result.endsWith("endsolid model\n"));
    }

    @Test
    void testNullModelThrowsException() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> writer.writeToString(null));
    }
}
