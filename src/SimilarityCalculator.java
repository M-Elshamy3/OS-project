import java.util.*;

public class SimilarityCalculator {

    private static final int N = 3;

    public Set<String> generateNGrams(List<String> tokens) {
        Set<String> ngrams = new HashSet<>();
        if (tokens.size() < N) {
            if (!tokens.isEmpty()) ngrams.add(String.join(" ", tokens));
            return ngrams;
        }
        for (int i = 0; i <= tokens.size() - N; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < N; j++) {
                if (j > 0) sb.append(' ');
                sb.append(tokens.get(i + j));
            }
            ngrams.add(sb.toString());
        }
        return ngrams;
    }

    public double calculateSimilarity(Set<String> ngramsA, Set<String> ngramsB) {
        if (ngramsA.isEmpty() && ngramsB.isEmpty()) return 100.0;
        if (ngramsA.isEmpty() || ngramsB.isEmpty()) return 0.0;

        Set<String> smaller = ngramsA.size() <= ngramsB.size() ? ngramsA : ngramsB;
        Set<String> larger = ngramsA.size() <= ngramsB.size() ? ngramsB : ngramsA;

        int intersection = 0;
        for (String gram : smaller) {
            if (larger.contains(gram)) intersection++;
        }

        int union = ngramsA.size() + ngramsB.size() - intersection;
        return (intersection * 100.0) / union;
    }
}
