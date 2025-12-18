function initializeWeatherTab() {
    const container = document.getElementById("weather-content");
    const uidInput = document.getElementById("deviceUidInput");
    const card = document.getElementById("weatherCard");
    const activationForm = document.getElementById("weatherActivationForm");
    const timezoneInput = document.getElementById("userTimezoneInput");
    const userTimezone = timezoneInput ? timezoneInput.value : undefined;

    if (activationForm && !uidInput) {
        sendLocationOnce();
    }

    const activateBtn = document.getElementById("openActivationFormBtn");
    if (activateBtn) {
        activateBtn.addEventListener("click", async () => {
            try {
                const res = await fetch("/dashboard/weather", {
                    headers: { "X-Requested-With": "XMLHttpRequest" }
                });

                if (res.ok) {
                    container.innerHTML = await res.text();
                    initializeWeatherTab();
                    if (typeof initializeRegisterStationGps === "function") {
                        initializeRegisterStationGps();
                    }
                }
            } catch (e) {
                console.error("Failed to load activation form", e);
            }
        });
    }

    if (activationForm) {
        activationForm.addEventListener("submit", async (e) => {
            e.preventDefault();

            try {
                const res = await fetch(activationForm.action, {
                    method: "POST",
                    body: new FormData(activationForm)
                });

                if (res.ok) {
                    container.innerHTML = await res.text();
                    initializeWeatherTab();
                }
            } catch (err) {
                console.error("Activation failed:", err);
            }
        });
    }

    if (uidInput && card) {
        refreshWeather(uidInput.value.trim(), userTimezone).then();
    }
}

let locationSent = false;

function sendLocationOnce() {
    if (locationSent) return;
    if (!navigator.geolocation) return;

    locationSent = true;

    navigator.geolocation.getCurrentPosition(async pos => {
        const url = new URL("/dashboard/weather", window.location.origin);
        url.searchParams.set("lat", pos.coords.latitude);
        url.searchParams.set("lon", pos.coords.longitude);

        try {
            const res = await fetch(url, {
                headers: { "X-Requested-With": "XMLHttpRequest" }
            });

            if (res.ok) {
                const content = await res.text();
                document.getElementById("weather-content").innerHTML = content;

                if (content.includes('id="weatherCard"')) {
                    if (typeof weatherCoordinates !== 'undefined') {
                        weatherCoordinates = {
                            lat: pos.coords.latitude,
                            lon: pos.coords.longitude
                        };
                    }
                }

                initializeWeatherTab();
            }
        } catch (e) {
            console.warn("Location send failed", e);
        }
    });
}

async function refreshWeather(deviceUid, userTimezone) {
    if (!deviceUid) return;

    try {
        const res = await fetch(`/dashboard/latest?deviceUid=${encodeURIComponent(deviceUid)}`);
        if (!res.ok) return;

        const data = await res.json();

        document.getElementById("weatherCard").style.display = "block";
        document.getElementById("temp").textContent = `${data.temperatureCelsius.toFixed(2)} °C`;
        document.getElementById("hum").textContent = `${data.humidityPercent.toFixed(2)} %`;
        document.getElementById("press").textContent = `${data.pressureHPa.toFixed(0)} hPa`;
        document.getElementById("gas").textContent = data.aqLabel;
        document.getElementById("gas").title = `AQI ${data.aqIndex}`;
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

    } catch (e) {
        console.error("Weather fetch failed", e);
    }
}

window.initializeWeatherTab = initializeWeatherTab;