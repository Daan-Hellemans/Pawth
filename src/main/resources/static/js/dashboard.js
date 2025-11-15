async function loadTabContent(tabId, url) {
    const container = document.getElementById(`${tabId}-content`);
    if (!container) return;

    try {
        const res = await fetch(url);
        if (res.ok) {
            container.innerHTML = await res.text();

            if (tabId === 'weather' && typeof initializeWeatherTab === 'function') {
                initializeWeatherTab();
            }
        } else {
            container.innerHTML = "<p class='text-danger'>Failed to load.</p>";
        }
    } catch (err) {
        console.error("Error loading tab:", err);
        container.innerHTML = "<p class='text-danger'>Error fetching data.</p>";
    }
}

//tab behaviour
document.addEventListener("DOMContentLoaded", () => {
    const tabList = document.querySelectorAll('#dashboardTabs button');
    tabList.forEach(triggerEl => {
        const tabTrigger = new bootstrap.Tab(triggerEl);

        // When tab is clicked, manually trigger the Bootstrap show()
        triggerEl.addEventListener('click', event => {
            event.preventDefault();
            tabTrigger.show();
        });
    });

    //tab active -> get its content
    document.getElementById("dashboardTabs").addEventListener("shown.bs.tab", event => {
        const tabId = event.target.id.replace("-tab", "");
        const urls = {
            weather: "/dashboard/weather",
            leaderboard: "/dashboard/leaderboard",
            badges: "/dashboard/badges"
        };
        loadTabContent(tabId, urls[tabId]);
    });

    //default tab
    loadTabContent("weather", "/dashboard/weather");
});
