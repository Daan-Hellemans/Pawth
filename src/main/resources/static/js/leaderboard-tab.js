/* UTILITIES */

const TOGGLE_CYCLE = [
    "desc",      // default numeric DESC
    "asc",       // numeric ASC
    "desc-alpha",
    "asc-alpha",
    "activity",
    "dash"       // activity inverted
];

const TOGGLE_ICONS = {
    "desc": '<i class="bi bi-sort-down"></i>',
    "asc": '<i class="bi bi-sort-down-alt"></i>',
    "desc-alpha": '<i class="bi bi-sort-alpha-down-alt"></i>',
    "asc-alpha": '<i class="bi bi-sort-alpha-down"></i>',
    "activity": '<i class="bi bi-activity"></i>',
    "dash": '<i class="bi bi-dash-lg"></i>'
};

function nextToggleState(current) {
    const i = TOGGLE_CYCLE.indexOf(current);
    return i === -1 ? TOGGLE_CYCLE[0] : TOGGLE_CYCLE[(i + 1) % TOGGLE_CYCLE.length];
}

function setToggleButtonState(btn, state) {
    btn.setAttribute("data-sort", state);
    btn.innerHTML = TOGGLE_ICONS[state] || TOGGLE_ICONS["desc"];
}

function normalizeDirection(direction) {
    if (direction === "asc"
        || direction === "asc-alpha"
        || direction === "dash")
        return "a";
    return "d";
}

function getElementIndexFromLi(li) {
    let idx = li.dataset.id;
    if (!idx && li.id) {
        const m = li.id.match(/^li-(\d+)$/);
        if (m) idx = m[1];
    }
    return idx || null;
}

// Convert current top-to-bottom sort-list into compact param, like "3a-1d-5a"
function serializeSorting() {
    const items = Array.from(document.querySelectorAll("#sort-list li"));
    return items
        .map(li => {
            const idx = getElementIndexFromLi(li);
            if (!idx) return null;
            const toggle = li.querySelector(".sort-toggle");
            const dirRaw = toggle ? toggle.getAttribute("data-sort") : "desc";
            const dir = normalizeDirection(dirRaw);
            return idx + dir;
        })
        .filter(Boolean)
        .join("-");
}

// Apply an "o" param, like "3a-1d", to reorder items and set their toggle states
function applySortingFromParam(o) {
    if (!o) return;
    const sortList = document.getElementById("sort-list");
    const ignoreList = document.getElementById("ignore-list");
    if (!sortList || !ignoreList) return;

    const order = o.split("-").filter(Boolean);
    const used = new Set();

    order.forEach(token => {
        const idx = token.slice(0, -1);
        const dir = token.slice(-1);
        const li = document.querySelector(`#sort-list li[data-id="${idx}"], #ignore-list li[data-id="${idx}"]`) || document.getElementById(`li-${idx}`);
        if (!li) return;

        // Move item into sortList
        sortList.appendChild(li);
        used.add(idx);

        const btn = li.querySelector(".sort-toggle");
        if (!btn) return;

        // Interpret requested dir ('a' or 'd') relative to current state & choose an appropriate state
        if (dir === "a") {
            const current = btn.getAttribute("data-sort");
            if (current === "desc") setToggleButtonState(btn, "asc");
            else if (current === "desc-alpha") setToggleButtonState(btn, "asc-alpha");
            else if (current === "activity") setToggleButtonState(btn, "dash");
        } else if (dir === "d") {
            const current = btn.getAttribute("data-sort");
            if (current === "asc") setToggleButtonState(btn, "desc");
            else if (current === "asc-alpha") setToggleButtonState(btn, "desc-alpha");
            else if (current === "dash") setToggleButtonState(btn, "activity");
        }
    });

    // Move all unused items into ignoreList
    document.querySelectorAll("#sort-list li, #ignore-list li").forEach(li => {
        const idx = getElementIndexFromLi(li);
        if (!used.has(idx)) ignoreList.appendChild(li);
    });

    updateOrderNumbers();
}

// Convert number to a small roman numeral (I..X)
function toRoman(num) {
    const map = [["X", 10], ["IX", 9], ["V", 5], ["IV", 4], ["I", 1]];
    let res = "";
    for (const [roman, value] of map) {
        while (num >= value) {
            res += roman;
            num -= value;
        }
    }
    return res;
}

function updateOrderNumbers() {
    document.querySelectorAll("#sort-list .order-number").forEach((el, idx) => {
        el.textContent = toRoman(idx + 1);
        el.style.display = "";
    });
    document.querySelectorAll("#ignore-list .order-number").forEach(el => {
        el.style.display = "none";
    });
}

// Highlight matched query in the leaderboard rows
function highlight(query) {
    if (!query) return;
    document.querySelectorAll("span[data-name]").forEach(el => {
        const name = el.dataset.name;
        const regex = new RegExp(query, "gi");
        el.innerHTML = name.replace(regex, match => `<span class="bg-primary-subtle">${match}</span>`);
    });
}

function highlightAll() {
    highlight(document.getElementById("leaderboard-search")?.value);
}

/* INITIALIZATION & EVENT WIRING */

