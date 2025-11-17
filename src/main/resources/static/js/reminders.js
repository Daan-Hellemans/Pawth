window.addEventListener('DOMContentLoaded', () => {
    const btn = document.getElementById("notifyBtn");

    if ("Notification" in window) {
        if (Notification.permission === "default") {
            Notification.requestPermission().then(permission => {
                if (permission === "granted") {
                    new Notification("Pawth", {body: "Welcome to Pawth! Reminders are enabled."});
                }
            });
        } else if (Notification.permission === "granted") {
            new Notification("Pawth", {body: "Welcome to Pawth! Reminders are enabled."});
            btn?.style.setProperty("display", "none");
        }
    }
});

function enableNotifications() {
    const btn = document.getElementById("notifyBtn");

    if ("Notification" in window) {
        Notification.requestPermission().then(permission => {
            if (permission === "granted") {
                new Notification("Pawth", {body: "Welcome to Pawth! Reminders are enabled."});
                btn?.style.setProperty("display", "none");
            }
        });
    }
}

