document.addEventListener("DOMContentLoaded", function () {
    const message = document.querySelector(".paper-3 p");
    const paper3 = document.querySelector(".paper-3");
    const autoForm = document.getElementById("auto-route-form");
    let startTime = null;
    let endTime = null;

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

    let chooseButton = document.getElementById("chooseBtn");
    if (!chooseButton) {
        chooseButton = document.createElement("button");
        chooseButton.classList.add("chooseBtn", "mt-2", "py-2", "px-5", "rounded-pill");
        chooseButton.textContent = "Choose this route";
        paper3.append(chooseButton);
    }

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
        const startedAt = startTime ? startTime.toISOString() : null;
        endTime = new Date();
        const durationSeconds = Math.floor((endTime - startTime) / 1000);

        const note = document.getElementById("notes").value;
        const isSatisfied = document.getElementById("isSatisfied").checked;
        const conditions = document.getElementById("conditions").value;

        const latitude = route.firstHalf.length > 0 ? route.firstHalf[0].latitude : null;
        const longitude = route.firstHalf.length > 0 ? route.firstHalf[0].longitude : null;

        let legs = [
            {
                steps: route.firstHalf.map(p => ({
                    latitude: p.latitude,
                    longitude: p.longitude,
                    distance: p.distance,
                    type: p.stepType || "ROAD",
                    isLit: p.stepType === "ROAD"
                }))
            },
            {
                steps: route.secondHalf.map(p => ({
                    latitude: p.latitude,
                    longitude: p.longitude,
                    distance: p.distance,
                    type: p.stepType || "ROAD",
                    isLit: p.stepType === "ROAD"
                }))
            }
        ];

        const fullWalkData = {
            startedAt: startedAt,
            durationSeconds: durationSeconds,
            note: note,
            isSatisfied: isSatisfied,
            conditions: conditions,
            latitude: latitude,
            longitude: longitude,
            legs: legs
        };

        const csrfMeta = document.querySelector('meta[name="_csrf"]');
        const csrfHeaderMeta = document.querySelector('meta[name="_csrf_header"]');

        let token = null;
        let headerName = null;

        if (csrfMeta && csrfHeaderMeta) {
            token = csrfMeta.getAttribute('content');
            headerName = csrfHeaderMeta.getAttribute('content');
        }

        const headers = { "Content-Type": "application/json" };
        if (token && headerName) {
            headers[headerName] = token;
        }

        fetch("/route/save", {
            method: "POST",
            headers,
            body: JSON.stringify(fullWalkData)
        }).then(response => {
            if (response.ok) {
                return response.json();
            } else {
                throw new Error("Failed to save walk.");
            }
        }).then(data => {
            if (data.walkId) {
                window.location.href = `/walks/${data.walkId}/summary`;
            } else {
                alert("Walk saved, but no walk ID returned.");
            }
        }).catch(error => {
            alert("Error: " + error.message);
        });
    });

});
