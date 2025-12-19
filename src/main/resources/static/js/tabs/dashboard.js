let weatherCoordinates = null;

async function loadTabContent(tabId, url) {
    const container = document.getElementById(`${tabId}-content`);
    if (!container) return;

    try {
        if (tabId === "weather" && weatherCoordinates) {
            const urlObj = new URL(url, window.location.origin);
            urlObj.searchParams.set("lat", weatherCoordinates.lat);
            urlObj.searchParams.set("lon", weatherCoordinates.lon);
            url = urlObj.toString();
        }

        const res = await fetch(url);

        if (!res.ok) {
            container.innerHTML = "<p class='text-danger'>Failed to load.</p>";
            return;
        }
        container.innerHTML = await res.text();

        if (tabId === "weather") {
            if (typeof initializeWeatherTab === "function") {
                initializeWeatherTab();
            }
            if (typeof initializeRegisterStationGps === "function") {
                initializeRegisterStationGps();
            }
        }

        if (tabId === "leaderboard") {
            initializeLeaderboardTab();
        }
    } catch (err) {
        console.error("Error loading tab:", err);
        container.innerHTML = "<p class='text-danger'>Error fetching data.</p>";
    }
}

document.addEventListener("DOMContentLoaded", () => {
    if (location.protocol === "http:")
        document.getElementById("https-warning").classList.remove("d-none");

    const tabList = document.querySelectorAll('#dashboardTabs button');
    tabList.forEach(triggerEl => {
        const tabTrigger = new bootstrap.Tab(triggerEl);

        triggerEl.addEventListener('click', event => {
            event.preventDefault();
            tabTrigger.show();
        });

        const errorAlert = document.querySelector('.alert-danger');
        if (errorAlert) {
            const weatherTab = document.getElementById('weather-tab');
            if (weatherTab) {
                bootstrap.Tab.getInstance(weatherTab)?.show();
            }
        }
    });

    document.getElementById("dashboardTabs").addEventListener("shown.bs.tab", event => {
        const tabId = event.target.id.replace("-tab", "");
        const urls = {
            weather: "/dashboard/weather",
            leaderboard: "/dashboard/leaderboard",
            badges: "/dashboard/badges"
        };
        loadTabContent(tabId, urls[tabId]).then();
    });

    loadTabContent("weather", "/dashboard/weather").then();
});