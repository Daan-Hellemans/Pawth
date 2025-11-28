const dayLabels = ['Sun','Mon','Tue','Wed','Thu','Fri','Sat'];

async function loadHeatmap() {
    try {
        let url = `/api/stats/distance-heatmap?userId=${userId}`;
        let res = await fetch(url);
        let heatmapData = await res.json();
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
                v: Math.round(heatmapData[w][d] / 1000 * 100) / 100
            });
        }
    }
    const maxValue = Math.max(...matrixData.map(cell => cell.v), 1);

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
                width: ({chart}) => (chart.chartArea || {}).width / days ,
                height: ({chart}) => (chart.chartArea || {}).height / weeks
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                x: {
                    type: 'category',
                    labels: dayLabels,
                    title: { display: true, text: 'Day' },
                    ticks: { padding: 15 }
                },
                y: {
                    type: 'category',
                    labels: weekLabels,
                    title: { display: true, text: 'Week' },
                    ticks: {padding: 6}
                }
            },
            plugins: {
                legend: { display: false },
                tooltip: {
                    callbacks: {
                        title: ctx => `Week: ${ctx[0].parsed.y}, Day: ${ctx[0].parsed.x}`,
                        label: ctx => `Distance: ${ctx.raw.v} km`
                    }
                },
                title: {
                    text: 'Distance Heatmap',
                    display: true,
                    padding: 20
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