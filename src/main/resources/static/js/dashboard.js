async function loadTabContent(tabId, url) {
    const container = document.getElementById(`${tabId}-content`);
    if (!container) return;

    try {
        const res = await fetch(url);

        if (!res.ok) {
            container.innerHTML = "<p class='text-danger'>Failed to load.</p>";
            return;
        }
        container.innerHTML = await res.text();

        if (tabId === "weather" && typeof initializeWeatherTab === "function") {
            initializeWeatherTab();
        }
    } catch (err) {
        console.error("Error loading tab:", err);
        container.innerHTML = "<p class='text-danger'>Error fetching data.</p>";
    }
}

document.addEventListener("DOMContentLoaded", () => {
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

document.addEventListener("click", event => {
    const link = event.target.closest(".pagination .page-link[data-page]");
    if (link) {
        event.preventDefault();
        const page = link.getAttribute("data-page");
        if (page !== null) loadTabContent("leaderboard", `/dashboard/leaderboard?page=${page}`).then();
    }
});