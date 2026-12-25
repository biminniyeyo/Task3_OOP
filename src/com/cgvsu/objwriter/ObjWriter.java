package com.cgvsu.objwriter;

import com.cgvsu.io.ModelWriter;
import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ObjWriter implements ModelWriter {

    @Override
    public String writeToString(Model model) {
        if (model == null) {
            throw new IllegalArgumentException("Модель не может быть null");
        }

        StringBuilder sb = new StringBuilder();

        for (Vector3f v : model.getVertices()) {
            appendVector3(sb, "v", v);
        }
        for (Vector2f vt : model.getTextureVertices()) {
            sb.append("vt ").append(vt.getX()).append(' ').append(vt.getY()).append('\n');
        }
        for (Vector3f vn : model.getNormals()) {
            appendVector3(sb, "vn", vn);
        }
        for (int i = 0; i < model.getPolygons().size(); i++) {
            sb.append(formatFace(model.getPolygons().get(i), i, model)).append('\n');
        }

        return sb.toString();
    }

    @Override
    public void write(Model model, Path path) throws IOException {
        if (path == null) {
            throw new IllegalArgumentException("Путь к файлу не может быть null");
        }
        Files.writeString(path, writeToString(model), StandardCharsets.UTF_8);
    }

    private void appendVector3(StringBuilder sb, String prefix, Vector3f v) {
        sb.append(prefix)
                .append(' ').append(v.getX())
                .append(' ').append(v.getY())
                .append(' ').append(v.getZ())
                .append('\n');
    }

    private String formatFace(Polygon polygon, int polygonIndex, Model model) {
        if (polygon == null) {
            throw new IllegalArgumentException("Полигон под индексом " + polygonIndex + " равен null");
        }

        List<Integer> vIndices = polygon.getVertexIndices();
        List<Integer> vtIndices = polygon.getTextureVertexIndices();
        List<Integer> vnIndices = polygon.getNormalIndices();

        if (vIndices == null || vIndices.size() < 3) {
            throw new IllegalArgumentException("Полигон должен содержать минимум 3 вершины");
        }

        boolean hasTextures = vtIndices != null && !vtIndices.isEmpty();
        boolean hasNormals = vnIndices != null && !vnIndices.isEmpty();

        if (hasTextures && vtIndices.size() != vIndices.size()) {
            throw new IllegalArgumentException("Количество текстурных индексов не совпадает с количеством вершин");
        }
        if (hasNormals && vnIndices.size() != vIndices.size()) {
            throw new IllegalArgumentException("Количество индексов нормалей не совпадает с количеством вершин");
        }

        StringBuilder sb = new StringBuilder("f");
        for (int i = 0; i < vIndices.size(); i++) {
            sb.append(' ').append(checkAndConvertIndex(vIndices.get(i), model.getVertices().size()));

            if (hasTextures) {
                sb.append('/').append(checkAndConvertIndex(vtIndices.get(i), model.getTextureVertices().size()));
            } else if (hasNormals) {
                sb.append('/');
            }

            if (hasNormals) {
                sb.append('/').append(checkAndConvertIndex(vnIndices.get(i), model.getNormals().size()));
            }
        }
        return sb.toString();
    }

    private int checkAndConvertIndex(int index, int maxSize) {
        if (index < 0 || index >= maxSize) {
            throw new IndexOutOfBoundsException("Индекс " + index + " выходит за границы массива размером " + maxSize);
        }
        return index + 1;
    }
}
