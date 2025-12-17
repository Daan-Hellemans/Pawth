const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;

// extract legs from GeneratedRoute
const plannedLeg1 = route && route.firstHalf
    ? route.firstHalf.map(p => [p.latitude, p.longitude])
    : [];

const plannedLeg2 = route && route.secondHalf
    ? route.secondHalf.map(p => [p.latitude, p.longitude])
    : [];

console.log("Route:", route);
console.log("Planned leg 1:", plannedLeg1);
console.log("Planned leg 2:", plannedLeg2);

let currentStepIndex = 0;
const liveInstruction = document.getElementById('live-instruction');

// find closest planned point to current GPS position
function findClosestStepIndex(lat, lng, points) {
    if (!points || points.length === 0) return 0;

    let minDist = Number.MAX_VALUE;
    let minIndex = 0;

    points.forEach((p, i) => {
        const d =
            Math.abs(p.latitude - lat) * Math.abs(p.latitude - lat) +
            Math.abs(p.longitude - lng) * Math.abs(p.longitude - lng);

        if (d < minDist) {
            minDist = d;
            minIndex = i;
        }
    });

    return minIndex;
}

// TTS - Wait for voices to be ready
function waitForVoices(callback) {
    let voices = speechSynthesis.getVoices();
    if (voices.length !== 0) {
        callback(voices);
    } else {
        speechSynthesis.onvoiceschanged = () => {
            callback(speechSynthesis.getVoices());
        };
    }
}

function showSingleInstruction(index, points) {
    if (!liveInstruction || !points || points.length === 0) return;

    if (points[index] && points[index].instruction) {
        const text = points[index].instruction + ` (step ${index + 1} / ${points.length})`;
        liveInstruction.textContent = text;

        liveInstruction.classList.remove("instruction-highlight");
        void liveInstruction.offsetWidth;
        liveInstruction.classList.add("instruction-highlight");

        // === TEXT TO SPEECH ===
        if ('speechSynthesis' in window) {
            // cancel any currently speaking
            speechSynthesis.cancel();

            const instructionText = points[index].instruction;

            // Find quoted street name (text between single quotes)
            const quoteMatch = instructionText.match(/'([^']+)'/);

            // helper to wait for voices
            waitForVoices((voices) => {
                // --- Voice selection (pleasant, non-creepy, matching tone) ---

                // Prefer known natural-sounding English voices (female / neutral)
                const englishVoice =
                    voices.find(v => v.name === "Google UK English Female") ||
                    voices.find(v => v.name === "Microsoft Zira") ||
                    voices.find(v => v.lang === "en-GB") ||
                    voices.find(v => v.lang.startsWith("en")) ||
                    voices[0];

                // Prefer known Dutch voices that don't sound robotic
                const dutchVoice =
                    voices.find(v => v.name === "Google Nederlands") ||
                    voices.find(v => v.lang === "nl-NL") ||
                    englishVoice; // fallback but NOT the same voice by default

                // Match tone / speed so they feel like the same person speaking
                const baseRate = 0.97;
                const basePitch = 1.05;
                const baseVolume = 1;

                // If there is a quoted street -> split into before / street / after and speak parts
                if (quoteMatch) {
                    // naive split on first and second single quote to preserve any other apostrophes in after
                    const parts = instructionText.split("'");
                    const before = parts[0] || "";
                    const street = parts[1] || "";
                    const after = parts.slice(2).join("'") || "";

                    if (before.trim() !== "") {
                        const u1 = new SpeechSynthesisUtterance(before.trim());
                        if (englishVoice) u1.voice = englishVoice;
                        u1.lang = "en-GB";
                        u1.rate = baseRate;
                        u1.pitch = basePitch;
                        u1.volume = baseVolume;
                        speechSynthesis.speak(u1);
                    }

                    // speak street name with a proper Dutch voice (same style / tone)
                    const u2 = new SpeechSynthesisUtterance(street.trim());
                    if (dutchVoice) u2.voice = dutchVoice;
                    u2.lang = dutchVoice.lang || "nl-NL";
                    u2.rate = baseRate;
                    u2.pitch = basePitch;
                    u2.volume = baseVolume;
                    speechSynthesis.speak(u2);

                    if (after.trim() !== "") {
                        const u3 = new SpeechSynthesisUtterance(after.trim());
                        if (englishVoice) u3.voice = englishVoice;
                        u3.lang = "en-GB";
                        u3.rate = baseRate;
                        u3.pitch = basePitch;
                        u3.volume = baseVolume;
                        speechSynthesis.speak(u3);
                    }
                } else {
                    // No quoted street — speak entire instruction in English with the English voice
                    const utterance = new SpeechSynthesisUtterance(instructionText);
                    if (englishVoice) utterance.voice = englishVoice;
                    utterance.lang = "en-GB";
                    utterance.rate = baseRate;
                    utterance.pitch = basePitch;
                    utterance.volume = baseVolume;
                    speechSynthesis.speak(utterance);
                }
            });
        }
    }
}

