package ca.dal.csci3130.g21.data.filtering;

/**
 * Defines how the result of a filter query should be sorted
 */
public enum EFilterSorting {
    /**
     * Sort by highest paying first
     */
    SALARY,
    /**
     * Sort by highest rating first
     */
    RATING,
    /**
     * Sort by lowest distance first
     */
    DISTANCE,
    /**
     * Sort by newest posting first
     */
    AGE,
    PAY_DESC,
    RELEVANCE,
    /**
     * Whatever the database returns
     */
    UNSPECIFIED
}
