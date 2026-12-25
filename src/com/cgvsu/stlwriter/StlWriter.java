package com.cgvsu.stlwriter;

import com.cgvsu.io.ModelWriter;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class StlWriter implements ModelWriter {

    @Override
    public String writeToString(Model model) {
        if (model == null) {
            throw new IllegalArgumentException("Модель не может быть null");
        }

        StringBuilder sb = new StringBuilder("solid model\n");
        List<Vector3f> vertices = model.getVertices();

        for (Polygon polygon : model.getPolygons()) {
            List<Integer> indices = polygon.getVertexIndices();
            if (indices.size() < 3) {
                throw new IllegalArgumentException("Полигон должен содержать минимум 3 вершины");
            }

            // Разбиваем полигон на треугольники (веерная триангуляция)
            for (int i = 1; i < indices.size() - 1; i++) {
                Vector3f v1 = vertices.get(indices.get(0));
                Vector3f v2 = vertices.get(indices.get(i));
                Vector3f v3 = vertices.get(indices.get(i + 1));

                sb.append("  facet normal 0.0 0.0 0.0\n");
                sb.append("    outer loop\n");
                appendVertex(sb, v1);
                appendVertex(sb, v2);
                appendVertex(sb, v3);
                sb.append("    endloop\n");
                sb.append("  endfacet\n");
            }
        }

        sb.append("endsolid model\n");
        return sb.toString();
    }

    @Override
    public void write(Model model, Path path) throws IOException {
        if (path == null) {
            throw new IllegalArgumentException("Путь к файлу не может быть null");
        }
        Files.writeString(path, writeToString(model), StandardCharsets.UTF_8);
    }

    private void appendVertex(StringBuilder sb, Vector3f v) {
        sb.append("      vertex ")
                .append(v.getX()).append(' ')
                .append(v.getY()).append(' ')
                .append(v.getZ()).append('\n');
    }
}
