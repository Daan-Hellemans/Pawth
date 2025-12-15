let weatherChartInstance = null;

async function fetchWeatherDistanceData(userId) {
    try {
        const url = `/api/stats/weather-vs-distance?userId=${userId}`;
        const res = await fetch(url);
        return await res.json();
    } catch (err) {
        console.error("Error fetching weather-distance data:", err);
        return [];
    }
}

function renderWeatherDistanceChart(data) {
    const canvas = document.getElementById("weatherDistanceChart");
    const container = document.getElementById("chart-weather");
    if (!canvas) {
        console.error("Canvas #weatherDistanceChart not found.");
        return;
    }

    // Always destroy previous chart
    if (weatherChartInstance) {
        weatherChartInstance.destroy();
        weatherChartInstance = null;
    }

    const cleanData = (data || []).filter(d =>
        d &&
        typeof d.day === "string" &&
        typeof d.totalDistanceKm === "number" &&
        typeof d.temperatureC === "number" &&
        typeof d.humidityPercent === "number"
    );

    const hasData = cleanData.length > 0 &&
        cleanData.some(d => d.totalDistanceKm > 0);

    if (!hasData) {
        if (container) container.classList.add("no-data-active");
        return;
    }
    if (container) container.classList.remove("no-data-active");

    const labels = cleanData.map(d => d.day);
    const distances = cleanData.map(d => d.totalDistanceKm);
    const temperatures = cleanData.map(d => d.temperatureC);
    const humidities = cleanData.map(d => d.humidityPercent);

    weatherChartInstance = new Chart(canvas, {
        type: "bar",
        data: {
            labels,
            datasets: [
                {
                    type: "bar",
                    label: "Distance (km)",
                    data: distances,
                    yAxisID: "y2",
                    backgroundColor: "rgb(78,119,122)",
                    borderColor: "rgb(115,174,179)",
                    borderWidth: 1,
                    order: 2
                },
                {
                    type: "line",
                    label: "Temperature (°C)",
                    data: temperatures,
                    yAxisID: "y1",
                    borderColor: "rgb(83,227,165)",
                    backgroundColor: "transparent",
                    tension: 0.2,
                    pointRadius: 3,
                    fill: false,
                    order: 1
                },
                {
                    type: "line",
                    label: "Humidity (%)",
                    data: humidities,
                    yAxisID: "y1",
                    borderColor: "#09d880",
                    backgroundColor: "transparent",
                    borderDash: [6, 6],
                    tension: 0.2,
                    pointRadius: 3,
                    fill: false,
                    order: 1
                }
            ]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                title: {
                    display: true,
                    text: "Weather vs. Walking Distance"
                },
                legend: { position: "top" }
            },
            scales: {
                y1: {
                    type: "linear",
                    position: "left",
                    title: { display: true, text: "Temp (°C) / Humidity (%)" },
                    min: 10,
                    max: 80
                },
                y2: {
                    type: "linear",
                    position: "right",
                    title: { display: true, text: "Distance (km)" },
                    min: 0,
                    max: 3
                }
            }
        }
    });
}

async function initWeatherChart() {
    try {
        const data = await fetchWeatherDistanceData(userId);
        renderWeatherDistanceChart(data);
    } catch (err) {
        console.error(err);
    }
}

window.initWeatherChart = initWeatherChart;
