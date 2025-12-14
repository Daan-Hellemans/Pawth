let weeklyGoalChartInstance = null;

async function fetchWeeklyGoalChart(dogId) {
    const res = await fetch(`/api/stats/distance-goal?dogId=${dogId}`);
    return await res.json();
}

function renderWeeklyGoalChart(weeksArray) {
    const canvas = document.getElementById("distanceGoalChart");
    const container = document.getElementById("chart-goal");
    if (!canvas) {
        console.error("Canvas #distanceGoalChart not found.");
        return;
    }
    const ctx = canvas.getContext("2d");

    // Always destroy previous chart
    if (weeklyGoalChartInstance) {
        weeklyGoalChartInstance.destroy();
        weeklyGoalChartInstance = null;
    }

    const cleanWeeks = (weeksArray || []).filter(w =>
        w &&
        typeof w.week === "number" &&
        typeof w.year === "number"
    );

    // No data: show message, leave canvas empty
    if (!cleanWeeks.length) {
        console.warn("No weekly goal data for this dog.", weeksArray);
        if (container) container.classList.add("no-data");
        return;
    }

    // We have data: hide message
    if (container) container.classList.remove("no-data");

    const labels = cleanWeeks.map(week =>
        `Week ${week.week}/${week.year % 100}`
    );

    const base = cleanWeeks[0];

    let barData, goalValue, yLabel;
    if (base.goalType === "METERS") {
        barData = cleanWeeks.map(w => w.totalDistanceMeters / 1000);
        goalValue = base.goal / 1000;
        yLabel = "Distance (km)";
    } else if (base.goalType === "TIMES") {
        barData = cleanWeeks.map(w => w.walks);
        goalValue = base.goal;
        yLabel = "Number of Walks";
    } else if (base.goalType === "MINUTES") {
        barData = cleanWeeks.map(w => w.totalMinutes);
        goalValue = base.goal;
        yLabel = "Minutes Walked";
    } else {
        barData = cleanWeeks.map(w => w.totalDistanceMeters / 1000);
        goalValue = base.goal / 1000;
        yLabel = "Distance (km)";
    }

    weeklyGoalChartInstance = new Chart(ctx, {
        type: "bar",
        data: {
            labels,
            datasets: [
                {
                    label: yLabel,
                    data: barData,
                    backgroundColor: "rgba(120,200,120,0.5)",
                    borderColor: "rgba(120,200,120,1)",
                    borderWidth: 1
                },
                {
                    label: `Goal: ${goalValue} ${yLabel}`,
                    type: "line",
                    data: Array(labels.length).fill(goalValue),
                    borderColor: "rgba(60,179,113,0.9)",
                    borderWidth: 2,
                    borderDash: [6, 6],
                    pointRadius: 0,
                    fill: false
                }
            ]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                title: { display: true, text: "Weekly Progress vs. Goal" },
                legend: { position: "top" }
            },
            scales: {
                y: {
                    title: { display: true, text: yLabel },
                    beginAtZero: true,
                    suggestedMax: Math.max(...barData, goalValue) * 1.2
                }
            }
        }
    });
}

async function initGoalChart() {
    const dogSelect = document.getElementById("dog");
    if (!dogSelect) {
        console.error("No element with id='dog' found in the DOM.");
        return;
    }

    // Load chart for initially selected dog (if any)
    if (dogSelect.value) {
        const initialData = await fetchWeeklyGoalChart(dogSelect.value);
        console.log("Initial weekly data:", initialData);
        renderWeeklyGoalChart(initialData);
    }

    dogSelect.addEventListener("change", async function () {
        const dogId = this.value;
        if (!dogId) {
            // Clear the chart when nothing is selected
            renderWeeklyGoalChart([]);
            return;
        }

        const data = await fetchWeeklyGoalChart(dogId);
        console.log("Weekly data for dog", dogId, ":", data);
        renderWeeklyGoalChart(data);
    });
}

window.initGoalChart = initGoalChart;
