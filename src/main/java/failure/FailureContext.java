package failure;

import org.openqa.selenium.By;

public class FailureContext {

    private String testName;
    private String exception;
    private String stackTrace;
    private String pageSource;

    private String failedLocatorKey;
    private String failedLocatorValue;
    private By     failedBy;
    private String elementHint;
    private String locatorFile;

    public String getTestName()              { return testName; }
    public void   setTestName(String v)      { this.testName = v; }

    public String getException()             { return exception; }
    public void   setException(String v)     { this.exception = v; }

    public String getStackTrace()            { return stackTrace; }
    public void   setStackTrace(String v)    { this.stackTrace = v; }

    public String getPageSource()            { return pageSource; }
    public void   setPageSource(String v)    { this.pageSource = v; }

    public String getFailedLocatorKey()           { return failedLocatorKey; }
    public void   setFailedLocatorKey(String v)   { this.failedLocatorKey = v; }

    public String getFailedLocatorValue()         { return failedLocatorValue; }
    public void   setFailedLocatorValue(String v) { this.failedLocatorValue = v; }

    public By  getFailedBy()               { return failedBy; }
    public void   setFailedBy(By v)           { this.failedBy = v; }

    public String getElementHint()            { return elementHint; }
    public void   setElementHint(String v)    { this.elementHint = v; }

    public String getLocatorFile()            { return locatorFile; }
    public void   setLocatorFile(String v)    { this.locatorFile = v; }

}
