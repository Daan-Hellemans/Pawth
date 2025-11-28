function selectAvatar(el) {
    document.querySelectorAll('.avatar-option').forEach(img => {
        img.classList.remove('selected-avatar');
    });

    el.classList.add('selected-avatar');

    const src = el.dataset.avatar;
    const hidden = document.getElementById('avatarUrlInput');

    const img = document.getElementById('mainUserAvatar')
        || document.querySelector('.selected-avatar img');

    if (img) img.src = src;
    if (hidden) hidden.value = src.replace('/images/', '');
}

document.addEventListener('DOMContentLoaded', () => {

    const editBtn = document.getElementById('editBtn');
    const discardBtn = document.getElementById('discardBtn');
    const saveBtn = document.getElementById('saveBtn');
    const avatarBtn = document.getElementById('changeAvatarBtn');

    const userInputs = document.querySelectorAll('#editUserForm input.form-control:not(.static-field), #editUserForm textarea');
    const prefInputs = document.querySelectorAll('#preferencesForm input.form-control, #preferencesForm input.form-check-input');
    const prefSelects = document.querySelectorAll('#preferencesForm select');

    const passwordWrapper = document.getElementById('passwordWrapper');
    const remindersCheckbox = document.getElementById('remindersEnabled');
    const reminderTimeWrapper = document.getElementById('reminderTimeWrapper');

    if (!editBtn) return;

    saveBtn.style.display = 'none';
    discardBtn.style.display = 'none';
    if (avatarBtn) avatarBtn.style.display = 'inline-flex';

    if (window.hasFormErrors === true) {
        editBtn.click();
    }

    document.querySelectorAll('[data-bs-title]').forEach(el => {
        new bootstrap.Tooltip(el, {
            placement: 'bottom',
            container: 'body'
        });
    });


    if (remindersCheckbox && reminderTimeWrapper) {
        remindersCheckbox.addEventListener('change', function() {
            if (this.checked) {
                reminderTimeWrapper.classList.remove('d-none');
            } else {
                reminderTimeWrapper.classList.add('d-none');
            }
        });
    }

    editBtn.addEventListener('click', () => {
        userInputs.forEach(i => i.disabled = false);
        prefInputs.forEach(i => i.disabled = false);
        prefSelects.forEach(s => s.disabled = false);

        if (passwordWrapper) {
            passwordWrapper.classList.remove('d-none');
        }

        if (avatarBtn) avatarBtn.style.display = 'none';
        editBtn.style.display = 'none';

        discardBtn.style.display = 'inline-flex';
        saveBtn.style.display = 'inline-flex';
    });
});