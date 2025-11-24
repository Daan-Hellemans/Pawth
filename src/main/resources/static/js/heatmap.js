const userId = 9;
const startDate = '2025-01-01';
const endDate   = '2025-12-31';

async function loadData() {
    // TEMP: dummy data
    const data = [
        { userId: 9, date: '2025-01-01', totalDistanceMeters: 1500 },
        { userId: 9, date: '2025-01-02', totalDistanceMeters: 3200 },
        { userId: 9, date: '2025-01-03', totalDistanceMeters: 500 },
        { userId: 9, date: '2025-01-05', totalDistanceMeters: 4200 },
        { userId: 9, date: '2025-01-08', totalDistanceMeters: 2500 }
    ];

    // REAL API CALL (later):
    // const url = `/api/stats/distance-heatmap?userId=${userId}&startDate=${startDate}&endDate=${endDate}`;
    // const resp = await fetch(url);
    // const data = await resp.json();

    const sorted = data.sort((a, b) => a.date.localeCompare(b.date));
    const labels = sorted.map(d => d.date);
    const distancesKm = sorted.map(d => d.totalDistanceMeters / 1000.0);

    const ctx = document.getElementById('heatmapCanvas').getContext('2d');
    new Chart(ctx, {
        type: 'bar',
        data: {
            labels,
            datasets: [{
                label: 'Distance (km)',
                data: distancesKm,
                backgroundColor: 'rgba(75, 192, 192, 0.6)',
                borderColor: 'rgba(75, 192, 192, 1)',
                borderWidth: 1
            }]
        },
        options: {
            indexAxis: 'x',
            scales: {
                x: {
                    title: { display: true, text: 'Date' }
                },
                y: {
                    title: { display: true, text: 'Distance (km)' },
                    beginAtZero: true
                }
            }
        }
    });
}

window.addEventListener('DOMContentLoaded', loadData);
