package ca.dal.csci3130.g21;

import com.google.android.gms.maps.model.LatLng;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import ca.dal.csci3130.g21.data.filtering.impl.FilterUtil;

@RunWith(JUnit4.class)
public class DistanceCalculatorTest {

    private static final double HALIFAX_WHITEHORSE_DISTANCE = 4864;

    private static final double MOSTLY_CORRECT_THRESHOLD = 1.0; // allow distances that are within 1km of the "Actual" distance
    @Test
    public void distance_HalifaxWhitehorse_MostlyCorrect() {
        double distance = FilterUtil.distanceKm(DistanceConstants.HALIFAX, DistanceConstants.WHITEHORSE);

        Assert.assertEquals("Halifax to Whitehorse distance mostly correct", HALIFAX_WHITEHORSE_DISTANCE, distance, MOSTLY_CORRECT_THRESHOLD);
    }

    @Test
    public void bidirectionalDistance_HalifaxWhitehorse_VeryCorrect() {
        double distanceA = FilterUtil.distanceKm(DistanceConstants.HALIFAX, DistanceConstants.WHITEHORSE);
        double distanceB = FilterUtil.distanceKm(DistanceConstants.WHITEHORSE, DistanceConstants.HALIFAX);

        Assert.assertEquals("Distances are the same no matter order of positions", distanceA, distanceB, 0.0001);
    }



}
