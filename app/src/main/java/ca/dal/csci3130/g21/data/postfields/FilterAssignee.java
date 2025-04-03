package ca.dal.csci3130.g21.data.postfields;

import java.util.logging.Filter;

public class FilterAssignee {
    boolean any;
    boolean none;
    String ID;

    public static final FilterAssignee ANY = new FilterAssignee(true, false, null);
    public static final FilterAssignee NONE = new FilterAssignee(false, true, null);
    public static FilterAssignee custom(String id) {
        return new FilterAssignee(false, false, id);
    }

    private FilterAssignee(boolean any, boolean none, String ID){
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
