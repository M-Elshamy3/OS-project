import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

public class SubmissionManager {

    public List<Submission> loadSubmissions(String directoryPath) throws IOException {
        File rootDir = new File(directoryPath);
        if (!rootDir.exists() || !rootDir.isDirectory())
            throw new IOException("Invalid directory: " + directoryPath);

        File[] subDirs = rootDir.listFiles(File::isDirectory);
        if (subDirs == null || subDirs.length == 0)
            throw new IOException("No team subdirectories found in: " + directoryPath);

        Arrays.sort(subDirs, Comparator.comparing(File::getName));

        List<Submission> submissions = new ArrayList<>();
        for (File teamDir : subDirs) {
            String combinedCode = readAllJavaFiles(teamDir);
            if (!combinedCode.isEmpty())
                submissions.add(new Submission(teamDir.getName(), combinedCode));
        }

        if (submissions.isEmpty())
            throw new IOException("No .java files found in any subdirectory of: " + directoryPath);

        return submissions;
    }

    private String readAllJavaFiles(File directory) throws IOException {
        List<Path> javaFiles;
        try (Stream<Path> stream = Files.walk(directory.toPath())) {
            javaFiles = stream
                .filter(p -> Files.isRegularFile(p) && p.toString().toLowerCase().endsWith(".java"))
                .sorted()
                .collect(Collectors.toList());
        }
        StringBuilder combined = new StringBuilder();
        for (Path javaFile : javaFiles)
            combined.append(new String(Files.readAllBytes(javaFile))).append("\n");
        return combined.toString();
    }

    public List<int[]> generateAllPairs(int submissionCount) {
        List<int[]> pairs = new ArrayList<>();
        for (int i = 0; i < submissionCount; i++)
            for (int j = i + 1; j < submissionCount; j++)
                pairs.add(new int[]{i, j});
        return pairs;
    }
}
