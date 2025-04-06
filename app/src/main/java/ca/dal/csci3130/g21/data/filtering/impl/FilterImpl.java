package ca.dal.csci3130.g21.data.filtering.impl;

import com.google.android.gms.maps.model.LatLng;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import ca.dal.csci3130.g21.data.filtering.EFilterSorting;
import ca.dal.csci3130.g21.data.filtering.FilterParameters;
import ca.dal.csci3130.g21.data.postfields.ECompleted;
import ca.dal.csci3130.g21.data.postfields.FilterID;
import ca.dal.csci3130.g21.ui.postinglist.JobPostingRecord;

public class FilterImpl {

    private FilterImpl() {
    }

    public static List<JobPostingRecord> filterIterable(Collection<JobPostingRecord> data, FilterParameters parameters) {
        var stream = data.stream()
                .filter(item -> item.post().pay() >= parameters.minimumPay());

        stream = filterLocation(parameters, stream);

        if (parameters.keywords() != null) {
            stream = stream.filter(job -> job.post().jobDescription().contains(parameters.keywords())
                                                            || job.post().jobName().contains(parameters.keywords()));
        }

        if (parameters.tags() != null) {
            stream = stream.filter(job -> Arrays.stream(job.post().tags()).anyMatch(tag -> parameters.tags().contains(tag)));
        }

        stream = filterHiredCompletedPoster(parameters, stream);
        stream = applySorting(parameters, stream);



        return stream.collect(Collectors.toUnmodifiableList());
    }

    private static Stream<JobPostingRecord> filterLocation(FilterParameters parameters, Stream<JobPostingRecord> stream) {
        if (parameters.location() != null) {
            stream = stream
                    .filter(job -> {
                        var jobPos = new LatLng(job.post().latitude(), job.post().longitude());
                        var distance = FilterUtil.distanceKm(jobPos, parameters.location());
                        return distance <= parameters.maximumDistance();
                    });
        }
        return stream;
    }

    private static Stream<JobPostingRecord> applySorting(FilterParameters parameters, Stream<JobPostingRecord> stream) {
        if (parameters.sorting() != EFilterSorting.UNSPECIFIED) {
            if (parameters.sorting() == EFilterSorting.AGE) {
                stream = stream.sorted((a, b) -> Math.toIntExact(b.post().dateOfPosting() - a.post().dateOfPosting()));
            } else if (parameters.sorting() == EFilterSorting.DISTANCE && parameters.location() != null) {
                stream = stream.sorted((a, b) -> {
                    var aPos = new LatLng(a.post().latitude(), a.post().longitude());
                    var bPos = new LatLng(b.post().latitude(), b.post().longitude());

                    var aDist = FilterUtil.distanceKm(aPos, parameters.location());
                    var bDist = FilterUtil.distanceKm(bPos, parameters.location());
                    return Math.toIntExact(Math.round(aDist) - Math.round(bDist));
                });
            } else if (parameters.sorting() == EFilterSorting.SALARY) {
                stream = stream.sorted((a, b) -> Math.toIntExact(Math.round(b.post().pay()) - Math.round(a.post().pay())));
            }
        }
        return stream;
    }

    private static Stream<JobPostingRecord> filterHiredCompletedPoster(FilterParameters parameters, Stream<JobPostingRecord> stream) {
        if (parameters.completed() == ECompleted.COMPLETED) {
            stream = stream.filter(job -> job.post().complete());
        } else if (parameters.completed() == ECompleted.NOTCOMPLETED) {
            stream = stream.filter(job -> !job.post().complete());
        }

        if (parameters.assignee().equals(FilterID.NONE)){
            stream = stream.filter(job -> job.post().assigneeId() == null);
        } else if (!parameters.assignee().equals(FilterID.ANY)){
            stream = stream.filter(job -> Objects.equals(job.post().assigneeId(), parameters.assignee().getId()));
        }

        if (parameters.employer().equals(FilterID.NONE)){
            stream = stream.filter(job -> job.post().employerId() == null);
        } else if (!parameters.employer().equals(FilterID.ANY)){
            stream = stream.filter(job -> Objects.equals(job.post().employerId(), parameters.employer().getId()));
        }
        return stream;
    }
}
