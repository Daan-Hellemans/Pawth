document.addEventListener("DOMContentLoaded", () => {
    const goalInput = document.getElementById("weekly-goal");
    const goalTypeSelect = document.getElementById("goal-type");

    const defaults = {
        METERS: 61950,
        MINUTES: 420,
        TIMES: 7
    };

    goalTypeSelect.addEventListener("change", () => {
        const selected = goalTypeSelect.value;
        if (defaults[selected] !== undefined)
            goalInput.value = defaults[selected];
    });

    if (!goalInput.value) updateDefaultValue();
});