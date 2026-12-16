package com.cavelagna.notification;

import com.cavelagna.entity.User;
import com.cavelagna.entity.WageHistory;

public interface WageNotificationSender {
    void notifyWageRaise(User user, WageHistory wageHistory);
}
