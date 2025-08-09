const ctx = document.getElementById('tempChart').getContext('2d');
const loadingSpinner = document.getElementById('loading');
const weatherInfo = document.getElementById('weatherInfo');
const tempChartCanvas = document.getElementById('tempChart');

let myChart = new Chart(ctx, {
    type: 'line',
    data: {
        labels: [],
        datasets: [{
            label: 'Temperature (°C)',
            data: [],
            borderColor: '#4e73df',
            backgroundColor: 'rgba(78, 115, 223, 0.2)',
            borderWidth: 2,
            tension: 0.4,
            pointRadius: 5,
            pointBackgroundColor: '#4e73df'
        }]
    },
    options: {
        responsive: true,
        animation: {
            duration: 1200,
            easing: 'easeInOutQuart'
        },
        plugins: {
            legend: { labels: { color: '#333' } }
        },
        scales: {
            x: { title: { display: true, text: 'Time (HH:mm)' } },
            y: { title: { display: true, text: 'Temperature (°C)' } }
        }
    }
});

document.getElementById('searchBtn').addEventListener('click', () => {
    const city = document.getElementById('cityInput').value.trim();
    if (city) {
        weatherInfo.classList.remove('show');
        loadingSpinner.classList.remove('hidden');

        fetch(`/weather?city=${city}`)
            .then(res => res.json())
            .then(data => {
                document.getElementById('cityName').textContent = data.city;

                const labels = data.hourlyData.map(item =>
                    new Date(item.time).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
                );

                const temps = data.hourlyData.map(item => item.temperature);

                myChart.data.labels = labels;
                myChart.data.datasets[0].data = temps;
                myChart.data.datasets[0].label = `Forecast Temperature in ${data.city} (°C)`;
                myChart.update();

                setTimeout(() => {
                    weatherInfo.classList.add('show');
                }, 200);
            })
            .catch(err => {
                console.error(err);
                alert("Error fetching weather data. Please try again.");
            })
            .finally(() => {
                loadingSpinner.classList.add('hidden');
            });
    }
});
