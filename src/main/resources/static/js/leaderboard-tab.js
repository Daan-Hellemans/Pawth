document.addEventListener("click", event => {
    const link = event.target.closest(".pagination .page-link[data-page]");
    if (link) {
        event.preventDefault();
        const page = link.getAttribute("data-page");
        if (page !== null) {
            const q = document.getElementById("leaderboard-search")?.value || "";
            loadTabContent("leaderboard", `/dashboard/leaderboard?page=${page}&q=${encodeURIComponent(q)}`).then(() => highlight(q));
        }
    }
});

function normalizeDirection(dir) {
    if (dir === "desc" || dir === "desc-alpha" || dir === "activity") return "d";
    if (dir === "asc" || dir === "asc-alpha" || dir === "dash") return "a";
    return "d";
}

function serializeSorting() {
    const items = Array.from(document.querySelectorAll("#sort-list li"));
    return items
        .map(li => {
            // id can be in data-id or in the element id like 'li-3'
            let num = li.dataset.id;
            if (!num && li.id) {
                const m = li.id.match(/^li-(\d+)$/);
                if (m) num = m[1];
            }
            if (!num) return null; // skip if we cannot determine id

            const toggle = li.querySelector(".sort-toggle");
            const dirRaw = toggle ? toggle.getAttribute("data-sort") : "desc";
            const dir = normalizeDirection(dirRaw);
            return num + dir;
        })
        .filter(x => x)
        .join("-");
}

function applySortingFromParam(o) {
    if (!o) return;

    const sortList = document.getElementById("sort-list");
    const ignoreList = document.getElementById("ignore-list");

    const order = o.split("-").filter(x => x);

    const used = new Set();

    order.forEach(entry => {
        const num = entry.slice(0, -1);
        const dir = entry.slice(-1);

        const li = document.querySelector(`#sort-list li[data-id="${num}"] , #ignore-list li[data-id="${num}"]`) || document.getElementById(`li-${num}`);
        if (!li) return;

        sortList.appendChild(li);
        used.add(num);

        const btn = li.querySelector(".sort-toggle");

        if (dir === "a") {
            let current = btn.getAttribute("data-sort");

            if (current === "desc") {
                btn.setAttribute("data-sort", "asc");
                btn.innerHTML = '<i class="bi bi-sort-down-alt"></i>';
            }
            else if (current === "desc-alpha") {
                btn.setAttribute("data-sort", "asc-alpha");
                btn.innerHTML = '<i class="bi bi-sort-alpha-down"></i>';
            }
            else if (current === "activity") {
                btn.setAttribute("data-sort", "dash");
                btn.innerHTML = '<i class="bi bi-dash-lg"></i>';
            }
        }
        else if (dir === "d") {
            let current = btn.getAttribute("data-sort");

            if (current === "asc") {
                btn.setAttribute("data-sort", "desc");
                btn.innerHTML = '<i class="bi bi-sort-down"></i>';
            }
            else if (current === "asc-alpha") {
                btn.setAttribute("data-sort", "desc-alpha");
                btn.innerHTML = '<i class="bi bi-sort-alpha-down-alt"></i>';
            }
            else if (current === "dash") {
                btn.setAttribute("data-sort", "activity");
                btn.innerHTML = '<i class="bi bi-activity"></i>';
            }
        }
    });

    const all = document.querySelectorAll("#sort-list li, #ignore-list li");
    all.forEach(li => {
        let num = li.dataset.id;
        if (!num && li.id) {
            const m = li.id.match(/^li-(\d+)$/);
            if (m) num = m[1];
        }
        if (!used.has(num)) ignoreList.appendChild(li);
    });

    updateOrderNumbers();
}

