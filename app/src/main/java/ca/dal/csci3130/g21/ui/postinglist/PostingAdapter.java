package ca.dal.csci3130.g21.ui.postinglist;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import ca.dal.csci3130.g21.R;
import ca.dal.csci3130.g21.data.postings.JobPostingModel;

public class PostingAdapter extends RecyclerView.Adapter<PostingAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(JobPostingModel models);
    }
    private final JobPostingModel[] posts;
    private final OnItemClickListener listener;

    public static class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private final TextView title;
        private final TextView pay;
        private final TextView description;

        private final TextView location;

        private final String name;

        public ViewHolder(View view) {
            super (view);

            name = view.findViewById(R.id.post_text).toString();//To See if ID
            title = view.findViewById(R.id.post_text);
            pay = view.findViewById(R.id.post_pay);
            description = view.findViewById(R.id.post_description);
            location = view.findViewById(R.id.post_location);
            view.setOnClickListener(this);
        }

        public void bind(final JobPostingModel post, final OnItemClickListener listener){
            itemView.setOnClickListener(v -> listener.onItemClick(post));
        }

        @Override
        public void onClick(View v)
        {
            var list = (ViewGroup) v;
            var a = ( list.getChildAt(1));

            Log.v("CLICK", v.toString());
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

    public PostingAdapter(JobPostingModel[] posts, OnItemClickListener listener){
        this.posts = posts;
        this.listener = listener;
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
        viewHolder.bind(posts[position], listener);
    }

    @Override
    public int getItemCount(){
        return posts.length;
    }

}
