package ca.dal.csci3130.g21.data;

public class JobPostingModel {

    private String jobName;

    private String nameOfEmployer;
    private String jobDescription;
    private String locationOfJob;
    private String typeOfJob;
    private String jobRequirements;
    private double pay;
    private String dateOfPosting;
    private String deadline;

    public JobPostingModel(){

    }

    public void setAll(String jobName, String nameOfEmployer, String jobDescription,
                        String locationOfJob, String typeOfJob, String jobRequirements,
                        double pay, String dateOfPosting, String deadline){
        setJobName(jobName);
        setNameOfEmployer(nameOfEmployer);
        setJobDescription(jobDescription);
        setLocationOfJob(locationOfJob);
        setTypeOfJob(typeOfJob);
        setJobRequirements(jobRequirements);
        setPay(pay);
        setDateOfPosting(dateOfPosting);
        setDeadline(deadline);
    }

    public void setJobName(String jobName){
        this.jobName = jobName;
    }

    public void setNameOfEmployer(String nameOfEmployer){
        this.nameOfEmployer = nameOfEmployer;
    }

    public void setJobDescription(String jobDescription){
        this.jobDescription = jobDescription;
    }

    public void setLocationOfJob(String locationOfJob){
        this.locationOfJob = locationOfJob;
    }

    public void setTypeOfJob(String typeOfJob){
        this.typeOfJob = typeOfJob;
    }

    public void setJobRequirements(String jobRequirements){
        this.jobRequirements = jobRequirements;
    }

    public void setPay(double pay){
        this.pay = pay;
    }

    public void setDateOfPosting(String dateOfPosting){
        this.dateOfPosting = dateOfPosting;
    }

    public void setDeadline(String deadline){
        this.deadline = deadline;
    }

    public String getJobName(){
        return jobName;
    }

    public String getNameOfEmployer(){
        return nameOfEmployer;
    }

    public String getJobDescription(){
        return jobDescription;
    }

    public String getLocationOfJob(){
        return locationOfJob;
    }

    public String getTypeOfJob(){
        return typeOfJob;
    }

    public String getJobRequirements(){
        return jobRequirements;
    }

    public double getPay(){
        return pay;
    }

    public String getDateOfPosting(){
        return dateOfPosting;
    }

    public String getDeadline(){
        return deadline;
    }
}
