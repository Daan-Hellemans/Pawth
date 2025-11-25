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

function renderParkVsStreetChart(labels, parkData, streetData) {
    new Chart(document.getElementById("parkStreetChart"), {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [
                {
                    label: "Park",
                    data: parkData,
                    backgroundColor: "rgba(120, 200, 120, 0.8)",
                },
                {
                    label: "Street",
                    data: streetData,
                    backgroundColor: "rgba(40, 100, 40, 0.8)",
                }
            ]
        },
        options: {
            plugins: {
                title: { display: true, text: "Walking Distance: Park vs. Street" },
                legend: { position: 'top' }
            },
            responsive: true,
            scales: {
                x: { stacked: true },
                y: {
                    stacked: true,
                    title: { display: true, text: "km" },
                    beginAtZero: true,
                    suggestedMax: 25 // Adjust based on your data
                }
            }
        }
    });
}

document.addEventListener("DOMContentLoaded", async () => {
    const userId = 8; // get dynamically as needed
    const data = await fetchParkVsStreet(userId);
    const { labels, parkData, streetData } = prepareChartData(data);
    renderParkVsStreetChart(labels, parkData, streetData);
});
