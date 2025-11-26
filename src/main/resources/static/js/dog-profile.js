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

    // enable dog form
    dogInputs.forEach(i => i.disabled = false);

    // enable preference form
    prefInputs.forEach(i => i.disabled = false);
    prefSelects.forEach(s => s.disabled = false);

    // swap age to birthdate
    if (ageWrapper && birthdateWrapper) {
        ageWrapper.classList.add('d-none');
        birthdateWrapper.classList.remove('d-none');
    }

    avatarBtn.style.display = 'none';
    editBtn.style.display = 'none';

    discardBtn.style.display = 'inline-flex';
    saveBtn.style.display = 'inline-flex';

    // Swap weekly goal view/edit
    const weeklyView = document.getElementById('weeklyGoalView');
    const weeklyEdit = document.getElementById('weeklyGoalEdit');
    if (weeklyView && weeklyEdit) {
        weeklyView.classList.add('d-none');
        weeklyEdit.classList.remove('d-none');
    }
});

function selectAvatar(el) {
    const src = el.dataset.avatar;
    document.querySelector('.dog-card-img img').src = src;

    // Add hidden input if not exists
    let hidden = document.querySelector('#editDogForm input[name="avatarUrl"]');
    if (!hidden) {
        hidden = document.createElement('input');
        hidden.type = 'hidden';
        hidden.name = 'avatarUrl';
        document.getElementById('editDogForm').appendChild(hidden);
    }

    hidden.value = src.replace('/images/','');

    const modalEl = document.getElementById('avatarModal');
    const modal = bootstrap.Modal.getInstance(modalEl);
    modal.hide();
}