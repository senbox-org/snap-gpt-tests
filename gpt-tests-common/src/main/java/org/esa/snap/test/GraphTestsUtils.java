package org.esa.snap.test;

import com.bc.ceres.core.runtime.internal.IOHelper;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;

/**
 * Created by obarrile on 06/03/2019.
 */
public class GraphTestsUtils {

    public static GraphTest[] mapGraphTests (Path file) throws IOException {
        if(!file.toString().endsWith(".json")) {
            return null;
        }
        byte[] jsonData = Files.readAllBytes(file);
        //create ObjectMapper instance
        ObjectMapper objectMapper = new ObjectMapper();
        //convert json string to object
        return objectMapper.readValue(jsonData, GraphTest[].class);

    }

    public static boolean createTestJSONListFile (Path testFolderPath, String scope, Path outputPath) {

        boolean success = true;
        try (Writer writer = new BufferedWriter(Files.newBufferedWriter(outputPath))) {
            final Collection<Path> files = IOHelper.listFiles(testFolderPath, path -> path.endsWith(".json"));
            if (files == null || files.isEmpty()) {
                return false;
            }
            for (Path file : files) {
                GraphTest[] graphTests = null;
                try {
                    graphTests = GraphTestsUtils.mapGraphTests(file);
                } catch (IOException e) {
                    //ignore and continue with following files
                    continue;
                }

                if (graphTests == null || graphTests.length == 0) {
                    continue;
                }
                for (GraphTest graphTest : graphTests) {
                    if(scope.toLowerCase().equals("release")) {
                        if (graphTest.getFrequency().toLowerCase().contains("release") ||
                                graphTest.getFrequency().toLowerCase().contains("weekly") ||
                                graphTest.getFrequency().toLowerCase().contains("daily")) {
                            writer.write(file.toString());
                            writer.write("\n");
                            break; //Once the file is included in the list, it is not needed to continue
                        }
                    } else if (scope.toLowerCase().equals("weekly")) {
                        if (graphTest.getFrequency().toLowerCase().contains("weekly") ||
                                graphTest.getFrequency().toLowerCase().contains("daily")) {
                            writer.write(file.toString());
                            writer.write("\n");
                            break; //Once the file is included in the list, it is not needed to continue
                        }
                    } else {
                        if (graphTest.getFrequency().toLowerCase().contains(scope.toLowerCase())) {
                            writer.write(file.toString());
                            writer.write("\n");
                            break; //Once the file is included in the list, it is not needed to continue
                        }
                    }

                }
            }
        } catch (IOException e) {
            success = false;
        }
        return success;
    }

    public static boolean createTestJSONListFiles (Path testFolderPath, String scope, Path outputPathParallel, Path outputPathSeq) {
        boolean success = true;
        try (Writer writerPar = new BufferedWriter(Files.newBufferedWriter(outputPathParallel));
             final Writer writerSeq = new BufferedWriter(Files.newBufferedWriter(outputPathSeq))){
            final Collection<Path> files = IOHelper.listFiles(testFolderPath, path -> path.endsWith(".json"));
            if (files == null || files.isEmpty()) {
                return false;
            }
            for (Path file : files) {
                GraphTest[] graphTests = null;
                try {
                    graphTests = GraphTestsUtils.mapGraphTests(file);
                } catch (IOException e) {
                    //ignore and continue with following files
                    continue;
                }

                if (graphTests == null || graphTests.length == 0) {
                    continue;
                }
                for (GraphTest graphTest : graphTests) {
                    if(scope.toLowerCase().equals("release")) {
                        if (graphTest.getFrequency().toLowerCase().contains("release") ||
                                graphTest.getFrequency().toLowerCase().contains("weekly") ||
                                graphTest.getFrequency().toLowerCase().contains("daily")) {
                            if(graphTest.getConfigVM() == null) {
                                writerPar.write(file.toString());
                                writerPar.write("\n");
                            } else {
                                writerSeq.write(file.toString());
                                writerSeq.write("\n");
                            }
                            break; //Once the file is included in the list, it is not needed to continue
                        }
                    } else if (scope.toLowerCase().equals("weekly")) {
                        if (graphTest.getFrequency().toLowerCase().contains("weekly") ||
                                graphTest.getFrequency().toLowerCase().contains("daily")) {
                            if(graphTest.getConfigVM() == null) {
                                writerPar.write(file.toString());
                                writerPar.write("\n");
                            } else {
                                writerSeq.write(file.toString());
                                writerSeq.write("\n");
                            }
                            break; //Once the file is included in the list, it is not needed to continue
                        }
                    } else {
                        if (graphTest.getFrequency().toLowerCase().contains(scope.toLowerCase())) {
                            if(graphTest.getConfigVM() == null) {
                                writerPar.write(file.toString());
                                writerPar.write("\n");
                            } else {
                                writerSeq.write(file.toString());
                                writerSeq.write("\n");
                            }
                            break; //Once the file is included in the list, it is not needed to continue
                        }
                    }

                }
            }
        } catch (IOException e) {
            success = false;
        }
        return success;
    }

    public static void createTestSummary (Path testFolderPath, Path outputPath) {
        try (Writer writer = new BufferedWriter(Files.newBufferedWriter(outputPath))){
            final Collection<Path> files = IOHelper.listFiles(testFolderPath, path -> path.endsWith(".json"));
            if (files == null || files.isEmpty()) {
                return;
            }
            for (Path file : files) {
                GraphTest[] graphTests = null;
                try {
                    graphTests = GraphTestsUtils.mapGraphTests(file);
                } catch (IOException e) {
                    //ignore and continue with following files
                    continue;
                }

                if (graphTests == null || graphTests.length == 0) {
                    continue;
                }
                for (GraphTest graphTest : graphTests) {
                    writer.write(graphTest.getId());
                    writer.write(";");
                    writer.write(graphTest.getDescription());
                    writer.write(";");
                    writer.write(graphTest.getFrequency());
                    writer.write(";");
                    writer.write(graphTest.getGraphPath());
                    writer.write(";");
                    writer.write(graphTest.getInputs().values().iterator().next());
                    writer.write(";");
                    writer.write(graphTest.getAuthor());
                    writer.write(";");
                    writer.write(graphTest.getDate());
                    writer.write("\n");
                }
            }
        } catch (IOException ignored) {
        }
    }

}
