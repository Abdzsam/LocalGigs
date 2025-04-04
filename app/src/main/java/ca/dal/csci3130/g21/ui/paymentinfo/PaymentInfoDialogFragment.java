package ca.dal.csci3130.g21.ui.paymentinfo;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

public class PaymentInfoDialogFragment extends DialogFragment {
    private String creditCardNumber;
    private String creditCardDate;
    private String creditCardCVC;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
    }
}
