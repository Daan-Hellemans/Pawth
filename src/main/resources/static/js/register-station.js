function initializeRegisterStationGps() {
    const useGpsBtn = document.getElementById('useGpsBtn');
    const gpsStatus = document.getElementById('gpsStatus');
    const latitudeInput = document.getElementById('latitude');
    const longitudeInput = document.getElementById('longitude');
    const form = document.getElementById('weatherActivationForm');

    if (form) {
        form.addEventListener('submit', async (e) => {
            e.preventDefault();

            const formData = new FormData(form);
            const csrfToken = form.querySelector('input[name="_csrf"]')?.value;

            try {
                const response = await fetch(form.action, {
                    method: 'POST',
                    headers: csrfToken ? {
                        'X-CSRF-TOKEN': csrfToken
                    } : {},
                    body: formData
                });

                const html = await response.text();
                const weatherContent = document.getElementById('weather-content');
                if (weatherContent) {
                    weatherContent.innerHTML = html;
                    initializeRegisterStationGps();
                    if (typeof initializeWeatherTab === 'function') {
                        initializeWeatherTab();
                    }
                }
            } catch (error) {
                console.error('Error submitting form:', error);
            }
        });
    }

    if (!useGpsBtn) return;

    if (!navigator.geolocation) {
        useGpsBtn.disabled = true;
        useGpsBtn.textContent = 'GPS Not Available';
        useGpsBtn.classList.add('btn-secondary');
        return;
    }

    useGpsBtn.addEventListener('click', () => {
        useGpsBtn.disabled = true;

        if (gpsStatus) {
            gpsStatus.style.display = 'block';
            gpsStatus.textContent = 'Getting location... Please allow GPS access.';
            gpsStatus.classList.remove('text-danger');
        }

        navigator.geolocation.getCurrentPosition(
            (position) => {
                latitudeInput.value = position.coords.latitude.toFixed(5);
                longitudeInput.value = position.coords.longitude.toFixed(5);

                if (gpsStatus) {
                    gpsStatus.textContent = 'Location acquired';
                    setTimeout(() => gpsStatus.style.display = 'none', 2000);
                }
                useGpsBtn.disabled = false;
            },
            (error) => {
                if (gpsStatus) {
                    gpsStatus.textContent = error.message;
                    gpsStatus.classList.add('text-danger');
                }
                useGpsBtn.disabled = false;
            }
        );
    });
}
