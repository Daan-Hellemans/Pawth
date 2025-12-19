document.addEventListener('DOMContentLoaded', () => {
    if (location.protocol === "http:")
        document.getElementById("https-warning").classList.remove("d-none");

    const form = document.getElementById('distance-form');
    const startLatInput = document.getElementById('startLatitude');
    const startLngInput = document.getElementById('startLongitude');

    if (!form || !startLatInput || !startLngInput) return;

    form.addEventListener('submit', (e) => {
        e.preventDefault(); // wait for geolocation

        if (!navigator.geolocation) {
            alert("Geolocation is not supported by your browser.");
            form.submit(); // fallback: submit without coords
            return;
        }

        navigator.geolocation.getCurrentPosition(
            (pos) => {
                startLatInput.value = pos.coords.latitude;
                startLngInput.value = pos.coords.longitude;
                form.submit(); // now submit with filled coords
            },
            (err) => {
                console.error("Geolocation error:", err);
                alert("Could not get your location. Using default start point.");
                form.submit(); // fallback
            }
        );
    });
});