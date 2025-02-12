package ca.dal.csci3130.g21.data;

public interface IJobPostingModel {
    void setJobName(String jobName);

    void setNameOfEmployer(String nameOfEmployer);

    void setJobDescription(String jobDescription);

    void setLocationOfJob(String locationOfJob);

    void setTypeOfJob(String typeOfJob);

    void setJobRequirements(String jobRequirements);

    void setPay(double pay);

    void setDateOfPosting(String dateOfPosting);

    void setDeadline(String deadline);

    void setPostId(String postId);

    String getJobName();

    String getNameOfEmployer();

    String getJobDescription();

    String getLocationOfJob();

    String getTypeOfJob();

    String getJobRequirements();

    double getPay();

    String getDateOfPosting();

    String getDeadline();

    String getPostId();
}
