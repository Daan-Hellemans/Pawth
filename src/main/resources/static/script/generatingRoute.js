document.addEventListener("DOMContentLoaded", function () {
    const message = document.querySelector(".paper-3 p");
    const paper3 = document.querySelector(".paper-3");
    const autoForm = document.getElementById("auto-route-form");

    if (route === null) {
        navigator.geolocation.getCurrentPosition(pos => {
            document.getElementById("startLatitude").value = pos.coords.latitude;
            document.getElementById("startLongitude").value = pos.coords.longitude;
            autoForm.submit();
        });
        return;
    }

    let firstHalf = route.firstHalf.map(p => [p.latitude, p.longitude]);
    let secondHalf = route.secondHalf.map(p => [p.latitude, p.longitude]);

    const map = L.map("map", { zoomControl: true });

    if (firstHalf.length > 0) {
        map.setView(firstHalf[0], 15);
    }

    if (!map._tileLayerAdded) {
        L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
            maxZoom: 19
        }).addTo(map);
        map._tileLayerAdded = true;
    }

    const firstHalfLine = L.polyline(firstHalf, { color: "darkgreen", weight: 5 });
    const secondHalfLine = L.polyline(secondHalf, { color: "brown", weight: 5 });

    firstHalfLine.addTo(map);
    secondHalfLine.addTo(map);

    route.firstHalf.forEach((p, i) => {
        L.circleMarker(firstHalf[i], { radius: 5, color: "darkgreen" })
            .addTo(map)
            .bindPopup(p.instruction);
    });

    route.secondHalf.forEach((p, i) => {
        L.circleMarker(secondHalf[i], { radius: 5, color: "brown" })
            .addTo(map)
            .bindPopup(p.instruction);
    });

    const showFirst = document.getElementById("show-first");
    const showSecond = document.getElementById("show-second");

    showFirst.addEventListener("change", () => {
        if (showFirst.checked) firstHalfLine.addTo(map);
        else map.removeLayer(firstHalfLine);
    });

    showSecond.addEventListener("change", () => {
        if (showSecond.checked) secondHalfLine.addTo(map);
        else map.removeLayer(secondHalfLine);
    });

    message.textContent = `Route Generated\nLength: ${route.distance} meters`;

    let refreshButton = document.getElementById("refresh-route-btn");
    if (!refreshButton) {
        refreshButton = document.createElement("button");
        refreshButton.classList.add("btn", "mt-2", "py-2", "px-5", "rounded-pill");
        refreshButton.textContent = "Refresh Route";
        paper3.appendChild(refreshButton);
    }

    refreshButton.addEventListener("click", () => {
        message.textContent = "Generating Route...";
            navigator.geolocation.getCurrentPosition(pos => {
            document.getElementById("startLatitude").value = pos.coords.latitude;
            document.getElementById("startLongitude").value = pos.coords.longitude;
            autoForm.submit();
        });
    });

});