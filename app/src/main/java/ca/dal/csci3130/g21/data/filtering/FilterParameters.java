package ca.dal.csci3130.g21.data.filtering;

import com.google.android.gms.maps.model.LatLng;

import org.jetbrains.annotations.Nullable;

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
) {
    public static final FilterParameters DEFAULT = new FilterParameters(Set.of(), null, Double.MAX_VALUE, 0d, null, EFilterSorting.UNSPECIFIED);
}
