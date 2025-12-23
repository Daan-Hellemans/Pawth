document.addEventListener("DOMContentLoaded", function () {

    const usersLabels = usersRecords.map(r =>
        new Date(r.capturedOn).toLocaleDateString()
    ).reverse();
    const usersData = usersRecords.map(r => r.usersAmount).reverse();

    new Chart(document.getElementById('usersChart'), {
        type: 'line',
        data: {
            labels: usersLabels,
            datasets: [{
                label: 'Total users',
                data: usersData,
                fill: false,
                tension: 0.3
            }]
        },
        options: {
            scales: {
                y: {
                    beginAtZero: true
                }
            }
        }
    });


    const activityLabels = activityRecords.map(r =>
        new Date(r.capturedOn).toLocaleString()
    ).reverse();
    const activityData = activityRecords.map(r => r.usersAmount).reverse();

    new Chart(document.getElementById('activityChart'), {
        type: 'bar',
        data: {
            labels: activityLabels,
            datasets: [{
                label: 'Active users',
                data: activityData
            }]
        },
        options: {
            scales: {
                y: {
                    beginAtZero: true
                }
            }
        }
    });

});