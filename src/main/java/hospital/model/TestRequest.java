package hospital.model;

import hospital.enums.TestRequestStatus;
public class TestRequest 
{
    private final String testRequestID;
    private final String testName;
    private TestRequestStatus status;
    
    public TestRequest(String testRequestID,String testName)
    {
        if(testRequestID==null || testRequestID.isBlank())
            throw new IllegalArgumentException("Test Request ID Cannot Be Null");
        if(testName==null || testName.isBlank())
            throw new IllegalArgumentException("Test Name Cannot Be Null");
        this.testRequestID = testRequestID;
        this.testName = testName;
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
