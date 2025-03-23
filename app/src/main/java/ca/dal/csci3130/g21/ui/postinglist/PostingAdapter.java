package ca.dal.csci3130.g21.ui.postinglist;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.maps.model.LatLng;

import ca.dal.csci3130.g21.R;
import ca.dal.csci3130.g21.data.filtering.FilterParameters;
import ca.dal.csci3130.g21.data.filtering.impl.FilterUtil;

public class PostingAdapter extends RecyclerView.Adapter<PostingAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(JobPostingRecord post);
    }
    private JobPostingRecord[] posts;
    private FilterParameters params;
    private final OnItemClickListener listener;

    public static class ViewHolder extends RecyclerView.ViewHolder  {
        private final TextView title;
        private final TextView pay;
        private final TextView description;

        private final TextView location;

        public ViewHolder(View view) {
            super (view);

            title = view.findViewById(R.id.post_text);
            pay = view.findViewById(R.id.post_pay);
            description = view.findViewById(R.id.post_description);
            location = view.findViewById(R.id.post_location);
        }

        public void bind(final JobPostingRecord post, final OnItemClickListener listener){
            itemView.setOnClickListener(v -> listener.onItemClick(post));
        }

        protected TextView getTitle(){
            return title;
        }

        protected TextView getPay(){
            return pay;
        }

        protected TextView getDescription(){
            return description;
        }

        protected TextView getLocation(){
            return location;
        }
    }

    public PostingAdapter(JobPostingRecord[] posts, FilterParameters params, OnItemClickListener listener){
        this.posts = posts;
        this.listener = listener;
        this.params = params;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType){
        View view = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.row_item, viewGroup, false);


        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, final int position){
        var pay = "$" + posts[position].post().pay();
        viewHolder.getTitle().setText(posts[position].post().jobName());
        viewHolder.getPay().setText(pay);
        viewHolder.getDescription().setText(posts[position].post().jobDescription());
        var jobLoc = new LatLng(posts[position].post().latitude(), posts[position].post().longitude());
        if (params.location() != null) {
            viewHolder.getLocation().setText(
                    String.format("%.2f km", FilterUtil.distanceKm(jobLoc, params.location()))
            );
        } else {
            viewHolder.getLocation().setText(
                    ""
            );
        }
        viewHolder.bind(posts[position], listener);

    }

    @Override
    public int getItemCount(){
        return posts.length;
    }

    public void setPosts(JobPostingRecord[] posts){
        this.posts = posts;
        notifyDataSetChanged();
    }
}
