function initializeWeatherTab() {
    const uidInput = document.getElementById("deviceUidInput");
    const card = document.getElementById("weatherCard");
    const activationForm = document.getElementById("weatherActivationForm");

    if (activationForm) {
        activationForm.addEventListener("submit", async (e) => {
            e.preventDefault();

            const formData = new FormData(activationForm);
            const container = document.getElementById("weather-content");

            try {
                const res = await fetch(activationForm.action, {
                    method: "POST",
                    body: formData,
                });

                if (res.ok) {
                    const html = await res.text();
                    container.innerHTML = html;

                    initializeWeatherTab();
                } else {
                    container.innerHTML = "<p class='text-danger'>Failed to activate. Please try again.</p>";
                }
            } catch (err) {
                console.error("Activation failed:", err);
                container.innerHTML = "<p class='text-danger'>An error occurred. Please try again.</p>";
            }
        });
        return;
    }

    if (!uidInput || !card) return;

    async function refresh(deviceUid) {
        if (!deviceUid) return;

        try {
            const res = await fetch(`/api/latest?deviceUid=${encodeURIComponent(deviceUid)}`);

            if (!res.ok) {
                card.style.display = "none";
                return;
            }

            const data = await res.json();
            card.style.display = "block";

            document.getElementById("temp").textContent = `${data.temperatureCelsius.toFixed(2)} °C`;
            document.getElementById("hum").textContent = `${data.humidityPercent.toFixed(2)} %`;
            document.getElementById("press").textContent = `${data.pressureHPa.toFixed(2)} hPa`;
            document.getElementById("gas").textContent = data.aqIndex;
            document.getElementById("uv").textContent = data.uvIndex;
            document.getElementById("time").textContent = new Date(data.timestamp).toLocaleString();

        } catch (err) {
            console.error("Weather fetch failed:", err);
            card.style.display = "none";
        }
    }

    refresh(uidInput.value.trim());
}

window.initializeWeatherTab = initializeWeatherTab;