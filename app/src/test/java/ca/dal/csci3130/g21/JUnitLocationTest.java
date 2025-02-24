package ca.dal.csci3130.g21;

import static org.junit.Assert.assertEquals;

import android.location.Location;

import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import org.junit.Test;

@RunWith(JUnit4.class)
public class JUnitLocationTest {

    private Location location;
    @Test
    public void Exampletest(){
        assertEquals(12,6+6);
    }
    public void locationUnitTest(){
        location = new Location("mock");
        location.setLongitude(10.0);
        location.setLongitude(10.0);

        assertEquals(10.0,location.getLatitude(),0);
        assertEquals(10.0,location.getLatitude(),0);
    }
}
