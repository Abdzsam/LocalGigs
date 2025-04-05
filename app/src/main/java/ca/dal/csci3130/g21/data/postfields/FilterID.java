package ca.dal.csci3130.g21.data.postfields;

import java.util.logging.Filter;

public class FilterID {
    boolean any;
    boolean none;
    String ID;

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

   private FilterID(boolean any, boolean none, String ID){
       this.any =  any;
       this.none = none;
       this.ID = ID;
   }

    /**
     * Is any user
     * @return any
     */
   public boolean isAny(){
       return any;
   }

    /**
     * Is no user
     * @return none
     */
   public boolean isNone(){
       return none;
   }

    /**
     * Is a specific user
     * @return userId
     */
   public String getID(){
       return ID;
   }

   @Override
   public String toString() {
       if (isAny()) {
           return "FilterID[any]";
       } else if (isNone()) {
           return "FilterID[none]";
       } else {
           return "FilterID[id=" + getID() + "]";
       }
   }
}
