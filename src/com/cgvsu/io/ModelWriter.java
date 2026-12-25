package com.cgvsu.io;

import com.cgvsu.model.Model;
import java.io.IOException;
import java.nio.file.Path;

public interface ModelWriter {
    String writeToString(Model model);
    void write(Model model, Path path) throws IOException;
}
