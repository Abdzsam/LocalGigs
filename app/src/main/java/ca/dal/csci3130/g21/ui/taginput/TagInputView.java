package ca.dal.csci3130.g21.ui.taginput;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;

import com.google.android.flexbox.FlexboxLayout;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.List;

import ca.dal.csci3130.g21.R;

public class TagInputView extends FlexboxLayout {
    private EditText textInput;

    private final List<String> tags = new ArrayList<>();

    public TagInputView(Context context) {
        super(context);
        init(context);
    }

    public TagInputView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        var child = LayoutInflater.from(context).inflate(R.layout.tag_input_view, this, true);
        this.setMinimumHeight(child.getMinimumHeight());
        textInput = findViewById(R.id.tag_input_text);
        textInput.setMinWidth(80);
        textInput.setOnEditorActionListener((view, action, event) -> {
            Log.d("TAGINPUT", "EDITOR ACTION: " + action);
            if (action == EditorInfo.IME_ACTION_DONE) {
                // enter key pressed
                var text = textInput.getText().toString();
                if (text.isBlank()) {
                    return true;
                }
                addTag(text);
                textInput.getText().clear();
            }
            return true;
        });
    }

    private void addTag(String value) {
        if (tags.contains(value)) {
            return; // dont allow duplicates
        }

        Chip chip = new Chip(this.getContext());
        chip.setText(value);
        chip.setCloseIconVisible(true);
        var group = (ViewGroup) textInput.getParent();

        chip.setOnCloseIconClickListener(event -> {
            var index = tags.indexOf(value);
            if (index < 0 ) {
                return; // ignore bugged stuff
            }
            tags.remove(index);
            group.removeViewAt(index);
            if (tagsChangedListener != null) {
                tagsChangedListener.onTagsChanged(tags);
            }
        });

        group.addView(chip, group.getChildCount() - 1);
        tags.add(value);
        if (tagsChangedListener != null && !suppressTagEvents) {
            tagsChangedListener.onTagsChanged(tags);
        }
    }

    /**
     * Get all the tags inputted by the user
     *
     * @return the tags as an array, or an empty array if the user has selected null
     */
    public String[] getTags() {
        return tags.toArray(String[]::new);
    }

    public interface OnTagsChangedListener {
        void onTagsChanged(List<String> tags);
    }

    private OnTagsChangedListener tagsChangedListener;
    private boolean suppressTagEvents = false;

    public void setOnTagsChangedListener(OnTagsChangedListener listener) {
        this.tagsChangedListener = listener;
    }

    public void setTags(List<String> tags, boolean suppressEvents) {
        this.tags.clear();
        ViewGroup parent = (ViewGroup) textInput.getParent();
        // Remove all chips except the EditText
        int childCount = parent.getChildCount();
        for (int i = childCount - 1; i >= 0; i--) {
            if (parent.getChildAt(i) != textInput) {
                parent.removeViewAt(i);
            }
        }
        suppressTagEvents = true;
        for (String tag : tags) {
            addTag(tag);
        }
        suppressTagEvents = false;
        if (!suppressEvents && tagsChangedListener != null) {
            tagsChangedListener.onTagsChanged(this.tags);
        }
    }
}
