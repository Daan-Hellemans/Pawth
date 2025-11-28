document.addEventListener('DOMContentLoaded', () => {
    const containers = document.querySelectorAll('.chart-container');
    const buttons = document.querySelectorAll('#chart-buttons button');

    const initialized = {
        heatmap: false,
        weather: false,
        parkStreet: false,
        goal: false,
        conditions: false
    };

    function showChart(name) {
        containers.forEach(c => c.classList.remove('active'));

        const container = document.getElementById('chart-' + name);
        if (container) {
            container.classList.add('active');
        }

        if(!initialized[name]) {
            initialized[name] = true;
            if(name === 'heatmap' && window.initHeatmapChart) {
                window.initHeatmapChart();
            } else if (name === 'weather' && window.initWeatherChart) {
                window.initWeatherChart();
            } else if (name === 'parkStreet' && window.initParkStreetChart) {
                window.initParkStreetChart();
            } else if (name === 'goal' && window.initGoalChart) {
                window.initGoalChart();
            } else if (name === 'conditions' && window.initConditionChart) {
                window.initConditionChart();
            }
        }
    }

    buttons.forEach(btn => {
        btn.addEventListener('click', () => {
            const name = btn.getAttribute('data-chart');
            showChart(name);
        });
    });
})