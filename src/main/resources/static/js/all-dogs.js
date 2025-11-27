document.addEventListener('DOMContentLoaded', () => {

    const selector = document.querySelector('.dog-selector');
    const carousel = document.getElementById('dogCardsCarousel');
    const buttons = selector ? selector.querySelectorAll('.dog-avatar-btn') : [];

    if (carousel && buttons.length > 0) {
        buttons.forEach((btn, index) => {
            btn.addEventListener('click', (e) => {
                e.stopPropagation();
                const carouselInstance = bootstrap.Carousel.getOrCreateInstance(carousel);
                carouselInstance.to(index);

                buttons.forEach(b => b.classList.remove('active'));
                btn.classList.add('active');
            });
        });

        carousel.addEventListener('slid.bs.carousel', function (event) {
            buttons.forEach(b => b.classList.remove('active'));
            if (buttons[event.to]) {
                buttons[event.to].classList.add('active');
            }
        });
    }

    // Delete confirmation modal logic
    const deleteModal = document.getElementById('confirmDeleteModal');
    const deleteForm = document.getElementById('deleteDogForm');

    if (deleteModal && deleteForm) {
        deleteModal.addEventListener('show.bs.modal', function (event) {
            const button = event.relatedTarget;
            const dogId = button.getAttribute('data-dog-id');
            deleteForm.setAttribute('action', `/dog/${dogId}/delete`);
        });
    }

    // Make card clickable w/o affecting inner buttons (such as delete)
    document.querySelectorAll('.dog-card-wrapper').forEach(card => {
        card.style.cursor = 'pointer';
        card.style.pointerEvents = 'auto';

        card.addEventListener('click', function(e) {
            if (e.target.closest('button') || e.target.closest('a')) return;
            const href = this.getAttribute('data-href');
            if (href) window.location.href = href;
        });
    });

});