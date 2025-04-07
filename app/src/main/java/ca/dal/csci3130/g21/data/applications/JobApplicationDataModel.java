package ca.dal.csci3130.g21.data.applications;

import java.util.Map;

public record JobApplicationDataModel(
        String employeeId,
        String jobId
) {
    /**
     * Creates an JobApplicationDataModel from a map
     * @param application th info for a Job application
     * @return JobApplicationDataModel with specified data from map
     */
    public static JobApplicationDataModel createApplicationFromHash(Map<String, Object> application){
        return new JobApplicationDataModel(application.get("employeeId").toString(),
                application.get("jobId").toString());
    }

}
