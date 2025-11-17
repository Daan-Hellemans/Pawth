document.addEventListener("DOMContentLoaded", function () {
    const message = document.querySelector(".paper-3 p");
    const paper3 = document.querySelector(".paper-3");
    const mapPreview = document.getElementById("map-preview");
    const loadingImage = document.getElementById("map-image");

    setTimeout(() => {
        message.textContent = "Route Generated!";

        const oldMapDiv = document.getElementById("map");
        if (oldMapDiv) {
            // Best practice: also remove Leaflet instance if it's global
            oldMapDiv.remove();
        }

        const loadingImage = document.getElementById("map-image");
        if (loadingImage) loadingImage.remove();

        const mapDiv = document.createElement("div");
        mapDiv.id = "map";
        mapPreview.appendChild(mapDiv);

        let refreshButton = document.querySelector(".btn");
        if (!refreshButton) {
            refreshButton = document.createElement("button");
            refreshButton.classList.add("btn", "mt-2", "py-2", "px-5", "rounded-pill");
            refreshButton.textContent = "Refresh Route";
            paper3.appendChild(refreshButton);
        }

        const map = L.map("map").setView([ 51.2211, 4.3997], 13);
        L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
            maxZoom: 19,
            attribution: "© OpenStreetMap contributors"
        }).addTo(map);

        let routeCoords = [
            [51.2172, 4.4212],
            [51.2176, 4.4130],
            [51.2167, 4.4149],
            [51.2211, 4.3997],
            [51.2204, 4.4008],
            [51.2235, 4.3972]
        ];
        let routeLine = L.polyline(routeCoords, { color: "blue", weight: 4 }).addTo(map);
        map.fitBounds(routeLine.getBounds());

        refreshButton.addEventListener("click", () => {
            map.removeLayer(routeLine);
            const newCoords = [
                [51.2161, 4.4236],
                [51.2127, 4.4174],
                [51.2161, 4.4109],
                [51.2219, 4.3975],
                [51.2189, 4.3974]
            ];
            routeLine = L.polyline(newCoords, { color: "red", weight: 4 }).addTo(map);
            map.fitBounds(routeLine.getBounds());
        });
    }, 3000);
});