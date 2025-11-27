document.addEventListener("DOMContentLoaded", () => {
    const goalInput = document.getElementById("weekly-goal");
    const goalTypeSelect = document.getElementById("goal-type");

    const defaults = {
        METERS: 61950,
        MINUTES: 420,
        TIMES: 7
    };

    const maximums = {
        METERS: 991200,
        MINUTES: 10080,
        TIMES: 168
    };

    goalTypeSelect.addEventListener("change", () => {
        const selected = goalTypeSelect.value;
        if (defaults[selected] !== undefined) {
            goalInput.value = defaults[selected];
            goalInput.max = maximums[selected];
        }
    });

    if (!goalInput.value) updateDefaultValue();
});