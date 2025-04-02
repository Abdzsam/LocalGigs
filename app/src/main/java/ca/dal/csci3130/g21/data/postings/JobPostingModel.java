package ca.dal.csci3130.g21.data.postings;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public record JobPostingModel(String jobName,
                             String employerId,
                             String jobDescription,
                             double longitude,
                             double latitude,
                             String[] tags,
                             double pay,
                             long dateOfPosting,
                             long deadline,
                             boolean complete,
                             @Nullable String assigneeId
                              )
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
            var complete = in.readBoolean();
            var assignee = in.readString();
            return new JobPostingModel(name, employerId, jobDescription, latitude, longitude,
                    tags, pay, dateOfPosting, deadline, complete, assignee);
        }

        @Override
        public JobPostingModel[] newArray(int size) {
            return new JobPostingModel[size];
        }
    };


    public static JobPostingModel createJobPostingModelFromHash(Map<String, Object> post) {
        var tags = ((List<String>) post.get("tags")).toArray(String[]::new);
        return new JobPostingModel((String) post.get("jobName"),
                (String) post.get("employerID"),
                (String) post.get("jobDescription"),
                Double.valueOf(post.get("latitude").toString()),
                Double.valueOf(post.get("longitude").toString()),
                tags,
                Double.valueOf(post.get("pay").toString()),
                Long.valueOf(post.get("dateOfPosting").toString()),
                Long.valueOf(post.get("deadline").toString()),
                (boolean) post.get("completed"),
                (String) post.get("assigneeId")

        );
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
        dest.writeDouble(longitude);
        dest.writeDouble(latitude);
        dest.writeInt(tags.length);
        dest.writeStringArray(tags);
        dest.writeDouble(pay);
        dest.writeLong(dateOfPosting);
        dest.writeLong(deadline);
        dest.writeBoolean(complete);
        dest.writeString(assigneeId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof JobPostingModel that)) return false;
        return Double.compare(pay, that.pay) == 0 && deadline == that.deadline && Double.compare(latitude, that.latitude) == 0 && Double.compare(longitude, that.longitude) == 0 && dateOfPosting == that.dateOfPosting && Objects.deepEquals(tags, that.tags) && Objects.equals(jobName, that.jobName) && Objects.equals(employerId, that.employerId) && Objects.equals(jobDescription, that.jobDescription)
                && that.complete == this.complete && Objects.equals(that.assigneeId, this.assigneeId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(jobName, employerId, jobDescription, longitude, latitude, Arrays.hashCode(tags), pay, dateOfPosting, deadline, complete, assigneeId);
    }
}
