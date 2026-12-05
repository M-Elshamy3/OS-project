import java.util.*;

public class Submission {

    private final String teamName;
    private String rawCode;
    private List<String> tokens = new ArrayList<>();
    private Set<String> ngrams = new HashSet<>();
    private boolean prepared = false;

    public Submission(String teamName, String rawCode) {
        this.teamName = teamName;
        this.rawCode = rawCode;
    }

    public String getTeamName() { return teamName; }
    public String getRawCode() { return rawCode; }
    public List<String> getTokens() { return tokens; }
    public Set<String> getNgrams() { return ngrams; }
    public boolean isPrepared() { return prepared; }

    public void setTokens(List<String> tokens) { this.tokens = tokens; }
    public void setNgrams(Set<String> ngrams) { this.ngrams = ngrams; }
    public void setPrepared(boolean prepared) { this.prepared = prepared; }

    @Override
    public String toString() { return teamName; }
}
