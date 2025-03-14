package ca.dal.csci3130.g21;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import java.util.List;

import ca.dal.csci3130.g21.data.filtering.FilterParameters;
import ca.dal.csci3130.g21.data.filtering.impl.FilterImpl;

@RunWith(JUnit4.class)
public class FilteringTest {
    @Test
    public void filterTest_empty_doesNotThrow() {
        FilterImpl.filterIterable(List.of(), FilterParameters.DEFAULT);
    }
}
