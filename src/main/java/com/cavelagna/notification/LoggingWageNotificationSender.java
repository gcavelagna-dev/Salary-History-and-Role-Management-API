package com.cavelagna.notification;

import com.cavelagna.entity.User;
import com.cavelagna.entity.WageHistory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class LoggingWageNotificationSender implements WageNotificationSender {

    @Override
    public void notifyWageRaise(User user, WageHistory wageHistory) {
        try {
            log.info("Wage raise notification -> to={}, userId={}, newWage={}, reason={}",
                    user.getEmail(), user.getId(), wageHistory.getNewWage(), wageHistory.getReason());
        } catch (Exception e) {
            log.warn("Failed to log wage raise notification for userId={}", user.getId(), e);
        }
    }
}
