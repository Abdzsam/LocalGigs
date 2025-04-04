package ca.dal.csci3130.g21.data.users;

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
        long moneyPool
) {
    public float calculateReview() {
        return ((float) ratingTotal/ratingCount);
    }

    public double calculateWithdraw(){
        return ((double) moneyPool/100);
    }
}
