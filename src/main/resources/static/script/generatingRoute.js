document.addEventListener("DOMContentLoaded", function () {
    const message = document.querySelector(".paper-3 p");
    const paper3 = document.querySelector(".paper-3");
    const mapPreview = document.getElementById("map-preview");
    const loadingImage = document.getElementById("map-image");

    setTimeout(() => {
        let startTime = null;
        let endTime = null;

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

        let chooseButton = document.querySelector(".choose-btn");
        if(!chooseButton){
            chooseButton = document.createElement("button");
            chooseButton.classList.add("choose-btn","mt-2", "py-2", "px-5", "rounded-pill");
            chooseButton.textContent = "Choose This Route";
            paper3.appendChild(chooseButton);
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
        let currentCoords = routeCoords;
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
            currentCoords = newCoords;
            routeLine = L.polyline(newCoords, { color: "red", weight: 4 }).addTo(map);
            map.fitBounds(routeLine.getBounds());
        });

        chooseButton.addEventListener("click", () => {
            const extraFieldsDiv = document.getElementById("after-walk");
            const paper3Children = Array.from(paper3.children);

            paper3Children.forEach(child => {
                if (child !== extraFieldsDiv) {
                    child.remove();
                }
            });

            extraFieldsDiv.classList.remove("d-none");
            extraFieldsDiv.classList.add("d-block");
            startTime = new Date();
        });

        const confirmButton = document.getElementById("confirmWalkBtn");
        confirmButton.addEventListener("click", () => {
            const isSatisfied = document.getElementById("isSatisfied").checked;
            const conditions = document.getElementById("conditions").value;
            const startedAt = startTime ? startTime.toISOString() : null;
            endTime = new Date();
            const endedAtISO = endTime.toISOString();
            const durationSeconds = Math.floor((endTime - startTime) / 1000);
            //adding the distance later

            const walkData = {
                startedAt: startedAt,
                durationSeconds: durationSeconds,
                isSatisfied: isSatisfied,
                conditions: conditions,
            }

            fetch("/route/save", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(walkData)
            }).then(response => {
                if (response.ok) {
                    return response.json();
                } else {
                    throw new Error("Failed to save walk.");
                }
            }). then(data => {
                alert("Walk saved successfully!");
            }).catch(error => {
                alert("Error: " + error.message);
            });
        });

    }, 3000);
});