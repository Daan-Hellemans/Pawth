async function fetchWeatherDistanceData(userId) {
    try {
        let url = `/api/stats/weather-vs-distance?userId=${userId}`;
        let res = await fetch(url);
        let data = await res.json();
        return data;
    } catch (err) {
        console.error('Error loading heatmap:', err)
        return [];
    }
}

function renderWeatherDistanceChart(data) {
    const labels = data.map(d => d.day);
    const distances = data.map(d => d.totalDistanceKm);
    const temperatures = data.map(d => d.temperatureC);
    const humidities = data.map(d => d.humidityPercent);

    new Chart(document.getElementById('weatherDistanceChart'), {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [
                {
                    type: 'bar',
                    label: 'Distance (km)',
                    data: distances,
                    yAxisID: 'y2',
                    backgroundColor: 'rgba(60,179,113,0.4)',
                    borderColor: 'rgba(60,179,113,1)',
                    borderWidth: 1,
                },
                {
                    type: 'line',
                    label: 'Temperature (°C)',
                    data: temperatures,
                    yAxisID: 'y1',
                    borderColor: 'darkgreen',
                    backgroundColor: 'transparent',
                    tension: 0.2,
                    pointRadius: 3,
                    fill: false,
                },
                {
                    type: 'line',
                    label: 'Humidity (%)',
                    data: humidities,
                    yAxisID: 'y1',
                    borderColor: 'lightgreen',
                    backgroundColor: 'transparent',
                    borderDash: [6, 6],
                    tension: 0.2,
                    pointRadius: 3,
                    fill: false,
                }
            ]
        },
        options: {
            responsive: true,
            plugins: {
                title: {
                    display: true,
                    text: 'Weather vs. Walking Distance'
                },
                legend: { position: 'top' }
            },
            scales: {
                y1: {
                    type: 'linear',
                    position: 'left',
                    title: { display: true, text: 'Temp (°C) / Humidity (%)' },
                    min: 10,
                    max: 80
                },
                y2: {
                    type: 'linear',
                    position: 'right',
                    title: { display: true, text: 'Distance (km)' },
                    min: 0,
                    max: 3
                }
            }
        }
    });
}

async function initWeatherChart() {
    fetchWeatherDistanceData(userId)
        .then(data => {
            if (Array.isArray(data)) {
                renderWeatherDistanceChart(data);
            } else {
                throw new Error("Data is not an array!");
            }
        })
        .catch(err => {
            console.error(err);
            const canvas = document.getElementById('weatherDistanceChart');
            if (canvas) {
                const ctx = canvas.getContext('2d');
                ctx.font = "20px Arial";
                ctx.fillStyle = "red";
                ctx.fillText("Error loading weather/distance data.", 10, 50);
            }
        });
};

window.initWeatherChart = initWeatherChart;