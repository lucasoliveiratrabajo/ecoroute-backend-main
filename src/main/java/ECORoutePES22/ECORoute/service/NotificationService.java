package ECORoutePES22.ECORoute.service;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    public void sendNotification(String token, String title, String body) {
        Message message = Message.builder()
                .putData("title", title) // Dades ocultes pel front
                .putData("body", body)
                .setNotification(Notification.builder() // Notificació visible
                        .setTitle(title)
                        .setBody(body)
                        .build())
                .setToken(token)
                .build();

        try {
            String response = FirebaseMessaging.getInstance().send(message);
            System.out.println("Notificació enviada: " + response);
        } catch (FirebaseMessagingException e) {
            e.printStackTrace();
        }
    }

}
