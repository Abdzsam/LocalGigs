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
    private EditText _textInput;

    private List<String> _tags = new ArrayList<>();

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
        _textInput = findViewById(R.id.tag_input_text);
        _textInput.setMinWidth(80);
        _textInput.setOnEditorActionListener((view, action, event) -> {
            Log.d("TAGINPUT", "EDITOR ACTION: " + action);
            if (action == EditorInfo.IME_ACTION_DONE) {
                // enter key pressed
                var text = _textInput.getText().toString();
                if (text.isBlank()) {
                    return true;
                }
                addTag(text);
                _textInput.getText().clear();
            }
            return true;
        });
    }

    private void addTag(String value) {
        if (_tags.contains(value)) {
            return; // dont allow duplicates
        }

        Chip chip = new Chip(this.getContext());
        chip.setText(value);
        chip.setCloseIconVisible(true);
        var group = ((ViewGroup) _textInput.getParent());

        chip.setOnCloseIconClickListener(event -> {
            var index = _tags.indexOf(value);
            if (index < 0 ) {
                return; // ignore bugged stuff
            }
            _tags.remove(index);
            group.removeViewAt(index);
        });

        group.addView(chip, group.getChildCount() - 1);
        _tags.add(value);
    }

    /**
     * Get all the tags inputted by the user
     *
     * @return the tags as an array, or an empty array if the user has selected null
     */
    public String[] getTags() {
        return _tags.toArray(String[]::new);
    }
}
