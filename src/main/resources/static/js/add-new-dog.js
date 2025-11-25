function selectAvatar(el) {
    const src = el.dataset.avatar;
    document.getElementById("avatarPreview").src = src;
    document.getElementById("avatarUrl").value = src;

    const modalElement = document.getElementById('avatarModal');
    const modal = bootstrap.Modal.getInstance(modalElement);
    modal.hide();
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