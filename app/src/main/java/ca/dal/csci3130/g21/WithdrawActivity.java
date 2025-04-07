package ca.dal.csci3130.g21;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.DecimalFormat;
import java.text.MessageFormat;
import java.util.Objects;

import ca.dal.csci3130.g21.data.DataLayerFactory;
import ca.dal.csci3130.g21.data.DataLayerType;
import ca.dal.csci3130.g21.data.users.IUserDataLayer;
import ca.dal.csci3130.g21.data.users.UserDataModel;
import ca.dal.csci3130.g21.data.users.impl.UserDataLayer;

public class WithdrawActivity extends AppCompatActivity {
    private IUserDataLayer userDataLayer;
    @Override
    protected void onCreate(Bundle savedInstanceBundle){
        super.onCreate(savedInstanceBundle);
        setContentView(R.layout.activity_withdraw);

        userDataLayer = DataLayerFactory.getDataLayer(DataLayerType.USERS);
        var future = userDataLayer.getUserById(Objects.requireNonNull(getIntent().getStringExtra("userId")));
        future.thenAccept(this::setMoney);
    }

    private void setMoney(UserDataModel user){
        var moneyText = (TextView) findViewById(R.id.withdraw_amount);

        double withdraw = user.calculateWithdraw();
        moneyText.setText(MessageFormat.format("${0}", new DecimalFormat("0.00").format(withdraw)));
        setButton(user, moneyText);
    }

    private void setButton(UserDataModel user, TextView moneyText){
        var button = findViewById(R.id.withdraw_button);
        button.setOnClickListener(result -> {
            userDataLayer.updateMoneyPool(user.userId(), 0);
            moneyText.setText(R.string._0_0);
        });
    }
}
