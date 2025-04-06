package ca.dal.csci3130.g21.data;

import ca.dal.csci3130.g21.data.applications.impl.JobApplicationDataLayer;
import ca.dal.csci3130.g21.data.postings.impl.JobPostingDataLayer;
import ca.dal.csci3130.g21.data.preferences.impl.FirebasePreferencesDataLayer;
import ca.dal.csci3130.g21.data.users.impl.UserDataLayer;

public class DataLayerFactory {

    // no constructor
    private DataLayerFactory() {}

    public static <T> T getDataLayer(DataLayerType<T> type) {
        if (type == DataLayerType.JOB_POSTINGS) {
            return (T) new JobPostingDataLayer();
        } else if (type == DataLayerType.PREFERENCES) {
            return (T) new FirebasePreferencesDataLayer();
        } else if (type == DataLayerType.USERS) {
            return (T) new UserDataLayer();
        } else if (type == DataLayerType.APPLICATIONS) {
            return (T) new JobApplicationDataLayer();
        }
        throw new IllegalArgumentException("Unable to get data layer for interface " + type.getTargetInterfaceType().toString());
    }
}
