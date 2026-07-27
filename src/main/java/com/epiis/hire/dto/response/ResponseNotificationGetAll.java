package com.epiis.hire.dto.response;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.epiis.hire.generic.ResponseGeneric;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResponseNotificationGetAll extends ResponseGeneric {
    private List<NotificationItem> listNotification = new ArrayList<>();

    @Getter
    @Setter
    public static class NotificationItem {
        private String idNotification;
        private String title;
        private String message;
        private boolean isRead;
        private Date createdAt;
    }
}
