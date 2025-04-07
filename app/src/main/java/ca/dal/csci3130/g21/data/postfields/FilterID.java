package ca.dal.csci3130.g21.data.postfields;

import java.util.function.Function;

public class FilterID {
    private boolean isAnyId;
    private boolean isEmptyId;
    private String id;

    /**
     * Any user
     */
   public static final FilterID ANY = new FilterID(true, false, null);
    /**
     * No user
     */
   public static final FilterID NONE = new FilterID(false, true, null);

    /**
     * Custom user
     * @param id of user
     * @return FilterID specifying user
     */
   public static FilterID custom(String id) {
       return new FilterID(false, false, id);
   }

   private FilterID(boolean any, boolean none, String id){
       this.isAnyId =  any;
       this.isEmptyId = none;
       this.id = id;
   }

    /**
     * Is any user
     * @return any
     */
   public boolean isAnyId(){
       return isAnyId;
   }

    /**
     * Is no user
     * @return none
     */
   public boolean isEmptyId(){
       return isEmptyId;
   }

    /**
     * Is a specific user
     * @return userId
     */
   public String getId(){
       return id;
   }

    /**
     * Test a string to check if it passes this filter
     */
   public boolean test(String str) {
       if (isAnyId()) {
           return true;
       } else if (isEmptyId) {
           return str == null || str.isEmpty();
       } else {
           return str != null && str.equals(id);
       }
   }

   @Override
   public String toString() {
       if (isAnyId()) {
           return "FilterID[any]";
       } else if (isEmptyId()) {
           return "FilterID[none]";
       } else {
           return "FilterID[id=" + getId() + "]";
       }
   }
}
