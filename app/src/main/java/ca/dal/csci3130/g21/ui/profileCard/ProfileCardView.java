package ca.dal.csci3130.g21.ui.profileCard;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.cardview.widget.CardView;

import ca.dal.csci3130.g21.R;

public class ProfileCardView extends CardView {

    private ImageView imageProfile;
    private TextView textName;
    private RatingBar ratingBar;

    public ProfileCardView(Context context) {
        super(context);
        init(context);
    }

    public ProfileCardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public ProfileCardView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        LayoutInflater.from(context).inflate(R.layout.profile_card, this, true);
        imageProfile = findViewById(R.id.image_profile);
        textName = findViewById(R.id.text_name);
        ratingBar = findViewById(R.id.rating_bar);
    }

    public void setProfileImage(Drawable drawable) {
        imageProfile.setImageDrawable(drawable);
    }

    public void setUserName(String name) {
        textName.setText(name);
    }

    public void setRating(float rating) {
        ratingBar.setRating(rating);
    }
}
