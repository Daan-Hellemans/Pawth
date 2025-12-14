async function fetchWalkConditionCounts(userId) {
    const res = await fetch(`/api/stats/conditions-count?userId=${userId}`);
    return await res.json();
}

function renderWalkConditionPieChart(data) {
    const labelMap = {
        "EXCELLENT": "Excellent",
        "ACCEPTABLE": "Acceptable",
        "NOT_OPTIMAL": "Not optimal"
    };
    const colorMap = {
        "EXCELLENT": "rgba(200,255,200,0.9)",
        "ACCEPTABLE": "rgba(150,230,150,1)",
        "NOT_OPTIMAL": "rgba(100,200,100,1)"
    };

    const labels = data.map(d => labelMap[d.condition]);
    const counts = data.map(d => d.count);
    const backgroundColors = data.map(d => colorMap[d.condition]);

    new Chart(document.getElementById('conditionCountChart'), {
        type: 'pie',
        data: {
            labels: labels,
            datasets: [{
                data: counts,
                backgroundColor: backgroundColors,
                borderWidth: 1,
                borderColor: "white"
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                title: { display: true, text: "Distribution of Walk Conditions" },
                legend: { position: 'bottom', labels: { boxWidth: 24 } }
            }
        }
    });
}

async function initConditionChart() {
    const container = document.getElementById('chart-conditions'); // div that wraps the canvas + optional message
    const data = await fetchWalkConditionCounts(userId);

    const cleanData = (data || []).filter(d =>
        d &&
        typeof d.count === "number" &&
        d.count > 0 &&
        d.condition
    );

    if (!cleanData.length) {
        // optional: if you follow the .no-data pattern from earlier
        if (container) container.classList.add('no-data');
        return; // nothing to draw
    }

    if (container) container.classList.remove('no-data');
    renderWalkConditionPieChart(cleanData);
};

window.initConditionChart = initConditionChart;