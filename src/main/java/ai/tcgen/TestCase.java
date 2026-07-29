package ai.tcgen;

import java.util.List;

public class TestCase {

        private String id;           // TC_001, TC_002 ...
        private String title;        // "Verify ADD TO CART button adds item to cart"
        private String category;     // POSITIVE, NEGATIVE, EDGE_CASE, ACCESSIBILITY
        private String priority;     // HIGH, MEDIUM, LOW
        private String precondition; // "User is logged in and on Products screen"
        private List<String> steps;  // ordered list of action steps
        private String expected;     // expected result
        private String element;      // which element this TC targets (from page source)
        private String screenName;   // which screen this was generated for

        //getters
        public String getId()           { return id; }
        public String getTitle()        { return title; }
        public String getCategory()     { return category; }
        public String getPriority()     { return priority; }
        public String getPrecondition() { return precondition; }
        public List<String> getSteps()  { return steps; }
        public String getExpected()     { return expected; }
        public String getElement()      { return element; }
        public String getScreenName()   { return screenName; }

        // Setters
        public void setId(String id)                   { this.id = id; }
        public void setTitle(String title)             { this.title = title; }
        public void setCategory(String category)       { this.category = category; }
        public void setPriority(String priority)       { this.priority = priority; }
        public void setPrecondition(String pre)        { this.precondition = pre; }
        public void setSteps(List<String> steps)       { this.steps = steps; }
        public void setExpected(String expected)       { this.expected = expected; }
        public void setElement(String element)         { this.element = element; }
        public void setScreenName(String screenName)   { this.screenName = screenName; }

        @Override
        public String toString() {
            return "[" + id + "] " + title + " (" + category + " | " + priority + ")";
        }
    }