package ca.dal.csci3130.g21;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.w3c.dom.Text;

import java.text.DecimalFormat;
import java.text.MessageFormat;
import java.util.Objects;

import ca.dal.csci3130.g21.data.users.UserDataModel;
import ca.dal.csci3130.g21.data.users.impl.UserDataLayer;

public class WithdrawActivity extends AppCompatActivity {

    private UserDataLayer userDataLayer;
    private UserDataModel user;

    @Override
    protected void onCreate(Bundle savedInstanceBundle){
        super.onCreate(savedInstanceBundle);
        setContentView(R.layout.activity_withdraw);

        userDataLayer = new UserDataLayer();
        var future = userDataLayer.getUserById(Objects.requireNonNull(getIntent().getStringExtra("userId")));
        future.thenAccept(this::setMoney);
    }

    private void setMoney(UserDataModel user){
        this.user = user;
        var moneyText = (TextView) findViewById(R.id.withdraw_amount);

        double withdraw = this.user.calculateWithdraw();
        moneyText.setText(MessageFormat.format("${0}", (new DecimalFormat("0.00")).format(withdraw)));
    }
}