function initializeLeaderboardTab() {
    // Search submit handler: load page 0 with 'serialized' sorting
    document.getElementById("leaderboard-content")?.addEventListener("submit", e => {
        if (e.target.id !== "leaderboard-search-form") return;
        e.preventDefault();
        const q = document.getElementById("leaderboard-search")?.value || "";
        const o = serializeSorting();
        loadTabContent("leaderboard", `/dashboard/leaderboard?page=0&q=${encodeURIComponent(q)}&o=${encodeURIComponent(o)}`)
            .then(() => highlight(q));
    });

    const sortList = document.getElementById("sort-list");
    const ignoreList = document.getElementById("ignore-list");

    // Sortable set up
    if (sortList) {
        new Sortable(sortList, {
            group: "sorting",
            animation: 150,
            ghostClass: "bg-paper",
            handle: ".bi-list",
            onAdd: evt => {
                const li = evt.item;
                const badge = li.querySelector(".order-number");
                if (badge) badge.style.display = "";
                updateOrderNumbers();
            },
            onSort: updateOrderNumbers
        });
    }

    if (ignoreList) {
        new Sortable(ignoreList, {
            group: "sorting",
            animation: 150,
            ghostClass: "bg-secondary",
            handle: ".bi-list",
            onAdd: evt => {
                const li = evt.item;
                const badge = li.querySelector(".order-number");
                if (badge) badge.style.display = "none";
                updateOrderNumbers();
            },
            onSort: updateOrderNumbers
        });
    }

    // Toggleable sorting panel controls
    const toggleButton = document.getElementById("toggle-sorting");
    const sortingDiv = document.getElementById("sorting-list");
    const applyButton = document.getElementById("apply-sorting");
    const resetButton = document.getElementById("reset-sorting");

    if (toggleButton && sortingDiv) {
        toggleButton.addEventListener("click", () => sortingDiv.classList.toggle("d-none"));
    }

    if (applyButton) {
        applyButton.addEventListener("click", () => {
            const q = document.getElementById("leaderboard-search")?.value || "";
            const o = serializeSorting();
            loadTabContent("leaderboard", `/dashboard/leaderboard?page=0&q=${encodeURIComponent(q)}&o=${encodeURIComponent(o)}`)
                .then(() => highlight(q));
        });
    }

    if (resetButton) {
        resetButton.addEventListener("click", () => {
            const q = document.getElementById("leaderboard-search")?.value || "";
            loadTabContent("leaderboard", `/dashboard/leaderboard?page=0&q=${encodeURIComponent(q)}&o=`)
                .then(() => highlight(q));
        });
    }

    // Clicks inside the sorting panel: stop propagation so external clicks don't close it
    if (sortingDiv) {
        sortingDiv.addEventListener("click", e => {
            const sortBtn = e.target.closest(".sort-toggle");
            const dragHandle = e.target.closest(".bi-list");

            if (sortBtn) {
                e.stopPropagation();
                // 'cycle' the state and update icon
                const current = sortBtn.getAttribute("data-sort") || "desc";
                const next = nextToggleState(current);
                setToggleButtonState(sortBtn, next);
                return;
            }

            if (dragHandle) {
                e.stopPropagation();
                return;
            }

            e.stopPropagation();
        });
    }

    // Close sorting menu when clicking outside it (global document click)
    document.addEventListener("click", e => {
        if (!sortingDiv) return;
        const clickedInsideMenu = sortingDiv.contains(e.target);
        const clickedToggle = toggleButton && toggleButton.contains(e.target);
        if (!clickedInsideMenu && !clickedToggle) {
            sortingDiv.classList.add("d-none");
        }
    });

    // Pagination links and in-global sort-toggle clicks are handled by a single delegated listener
    document.addEventListener("click", e => {
        // Pagination links (.pagination .page-link[data-page]) -> load that page preserving q & o
        const link = e.target.closest(".pagination .page-link[data-page]");
        if (link) {
            e.preventDefault();
            const page = link.getAttribute("data-page");
            if (page !== null) {
                const q = document.getElementById("leaderboard-search")?.value || "";
                const o = serializeSorting();
                loadTabContent("leaderboard", `/dashboard/leaderboard?page=${page}&q=${encodeURIComponent(q)}&o=${encodeURIComponent(o)}`)
                    .then(() => highlight(q));
            }
            return;
        }

        // Global sort-toggle handler (outside the sortingDiv) - cycles states and updates icon
        const btn = e.target.closest(".sort-toggle");
        if (btn && (!sortingDiv || !sortingDiv.contains(btn))) {
            const current = btn.getAttribute("data-sort") || "desc";
            const next = nextToggleState(current);
            setToggleButtonState(btn, next);
        }
    });

    // After fragment render, read existing param and apply
    setTimeout(() => {
        const sortParam = document.getElementById("leaderboard-sort")?.value || "";
        applySortingFromParam(sortParam);
        updateOrderNumbers();
    }, 0);
}

// Export initialize function to be called from outer dashboard loader
window.initializeLeaderboardTab = initializeLeaderboardTab;
window.serializeSorting = serializeSorting;
window.applySortingFromParam = applySortingFromParam;