package ca.dal.csci3130.g21.data;

public interface IJobPostingModel {

    String getJobName();

    String getNameOfEmployer();

    String getJobDescription();

    String getLocationOfJob();

    String getTypeOfJob();

    String getJobRequirements();

    double getPay();

    String getDateOfPosting();

    String getDeadline();
}
