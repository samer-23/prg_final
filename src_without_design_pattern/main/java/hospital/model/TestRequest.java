package hospital.model;

import hospital.enums.TestRequestStatus;
import hospital.validation.ValidationRules;
public class TestRequest 
{
    private final String testRequestID;
    private final String testName;
    private TestRequestStatus status;
    
    public TestRequest(String testRequestID,String testName)
    {
        this.testRequestID = ValidationRules.identifier(testRequestID, "Test request ID");
        this.testName = ValidationRules.requiredText(testName, "Test name", 120);
        this.status = TestRequestStatus.REQUESTED;
    }

    public String getTestRequestID(){
        return this.testRequestID;
    }
    public String getTestName(){
        return this.testName;
    }
    public TestRequestStatus getStatus(){
        return this.status;
    }

    public void setStatus(TestRequestStatus newStatus)
    {
        if(newStatus==null)
            throw new IllegalArgumentException("Status Cannot Be Null");
        if(this.status==TestRequestStatus.COMPLETED && newStatus==TestRequestStatus.REQUESTED)
            throw new IllegalStateException("Completed Test Request Cannot Be Reopened");
        this.status = newStatus;
    }
}
