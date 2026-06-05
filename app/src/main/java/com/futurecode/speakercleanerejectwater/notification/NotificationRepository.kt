package com.futurecode.speakercleanerejectwater.notification

import com.futurecode.scarymonstercallchat.utils.getNotificationListFromPrefs

object NotificationRepository {
    val notifications = getNotificationListFromPrefs()
}