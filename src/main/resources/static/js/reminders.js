window.addEventListener('DOMContentLoaded', () => {
    if ("Notification" in window) {
        if (Notification.permission === "default") {
            Notification.requestPermission().then(permission => {
                if (permission === "granted") {
                    new Notification("Pawth", {body: "Welcome to Pawth! Reminders are enabled."});
                }
            });
        } else if (Notification.permission === "granted") {
            new Notification("Pawth", {body: "Welcome to Pawth! Reminders are enabled."});
        }
    }
});

function enableNotifications() {
    if ("Notification" in window) {
        Notification.requestPermission().then(permission => {
            if (permission === "granted") {
                new Notification("Pawth", {body: "Welcome to Pawth! Reminders are enabled."});
            }
        });
    }
}

let mac = "";

async function refreshData() {
    if (!mac) return;
    try {
        const res = await fetch(`/api/latest?mac=${encodeURIComponent(mac)}`);
        const card = document.querySelector(".card");

        if (!res.ok) {
            if (card) card.style.display = "none";
            console.warn("No data found for MAC:", mac);
            return;
        }

        const data = await res.json();
        if (!data) {
            if (card) card.style.display = "none";
            return;
        }

        if (card) card.style.display = "block";

        document.getElementById("temp").textContent =
            data.temperatureCelsius != null ? data.temperatureCelsius.toFixed(2) + " °C" : "-";
        document.getElementById("hum").textContent =
            data.humidityPercent != null ? data.humidityPercent.toFixed(2) + " %" : "-";
        document.getElementById("press").textContent =
            data.pressureHPa != null ? data.pressureHPa.toFixed(2) + " hPa" : "-";
        document.getElementById("gas").textContent =
            data.aqIndex != null ? data.aqIndex.toFixed(2) : "-";
        document.getElementById("uv").textContent =
            data.uvIndex != null ? data.uvIndex : "-";
        document.getElementById("time").textContent =
            data.timestamp != null ? new Date(data.timestamp).toLocaleString() : "-";

    } catch (e) {
        console.error("Failed to refresh data:", e);
        const card = document.querySelector(".card");
        if (card) card.style.display = "none";
    }
}

function setMac() {
    mac = document.getElementById("macInput").value.trim();
    refreshData();
}

setInterval(refreshData, 600000);