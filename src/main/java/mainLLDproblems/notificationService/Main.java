package mainLLDproblems.notificationService;



/*
Design a Notification Service that can send notifications through different channels:
Email
SMS
Push Notification


requirements:
- type: otp/marketing
- different channels: email, sms, pushNotification
- template: custom templates
- userId is already there
- send a notification
- added functionality - scheduled for later time
-

Non-functional:
- extensible - extensible to type and channels
- thread safe

payload:
-user, params, channel:[], templateId:

Entity:
1. User: id, ..metadata
2. userPreference: userId, channel, boolean: optIn (userId, channel) composite unique key
3. enum- channels: {EMAIL, SML, PUSH_NOTIFICATION}
4. template: id, channel, subject:, body:
5. notification:
id,
templateId,
userId:
channel:
param: {},
schduledAt: ,
type: {},
status: CREATED, IN_QUEUE, SENT, FAILED,

6. Delivery_attempts:
id,
notificationId,
status: SUCCESS/FAILED
errorMsg:
*/

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

enum Channel{
    EMAIL, SMS, PUSH_NOTIFICATION
}
enum Status{
    CREATED, INQUEUE, SENT, FAILED
}
class Param{
    String subject;
    String body;

    public Param(String subject, String body) {
        this.subject = subject;
        this.body = body;
    }
}

class ChannelDetails{
    Channel channel;
    String description;
    int max_retries;
}
class Notification{
    String id;
    String user_id;
    Channel channel;
    Param param;
    Status status;

    public Notification(String id, String user_id, Channel channel, Param param, Status status) {
        this.id = id;
        this.user_id = user_id;
        this.channel = channel;
        this.param = param;
        this.status = status;
    }
}

interface ChannelProviderService{
    void sendMessage(Param param);
}
class EmailService implements ChannelProviderService{
    public void sendMessage(Param param){
        System.out.println("Email Service");
    }
}
class SmsService implements ChannelProviderService{
    public void sendMessage(Param param){
        System.out.println("SMS Service");
    }
}
class PushNotificationService implements ChannelProviderService{
    public void sendMessage(Param param){
        System.out.println("Email Service");
    }
}


class NotificationRepository{
    Map<String, Notification> notificationMap = new HashMap<>();

    public Notification getNotification(String notificationId){
        return notificationMap.get(notificationId);
    }
    public Notification createNotification(String userId, Channel channel, Param param){
        Notification newNotification = new Notification(UUID.randomUUID().toString(), userId, channel,param, Status.CREATED);
        notificationMap.put(newNotification.id, newNotification);
        return newNotification;
    }
}

class RetryableException extends RuntimeException{}

class ChannelProviderFactory{
    public ChannelProviderService selectProvider(Channel channel){
        switch (channel){
            case Channel.EMAIL -> new EmailService();
            case Channel.SMS -> new SmsService();
            case Channel.PUSH_NOTIFICATION -> new PushNotificationService();
        }
        return null;
    }
}

class NotificationService{
    ChannelProviderFactory channelProviderFactory = new ChannelProviderFactory();
    NotificationRepository notificationRepository = new NotificationRepository();
    Map<Channel, ChannelDetails> channelDetailsMap = new HashMap<>();
    String createNotification(String userId, Channel channel, Param param){
        return notificationRepository.createNotification( userId, channel, param).id;
    }
    void sendNotification(String notificationId, int retry){
        Notification notification = notificationRepository.getNotification(notificationId);
        ChannelDetails channelDetails = channelDetailsMap.get(notification.channel);
        try{

            ChannelProviderService channelProviderService = channelProviderFactory.selectProvider(notification.channel);
            channelProviderService.sendMessage(notification.param);
            notification.status = Status.SENT;
        }catch(RetryableException ex){
            if(retry<channelDetails.max_retries){
                sendNotification(notificationId, retry+1);
            }else{
                throw new RuntimeException("max retries exhausted");
            }
        }catch(Exception ex){
            System.out.println("notificaitonFailed");
            notification.status = Status.FAILED;
        }

    }
    void sendRealTimeNotification(String userId, Channel channel, Param param){

        String notificationId = createNotification( userId,  channel,  param);
        sendNotification( notificationId, 0);
    }
}

public class Main {


    public static void main(String[] args) {

    }
}
