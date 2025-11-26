let weeklyGoalChartInstance = null; // for reusing or updating Chart

async function fetchWeeklyGoalChart(dogId) {
    const res = await fetch(`/api/stats/distance-goal?dogId=${dogId}`);
    return await res.json();
}

function renderWeeklyGoalChart(weeksArray) {
    if (!Array.isArray(weeksArray) || weeksArray.length === 0) {
        console.error("API did not return an array or it's empty:", weeksArray);
        return;
    }

    const labels = weeksArray.map(week =>
        `Week ${week.week}/${week.year % 100}`
    );

    // Use first week's goalType & goal for chart. Adjust if these can differ by week.
    const base = weeksArray[0];

    let barData, goalValue, yLabel;
    if (base.goalType === 'METERS') {
        barData = weeksArray.map(w => w.totalDistanceMeters / 1000);
        goalValue = base.goal / 1000;
        yLabel = 'Distance (km)';
    } else if (base.goalType === 'TIMES') {
        barData = weeksArray.map(w => w.walks);
        goalValue = base.goal;
        yLabel = 'Number of Walks';
    } else if (base.goalType === 'MINUTES') {
        barData = weeksArray.map(w => w.totalMinutes);
        goalValue = base.goal;
        yLabel = 'Minutes Walked';
    } else {
        barData = weeksArray.map(w => w.totalDistanceMeters / 1000);
        goalValue = base.goal / 1000;
        yLabel = 'Distance (km)';
    }

    const ctx = document.getElementById("distanceGoalChart").getContext('2d');

    if (weeklyGoalChartInstance) {
        weeklyGoalChartInstance.destroy();
    }

    weeklyGoalChartInstance = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [
                {
                    label: yLabel,
                    data: barData,
                    backgroundColor: "rgba(120,200,120,0.5)",
                    borderColor: "rgba(120,200,120,1)",
                    borderWidth: 1,
                },
                {
                    label: `Goal: ${goalValue} ${yLabel}`,
                    type: 'line',
                    data: Array(labels.length).fill(goalValue),
                    borderColor: "rgba(60,179,113,0.9)",
                    borderWidth: 2,
                    borderDash: [6, 6],
                    pointRadius: 0,
                    fill: false,
                }
            ]
        },
        options: {
            plugins: {
                title: { display: true, text: "Weekly Progress vs. Goal" },
                legend: { position: 'top' }
            },
            responsive: true,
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


// Wait for DOM content to be loaded
document.addEventListener("DOMContentLoaded", function () {
    const dogSelect = document.getElementById("dog");
    if (dogSelect) {
        dogSelect.addEventListener("change", async function () {
            const dogId = this.value;
            if (dogId) {
                const data = await fetchWeeklyGoalChart(dogId);
                renderWeeklyGoalChart(data);
            }
        });
    } else {
        console.error("No element with id='dog' found in the DOM.");
    }
});
