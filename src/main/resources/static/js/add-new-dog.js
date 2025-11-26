function selectAvatar(el) {

    document.querySelectorAll('.avatar-option').forEach(img => {
        img.classList.remove('selected-avatar');
    });

    el.classList.add('selected-avatar');

    const src = el.dataset.avatar;

    const preview = document.getElementById("avatarPreview");
    if (preview) {
        preview.src = src;
    }

    const avatarUrlInput = document.getElementById("avatarUrl");
    if (avatarUrlInput) {
        avatarUrlInput.value = src.replace('/images/', '');
    }

    const modalElement = document.getElementById('avatarModal');
    const modal = bootstrap.Modal.getInstance(modalElement);
    if (modal) modal.hide();
}

const fileInput = document.getElementById("customAvatarInput");
const preview = document.getElementById("avatarPreview");

if (fileInput && preview) {
    fileInput.addEventListener("change", function () {
        const file = this.files && this.files[0];
        if (!file) return;

        const reader = new FileReader();
        reader.onload = (e) => {
            preview.src = e.target.result;
        };
        reader.readAsDataURL(file);

        const avatarUrlInput = document.getElementById("avatarUrl");
        if (avatarUrlInput) avatarUrlInput.value = "";
    });
}

document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('[data-bs-title]').forEach(el => {
        new bootstrap.Tooltip(el, {
            placement: 'bottom',
            container: 'body'
        });
    });
});