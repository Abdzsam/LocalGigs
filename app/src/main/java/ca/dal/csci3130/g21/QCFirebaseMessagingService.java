package ca.dal.csci3130.g21;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

public class QCFirebaseMessagingService extends FirebaseMessagingService {
//    @Override
//    public void onNewToken(@NonNull String token) {
//        super.onNewToken(token);
//        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
//            FirebaseFirestore.getInstance()
//                    .collection("user")
//                    .document(FirebaseAuth.getInstance().getCurrentUser().getUid())
//                    .update("fcmToken", token);
//
//            Log.d("FCM", "New token: " + token);
//        }
//    }
//
//    private void createNotificationChannel() {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//            NotificationChannel channel = new NotificationChannel(
//                    "jobs",
//                    "Job Notifications",
//                    NotificationManager.IMPORTANCE_HIGH);
//            channel.setDescription("Notifications for job alerts");
//            NotificationManager notificationManager = getSystemService(NotificationManager.class);
//            notificationManager.createNotificationChannel(channel);
//        }
//    }
//
//    @Override
//    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
//        super.onMessageReceived(remoteMessage);
//        // Display notification
//        RemoteMessage.Notification notification = remoteMessage.getNotification();
//        if (notification == null) {
//            return;
//        }
//
//        Log.d("FCM", "Notification received: " + remoteMessage.getData().toString());
//        Log.d("FCM", "Notification title: " + remoteMessage.getNotification().getTitle());
//        Log.d("FCM", "Notification body: " + remoteMessage.getNotification().getBody());
//
//
//        createNotificationChannel();
//
//        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "jobs")
//                .setContentTitle(remoteMessage.getNotification().getTitle())
//                .setContentText(remoteMessage.getNotification().getBody())
//                .setSmallIcon(R.drawable.ic_notification);
//
//        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
//            return;
//        }
//        NotificationManagerCompat.from(this).notify(123, builder.build());
//    }

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        Log.d("FCM Token", "Token: " + token);
    }

    //main method
    @Override
    public void onMessageReceived(@NonNull RemoteMessage message) {
        super.onMessageReceived(message);
        Log.d("message received","received"+message);
        // If the notification message received is null, return. safety check
        if (message.getNotification() == null) {
            return;
        }

        // Extract fields from the notification message.
        final String title = message.getNotification().getTitle();
        final String body = message.getNotification().getBody();

        //getting the data
        final Map<String, String> data = message.getData();
        Log.d("NotificationReceived", "Title: " + title + ", Body: " + body + ", Data: " + data);

        final String jobId = data.get("job_id");
        final String jobLocation = data.get("jobLocation");

        // Create an intent to start activity when the notification is clicked.
        Intent intent = new Intent(this, JobViewingActivity.class);
        intent.putExtra("title", title);
        intent.putExtra("body", body);
        intent.putExtra("job_id", jobId);
        intent.putExtra("jobLocation", jobLocation);
        //based on the flag, the notification will be displayed
        PendingIntent pendingIntent = PendingIntent.getActivity(getApplicationContext(), 10, intent,  PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE);

        // Create a notification that will be displayed in the notification tray.
        NotificationCompat.Builder notificationBuilder =
                new NotificationCompat.Builder(this, "jobs")
                        .setSmallIcon(R.drawable.ic_notification)
                        .setContentTitle(title)
                        .setContentText(body)
                        .setPriority(NotificationCompat.PRIORITY_HIGH);

        // Add the intent to the notification.
        notificationBuilder.setContentIntent(pendingIntent);

        // Notification manager to display the notification.
        NotificationManager notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        int id = (int) System.currentTimeMillis();
        if (notificationManager == null) {
            Log.e("NotificationError", "NotificationManager is null.");
            return;
        }

        // If the build version is greater than, put the notification in a channel.
        //grouping the notifications
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel("jobs", "jobs", NotificationManager.IMPORTANCE_HIGH);
            notificationManager.createNotificationChannel(channel);
        }

        // Display the push notification.
        notificationManager.notify(id, notificationBuilder.build());
    }

}