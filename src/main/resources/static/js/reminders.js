// reminders.js

function showPawthReminder(message) {
    console.log("showPawthReminder called with:", message);

    if (window.REMINDERS_ENABLED === false) {
        return;
    }

    if (!("Notification" in window)) {
        console.log("Notifications are not supported in this browser.");
        return;
    }

    if (Notification.permission === "granted") {
        new Notification("Pawth", { body: message });
    } else if (Notification.permission === "default") {
        Notification.requestPermission().then(permission => {
            if (permission === "granted") {
                new Notification("Pawth", { body: message });
            }
        });
    }
}

function enableNotifications() {
    if (window.REMINDERS_ENABLED === false) {
        return;
    }

    if (!("Notification" in window)) {
        console.log("Notifications are not supported in this browser.");
        return;
    }

    if (Notification.permission === "default") {
        Notification.requestPermission();
    }
}
