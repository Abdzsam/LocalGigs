package ca.dal.csci3130.g21.ui.application;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

import ca.dal.csci3130.g21.data.applications.JobApplicationDataModel;

public class JobApplicationsAdapter extends RecyclerView.Adapter<JobApplicationsAdapter.ViewHolder> {

    private  List<JobApplicationDataModel> applications;

    public JobApplicationsAdapter(List<JobApplicationDataModel> applications) {
        this.applications = applications;
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        JobApplicationDataModel app = applications.get(position);
        holder.text1.setText("Job ID: " + app.jobId());
        holder.text2.setText("Employee ID: " + app.employeeId());
    }

    @Override
    public int getItemCount() {
        return applications.size();
    }
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView text1;
        TextView text2;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            text1 = itemView.findViewById(android.R.id.text1);
            text2 = itemView.findViewById(android.R.id.text2);
        }
    }
}


