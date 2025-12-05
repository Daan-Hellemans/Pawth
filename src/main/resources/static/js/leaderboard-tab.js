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

function initializeLeaderboardTab() {
    // Leaderboard search form submit handler
    document.getElementById("leaderboard-content")?.addEventListener("submit", e => {
        if (e.target.id === "leaderboard-search-form") {
            e.preventDefault();
            const q = document.getElementById("leaderboard-search").value;
            loadTabContent("leaderboard", `/dashboard/leaderboard?page=0&q=${encodeURIComponent(q)}`).then(() => highlight(q));
        }
    });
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