// Render initial leg instructions
showSingleInstruction(0, route && route.firstHalf ? route.firstHalf : []);

function stopVoice() {
    if ('speechSynthesis' in window) {
        speechSynthesis.cancel();
    }
}

// --- BASE STATE ---
let map;
let userMarker;
let pathLine;

let watchId = null;
let positions = [];
let totalDistance = 0;
let totalSeconds = 0;
let currentLeg = 1;
let timerInterval;
let startTime = Date.now();
const legs = [];

let plannedPolyline = null;
let completedPolyline = null;
let activeRoute = (plannedLeg1 && plannedLeg1.length > 0) ? plannedLeg1 : [];

let isPaused = false;

const distanceEl = document.getElementById('distance');
const timeEl = document.getElementById('time');
const legEl = document.getElementById('leg');

const mainBtn = document.getElementById('mainBtn');
const legBtn = document.getElementById('legBtn');

// --- INIT MAP ---
map = L.map('map').setView([51.2194, 4.4025], 15); // Antwerp default

// Fix Leaflet size calculation when inside flex containers
setTimeout(() => {
    map.invalidateSize();
}, 100);
window.addEventListener('resize', () => map.invalidateSize());

L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    maxZoom: 18
}).addTo(map);

completedPolyline = L.polyline([], { color: '#0077ff', weight: 6, opacity: 0.95 }).addTo(map);
completedPolyline.bringToFront();

if (plannedLeg1 && plannedLeg1.length > 0) {
    plannedPolyline = L.polyline(plannedLeg1, {
        color: '#ff7a00',
        weight: 7,
        opacity: 1
    }).addTo(map);
    plannedPolyline.bringToBack();

    map.fitBounds(plannedPolyline.getBounds());
} else {
    const info = document.createElement("div");
    info.style.marginTop = "1rem";
    info.style.textAlign = "center";
    info.style.color = "white";
    info.innerText = "No planned route found. Press Start and begin walking to see your path.";

    const stats = document.querySelector(".walk-stats");
    if (stats) {
        stats.before(info);
    }
    const instructionList = document.getElementById('instructionList');
    if (instructionList) instructionList.innerHTML = '<li>No instructions found</li>';
}

// --- DISTANCE CALC ---
function calculateDistance(lat1, lon1, lat2, lon2) {
    const R = 6371e3;
    const toRad = x => x * Math.PI / 180;

    const dLat = toRad(lat2 - lat1);
    const dLon = toRad(lon2 - lon1);

    const a = Math.sin(dLat/2) * Math.sin(dLat/2) +
        Math.cos(toRad(lat1)) * Math.cos(toRad(lat2)) *
        Math.sin(dLon/2) * Math.sin(dLon/2);

    const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
    return R * c;
}

// --- DISPLAY TIME ---
function updateTimeDisplay() {
    const mins = Math.floor(totalSeconds / 60);
    const secs = totalSeconds % 60;
    timeEl.textContent = `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`;
}

// --- LOCATION TRACKING ---
function onLocation(position) {
    const lat = position.coords.latitude;
    const lng = position.coords.longitude;

    const newPoint = [lat, lng];

    const legPoints = (currentLeg === 1)
        ? (route && route.firstHalf ? route.firstHalf : [])
        : (route && route.secondHalf ? route.secondHalf : []);

    const closestIndex = findClosestStepIndex(lat, lng, legPoints);

    if (closestIndex !== currentStepIndex) {
        currentStepIndex = closestIndex;
        showSingleInstruction(currentStepIndex, legPoints);
    }

    if (positions.length > 0) {
        const last = positions[positions.length - 1];

        if (last && Number.isFinite(last.lat) && Number.isFinite(last.lng)) {
            const dist = calculateDistance(last.lat, last.lng, lat, lng);
            totalDistance += dist;
            distanceEl.textContent = Math.round(totalDistance) + " m";
        }

        distanceEl.textContent = Math.round(totalDistance) + " m";
    }

    // Get step type and lighting info from closest planned point
    const closestPlannedPoint = legPoints[closestIndex];
    const stepType = closestPlannedPoint?.stepType || "ROAD";
    const isLit = closestPlannedPoint?.isLit !== undefined ? closestPlannedPoint.isLit : true;

    const point = {
        lat,
        lng,
        timestamp: position.timestamp,
        leg: currentLeg,
        cumulativeDistance: totalDistance || 0,
        stepType: stepType,
        isLit: isLit
    }

    positions.push(point);

    completedPolyline.addLatLng(newPoint);

    if (!userMarker) {
        userMarker = L.marker(newPoint).addTo(map);

        // Zoom in more on first location fix after Start
        map.setView(newPoint, 18, { animate: true });
    } else {
        userMarker.setLatLng(newPoint);
    }

    map.panTo(newPoint, { animate: true });
}

