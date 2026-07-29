package failure;

/**
 * Result of an AI-powered failure analysis.
 *
 * Changes vs. original:
 *   Added healingAttempted / healingSucceeded fields so ExtentListener
 *   can report the self-healing outcome alongside the analysis.
 */
public class FailureAnalysis {

    private String  category;
    private String  rootCause;
    private String  confidence;
    private String  recommendation;

    private boolean healingAttempted;
    private boolean healingSucceeded;

    public String  getCategory()              { return category; }
    public void    setCategory(String v)      { this.category = v; }

    public String  getRootCause()             { return rootCause; }
    public void    setRootCause(String v)     { this.rootCause = v; }

    public String  getConfidence()            { return confidence; }
    public void    setConfidence(String v)    { this.confidence = v; }

    public String  getRecommendation()        { return recommendation; }
    public void    setRecommendation(String v){ this.recommendation = v; }

    public boolean isHealingAttempted()           { return healingAttempted; }
    public void    setHealingAttempted(boolean v) { this.healingAttempted = v; }

    public boolean isHealingSucceeded()           { return healingSucceeded; }
    public void    setHealingSucceeded(boolean v) { this.healingSucceeded = v; }

    @Override
    public String toString() {
        return "FailureAnalysis{" +
                "category='" + category + '\'' +
                ", confidence='" + confidence + '\'' +
                ", healingAttempted=" + healingAttempted +
                ", healingSucceeded=" + healingSucceeded + '}';
    }
}
