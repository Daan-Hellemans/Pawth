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

    const days = 7; // always 7 days per week
    const weekLabels = Array.from({ length: weeks }, (_, i) => `Week ${i + 1}`);

    const matrixData = [];
    for (let w = 0; w < weeks; w++) {
        for (let d = 0; d < days; d++) {
            matrixData.push({
                x: dayLabels[d],
                y: weekLabels[w],
                v: Math.round((heatmapData[w][d] || 0) / 1000 * 100) / 100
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
                    if (val === 0) return '#e5e7eb';
                    const lightness = 85 - 50 * (val / maxValue);
                    return `hsl(184, 35%, ${lightness}%)`;
                },
                borderColor: '#d1d5db',
                borderWidth: 1,
                width: ({ chart }) => {
                    const area = chart.chartArea || {};
                    return (area.width || 700) / days - 2;
                },
                height: ({ chart }) => {
                    const area = chart.chartArea || {};
                    return (area.height || 400) / weeks - 2;
                }
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            layout: {
                padding: {
                    top: 10,
                    bottom: 10,
                    left: 10,
                    right: 10
                }
            },
            scales: {
                x: {
                    type: 'category',
                    labels: dayLabels,
                    position: 'bottom',
                    offset: true,
                    grid: {
                        display: false
                    },
                    ticks: {
                        padding: 5,
                        font: {
                            size: 12,
                            weight: 'bold'
                        }
                    },
                    title: {
                        display: true,
                        text: 'Day of Week',
                        font: {
                            size: 13,
                            weight: 'bold'
                        }
                    }
                },
                y: {
                    type: 'category',
                    labels: weekLabels,
                    offset: true,
                    reverse: true,
                    grid: {
                        display: false
                    },
                    ticks: {
                        padding: 5,
                        font: {
                            size: 12
                        }
                    },
                    title: {
                        display: true,
                        text: 'Week',
                        font: {
                            size: 13,
                            weight: 'bold'
                        }
                    }
                }
            },
            plugins: {
                legend: {
                    display: false
                },
                tooltip: {
                    callbacks: {
                        label: ctx => `Distance: ${ctx.raw.v} km`
                    }
                },
                title: {
                    display: true,
                    text: 'Distance Heatmap (Last 4 Weeks)',
                    font: {
                        size: 16,
                        weight: 'bold'
                    },
                    padding: {
                        top: 10,
                        bottom: 20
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
}

window.initHeatmapChart = initHeatmapChart;
