package com.cgvsu;

import com.cgvsu.io.ModelReader;
import com.cgvsu.io.ModelWriter;
import com.cgvsu.model.Model;
import com.cgvsu.objreader.ObjReader;
import com.cgvsu.objwriter.ObjWriter;
import com.cgvsu.stlwriter.StlWriter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class Main {

    public static void main(String[] args) throws IOException {
        Path fileName = Path.of("OBG_format.obj");
        String fileContent = Files.readString(fileName);

        ModelReader reader = new ObjReader();
        Model model = reader.read(fileContent);

        System.out.println("Vertices: " + model.getVertices().size());
        System.out.println("Texture vertices: " + model.getTextureVertices().size());
        System.out.println("Normals: " + model.getNormals().size());
        System.out.println("Polygons: " + model.getPolygons().size());

        Map<String, ModelWriter> writers = new LinkedHashMap<>();
        writers.put("output.obj", new ObjWriter());
        writers.put("output.stl", new StlWriter());

        for (Map.Entry<String, ModelWriter> entry : writers.entrySet()) {
            Path outputPath = Path.of(entry.getKey());
            entry.getValue().write(model, outputPath);
            System.out.println("Saved: " + outputPath.toAbsolutePath());
        }
    }
}
