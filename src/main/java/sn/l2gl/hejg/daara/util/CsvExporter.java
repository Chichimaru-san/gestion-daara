package sn.l2gl.hejg.daara.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;


public class CsvExporter {

    private CsvExporter() { /* classe utilitaire, non instanciable */ }



    public static void exporter(File fichier,
                                String[] entetes,
                                List<String[]> lignes) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(
                fichier.toPath(), StandardCharsets.UTF_8)) {
            w.write(String.join(",", entetes));
            w.newLine();
            for (String[] ligne : lignes) {

                String[] echappees = new String[ligne.length];
                for (int i = 0; i < ligne.length; i++) {
                    String val = ligne[i] == null ? "" : ligne[i];
                    echappees[i] = val.contains(",") ? "\"" + val + "\"" : val; 
                }
                w.write(String.join(",", echappees));
                w.newLine();
            }
        }
    }
}
