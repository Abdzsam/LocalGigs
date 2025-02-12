package ca.dal.csci3130.g21.data;

import java.util.HashMap;

public record JobPostingModel(String jobName,
                             String nameOfEmployer,
                             String jobDescription,
                             String locationOfJob,
                             String typeOfJob,
                             String jobRequirements,
                             double pay,
                             String dateOfPosting,
                             String deadline)
        implements IJobPostingModel {


    public static JobPostingModel createJobPostingModelFromHash(HashMap<String, Object> post){
        return new JobPostingModel((String) post.get("jobName"),
                (String) post.get("nameOfEmployer"),
                (String) post.get("jobDescription"),
                (String)  post.get("locationOfJob"),
                (String) post.get("typeOfJob"),
                (String) post.get("jobRequirements"),
                (double) post.get("pay"),
                (String) post.get("dateOfPosting"),
                (String) post.get("deadline"));
    }
     @Override
     public String getJobName() {
        return jobName;
    }

     @Override
     public String getNameOfEmployer() {
        return nameOfEmployer;
    }

     @Override
     public String getJobDescription() {
        return jobDescription;
    }

     @Override
     public String getLocationOfJob() {
        return locationOfJob;
    }

     @Override
     public String getTypeOfJob() {
        return typeOfJob;
    }

     @Override
     public String getJobRequirements() {
        return jobRequirements;
    }

     @Override
     public double getPay() {
        return pay;
    }

     @Override
     public String getDateOfPosting() {
        return dateOfPosting;
    }

     @Override
     public String getDeadline() {
        return deadline;
    }
}
