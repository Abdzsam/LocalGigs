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
        EFilterSorting sorting
) implements Parcelable {
    public static final FilterParameters DEFAULT = new FilterParameters(null, null, Double.MAX_VALUE, 0d, null, EFilterSorting.UNSPECIFIED);

    public static final Creator<FilterParameters> CREATOR = new Creator<FilterParameters>() {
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
            return new FilterParameters(tags, location, maximumDistance, minimumPay, keywords, sorting);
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
    }
}
