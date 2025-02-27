package ca.dal.csci3130.g21.ui.postinglist;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import ca.dal.csci3130.g21.R;
import ca.dal.csci3130.g21.data.postings.JobPostingModel;

public class PostingAdapter extends RecyclerView.Adapter<PostingAdapter.ViewHolder> {

    private final JobPostingModel[] posts;

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView title;
        private final TextView pay;
        private final TextView description;

        private final TextView location;


        public ViewHolder(View view) {
            super (view);

            title = (TextView) view.findViewById(R.id.post_text);
            pay = (TextView) view.findViewById(R.id.post_pay);
            description = (TextView) view.findViewById(R.id.post_description);
            location = (TextView) view.findViewById(R.id.post_location);
        }

        public TextView getTitle(){
            return title;
        }

        public TextView getPay(){
            return pay;
        }

        public TextView getDescription(){
            return description;
        }

        public TextView getLocation(){
            return location;
        }
    }

    public PostingAdapter(JobPostingModel[] posts){
        this.posts = posts;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType){
        View view = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.row_item, viewGroup, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, final int position){
        var pay = "$" + posts[position].getPay();
        viewHolder.getTitle().setText(posts[position].getJobName());
        viewHolder.getPay().setText(pay);
        viewHolder.getDescription().setText(posts[position].getJobDescription());
        viewHolder.getLocation().setText(posts[position].getLocationOfJob());
    }

    @Override
    public int getItemCount(){
        return posts.length;
    }

}
