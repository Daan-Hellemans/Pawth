async function fetchParkVsStreet(userId) {
    const res = await fetch(`/api/stats/distance-park-street?userId=${userId}`);
    return await res.json();
}

function prepareChartData(data) {
    const labels = data.map(e => `Week ${e.week}`);
    const parkData = data.map(e => e.parkDistance);
    const streetData = data.map(e => e.streetDistance);
    return { labels, parkData, streetData };
}

let parkStreetChartInstance = null;

function renderParkVsStreetChart(labels, parkData, streetData) {
    const canvas = document.getElementById("parkStreetChart");
    const container = document.getElementById("chart-parkStreet");
    if (!canvas) return;

    // destroy previous chart if any
    if (parkStreetChartInstance) {
        parkStreetChartInstance.destroy();
        parkStreetChartInstance = null;
    }

    // no data case: show label, hide canvas via CSS class
    const hasData =
        labels.length &&
        (parkData.some(v => v > 0) || streetData.some(v => v > 0));

    if (!hasData) {
        if (container) container.classList.add("no-data-active");
        return;
    }
    if (container) container.classList.remove("no-data-active");

    parkStreetChartInstance = new Chart(canvas, {
        type: "bar",
        data: {
            labels,
            datasets: [
                {
                    label: "Park",
                    data: parkData,
                    backgroundColor: "rgba(120, 200, 120, 0.8)"
                },
                {
                    label: "Street",
                    data: streetData,
                    backgroundColor: "rgba(40, 100, 40, 0.8)"
                }
            ]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                title: { display: true, text: "Walking Distance: Park vs. Street" },
                legend: { position: "top" }
            },
            scales: {
                x: { stacked: true },
                y: {
                    stacked: true,
                    title: { display: true, text: "km" },
                    beginAtZero: true,
                    suggestedMax: 25
                }
            }
        }
    });
}

async function initParkStreetChart() {
    const raw = await fetchParkVsStreet(userId);
    const { labels, parkData, streetData } = prepareChartData(raw || []);
    renderParkVsStreetChart(labels, parkData, streetData);
}

window.initParkStreetChart = initParkStreetChart;
