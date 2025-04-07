package ca.dal.csci3130.g21;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TaskStackBuilder;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

import ca.dal.csci3130.g21.data.postings.JobPostingModel;
import ca.dal.csci3130.g21.ui.postinglist.JobPostingRecord;

public class QCFirebaseMessagingService extends FirebaseMessagingService {

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        Log.d("FCM Token", "Token: " + token);
        saveFcmTokenToFirestore(token);
    }

    public static void saveFcmTokenToFirestore(String token) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || token == null) return;

        FirebaseFirestore
                .getInstance()
                .collection("user")
                .document(user.getUid())
                .update("fcmToken", token)
                .addOnSuccessListener(aVoid ->
                        Log.d("FCM", "Token saved to Firestore"))
                .addOnFailureListener(e ->
                        Log.e("FCM", "Error saving token", e));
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

        // Extract notification data
        final String title = message.getNotification().getTitle();
        final String body = message.getNotification().getBody();
        final Map<String, String> data = message.getData();

        String jobId = data.get("job_id");
        String jobName = data.get("jobName");
        String employerId = data.get("employerId");
        String jobDescription = data.get("jobDescription");
        double longitude = Double.parseDouble(data.get("longitude"));
        double latitude = Double.parseDouble(data.get("latitude"));
        String[] tags = data.get("tags").split(",");
        double pay = Double.parseDouble(data.get("pay"));
        long dateOfPosting = Long.parseLong(data.get("dateOfPosting"));
        long deadline = Long.parseLong(data.get("deadline"));
        boolean complete = Boolean.parseBoolean(data.get("complete"));
        String assigneeId = data.get("assigneeId");

        // Build JobPostingModel
        JobPostingModel post = new JobPostingModel(
                jobName,
                employerId,
                jobDescription,
                latitude,
                longitude,
                tags,
                pay,
                dateOfPosting,
                deadline,
                complete,
                assigneeId
        );

        // Build JobPostingRecord
        JobPostingRecord postRecord = new JobPostingRecord(post, jobId);

        Intent intent = new Intent(this, JobViewingActivity.class);
        intent.putExtra(JobViewingActivity.TARGET_POST_ID, postRecord); // Key must match

        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        TaskStackBuilder stackBuilder = TaskStackBuilder.create(this);
        stackBuilder.addNextIntentWithParentStack(intent);

        PendingIntent pendingIntent = stackBuilder.getPendingIntent(
                10,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE
        );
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

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel("jobs", "jobs", NotificationManager.IMPORTANCE_HIGH);
            notificationManager.createNotificationChannel(channel);
        }

        // Display the push notification.
        notificationManager.notify(id, notificationBuilder.build());
    }

}