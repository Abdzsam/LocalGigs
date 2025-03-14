package ca.dal.csci3130.g21.data.postings;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import java.util.Date;
import java.util.List;
import java.util.Map;

public record JobPostingModel(String jobName,
                             String employerId,
                             String jobDescription,
                             double longitude,
                             double latitude,
                             String[] tags,
                             double pay,
                             long dateOfPosting,
                             long deadline)
        implements Parcelable {

    public static final Creator<JobPostingModel> CREATOR = new Creator<JobPostingModel>() {
        @Override
        public JobPostingModel createFromParcel(Parcel in) {
            var name = in.readString();
            var employerId = in.readString();
            var jobDescription = in.readString();
            var longitude = in.readDouble();
            var latitude = in.readDouble();
            var tagsLen = in.readInt();
            String[] tags = new String[tagsLen];
            in.readStringArray(tags);

            var pay = in.readDouble();
            var dateOfPosting = (in.readLong());
            var deadline = in.readLong();
            return new JobPostingModel(name, employerId, jobDescription, latitude, longitude,
                    tags, pay, dateOfPosting, deadline);
        }

        @Override
        public JobPostingModel[] newArray(int size) {
            return new JobPostingModel[size];
        }
    };

    /**
     * Shim to support outdated code
     * This was added to prevent merge conflicts while people are updating various parts of the codebase during the refactor
     * @deprecated Use actual constructor!
     */
    @Deprecated
    public JobPostingModel(String jobName, String employerName, String jobDescription, String jobLocation, String typeOfJob, String jobRequirements, double pay, long dateOfPosting, String deadline) {
        this(jobName, employerName, jobDescription, 0, 0, new String[]{}, pay, System.currentTimeMillis(), System.currentTimeMillis());
    }

    public static JobPostingModel createJobPostingModelFromHash(Map<String, Object> post) {
        var tags = ((List<String>) post.get("tags")).toArray(String[]::new);
        return new JobPostingModel((String) post.get("jobName"),
                (String) post.get("employerId"),
                (String) post.get("jobDescription"),
                (double) post.get("latitude"),
                (double) post.get("longitude"),
                tags,
                Double.valueOf(post.get("pay").toString()),
                Long.valueOf(post.get("dateOfPosting").toString()),
                Long.valueOf(post.get("deadline").toString()));
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(jobName);
        dest.writeString(employerId);
        dest.writeString(jobDescription);
        dest.writeDouble(latitude);
        dest.writeDouble(longitude);
        dest.writeInt(tags.length);
        dest.writeStringArray(tags);
        dest.writeDouble(pay);
        dest.writeLong(dateOfPosting);
        dest.writeLong(deadline);
    }
}
