window.addEventListener('DOMContentLoaded', () => {
    if (window.__PAWTH_REMINDER_SHOWN__) {
        return;
    }
    window.__PAWTH_REMINDER_SHOWN__ = true;

    if (window.REMINDERS_ENABLED === false) {
        return;
    }

    if (!("Notification" in window)) {
        console.log("Notifications are not supported in this browser.");
        return;
    }

    if (Notification.permission === "granted") {
        new Notification("Pawth", { body: "Time to walk your dog! (test reminder)" });
    }
}, { once: true });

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
