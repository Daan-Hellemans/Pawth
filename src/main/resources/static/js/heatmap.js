const dayLabels = ['Sun','Mon','Tue','Wed','Thu','Fri','Sat'];

async function loadHeatmap() {
    try {
        const url = `/api/stats/distance-heatmap?userId=${userId}`;
        const res = await fetch(url);
        const heatmapData = await res.json();
        drawHeatmap(heatmapData);
    } catch (err) {
        console.error('Error loading heatmap:', err);
    }
}

// keep only the last 4 weeks (28 days) worth of rows
function limitToLast4Weeks(heatmapData) {
    const MAX_WEEKS = 4;
    if (!Array.isArray(heatmapData)) return [];
    if (heatmapData.length <= MAX_WEEKS) return heatmapData;
    return heatmapData.slice(-MAX_WEEKS);
}

function drawHeatmap(heatmapData) {
    const container = document.getElementById('chart-heatmap');

    // Filter to last 4 weeks
    heatmapData = limitToLast4Weeks(heatmapData || []);

    const weeks = heatmapData.length;

    // If no weeks or all zeros -> show no-data state
    const hasNonZero = weeks > 0 &&
        heatmapData.some(week => Array.isArray(week) && week.some(v => v > 0));

    if (window.heatmapChart && typeof window.heatmapChart.destroy === 'function') {
        window.heatmapChart.destroy();
        window.heatmapChart = null;
    }

    if (!hasNonZero) {
        if (container) container.classList.add('no-data-active');
        return;
    }
    if (container) container.classList.remove('no-data-active');

    const days = heatmapData[0].length || 7;
    const weekLabels = Array.from({ length: weeks }, (_, i) => `Week ${i + 1}`);

    const matrixData = [];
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
                    return `hsl(184,22%,${lightness}%)`;
                },
                borderColor: '#bbb',
                width: ({ chart }) => (chart.chartArea || {}).width / days,
                height: ({ chart }) => (chart.chartArea || {}).height / weeks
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
                    ticks: { padding: 6 }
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
}

window.initHeatmapChart = initHeatmapChart;
