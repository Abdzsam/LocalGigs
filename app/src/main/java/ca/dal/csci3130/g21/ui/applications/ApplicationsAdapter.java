package ca.dal.csci3130.g21.ui.applications;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.function.Consumer;

import ca.dal.csci3130.g21.R;
import ca.dal.csci3130.g21.data.DataLayerFactory;
import ca.dal.csci3130.g21.data.DataLayerType;
import ca.dal.csci3130.g21.data.applications.JobApplicationDataModel;
import ca.dal.csci3130.g21.data.users.IUserDataLayer;
import ca.dal.csci3130.g21.data.users.impl.UserDataLayer;
import ca.dal.csci3130.g21.ui.profilecard.ProfileCardView;

public class ApplicationsAdapter extends RecyclerView.Adapter<ApplicationsAdapter.ViewHolder> {
    private JobApplicationDataModel[] applications;
    private IUserDataLayer userDataLayer = DataLayerFactory.getDataLayer(DataLayerType.USERS);

    private Consumer<String> hireUserAction = null;

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private ProfileCardView cardView;
        private Button button;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.profile_card);
            button = itemView.findViewById(R.id.hire_button);
        }

        public ProfileCardView getCardView() {
            return cardView;
        }

        public Button getButton() {
            return button;
        }
    }

    public ApplicationsAdapter(JobApplicationDataModel[] applications) {
        this.applications = applications;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        var view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.application_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.getCardView().setLoading(true);
        userDataLayer.getUserById(applications[position].employeeId())
                .thenAccept(user -> {
                   holder.getCardView().setUserName(user.name());
                   holder.getCardView().setRating(user.calculateReview());
                   holder.getCardView().setLoading(false);
                   holder.getCardView().setId(user.userId());
                   holder.getButton().setOnClickListener(view -> {
                       if (hireUserAction != null) {
                           hireUserAction.accept(user.userId());
                       }
                   });
                });
    }

    @Override
    public int getItemCount() {
        return applications.length;
    }

    /**
     * Sets a function to be run when the user presses the "Hire" button on an application
     * @param hireUserAction
     */
    public void setHireUserAction(Consumer<String> hireUserAction) {
        this.hireUserAction = hireUserAction;
    }
}
