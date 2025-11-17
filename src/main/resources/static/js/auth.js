document.addEventListener('DOMContentLoaded', function() {
    var signupForm = document.querySelector('form[action="/signup"]');
    if (signupForm) {
        signupForm.addEventListener('submit', function(event) {
            var pw = signupForm.querySelector('input[name="password"]').value;
            var cpw = signupForm.querySelector('input[name="confirmPassword"]').value;
            if (pw !== cpw) {
                event.preventDefault();
                alert('Passwords do not match!');
            }
        });
    }
});
