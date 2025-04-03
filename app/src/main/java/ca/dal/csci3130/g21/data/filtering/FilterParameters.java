package ca.dal.csci3130.g21.data.filtering;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.android.gms.maps.model.LatLng;

import org.jetbrains.annotations.Nullable;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Filter;

import ca.dal.csci3130.g21.data.postfields.ECompleted;
import ca.dal.csci3130.g21.data.postfields.FilterAssignee;
import ca.dal.csci3130.g21.data.postfields.FilterID;

/**
 * A record storing all of the parameters used to search the database, and how the result should be sorted
 * @param tags a list of tags that should be included on every result's tags field
 * @param location the current location of the searcher. may be null of not applicable
 * @param maximumDistance maximum distance between the searcher and the target. ignored if location is null
 *                         or the type being filtered has no location information
 * @param minimumPay the minimum amount of pay. ignored if the type being filter does not have a pay field
 * @param keywords keywords that should appear in the target object. case insensitive.
 * @param sorting how the results should be sorted
 */
public record FilterParameters(
        @Nullable Set<String> tags,
        @Nullable LatLng location,
        double maximumDistance,
        double minimumPay,
        @Nullable String keywords,
        EFilterSorting sorting,
        ECompleted completed,
        FilterID employer,
        FilterAssignee assignee
) implements Parcelable {
    public static final FilterParameters DEFAULT = new FilterParameters(null, null, Double.MAX_VALUE, 0d, null, EFilterSorting.UNSPECIFIED, ECompleted.NOTCOMPLETED, FilterID.ANY, FilterAssignee.NONE);

    public static final Creator<FilterParameters> CREATOR = new Creator<FilterParameters>() {
        public FilterID employer;

        @Override
        public FilterParameters createFromParcel(Parcel in) {
            var location = in.readParcelable(LatLng.class.getClassLoader(), LatLng.class);
            var maximumDistance = in.readDouble();
            var minimumPay = in.readDouble();
            var keywords = in.readString();
            var sorting = EFilterSorting.valueOf(EFilterSorting.class, in.readString());
            Set<String> tags = null;
            var len = in.readInt();
            if (len != 0) {
                tags = new HashSet<>();
                for (int i = 0; i < len; i++) {
                    tags.add(in.readString());
                }
            }
            var completed = ECompleted.values()[in.readInt()];
            var selectedID = in.readInt();
            FilterID employer;
            if (0 == selectedID){
                employer = FilterID.ANY;
            } else if (1 == selectedID){
                employer = FilterID.NONE;
            } else {
                employer = FilterID.custom(in.readString());
            }
            selectedID = in.readInt();
            FilterAssignee assignee;
            if (selectedID == 0){
                assignee = FilterAssignee.ANY;
            } else if (selectedID == 1) {
                assignee = FilterAssignee.NONE;
            } else {
                assignee = FilterAssignee.custom(in.readString());
            }
            return new FilterParameters(tags, location, maximumDistance, minimumPay, keywords, sorting, completed, employer, assignee);
        }

        @Override
        public FilterParameters[] newArray(int size) {
            return new FilterParameters[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(location, flags);
        dest.writeDouble(maximumDistance);
        dest.writeDouble(minimumPay);
        dest.writeString(keywords);
        dest.writeString(sorting.name());
        if (tags() == null) {
            dest.writeInt(0);
        } else {
            var tags = tags().toArray(String[]::new);
            dest.writeInt(tags.length);
            for (var tag : tags) {
                dest.writeString(tag);
            }
        }
        dest.writeInt(completed.ordinal());
        if (employer.equals(FilterID.ANY)){
           dest.writeInt(0);
        } else if (employer.equals(FilterID.NONE)){
            dest.writeInt(1);
        } else {
            dest.writeInt(2);
            dest.writeString(employer.getID());
        }
        if (assignee.equals(FilterAssignee.ANY)){
            dest.writeInt(0);
        } else if (assignee.equals(FilterAssignee.NONE)) {
            dest.writeInt(1);
        } else {
            dest.writeInt(2);
            dest.writeString(assignee.getID());
        }
    }
}
