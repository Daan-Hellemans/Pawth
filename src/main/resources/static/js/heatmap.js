const dayLabels = ['Sun','Mon','Tue','Wed','Thu','Fri','Sat'];

async function loadHeatmap() {
    try {
        let url = `/api/stats/distance-heatmap?userId=${userId}`;
        let res = await fetch(url);
        let heatmapData = await res.json();
        if (!Array.isArray(heatmapData) || heatmapData.length === 0) {
            alert('No data available');
            return;
        }
        drawHeatmap(heatmapData);
    } catch (err) {
        console.error('Error loading heatmap:', err);
    }
}

function drawHeatmap(heatmapData) {
    const weeks = heatmapData.length;
    const days = weeks > 0 ? heatmapData[0].length : 7;
    const weekLabels = Array.from({length: weeks}, (_, i) => `Week ${i+1}`);

    let matrixData = [];
    for (let w = 0; w < weeks; w++) {
        for (let d = 0; d < days; d++) {
            matrixData.push({
                x: dayLabels[d],
                y: weekLabels[w],
                v: Math.round(heatmapData[w][d] / 1000 * 100) / 100 // meters to km
            });
        }
    }
    const maxValue = Math.max(...matrixData.map(cell => cell.v), 1); // Always >= 1 to avoid NaN

    if (window.heatmapChart && typeof window.heatmapChart.destroy === 'function') {
        window.heatmapChart.destroy();
    }

    window.heatmapChart = new Chart(document.getElementById('heatmapChart'), {
        type: 'matrix',
        data: {
            datasets: [{
                label: 'Distance (km)',
                data: matrixData,
                backgroundColor(ctx) {
                    const val = ctx.dataset.data[ctx.dataIndex].v;
                    if (val === 0) return '#eee';
                    const lightness = 90 - 60 * (val / maxValue);
                    return `hsl(140,80%,${lightness}%)`;
                },
                borderColor: '#bbb',
                width: ({chart}) => (chart.chartArea || {}).width / days - 2,
                height: ({chart}) => (chart.chartArea || {}).height / weeks - 2
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                x: {
                    type: 'category',
                    labels: dayLabels,
                    title: { display: true, text: 'Day' }
                },
                y: {
                    type: 'category',
                    labels: weekLabels,
                    title: { display: true, text: 'Week' }
                }
            },
            plugins: {
                legend: { display: false },
                tooltip: {
                    callbacks: {
                        title: ctx => `Week: ${ctx[0].parsed.y}, Day: ${ctx[0].parsed.x}`,
                        label: ctx => `Distance: ${ctx.raw.v} km`
                    }
                }
            }
        }
    });
}

async function initHeatmapChart() {
    if (window.MatrixController && window.MatrixElement && window.Chart) {
        window.Chart.register(window.MatrixController, window.MatrixElement);
    }
    loadHeatmap();
};

window.initHeatmapChart = initHeatmapChart;