//TODO: get mac address/weather station identifier from user account
function initializeWeatherTab() {
    const uidInput = document.getElementById("deviceUidInput");
    const card = document.getElementById("weatherCard");

    if (!uidInput || !card) {
        console.warn("Weather tab elements not found");
        return;
    }

    async function refreshData(deviceUid) {
        if (!deviceUid) return;

        try {
            const res = await fetch(`/api/latest?deviceUid=${encodeURIComponent(deviceUid)}`);
            if (!res.ok) {
                card.style.display = "none";
                return;
            }

            const data = await res.json();
            if (!data) {
                card.style.display = "none";
                return;
            }

            card.style.display = "block";
            document.getElementById("temp").textContent = `${data.temperatureCelsius?.toFixed(2)} °C`;
            document.getElementById("hum").textContent = `${data.humidityPercent?.toFixed(2)} %`;
            document.getElementById("press").textContent = `${data.pressureHPa?.toFixed(2)} hPa`;
            document.getElementById("gas").textContent = data.aqIndex?.toFixed(2);
            document.getElementById("uv").textContent = data.uvIndex;
            document.getElementById("time").textContent = new Date(data.timestamp).toLocaleString();

        } catch (err) {
            console.error("Error fetching weather:", err);
            card.style.display = "none";
        }
    }

    // AUTO-LOAD weather for the user
    refreshData(uidInput.value.trim());
}

window.initializeWeatherTab = initializeWeatherTab;
