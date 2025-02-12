package ca.dal.csci3130.g21.data;

public interface IJobPostingModel {

    /**
     * Gets name of job posting.
     * @return Returns job name.
     */
    String getJobName();

    /**
     * Gets name of employer.
     * @return Returns employer name.
     */
    String getNameOfEmployer();

    /**
     * Gets job description
     * @return Returns job description
     */
    String getJobDescription();

    /**
     * Gets job location.
     * @return Returns location of job.
     */
    String getLocationOfJob();

    /**
     * Gets job type.
     * @return Returns type of job.
     */
    String getTypeOfJob();

    /**
     * Gets job requirements.
     * @return Returns job requirements.
     */
    String getJobRequirements();

    /**
     * Gets job pay.
     * @return Returns job pay.
     */
    double getPay();

    /**
     * Gets date the job was posted.
     * @return Returns date of posting.
     */
    String getDateOfPosting();

    /**
     * Gets date of deadline.
     * @return Returns date of deadline.
     */
    String getDeadline();
}
