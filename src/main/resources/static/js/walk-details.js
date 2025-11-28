document.addEventListener("DOMContentLoaded", function () {
    const editBtn = document.getElementById("editBtn");
    const discardBtn = document.getElementById("discardBtn");
    const noteView = document.getElementById("note-view");
    const noteForm = document.getElementById("note-form");
    const noteTextarea = document.getElementById("note-textarea");
    const noteCounter = document.getElementById("note-counter");

    function updateCounter() {
        const length = noteTextarea.value.length;
        noteCounter.textContent = length + " character" + (length === 1 ? "" : "s");
    }

    editBtn.addEventListener("click", () => {
        noteView.classList.add("d-none");
        noteForm.classList.remove("d-none");
        discardBtn.classList.remove("d-none");
        editBtn.classList.add("d-none");
        noteTextarea.focus();
        updateCounter();
    });

    noteTextarea.addEventListener("input", updateCounter);

    discardBtn.addEventListener("click", function (e) {
        e.preventDefault();
        location.reload();
    });

    document.querySelectorAll('[data-bs-title]').forEach(el => {
        new bootstrap.Tooltip(el, {
            placement: 'bottom',
            container: 'body'
        });
    });

    if (noteTextarea) {
        const autoResize = () => {
            noteTextarea.style.height = "auto";
            noteTextarea.style.height = noteTextarea.scrollHeight + "px";
        };
        editBtn.addEventListener("click", autoResize);
        noteTextarea.addEventListener("input", autoResize);
        autoResize();
    }

});