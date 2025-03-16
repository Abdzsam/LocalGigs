package ca.dal.csci3130.g21.ui.postinglist;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import ca.dal.csci3130.g21.data.postings.JobPostingModel;

public record JobPostingRecord(
        JobPostingModel post,
        String id
) implements Parcelable {

    public static final Creator<JobPostingRecord> CREATOR = new Creator<JobPostingRecord>() {
        @Override
        public JobPostingRecord createFromParcel(Parcel in) {
            JobPostingModel post = in.readParcelable(JobPostingModel.class.getClassLoader(), JobPostingModel.class);
            String id = in.readString();
            return new JobPostingRecord(post, id);
        }

        @Override
        public JobPostingRecord[] newArray(int size) {
            return new JobPostingRecord[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(post, flags);
        dest.writeString(id);
    }
}
