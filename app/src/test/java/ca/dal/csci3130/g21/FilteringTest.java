package ca.dal.csci3130.g21;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import java.util.List;

import ca.dal.csci3130.g21.data.filtering.EFilterSorting;
import ca.dal.csci3130.g21.data.filtering.FilterParameters;
import ca.dal.csci3130.g21.data.filtering.impl.FilterImpl;
import ca.dal.csci3130.g21.data.postfields.ECompleted;
import ca.dal.csci3130.g21.data.postfields.FilterID;
import ca.dal.csci3130.g21.data.postings.JobPostingModel;
import ca.dal.csci3130.g21.ui.postinglist.JobPostingRecord;

@RunWith(JUnit4.class)
public class FilteringTest {

    private static final JobPostingModel MODEL_A = new JobPostingModel(
            "Test Job",
            "",
            "Do things at a jobsite",
            DistanceConstants.HALIFAX.latitude,
            DistanceConstants.HALIFAX.longitude,
            new String[] {"apple", "banana"},
            15.25,
            1741727110000L, // Tue Mar 11 2025
            1742072710000L, // Sat Mar 15 2025
            false,
            null
    );
    private static final JobPostingModel MODEL_B = new JobPostingModel(
            "Other Test Job",
            "herbert",
            "Do more things somewhere else",
            DistanceConstants.DARTMOUTH.latitude,
            DistanceConstants.DARTMOUTH.longitude,
            new String[] {"pear", "passionfruit", "banana"},
            20.25,
            1741727110000L, // Tue Mar 11 2025
            1742072710000L, // Sat Mar 15 2025
            false,
            null
    );
    private static final JobPostingModel MODEL_C = new JobPostingModel(
            "Completed Test Job",
            "rid",
            "Do more things somewhere else",
            DistanceConstants.DARTMOUTH.latitude,
            DistanceConstants.DARTMOUTH.longitude,
            new String[] {"pear", "passionfruit", "banana"},
            20.25,
            1741727110000L, // Tue Mar 11 2025
            1742072710000L, // Sat Mar 15 2025
            true,
            null
    );
    private static final JobPostingModel MODEL_D = new JobPostingModel(
            "Completed Test Job",
            "eid",
            "Do more things somewhere else",
            DistanceConstants.DARTMOUTH.latitude,
            DistanceConstants.DARTMOUTH.longitude,
            new String[] {"pear", "passionfruit", "banana"},
            20.25,
            1741727110000L, // Tue Mar 11 2025
            1742072710000L, // Sat Mar 15 2025
            false,
            "id"
    );

    private static final List<JobPostingRecord> TEST_A = List.of(new JobPostingRecord(MODEL_A, "A"), new JobPostingRecord(MODEL_B, "B"),
            new JobPostingRecord(MODEL_C, "C"), new JobPostingRecord(MODEL_D, "D"));

    @Test
    public void filterTest_empty_doesNotThrow() {
        var result = FilterImpl.filterIterable(List.of(), FilterParameters.DEFAULT);
        Assert.assertEquals("Empty input results in empty output", 0, result.size());
    }

    @Test
    public void filterTest_defaults_preservesAll() {
        var filtered = FilterImpl.filterIterable(TEST_A, FilterParameters.DEFAULT);
        Assert.assertEquals("List length unchanged", TEST_A.size()-2, filtered.size());
    }

    @Test
    public void filterTest_sortingSalary_sortsCorrectly() {
        FilterParameters parameters = new FilterParameters(null, null, 100.0, 0.0, null, EFilterSorting.SALARY, ECompleted.NOTCOMPLETED, FilterID.ANY, FilterID.NONE);

        var filtered = FilterImpl.filterIterable(TEST_A, parameters);

        Assert.assertEquals("List length unchanged", TEST_A.size()-2, filtered.size());
        Assert.assertEquals("Order correct A", TEST_A.get(1), filtered.get(0));
        Assert.assertEquals("Order correct B", TEST_A.get(0), filtered.get(1));
    }

    @Test
    public void filterTest_sortingDistance_sortsCorrectly() {
        FilterParameters parameters = new FilterParameters(null, DistanceConstants.ROBIE_STREET, 100.0, 0.0, null, EFilterSorting.DISTANCE, ECompleted.NOTCOMPLETED, FilterID.ANY, FilterID.NONE);

        var filtered = FilterImpl.filterIterable(TEST_A, parameters);

        Assert.assertEquals("List length unchanged", TEST_A.size()-2, filtered.size());
        Assert.assertEquals("Order correct A", TEST_A.get(0), filtered.get(0));
        Assert.assertEquals("Order correct B", TEST_A.get(1), filtered.get(1));
    }

