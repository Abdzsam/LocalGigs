package ca.dal.csci3130.g21.ui.profileCard;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.cardview.widget.CardView;

import ca.dal.csci3130.g21.R;

/**
 * Custom CardView component to display a user profile with an image, name, and rating.
 * Author: Abdul Samad
 * Date: March 13 2025
 */

public class ProfileCardView extends LinearLayout {

    // UI components
    private ImageView imageProfile;
    private TextView textName;
    private RatingBar ratingBar;

    //Constructor for programmatic instantiation.
    public ProfileCardView(Context context) {
        super(context);
        init(context);
    }

//    Constructor for XML inflation with attributes.
    public ProfileCardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    //Constructor with style attributes.
    public ProfileCardView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    // Initializes the view by inflating the layout and binding UI components.
    private void init(Context context) {
        LayoutInflater.from(context).inflate(R.layout.profile_card, this, true);
        imageProfile = findViewById(R.id.image_profile);
        textName = findViewById(R.id.text_name);
        ratingBar = findViewById(R.id.rating_bar);
    }

    //Sets the profile image for the card.
    public void setProfileImage(Drawable drawable) {
        imageProfile.setImageDrawable(drawable);
    }

    //Sets the user name on the card.
    public void setUserName(String name) {
        this.textName.setText(name);
        Log.v("TEXT", textName.getText().toString());
    }

    //Sets the rating on the rating bar.
    public void setRating(float rating) {
        ratingBar.setRating(rating);
    }
}
