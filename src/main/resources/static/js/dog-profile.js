document.addEventListener('DOMContentLoaded', () => {
    const deleteModal = document.getElementById('confirmDeleteModal');
    const deleteForm = document.getElementById('deleteDogForm');

    if (deleteModal && deleteForm) {
        deleteModal.addEventListener('show.bs.modal', function (event) {
            const button = event.relatedTarget;
            const dogId = button.getAttribute('data-dog-id');
            deleteForm.setAttribute('action', `/dog/${dogId}/delete`);
        });
    }

    saveBtn.style.display = 'none';
    discardBtn.style.display = 'none';
    avatarBtn.style.display = 'inline-flex';

    if (window.hasFormErrors === true) {
        if (typeof editBtn !== 'undefined' && editBtn) {
            editBtn.click();
        }
    }

    document.querySelectorAll('[data-bs-title]').forEach(el => {
        new bootstrap.Tooltip(el, {
            placement: 'bottom',
            container: 'body'
        });
    });

});

const editBtn = document.getElementById('editBtn');
const discardBtn = document.getElementById('discardBtn');
const saveBtn = document.getElementById('saveBtn');
const avatarBtn = document.getElementById('changeAvatarBtn');

const dogInputs = document.querySelectorAll('#editDogForm input.form-control, #editDogForm select');
const prefInputs = document.querySelectorAll('#preferencesForm input.form-control');
const prefSelects = document.querySelectorAll('#preferencesForm select');

const ageWrapper = document.getElementById('ageWrapper');
const birthdateWrapper = document.getElementById('birthdateWrapper');

editBtn.addEventListener('click', () => {

    dogInputs.forEach(i => i.disabled = false);
    prefInputs.forEach(i => i.disabled = false);
    prefSelects.forEach(s => s.disabled = false);

    if (ageWrapper && birthdateWrapper) {
        ageWrapper.classList.add('d-none');
        birthdateWrapper.classList.remove('d-none');
    }

    avatarBtn.style.display = 'none';
    editBtn.style.display = 'none';

    discardBtn.style.display = 'inline-flex';
    saveBtn.style.display = 'inline-flex';

    const weeklyView = document.getElementById('weeklyGoalView');
    const weeklyEdit = document.getElementById('weeklyGoalEdit');
    if (weeklyView && weeklyEdit) {
        weeklyView.classList.add('d-none');
        weeklyEdit.classList.remove('d-none');
    }
});

function selectAvatar(el) {

    document.querySelectorAll('.avatar-option').forEach(img => {
        img.classList.remove('selected-avatar');
    });

    el.classList.add('selected-avatar');

    const src = el.dataset.avatar;

    const hidden = document.getElementById('avatarUrlInput');
    const img = document.getElementById('mainDogAvatar')
        || document.querySelector('.dog-card-img img')
        || document.querySelector('.selected-avatar img');

    if (img) img.src = src;
    if (hidden) hidden.value = src.replace('/images/', '');

}