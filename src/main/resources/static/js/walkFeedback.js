document.addEventListener('DOMContentLoaded', () => {
    const map = L.map('map').setView([walkLat, walkLng], 15); //make it dynamic with the route
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 18
    }).addTo(map);

    const allPoints = [];


    (walkLegs || []).forEach(leg => {
        const latlngs = (leg.steps || []).map(s => {
            const pt = [s.latitude, s.longitude];
            allPoints.push(pt);
            return pt;
        });
        if (latlngs.length > 0) {
            L.polyline(latlngs, { color: '#0077ff', weight: 5 }).addTo(map);
        }
    });

    if (allPoints.length > 0) {
        map.fitBounds(allPoints);
    }

});