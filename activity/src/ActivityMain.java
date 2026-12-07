import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.StringTokenizer;

public class ActivityMain {

    public static void main(String[] args) throws IOException {
        if (args.length < 1) {
            System.err.println("Usage: java -jar activity_23010276.jar absolute_path_to_input_file");
            System.exit(1);
        }

        Path in = Paths.get(args[0]);
        String text = Files.readString(in);
        StringTokenizer st = new StringTokenizer(text);

        int n = Integer.parseInt(st.nextToken());
        long[][] rows = new long[n][3];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < 3; j++) {
                rows[i][j] = Long.parseLong(st.nextToken());
            }
        }

        long result = WeightedActivitySelection.maxWeight(rows);

        String name = in.getFileName().toString();
        int dot = name.lastIndexOf('.');
        String base = dot > 0 ? name.substring(0, dot) : name;
        Path out = in.toAbsolutePath().getParent().resolve(base + "_23010276.out");

        Files.writeString(out, result + System.lineSeparator());
    }
}