function initializeLeaderboardTab() {
    // Leaderboard search form submit handler
    document.getElementById("leaderboard-content")?.addEventListener("submit", e => {
        if (e.target.id === "leaderboard-search-form") {
            e.preventDefault();
            const q = document.getElementById("leaderboard-search").value;
            const o = serializeSorting();
            loadTabContent("leaderboard", `/dashboard/leaderboard?page=0&q=${encodeURIComponent(q)}&o=${encodeURIComponent(o)}`)
                .then(() => highlight(q));
        }
    });
    const sortList = document.getElementById("sort-list");
    const ignoreList = document.getElementById("ignore-list");

    new Sortable(sortList, {
        group: "sorting",
        animation: 150,
        ghostClass: "bg-paper",
        handle: ".bi-list",
        onAdd: evt => {
            const li = evt.item;
            li.classList.remove("text-secondary", "bg-light");
            let badge = li.querySelector(".order-number");
            if (badge) badge.style.display = "";
            updateOrderNumbers();
        },
        onSort: updateOrderNumbers
    });

    new Sortable(ignoreList, {
        group: "sorting",
        animation: 150,
        ghostClass: "bg-secondary",
        handle: ".bi-list",
        onAdd: evt => {
            const li = evt.item;
            li.classList.add("text-secondary", "bg-light");
            let badge = li.querySelector(".order-number");
            if (badge) badge.style.display = "none";
            updateOrderNumbers();
        },
        onSort: updateOrderNumbers
    });

    const toggleBtn = document.getElementById("toggle-sorting");
    const sortingDiv = document.getElementById("sorting-list");

    // Prevent clicks inside the sorting panel from bubbling up and triggering the global document click handler
    if (sortingDiv) {
        sortingDiv.addEventListener('click', e => {
            const sortBtn = e.target.closest('.sort-toggle');
            const dragHandle = e.target.closest('.bi-list');

            // Handle sort-toggle buttons manually so bubbling does NOT close the panel
            if (sortBtn) {
                e.stopPropagation(); // prevent panel from closing

                // Trigger the global toggle handler manually
                const current = sortBtn.getAttribute("data-sort");

                if (current === "desc") {
                    sortBtn.setAttribute("data-sort", "asc");
                    sortBtn.innerHTML = '<i class="bi bi-sort-down-alt"></i>';
                }
                else if (current === "asc") {
                    sortBtn.setAttribute("data-sort", "desc");
                    sortBtn.innerHTML = '<i class="bi bi-sort-down"></i>';
                }
                else if (current === "desc-alpha") {
                    sortBtn.setAttribute("data-sort", "asc-alpha");
                    sortBtn.innerHTML = '<i class="bi bi-sort-alpha-down"></i>';
                }
                else if (current === "asc-alpha") {
                    sortBtn.setAttribute("data-sort", "desc-alpha");
                    sortBtn.innerHTML = '<i class="bi bi-sort-alpha-down-alt"></i>';
                }
                else if (current === "activity") {
                    sortBtn.setAttribute("data-sort", "dash");
                    sortBtn.innerHTML = '<i class="bi bi-dash-lg"></i>';
                }
                else if (current === "dash") {
                    sortBtn.setAttribute("data-sort", "activity");
                    sortBtn.innerHTML = '<i class="bi bi-activity"></i>';
                }

                return;
            }

            // Allow drag handle interaction, but keep panel open
            if (dragHandle) {
                e.stopPropagation();
                return;
            }

            // Stop propagation for all other clicks inside the panel
            e.stopPropagation();
        });
    }

    if (toggleBtn && sortingDiv) {
        toggleBtn.addEventListener("click", () => {
            sortingDiv.classList.toggle("d-none");
        });
    }

    const applyBtn = document.getElementById("apply-sorting");
    const resetBtn = document.getElementById("reset-sorting");

    if (applyBtn) {
        applyBtn.addEventListener("click", () => {
            const q = document.getElementById("leaderboard-search").value || "";
            const o = serializeSorting();
            loadTabContent("leaderboard", `/dashboard/leaderboard?page=0&q=${encodeURIComponent(q)}&o=${encodeURIComponent(o)}`)
                .then(() => highlight(q));
        });
    }

    if (resetBtn) {
        resetBtn.addEventListener("click", () => {
            const q = document.getElementById("leaderboard-search").value || "";
            loadTabContent("leaderboard", `/dashboard/leaderboard?page=0&q=${encodeURIComponent(q)}&o=`)
                .then(() => highlight(q));
        });
    }

    // Close sorting menu when clicking outside
    document.addEventListener("click", e => {
        if (!sortingDiv) return;

        const clickedInsideMenu = sortingDiv.contains(e.target);
        const clickedToggle = toggleBtn && toggleBtn.contains(e.target);

        // Only close if click is completely outside the menu AND filter button
        if (!clickedInsideMenu && !clickedToggle) {
            sortingDiv.classList.add("d-none");
        }
    });

    // Apply sorting AFTER fragment is fully rendered
    setTimeout(() => {
        const sortParam = document.getElementById("leaderboard-sort")?.value || "";
        applySortingFromParam(sortParam);
        updateOrderNumbers();
    }, 0);
}

function highlight(query) {
    if (!query) return;

    document.querySelectorAll("span[data-name]").forEach(el => {
        const name = el.dataset.name;
        const regex = new RegExp(query, "gi");
        el.innerHTML = name.replace(regex, match =>
            `<span class="bg-primary-subtle">${match}</span>`
        );
    });
}

function highlightAll() {
    highlight(document.getElementById("leaderboard-search").value)
}

document.addEventListener("click", e => {
    const btn = e.target.closest(".sort-toggle");
    if (!btn) return;

    const current = btn.getAttribute("data-sort");

    if (current === "desc") {
        btn.setAttribute("data-sort", "asc");
        btn.innerHTML = '<i class="bi bi-sort-down-alt"></i>';
    }
    else if (current === "asc") {
        btn.setAttribute("data-sort", "desc");
        btn.innerHTML = '<i class="bi bi-sort-down"></i>';
    }

    else if (current === "desc-alpha") {
        btn.setAttribute("data-sort", "asc-alpha");
        btn.innerHTML = '<i class="bi bi-sort-alpha-down"></i>';
    }
    else if (current === "asc-alpha") {
        btn.setAttribute("data-sort", "desc-alpha");
        btn.innerHTML = '<i class="bi bi-sort-alpha-down-alt"></i>';
    }

    else if (current === "activity") {
        btn.setAttribute("data-sort", "dash");
        btn.innerHTML = '<i class="bi bi-dash-lg"></i>';
    }
    else if (current === "dash") {
        btn.setAttribute("data-sort", "activity");
        btn.innerHTML = '<i class="bi bi-activity"></i>';
    }
});

function toRoman(num) {
    const map = [ ["X", 10], ["IX", 9], ["V", 5], ["IV", 4], ["I", 1] ];
    let result = "";
    for (const [roman, value] of map) {
        while (num >= value) {
            result += roman;
            num -= value;
        }
    }
    return result;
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