function onLocationError(error) {
    console.error('GPS Error:', error);

    let message = '';
    switch(error.code) {
        case error.PERMISSION_DENIED:
            message = "GPS permission denied. Please enable location access in your browser settings.";
            break;
        case error.POSITION_UNAVAILABLE:
            message = "GPS position unavailable. Please check your device's location services.";
            break;
        case error.TIMEOUT:
            message = "GPS timeout. Retrying...";
            // Don't show alert for timeout, just retry
            return;
        default:
            message = "GPS error occurred. Please try again.";
    }

    alert(message);
    stopTracking();

    // Reset button states
    mainBtn.textContent = '▶ Start';
    mainBtn.classList.remove('btn-warning');
    mainBtn.classList.add('btn-success');
    isPaused = false;
}

function startTracking() {
    if (!navigator.geolocation) {
        alert("Geolocation is not supported by your browser. Please use a modern browser with GPS support.");
        return;
    }

    watchId = navigator.geolocation.watchPosition(
        onLocation,
        onLocationError,
        { enableHighAccuracy: true, maximumAge: 0, timeout: 5000 }
    );

    timerInterval = setInterval(() => {
        totalSeconds++;
        updateTimeDisplay();
    }, 1000);
}

function stopTracking() {
    if (watchId !== null && navigator.geolocation) {
        navigator.geolocation.clearWatch(watchId);
        watchId = null;
    }
    if (timerInterval) {
        clearInterval(timerInterval);
        timerInterval = null;
    }
}

function buildLegsFromPositions(pos) {
    const legMap = new Map();

    pos.forEach(p => {
        const legIndex = p.leg || 1;
        if (!legMap.has(legIndex)) {
            legMap.set(legIndex,[]);
        }
        legMap.get(legIndex).push(p);
    });

    console.log(legMap.size);

    for (const [, legPositions] of legMap.entries()){
        console.log("step");
        const steps = legPositions.map((p,idx) => ({
            distance: idx===0 ? 0 : p.cumulativeDistance - legPositions[idx-1].cumulativeDistance,
            type: p.stepType || "ROAD",
            isLit: p.isLit !== undefined ? p.isLit : true,
            latitude: p.lat,
            longitude: p.lng
        }));
        legs.push({steps});
    }

    console.log(legs);

}

function saveWalk(walk) {
    const headers = {
        "Content-Type": "application/json"
    };

    if (csrfToken && csrfHeader) {
        headers[csrfHeader] = csrfToken;
    }

    fetch("/route/save", {
        method: "POST",
        headers,
        body: JSON.stringify(walk)
    })
        .then(response => {
            if (!response.ok) {
                throw new Error("Failed to save walk");
            }
            return response.json();
        })
        .then(data => {
            window.location.href = `/route/walk/${data.walkId}`;
        })
        .catch(error => {
            alert("Error: " + error.message);
        });
}

// --- BUTTONS ---
mainBtn.addEventListener('click', () => {
    if (!watchId && !isPaused) {
        // START
        startTracking();
        mainBtn.textContent = '⏸ Pause';
        mainBtn.classList.remove('btn-success');
        mainBtn.classList.add('btn-warning');
        legBtn.disabled = false;
    }
    else if (watchId && !isPaused) {
        // PAUSE
        stopTracking();
        stopVoice();
        isPaused = true;
        mainBtn.textContent = '▶ Resume';
        mainBtn.classList.remove('btn-warning');
        mainBtn.classList.add('btn-success');
    }
    else {
        // RESUME
        startTracking();
        isPaused = false;
        mainBtn.textContent = '⏸ Pause';
        mainBtn.classList.remove('btn-success');
        mainBtn.classList.add('btn-warning');
    }
});

legBtn.addEventListener('click', () => {
    if (currentLeg === 1) {
        stopTracking();

        currentLeg = 2;
        currentStepIndex = 0;
        legEl.textContent = "Leg 2 / 2";

        completedPolyline.setLatLngs([]);
        activeRoute = plannedLeg2;

        if (plannedPolyline) {
            map.removeLayer(plannedPolyline);
        }

        if (activeRoute && activeRoute.length > 0) {
            plannedPolyline = L.polyline(activeRoute, {
                color: '#ff7a00',
                weight: 7,
                opacity: 1
            }).addTo(map);
            plannedPolyline.bringToBack();

            map.fitBounds(plannedPolyline.getBounds());
        }

        showSingleInstruction(0, route && route.secondHalf ? route.secondHalf : []);

        isPaused = false;
        startTracking();

        legBtn.textContent = 'Finish ✓';
        mainBtn.textContent = '⏸ Pause';
    }
    else {
        stopTracking();

        const finishedAt = Date.now();
        buildLegsFromPositions(positions);
        const walk = {
            startedAt: new Date(startTime).toISOString(),
            durationSeconds: totalSeconds,
            note: null,
            isSatisfied: null,
            conditions: null,
            latitude: positions[0]?.lat ?? null,
            longitude: positions[0]?.lng ?? null,
            legs: legs
        };

        saveWalk(walk);

        stopVoice();

    }
});