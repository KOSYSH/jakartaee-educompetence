'use strict';

for (const figure of document.querySelectorAll('[data-chart]')) {
    const canvas = figure.querySelector('canvas');
    if (!canvas || typeof Chart === 'undefined') {
        continue;
    }

    const points = Array.from(figure.querySelectorAll('tbody tr[data-value]'));
    const line = figure.dataset.chart !== 'distribution';
    const percentage = figure.dataset.chart === 'atteinte';
    const values = points.map(row => row.dataset.value === '' ? null : Number(row.dataset.value));
    const rail = '#dce3eb';
    new Chart(canvas, {
        type: line ? 'line' : 'bar',
        data: {
            labels: points.map(row => row.dataset.label),
            datasets: [{
                data: values,
                backgroundColor: line ? '#244870' : ['#8f392c', '#ad6145', '#527399', '#244870'],
                borderColor: '#244870',
                borderWidth: line ? 2 : 0,
                pointRadius: 3,
                tension: 0,
                maxBarThickness: 56
            }]
        },
        options: {
            animation: false,
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { display: false },
                tooltip: { callbacks: {
                    label: item => percentage
                        ? item.formattedValue + ' % (' + points[item.dataIndex].dataset.effectif + ')'
                        : item.formattedValue
                } }
            },
            scales: {
                x: { grid: { display: false }, ticks: { maxRotation: 0 } },
                y: {
                    beginAtZero: true,
                    max: percentage ? 100 : line ? 4 : undefined,
                    grid: { color: rail },
                    ticks: {
                        precision: 0,
                        callback: value => percentage ? value + ' %' : value
                    }
                }
            }
        }
    });
    canvas.parentElement.hidden = false;
    Chart.getChart(canvas).resize();
    figure.querySelector('details').removeAttribute('open');
}
