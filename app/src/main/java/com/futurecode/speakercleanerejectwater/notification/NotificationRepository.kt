package com.futurecode.speakercleanerejectwater.notification

import com.futurecode.speakercleanerejectwater.utils.getNotificationListFromPrefs


object NotificationRepository {
    val notifications = getNotificationListFromPrefs()
}