package ca.dal.csci3130.g21.data;

import ca.dal.csci3130.g21.data.applications.IJobApplicationDataLayer;
import ca.dal.csci3130.g21.data.postings.IJobPostingDataLayer;
import ca.dal.csci3130.g21.data.preferences.IPreferencesDataLayer;
import ca.dal.csci3130.g21.data.users.IUserDataLayer;

/**
 * Used to request different types of data layer from DataLayerFactory
 * @param <T>
 */
public class DataLayerType<T> {
    public static final DataLayerType<IJobPostingDataLayer> JOB_POSTINGS = new DataLayerType<>(IJobPostingDataLayer.class);
    public static final DataLayerType<IPreferencesDataLayer> PREFERENCES = new DataLayerType<>(IPreferencesDataLayer.class);
    public static final DataLayerType<IUserDataLayer> USERS = new DataLayerType<>(IUserDataLayer.class);
    public static final DataLayerType<IJobApplicationDataLayer> APPLICATIONS = new DataLayerType<>(IJobApplicationDataLayer.class);

    private final Class<T> targetInterfaceType;

    private DataLayerType(Class<T> targetInterfaceType) {
        this.targetInterfaceType = targetInterfaceType;
    }

    public Class<T> getTargetInterfaceType() {
        return targetInterfaceType;
    }
}
