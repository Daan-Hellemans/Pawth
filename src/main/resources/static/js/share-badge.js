document.addEventListener('DOMContentLoaded', function() {
    const linkInput = document.getElementById('shareLink');
    if (linkInput) {
        linkInput.value = window.location.href;
    }
});

function copyToClipboard() {
    const linkInput = document.getElementById('shareLink');
    linkInput.select();
    navigator.clipboard.writeText(linkInput.value).then();
}
