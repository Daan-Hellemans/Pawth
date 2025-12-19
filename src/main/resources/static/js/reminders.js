function showPawthReminder(message) {
    console.log("showPawthReminder called with:", message);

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
    if (!("Notification" in window)) {
        console.log("Notifications are not supported in this browser.");
        return;
    }

    if (Notification.permission === "default") {
        Notification.requestPermission();
    }
}

async function checkScheduledReminder() {
    try {
        const resp = await fetch('/api/reminders/latest', { cache: 'no-store' });
        if (resp.status === 200) {
            const text = await resp.text();
            if (text) {
                showPawthReminder(text);
            }
        }
    } catch (e) {
        console.error('Error checking reminder', e);
    }
}

setInterval(checkScheduledReminder, 30000);
