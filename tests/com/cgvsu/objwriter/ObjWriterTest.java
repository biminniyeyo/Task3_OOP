package com.cgvsu.objwriter;

import com.cgvsu.io.ModelReader;
import com.cgvsu.io.ModelWriter;
import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;
import com.cgvsu.objreader.ObjReader;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

class ObjWriterTest {

    private final ModelWriter writer = new ObjWriter();
    private final ModelReader reader = new ObjReader();

    private Polygon createPolygon(Integer... vertexIndices) {
        Polygon polygon = new Polygon();
        polygon.setVertexIndices(Arrays.asList(vertexIndices));
        return polygon;
    }

    private Model createTriangleModel() {
        Model model = new Model();
        model.addVertex(new Vector3f(0.0f, 0.0f, 0.0f));
        model.addVertex(new Vector3f(1.0f, 0.0f, 0.0f));
        model.addVertex(new Vector3f(0.0f, 1.0f, 0.0f));
        return model;
    }

    private Model createFullModel() {
        Model model = new Model();
        model.addVertex(new Vector3f(0.0f, 0.0f, 0.0f));
        model.addVertex(new Vector3f(1.0f, 0.0f, 0.0f));
        model.addVertex(new Vector3f(0.0f, 1.0f, 0.0f));
        model.addVertex(new Vector3f(1.0f, 1.0f, 0.0f));

        model.addTextureVertex(new Vector2f(0.0f, 0.0f));
        model.addTextureVertex(new Vector2f(1.0f, 0.0f));
        model.addTextureVertex(new Vector2f(1.0f, 1.0f));
        model.addTextureVertex(new Vector2f(0.0f, 1.0f));

        model.addNormal(new Vector3f(0.0f, 0.0f, 1.0f));

        Polygon polygon = createPolygon(0, 1, 2, 3);
        polygon.setTextureVertexIndices(Arrays.asList(0, 1, 2, 3));
        polygon.setNormalIndices(Arrays.asList(0, 0, 0, 0));
        model.addPolygon(polygon);

        return model;
    }

    private String getLastLine(String text) {
        String[] lines = text.split("\n");
        return lines[lines.length - 1];
    }

    @Test
    void testWriteVertices() {
        Model model = new Model();
        model.addVertex(new Vector3f(1.0f, 2.0f, 3.0f));
        model.addVertex(new Vector3f(-4.5f, 0.0f, 6.25f));

        String expected = "v 1.0 2.0 3.0\nv -4.5 0.0 6.25\n";
        Assertions.assertEquals(expected, writer.writeToString(model));
    }

    @Test
    void testWriteTextureVertices() {
        Model model = new Model();
        model.addTextureVertex(new Vector2f(0.5f, 0.25f));
        model.addTextureVertex(new Vector2f(1.0f, 0.0f));

        String expected = "vt 0.5 0.25\nvt 1.0 0.0\n";
        Assertions.assertEquals(expected, writer.writeToString(model));
    }

    @Test
    void testWriteNormals() {
        Model model = new Model();
        model.addNormal(new Vector3f(0.0f, 0.0f, 1.0f));
        model.addNormal(new Vector3f(0.0f, -1.0f, 0.0f));

        String expected = "vn 0.0 0.0 1.0\nvn 0.0 -1.0 0.0\n";
        Assertions.assertEquals(expected, writer.writeToString(model));
    }

    @Test
    void testWriteEmptyModel() {
        Assertions.assertEquals("", writer.writeToString(new Model()));
    }

    @Test
    void testWriteFaceWithoutTextureAndNormal() {
        Model model = createTriangleModel();
        model.addPolygon(createPolygon(0, 1, 2));

        Assertions.assertEquals("f 1 2 3", getLastLine(writer.writeToString(model)));
    }

