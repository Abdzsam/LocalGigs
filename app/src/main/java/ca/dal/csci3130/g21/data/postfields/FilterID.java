package ca.dal.csci3130.g21.data.postfields;

import java.util.logging.Filter;

public class FilterID {
    boolean any;
    boolean none;
    String ID;

   public static final FilterID ANY = new FilterID(true, false, null);
   public static final FilterID NONE = new FilterID(false, true, null);
   public static FilterID custom(String id) {
       return new FilterID(false, false, id);
   }

   private FilterID(boolean any, boolean none, String ID){
       this.any =  any;
       this.none = none;
       this.ID = ID;
   }

   public boolean isAny(){
       return any;
   }

   public boolean isNone(){
       return none;
   }

   public String getID(){
       return ID;
   }
}
