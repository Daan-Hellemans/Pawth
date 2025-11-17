//TODO: get mac address/weather station identifier from user account
function initializeWeatherTab() {
    const btn = document.getElementById("loadBtn");
    const macInput = document.getElementById("macInput");
    const card = document.getElementById("weatherCard");

    if (!btn || !macInput || !card) {
        console.warn("Weather tab elements not found");
        return;
    }

    //async function refreshData(deviceUid) {
    //     if (!deviceUid) return;
    async function refreshData(mac) {
        if (!mac) return;
        try {
            //const res = await fetch(`/api/latest?deviceUid=${encodeURIComponent(deviceUid)}`);
            const res = await fetch(`/api/latest?mac=${encodeURIComponent(mac)}`);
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

    btn.replaceWith(btn.cloneNode(true));
    const newBtn = document.getElementById("loadBtn");

    newBtn.addEventListener("click", () => {
        refreshData(macInput.value.trim());
    });

    //auto-load default MAC on first appearance
    refreshData(macInput.value.trim());
}

window.initializeWeatherTab = initializeWeatherTab;