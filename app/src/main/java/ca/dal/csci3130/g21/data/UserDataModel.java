package ca.dal.csci3130.g21.data;

/**
 *
 * @param userId
 * @param email
 */
public record UserDataModel(
        String userId,
        String email,
        String name,
        EUserRole role
) {
}
