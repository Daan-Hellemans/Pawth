function initializeWeatherTab() {
    const uidInput = document.getElementById("deviceUidInput");
    const card = document.getElementById("weatherCard");
    const activationForm = document.getElementById("weatherActivationForm");
    const timezoneInput = document.getElementById("userTimezoneInput");
    const userTimezone = timezoneInput ? timezoneInput.value : undefined;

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
                    container.innerHTML = await res.text();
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
            const res = await fetch(`/dashboard/latest?deviceUid=${encodeURIComponent(deviceUid)}`);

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
            const date = new Date(data.timestamp);
            try {
                const utcDate = data.timestamp.endsWith('Z')
                    ? new Date(data.timestamp)
                    : new Date(data.timestamp + 'Z');

                document.getElementById("time").textContent = utcDate.toLocaleString(undefined, {
                    timeZone: userTimezone,
                    dateStyle: 'medium',
                    timeStyle: 'medium'
                });
            } catch (e) {
                document.getElementById("time").textContent = date.toLocaleString();
            }

        } catch (err) {
            console.error("Weather fetch failed:", err);
            card.style.display = "none";
        }
    }

    refresh(uidInput.value.trim()).then();
}

window.initializeWeatherTab = initializeWeatherTab;