package com.cavelagna.notification;

import com.cavelagna.entity.User;
import com.cavelagna.entity.WageHistory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@Primary
public class MailSenderWageNotificationService implements WageNotificationSender{

    private final JavaMailSender mailSender;
    private final String fromAddress;

    public MailSenderWageNotificationService(JavaMailSender mailSender, @Value("${app.mail.from:no-reply@wagerolapi.local}") String fromAddress) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    @Override
    public void notifyWageRaise(User user, WageHistory wageHistory) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(user.getEmail());
            message.setSubject("Wage Raise Notification - " + user.getName());
            message.setText(
                    "Hello " + user.getName() + ",\n\n" +
                            "Your wage has been updated.\n" +
                            "Previous wage: " + wageHistory.getPreviousWage() + "\n" +
                            "New wage: " + wageHistory.getNewWage() + "\n" +
                            "Reason: " + wageHistory.getReason()
            );

            mailSender.send(message);
        } catch (Exception ex) {
            log.warn("Could not send wage raise email to {} for userId={}", user.getEmail(), user.getId(), ex);
        }
    }
}