    @Test
    void testWriteFaceWithTexture() {
        Model model = createTriangleModel();
        model.addTextureVertex(new Vector2f(0.0f, 0.0f));
        model.addTextureVertex(new Vector2f(1.0f, 0.0f));
        model.addTextureVertex(new Vector2f(0.0f, 1.0f));

        Polygon polygon = createPolygon(0, 1, 2);
        polygon.setTextureVertexIndices(Arrays.asList(0, 1, 2));
        model.addPolygon(polygon);

        Assertions.assertEquals("f 1/1 2/2 3/3", getLastLine(writer.writeToString(model)));
    }

    @Test
    void testWriteFaceWithNormalOnly() {
        Model model = createTriangleModel();
        model.addNormal(new Vector3f(0.0f, 0.0f, 1.0f));
        model.addNormal(new Vector3f(0.0f, 1.0f, 0.0f));
        model.addNormal(new Vector3f(1.0f, 0.0f, 0.0f));

        Polygon polygon = createPolygon(0, 1, 2);
        polygon.setNormalIndices(Arrays.asList(0, 1, 2));
        model.addPolygon(polygon);

        Assertions.assertEquals("f 1//1 2//2 3//3", getLastLine(writer.writeToString(model)));
    }

    @Test
    void testWriteFullModel() {
        String expected = """
                v 0.0 0.0 0.0
                v 1.0 0.0 0.0
                v 0.0 1.0 0.0
                v 1.0 1.0 0.0
                vt 0.0 0.0
                vt 1.0 0.0
                vt 1.0 1.0
                vt 0.0 1.0
                vn 0.0 0.0 1.0
                f 1/1/1 2/2/1 3/3/1 4/4/1
                """;

        Assertions.assertEquals(expected, writer.writeToString(createFullModel()));
    }

    @Test
    void testReadWriteRoundTrip() {
        String source = """
                v 1.0 2.0 3.0
                v -1.0 0.0 4.5
                v 0.0 1.0 -2.0
                vt 0.0 0.0
                vt 1.0 0.0
                vt 0.5 1.0
                vn 0.0 0.0 1.0
                f 1/1/1 2/2/1 3/3/1
                """;

        Model model = reader.read(source);
        Assertions.assertEquals(source, writer.writeToString(model));
    }

    @Test
    void testWriteToFileAndReadBack(@TempDir Path tempDir) throws IOException {
        Model model = createFullModel();
        Path file = tempDir.resolve("model.obj");

        writer.write(model, file);

        String fileContent = Files.readString(file, StandardCharsets.UTF_8);
        Assertions.assertEquals(writer.writeToString(model), fileContent);

        Model loadedModel = reader.read(fileContent);
        Assertions.assertEquals(model.getVertices().size(), loadedModel.getVertices().size());
        Assertions.assertEquals(model.getPolygons().size(), loadedModel.getPolygons().size());
    }

    @Test
    void testNullModelThrowsException() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> writer.writeToString(null));
    }

    @Test
    void testEmptyPolygonThrowsException() {
        Model model = new Model();
        model.addPolygon(new Polygon());

        Assertions.assertThrows(IllegalArgumentException.class, () -> writer.writeToString(model));
    }

    @Test
    void testVertexIndexOutOfBoundsThrowsException() {
        Model model = createTriangleModel();
        model.addPolygon(createPolygon(0, 1, 5));

        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> writer.writeToString(model));
    }

    @Test
    void testNegativeVertexIndexThrowsException() {
        Model model = createTriangleModel();
        model.addPolygon(createPolygon(0, 1, -1));

        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> writer.writeToString(model));
    }

    @Test
    void testTextureIndexCountMismatchThrowsException() {
        Model model = createTriangleModel();
        model.addTextureVertex(new Vector2f(0.0f, 0.0f));
        model.addTextureVertex(new Vector2f(1.0f, 0.0f));
        model.addTextureVertex(new Vector2f(0.0f, 1.0f));

        Polygon polygon = createPolygon(0, 1, 2);
        polygon.setTextureVertexIndices(Arrays.asList(0, 1, 2, 0));
        model.addPolygon(polygon);

        Assertions.assertThrows(IllegalArgumentException.class, () -> writer.writeToString(model));
    }
}
