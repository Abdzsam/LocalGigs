package ca.dal.csci3130.g21;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import ca.dal.csci3130.g21.data.filtering.impl.FilterUtil;

@RunWith(JUnit4.class)
public class DistanceCalculatorTest {

    private static final double HALIFAX_WHITEHORSE_DISTANCE = 4864; // 4864km according to WolframAlpha
    private static final double ROBIE_DARTMOUTH_DISTANCE = 5; // 5km on google maps

    private static final double IMPRECISE_THRESHOLD = 15.0; // allow distances that are within 15km of the "Actual" distance when dealing with far distances
    private static final double PRECISE_THRESHOLD = 0.5; // allow variation of 0.5km for more precise distances;

    @Test
    public void distance_HalifaxWhitehorse_MostlyCorrect() {
        double distance = FilterUtil.distanceKm(DistanceConstants.HALIFAX, DistanceConstants.WHITEHORSE);

        Assert.assertEquals("Halifax to Whitehorse distance mostly correct", HALIFAX_WHITEHORSE_DISTANCE, distance, IMPRECISE_THRESHOLD);
    }

    @Test
    public void bidirectionalDistance_HalifaxWhitehorse_VeryCorrect() {
        double distanceA = FilterUtil.distanceKm(DistanceConstants.HALIFAX, DistanceConstants.WHITEHORSE);
        double distanceB = FilterUtil.distanceKm(DistanceConstants.WHITEHORSE, DistanceConstants.HALIFAX);

        Assert.assertEquals("Distances are the same no matter order of positions", distanceA, distanceB, 0.0001);
    }

    @Test
    public void distance_RobieDartmouth_VeryCorrect() {
        double distance = FilterUtil.distanceKm(DistanceConstants.ROBIE_STREET, DistanceConstants.DARTMOUTH);

        Assert.assertEquals("Robie to Dartmouth distance correct", ROBIE_DARTMOUTH_DISTANCE, distance, PRECISE_THRESHOLD);
    }



}
