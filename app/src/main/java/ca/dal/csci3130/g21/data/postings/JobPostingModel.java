package ca.dal.csci3130.g21.data.postings;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import java.util.Map;

public record JobPostingModel(String jobName,
                             String nameOfEmployer,
                             String jobDescription,
                             String locationOfJob,
                             String typeOfJob,
                             String jobRequirements,
                             double pay,
                             String dateOfPosting,
                             String deadline,
                             String id)
        implements Parcelable {

    public static final Creator<JobPostingModel> CREATOR = new Creator<JobPostingModel>() {
        @Override
        public JobPostingModel createFromParcel(Parcel in) {
            var name = in.readString();
            var employerName = in.readString();
            var jobDescription = in.readString();
            var jobLocation = in.readString();
            var jobType = in.readString();
            var jobRequirements = in.readString();
            var pay = in.readDouble();
            var dateOfPosting = in.readString();
            var deadline = in.readString();
            var id = in.readString();
            return new JobPostingModel(name, employerName, jobDescription, jobLocation, jobType,
                    jobRequirements, pay, dateOfPosting, deadline, id);
        }

        @Override
        public JobPostingModel[] newArray(int size) {
            return new JobPostingModel[size];
        }
    };

    public static JobPostingModel createJobPostingModelFromHash(Map<String, Object> post){
        return new JobPostingModel((String) post.get("jobName"),
                (String) post.get("nameOfEmployer"),
                (String) post.get("jobDescription"),
                (String)  post.get("locationOfJob"),
                (String) post.get("typeOfJob"),
                (String) post.get("jobRequirements"),
                new Double(post.get("pay").toString()),
                (String) post.get("dateOfPosting"),
                (String) post.get("deadline"),
                (String) post.get("id"));
    }
     public String getJobName() {
        return jobName;
    }

     public String getNameOfEmployer() {
        return nameOfEmployer;
    }

     public String getJobDescription() {
        return jobDescription;
    }

     public String getLocationOfJob() {
        return locationOfJob;
    }

     public String getTypeOfJob() {
        return typeOfJob;
    }

     public String getJobRequirements() {
        return jobRequirements;
    }

     public double getPay() {
        return pay;
    }

     public String getDateOfPosting() {
        return dateOfPosting;
    }

     public String getDeadline() {
        return deadline;
    }

     public String getId() { return id; }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(jobName);
        dest.writeString(nameOfEmployer);
        dest.writeString(jobDescription);
        dest.writeString(locationOfJob);
        dest.writeString(typeOfJob);
        dest.writeString(jobRequirements);
        dest.writeDouble(pay);
        dest.writeString(dateOfPosting);
        dest.writeString(deadline);
    }
}
