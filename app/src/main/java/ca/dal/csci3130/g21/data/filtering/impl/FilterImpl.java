package ca.dal.csci3130.g21.data.filtering.impl;

import com.google.android.gms.maps.model.LatLng;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import ca.dal.csci3130.g21.data.filtering.EFilterSorting;
import ca.dal.csci3130.g21.data.filtering.FilterParameters;
import ca.dal.csci3130.g21.data.postings.JobPostingModel;

public class FilterImpl {

    private FilterImpl() {

    }

    public static List<JobPostingModel> filterIterable(Collection<JobPostingModel> data, FilterParameters parameters) {
        var stream = data.stream()
                .filter(item -> item.pay() >= parameters.minimumPay());
        if (parameters.location() != null) {
            stream = stream
                    .filter(job -> {
                        var jobPos = new LatLng(job.latitude(), job.longitude());
                        var distance = FilterUtil.distanceKm(jobPos, parameters.location());
                        return distance <= parameters.maximumDistance();
                    });
        }

        if (parameters.keywords() != null) {
            stream = stream.filter(job -> job.jobDescription().contains(parameters.keywords())
                                                            || job.jobName().contains(parameters.keywords()));
        }

        if (parameters.tags() != null) {
            stream = stream.filter(job -> Arrays.stream(job.tags()).anyMatch(tag -> parameters.tags().contains(tag)));
        }

        if (parameters.sorting() != EFilterSorting.UNSPECIFIED) {
            if (parameters.sorting() == EFilterSorting.AGE) {
                stream = stream.sorted((a, b) -> Math.toIntExact(b.dateOfPosting() - a.dateOfPosting()));
            } else if (parameters.sorting() == EFilterSorting.DISTANCE && parameters.location() != null) {
                stream = stream.sorted((a, b) -> {
                    var aPos = new LatLng(a.latitude(), a.longitude());
                    var bPos = new LatLng(b.latitude(), b.longitude());

                    var aDist = FilterUtil.distanceKm(aPos, parameters.location());
                    var bDist = FilterUtil.distanceKm(bPos, parameters.location());
                    return Math.toIntExact(Math.round(aDist) - Math.round(bDist));
                });
            } else if (parameters.sorting() == EFilterSorting.SALARY) {
                stream = stream.sorted((a, b) -> Math.toIntExact(Math.round(b.pay()) - Math.round(a.pay())));
            }
        }


        return stream.collect(Collectors.toUnmodifiableList());
    }
}
