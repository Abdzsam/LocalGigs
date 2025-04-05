package ca.dal.csci3130.g21.data.users;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.GeoPoint;

import java.util.List;
import java.util.Map;

/**
 *
 * @param userId
 * @param email
 */
public record UserDataModel(
        String userId,
        String email,
        String name,
        EUserRole role,
        double ratingTotal,
        long ratingCount,
        List<String> preferredJobTypes,
        GeoPoint location,
        long radius,
        String fcmToken,
        long moneyPool
) {
    public float calculateReview() {
        return ((float) ratingTotal/ratingCount);
    }

    // Getters
    public List<String> preferredJobTypes() { return preferredJobTypes; }
    public GeoPoint location() { return location; }
    public long radius() { return radius; }
    public String getFcmToken() { return fcmToken; }

    public static UserDataModel fromSnapshot(DocumentSnapshot snapshot) {
        Map<String, Object> data = snapshot.getData();
        if(data == null) return null;

        String userId = (String) data.get("userId");
        String email = (String) data.get("email");
        String name = (String) data.get("name");
        // Assuming role is stored as String; adjust if different
        String roleStr = (String) data.get("role");
        EUserRole role = EUserRole.valueOf(roleStr);
        double ratingTotal = ((Number) data.get("ratingTotal")).doubleValue();
        long ratingCount = ((Number) data.get("ratingCount")).longValue();
        List<String> preferredJobTypes = (List<String>) data.get("preferredJobTypes");
        GeoPoint location = (GeoPoint) data.get("location");
        Number radiusNum = (Number) data.get("radius");
        long radius = radiusNum != null ? radiusNum.longValue() : 0L;
        String fcmToken = (String) data.get("fcmToken");
        long moneyPool = ((Number) data.get("moneyPool")).longValue();

        return new UserDataModel(userId, email, name, role, ratingTotal, ratingCount, preferredJobTypes, location, radius, fcmToken, moneyPool);
    }

    public double calculateWithdraw(){
        return ((double) moneyPool/100);
    }
}
