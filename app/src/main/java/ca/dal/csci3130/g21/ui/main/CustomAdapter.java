package ca.dal.csci3130.g21.ui.main;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.Map;

import ca.dal.csci3130.g21.R;
import ca.dal.csci3130.g21.data.JobPostingModel;

public class CustomAdapter extends RecyclerView.Adapter<CustomAdapter.ViewHolder> {

    private final JobPostingModel[] posts;

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView textView;

        public ViewHolder(View view) {
            super (view);

            textView = (TextView) view.findViewById(R.id.post_text);
        }

        public TextView getTextView(){
            return  textView;
        }
    }

    public CustomAdapter(JobPostingModel[] posts){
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
        viewHolder.getTextView().setText(posts[position].getJobName());
    }

    @Override
    public int getItemCount(){
        return posts.length;
    }

}
