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

const MAX_SIZE = 1024 * 1024; // 1MB

if (fileInput && preview) {
    fileInput.addEventListener("change", async function () {
        const file = this.files && this.files[0];
        if (!file) return;

        let finalFile = file;
        if (file.size > MAX_SIZE)
            finalFile = await resizeImage(file);

        if (finalFile.size > MAX_SIZE) {
            alert("Image is still larger than 1MB after resizing.");
            this.value = "";
            return;
        }

        const dt = new DataTransfer();
        dt.items.add(finalFile);
        this.files = dt.files;

        const reader = new FileReader();
        reader.onload = (e) => { preview.src = e.target.result };
        reader.readAsDataURL(finalFile);

        const avatarUrlInput = document.getElementById("avatarUrl");
        if (avatarUrlInput) avatarUrlInput.value = "";
    });
}

function resizeImage(file) {
    return new Promise(resolve => {
        const img = new Image();
        const url = URL.createObjectURL(file);

        img.onload = () => {
            const canvas = document.createElement("canvas");
            const maxSize = 768;

            let { width, height } = img;

            if (width > height) {
                if (width > maxSize) {
                    height *= maxSize / width;
                    width = maxSize;
                }
            } else {
                if (height > maxSize) {
                    width *= maxSize / height;
                    height = maxSize;
                }
            }

            canvas.width = width;
            canvas.height = height;

            const ctx = canvas.getContext("2d");
            ctx.drawImage(img, 0, 0, width, height);

            canvas.toBlob(blob => {
                const newFile = new File( [blob],
                    file.name.replace(/\.\w+$/, '.jpg'),
                    { type: "image/jpeg", lastModified: Date.now() }
                );

                resolve(newFile);
            }, "image/jpeg", .9);
        };

        img.src = url;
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