    @Test
    public void filterTest_filteringPay_filtersCorrectly() {
        FilterParameters parameters = new FilterParameters(null, DistanceConstants.ROBIE_STREET, 100.0, 18.0, null, EFilterSorting.UNSPECIFIED, ECompleted.NOTCOMPLETED, FilterID.ANY, FilterID.NONE);

        var filtered = FilterImpl.filterIterable(TEST_A, parameters);

        Assert.assertEquals("List length changed", 1, filtered.size());
        Assert.assertEquals("Filter correct A", TEST_A.get(1), filtered.get(0));
    }

    @Test
    public void filterTest_filteringCompleted_filtersCorrectly() {
        FilterParameters parameters = new FilterParameters(null, DistanceConstants.ROBIE_STREET, 100.0, 0.0, null, EFilterSorting.UNSPECIFIED, ECompleted.COMPLETED, FilterID.ANY, FilterID.NONE);

        var filtered = FilterImpl.filterIterable(TEST_A, parameters);

        Assert.assertEquals("List length unchanged", 1, filtered.size());
        Assert.assertEquals("Order correct C", TEST_A.get(2), filtered.get(0));
    }

    @Test
    public void filterTest_filteringAssignee_filtersCorrectly() {
        FilterParameters parameters = new FilterParameters(null, DistanceConstants.ROBIE_STREET, 100.0, 0.0, null, EFilterSorting.UNSPECIFIED, ECompleted.NOTCOMPLETED, FilterID.ANY, FilterID.custom("id"));

        var filtered = FilterImpl.filterIterable(TEST_A, parameters);

        Assert.assertEquals("List length unchanged", 1, filtered.size());
        Assert.assertEquals("Order correct D", TEST_A.get(3), filtered.get(0));
    }

    @Test
    public void filterTest_filteringEmployer_filtersCorrectly() {
        FilterParameters parameters = new FilterParameters(null, DistanceConstants.ROBIE_STREET, 100.0, 0.0, null, EFilterSorting.UNSPECIFIED, ECompleted.NOTCOMPLETED, FilterID.custom("herbert"), FilterID.NONE);

        var filtered = FilterImpl.filterIterable(TEST_A, parameters);

        Assert.assertEquals("List length correct", 1, filtered.size());
        Assert.assertEquals("Order correct C", TEST_A.get(1), filtered.get(0));
    }

    @Test
    public void filterTest_filteringEmployerAny_filtersCorrectly() {
        FilterParameters parameters = new FilterParameters(
                null,
                null,
                0,
                0.0,
                null,
                EFilterSorting.UNSPECIFIED,
                ECompleted.ANY,
                FilterID.ANY,
                FilterID.ANY);


        var filtered = FilterImpl.filterIterable(TEST_A, parameters);

        Assert.assertEquals("List length unchanged", TEST_A.size(), filtered.size());

    }

    @Test
    public void filterTest_filteringAssingeeSpecific_filtersCorrectly() {
        FilterParameters parameters = new FilterParameters(
                null,
                null,
                0,
                0.0,
                null,
                EFilterSorting.UNSPECIFIED,
                ECompleted.ANY,
                FilterID.ANY,
                FilterID.custom("id"));


        var filtered = FilterImpl.filterIterable(TEST_A, parameters);

        Assert.assertEquals("List length correct", 1, filtered.size());
        Assert.assertEquals("List correct", MODEL_D, filtered.get(0).post());

    }

    @Test
    public void filterTest_filteringAssingeeNone_filtersCorrectly() {
        FilterParameters parameters = new FilterParameters(
                null,
                null,
                0,
                0.0,
                null,
                EFilterSorting.UNSPECIFIED,
                ECompleted.ANY,
                FilterID.ANY,
                FilterID.NONE);


        var filtered = FilterImpl.filterIterable(TEST_A, parameters);

        Assert.assertEquals("List length correct", TEST_A.size() - 1, filtered.size());
        Assert.assertFalse(
                "List does not contain model D",
                filtered.stream()
                        .map(JobPostingRecord::post)
                        .anyMatch(f -> f == MODEL_D)
        );

    }
}
